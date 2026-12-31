package com.portal.referralportal.service;


import com.portal.referralportal.audit.Auditable;
import com.portal.referralportal.dto.custom.EmployeeRankingResult;
import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.request.UserProfileUpdateRequest;
import com.portal.referralportal.dto.response.EmployeeRankingResponse;
import com.portal.referralportal.dto.response.EmployeeUnifiedResponse;
import com.portal.referralportal.dto.response.UserResponse;
import com.portal.referralportal.enums.CandidateStatus;
import com.portal.referralportal.exception.EntityNotFoundException;
import com.portal.referralportal.model.Candidate;
import com.portal.referralportal.model.Employee;
import com.portal.referralportal.model.Recruiter;
import com.portal.referralportal.model.Users;
import com.portal.referralportal.repository.EmployeeRepository;
import com.portal.referralportal.repository.RecruiterRepository;
import com.portal.referralportal.repository.TransactionsRepository;
import com.portal.referralportal.repository.UsersRepository;
import com.portal.referralportal.util.DynamicSortUtil;
import com.portal.referralportal.repository.helper.impl.EmployeeSortHelper;
import com.portal.referralportal.repository.helper.specification.EmployeeSpecification;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.portal.referralportal.repository.helper.specification.UserSpecification.hasSearchValue;
import static com.portal.referralportal.repository.helper.specification.UserSpecification.hasStatus;

@Service
public class ProfileService {

    private final EmployeeRepository employeeRepository;
    private final RecruiterRepository recruiterRepository;
    private final TransactionsRepository transactionsRepository;
    private final EmployeeSortHelper employeeSortHelper;
    private final UsersRepository usersRepository;
    private final DynamicSortUtil dynamicSortUtil;

    public ProfileService(EmployeeRepository employeeRepository, RecruiterRepository recruiterRepository, TransactionsRepository transactionsRepository, EmployeeSortHelper employeeSortHelper, UsersRepository usersRepository, DynamicSortUtil dynamicSortUtil) {
        this.employeeRepository = employeeRepository;
        this.recruiterRepository = recruiterRepository;
        this.transactionsRepository = transactionsRepository;
        this.employeeSortHelper = employeeSortHelper;
        this.usersRepository = usersRepository;
        this.dynamicSortUtil = dynamicSortUtil;
    }

    public Object getUserDetails(Long id, String role) {
        if (role == null) {
            throw new IllegalArgumentException("Role is required");
        }

        switch (role.toLowerCase()) {
            case "employee":
                return employeeRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Employee with ID " + id + " not found"));

            case "recruiter":
            case "admin":
                return recruiterRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Recruiter with ID " + id + " not found"));

            default:
                throw new IllegalArgumentException("Invalid role. Use 'Employee' or 'Recruiter'");
        }
    }

//    public void updateCandidateCounts(Candidate candidate){
//
//    }

//    public void updateCandidatePayouts(Long employeeId,Long Amount){
//
//    }

    public void updateCandidateCounts(
            Candidate candidate,
            CandidateStatus oldStatus,
            CandidateStatus newStatus) {

        if (oldStatus == newStatus) return;

        Employee employee = employeeRepository
                .findById(candidate.getReferrerId())
                .orElseThrow(() ->
                        new IllegalStateException("Employee not found"));

        // 1️⃣ Handle decrement for old status
        adjustCounters(employee, oldStatus, -1);

        // 2️⃣ Handle increment for new status
        adjustCounters(employee, newStatus, +1);

        employee.setUpdatedDate(new Date());
        employeeRepository.save(employee);
    }


    private void adjustCounters(
            Employee employee,
            CandidateStatus status,
            int delta) {

        // Every valid status counts as a referral
        employee.setTotalReferrals(
                safe(employee.getTotalReferrals()) + delta);

        switch (status) {
            case COMPLETED -> employee.setTotalHired(
                    safe(employee.getTotalHired()) + delta);

            case REJECTED -> employee.setRejected(
                    safe(employee.getRejected()) + delta);

            case CANCELLED -> employee.setDeclineReferrals(
                    safe(employee.getDeclineReferrals()) + delta);

            default -> {
                // PENDING, ON_PROCESS → no extra counters
            }
        }
    }


    public void updateCandidatePayoutsToEmployee(
            Long employeeId,
            Double amount,
            CandidateStatus oldStatus,
            CandidateStatus newStatus,
            boolean isCredited) {

        if (oldStatus == newStatus) return;

        Employee employee = employeeRepository
                .findById(employeeId)
                .orElseThrow(() ->
                        new IllegalStateException("Employee not found"));

        // Add possible payout only when entering COMPLETED
        if (oldStatus != CandidateStatus.COMPLETED
                && newStatus == CandidateStatus.COMPLETED) {

            employee.setPossiblePayout(
                    (long) (safe(employee.getPossiblePayout()) + amount));
        }

        if (isCredited) {
            employee.setPayout(
                    (long) (safe(employee.getPayout()) + amount));
        }

        employee.setPendingPayout(
                safe(employee.getPossiblePayout())
                        - safe(employee.getPayout()));

        employee.setUpdatedDate(new Date());
        employeeRepository.save(employee);
    }

    private long safe(Long value) {
        return value == null ? 0L : value;
    }


    public PagedResponse<UserResponse> getAllUsers(String searchValue, String status, Pageable pageable) {

        // Build specification for Users table
        Specification<Users> userSpec = Specification.allOf(hasStatus(status),hasSearchValue(searchValue));

        // Fetch paged Users
        Page<Users> userPage = usersRepository.findAll(userSpec, pageable);

        // Convert to UserResponse
        List<UserResponse> userResponses = new ArrayList<>();
        userPage.getContent().forEach(user -> userResponses.add(
                new UserResponse(
                        user.getId(),
                        user.getName(),
                        user.getEmail(),
                        user.getCountry(),
                        user.getRole(),
                        user.getStatus()
                )
        ));

        long totalElements = userPage.getTotalElements();
        int totalPages = userPage.getTotalPages();

        // Extract sort info
        String sortBy = "";
        String sortDirection = "";
        if (pageable.getSort().isSorted()) {
            Sort.Order order = pageable.getSort().iterator().next(); // take first sort order
            sortBy = order.getProperty();
            sortDirection = order.getDirection().name();
        }

        return new PagedResponse<>(
                userResponses,
                pageable.getPageNumber(),
                totalPages,
                totalElements,
                sortBy,
                sortDirection
        );
    }



    @Auditable(action = "CREATE_USER", entity = "Users", captureBefore = false)
    public ResponseEntity<?> createUser(String name, String email, String role, String country) {
        Date now = new Date();

        // Create master Users record
        Users user = new Users();
        user.setName(name);
        user.setEmail(email);
        user.setRole(role.toLowerCase());
        user.setStatus("pending");
        user.setCountry(country);
        user.setCreatedDate(now);
        user.setUpdatedDate(now);

        Users savedUser = usersRepository.save(user);

        // Create role-specific table entry with user_id reference
        if ("recruiter".equalsIgnoreCase(role)) {
            Recruiter recruiter = new Recruiter();
            recruiter.setName(name);
            recruiter.setEmail(email);
            recruiter.setRole(role.toLowerCase());
            recruiter.setStatus("pending");
            recruiter.setCountry(country);
            recruiter.setCreatedDate(now);
            recruiter.setUpdatedDate(now);
            recruiterRepository.save(recruiter);
            savedUser.setUserId(recruiter.getId());

        } else if ("employee".equalsIgnoreCase(role)) {
            Employee emp = new Employee();
            emp.setName(name);
            emp.setEmail(email);
            emp.setRole(role.toLowerCase());
            emp.setStatus("pending");
            emp.setCountry(country);
            emp.setDeclineReferrals(0L);
            emp.setRejected(0L);
            emp.setTotalReferrals(0L);
            emp.setPendingPayout(0L);
            emp.setTotalHired(0L);
            emp.setPayout(0L);
            emp.setPossiblePayout(0L);
            emp.setCreatedDate(now);
            emp.setUpdatedDate(now);
            employeeRepository.save(emp);
            savedUser.setUserId(emp.getId());
        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid role. Use 'employee' or 'recruiter'."));
        }

        usersRepository.save(savedUser);

        return ResponseEntity.ok(Map.of(
                "message", "User created successfully!",
                "role", role.toLowerCase(),
                "userId", savedUser.getId()
        ));
    }

    @Auditable(action = "UPDATE_USER", entity = "Users", idParam = "id")
    public ResponseEntity<?> updateUser(String role, Long id, UserProfileUpdateRequest request) {
        Optional<Users> optionalUser = usersRepository.findById(id);
        if (optionalUser.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found"));
        }

        Users user = optionalUser.get();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setCountry(request.country());
        user.setStatus(request.status());
        user.setRole(role.toLowerCase());
        user.setUpdatedDate(new Date());
        usersRepository.save(user);

        Long userId = user.getUserId();

        // Update role-specific table
        if ("employee".equalsIgnoreCase(role)) {
            Employee emp = employeeRepository.findById(userId)
                    .orElseGet(Employee::new); // create if missing
            emp.setName(request.name());
            emp.setEmail(request.email());
            emp.setCountry(request.country());
            emp.setStatus(request.status());
            emp.setRole(role.toLowerCase());
            emp.setUpdatedDate(new Date());
            employeeRepository.save(emp);


        } else if ("recruiter".equalsIgnoreCase(role) || "admin".equalsIgnoreCase(role)) {
            Recruiter rec = recruiterRepository.findById(userId)
                    .orElseGet(Recruiter::new); // create if missing
            rec.setName(request.name());
            rec.setEmail(request.email());
            rec.setCountry(request.country());
            rec.setStatus(request.status());
            rec.setRole(role.toLowerCase());
            rec.setUpdatedDate(new Date());
            recruiterRepository.save(rec);

        } else {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Invalid role provided"));
        }

        return ResponseEntity.ok(Map.of(
                "message", "User updated successfully!",
                "role", role.toLowerCase(),
                "userId", id
        ));
    }


    public EmployeeUnifiedResponse getEmployeeDetails(Long employeeId) {

        // Fetch employee
        Employee emp = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + employeeId));

        // Safe parse of numeric fields
        long payout = emp.getPayout()==null?0L:emp.getPayout();
        long pendingPayout = emp.getPendingPayout()==null?0L:emp.getPendingPayout();

        // Safe fetch of latest credit amount
        List<Double> lastCredits = transactionsRepository
                .findLatestPaidAmountByEmployeeId(employeeId, PageRequest.of(0,1));
        double lastCreditAmount = lastCredits.isEmpty() ? 0.0 : lastCredits.get(0);

        // Safe decline referrals
        long declineReferrals = (emp.getDeclineReferrals() != null) ? emp.getDeclineReferrals() : 0L;

        long pendingReferrals = emp.getTotalReferrals() - (declineReferrals + emp.getTotalHired());

        // Build response
        return new EmployeeUnifiedResponse(
                emp.getId(),
                emp.getName(),
                emp.getEmail(),
                emp.getCountry(),
                emp.getMobileNumber(),
                emp.getRole(),
                payout,
                pendingPayout,
                emp.getTotalReferrals(),
                emp.getTotalHired(),
                declineReferrals,
                pendingReferrals,
                payout, // repeated field, consider removing if unnecessary
                lastCreditAmount,
                payout + pendingPayout
        );
    }


public EmployeeRankingResult getEmployeeRanking(
        String reqId,
        String country,
        String searchValue,
        int page,
        int size,
        Date start,
        Date end,
        String sortBy,
        boolean ascending
) {
    int offset = page * size;
    String sortDir = ascending ? "ASC" : "DESC";

    // Format search value for LIKE query
    String searchPattern = null;
    if (searchValue != null && !searchValue.isBlank()) {
        searchPattern = "%" + searchValue.trim() + "%";
    }

    // 🔹 Fetch Top 3 employees (always based on referralsHired)
    List<Map<String, Object>> top3List = employeeRepository.findTop3EmployeeRanking();
    List<EmployeeRankingResponse> topThree = top3List.stream()
            .map(this::mapToResponse)
            .collect(Collectors.toList());

    // 🔹 Fetch filtered, sorted, paginated list from SQL query
    List<Map<String, Object>> pagedList = employeeRepository.findEmployeeRankingPaged(
            reqId,
            country,
            start,
            end,
            searchPattern,
            offset,
            size,
            sortBy,
            sortDir
    );

    // 🔹 Count total records for pagination
    long totalCount = employeeRepository.countEmployeeRanking(reqId, country, start, end, searchPattern);

    // 🔹 Convert to DTO
    List<EmployeeRankingResponse> rankingResponses = pagedList.stream()
            .map(this::mapToResponse)
            .toList();

    // 🔹 Build pageable metadata
    Sort.Direction direction = ascending ? Sort.Direction.ASC : Sort.Direction.DESC;
    Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

    // 🔹 Create Page object
    Page<EmployeeRankingResponse> responsePage = new PageImpl<>(rankingResponses, pageable, totalCount);

    // 🔹 Return combined result (top 3 + paginated list)
    return new EmployeeRankingResult(topThree, responsePage);
}





    private EmployeeRankingResponse mapToResponse(Map<String,Object> row) {
        return new EmployeeRankingResponse(
                ((Number) row.get("rank")).longValue(),
                (String) row.get("reqId"),
                (String) row.get("employeeName"),
                (String) row.get("country"),
                (String) row.get("email"),
                row.get("referralsMade") != null ? ((Number) row.get("referralsMade")).intValue() : 0,
                row.get("referralsHired") != null ? ((Number) row.get("referralsHired")).intValue() : 0,
                row.get("incentiveEarned") != null ? new BigDecimal(row.get("incentiveEarned").toString()) : BigDecimal.ZERO
        );
    }



    // Public method for tracking with search and date filter
    public PagedResponse<EmployeeUnifiedResponse> getEmployeeTracking(
            String period,
            String searchValue,
            int page,
            int size,
            String sortBy,
            boolean ascending) {

        // Map string to enum
        Date fromDate = null;
        Date toDate = null; // inclusive end (now)
        if (period != null) {
            LocalDate now = LocalDate.now(ZoneId.systemDefault());
            LocalDate start;
            switch (period) {
                case "quarterly":
                    start = now.minus(3, ChronoUnit.MONTHS);
                    break;
                case "half_yearly":
                    start = now.minus(6, ChronoUnit.MONTHS);
                    break;
                case "yearly":
                    start = now.minus(12, ChronoUnit.MONTHS);
                    break;
                default:
                    start = null;
            }
            if (start != null) {
                // convert LocalDate to Date at start of day
                fromDate = Date.from(start.atStartOfDay(ZoneId.systemDefault()).toInstant());
                // toDate -> now end of day (or current instant)
                toDate = Date.from(now.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()); // exclusive end
            }
        }

        Specification<Employee> spec = EmployeeSpecification.withFilters(searchValue, null, fromDate,toDate,null,null);
        Pageable pageable = createPageable(page, size, sortBy, ascending);

        return fetchEmployeePage(spec, pageable);
    }

    // Public method for payout filter
    public PagedResponse<EmployeeUnifiedResponse> getEmployeePayout(
            String payoutStatus,
            int page,
            int size,
            String sortBy,
            boolean ascending) {

        Specification<Employee> spec = EmployeeSpecification.withFilters(null, payoutStatus, null,null,null,null);
        Pageable pageable = createPageable(page, size, sortBy, ascending);

        return fetchEmployeePage(spec, pageable);
    }

    // 🔹 Private helper to create Pageable
    private Pageable createPageable(int page, int size, String sortBy, boolean ascending) {
        return PageRequest.of(
                page,
                size,
                ascending ? Sort.Direction.ASC : Sort.Direction.DESC,
                sortBy
        );
    }

    // 🔹 Private helper to fetch page and map to response
    private PagedResponse<EmployeeUnifiedResponse> fetchEmployeePage(
            Specification<Employee> spec, Pageable pageable) {

        Map<String, Function<EmployeeUnifiedResponse, Comparable>> fieldExtractors = Map.of(
                "incentiveEarned", EmployeeUnifiedResponse::incentiveEarned
        );

        Page<EmployeeUnifiedResponse> page = dynamicSortUtil.fetchWithConditionalSorting(
                employeeRepository,
                spec,
                pageable,
                Employee.class,
                this::mapToUnifiedResponse,
                fieldExtractors,
                employeeSortHelper
        );

        String sortBy = pageable.getSort().isSorted()
                ? pageable.getSort().iterator().next().getProperty()
                : "createdDate";

        String sortDirection = pageable.getSort().isSorted()
                ? pageable.getSort().iterator().next().getDirection().name()
                : "DESC";

        return new PagedResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getTotalPages(),
                page.getTotalElements(),
                sortBy,
                sortDirection
        );
    }



    private EmployeeUnifiedResponse mapToUnifiedResponse(Employee emp) {
        long totalReferrals = safeLong(emp.getTotalReferrals());
        long totalHired = safeLong(emp.getTotalHired());
        long declined = safeLong(emp.getDeclineReferrals());
        long pending = Math.max(0L, totalReferrals - (declined + totalHired));
        long payout = safeLong(emp.getPayout());
        long pendingPayout = safeLong(emp.getPendingPayout());
        long incentiveEarned = payout + pendingPayout;

        return new EmployeeUnifiedResponse(
                emp.getId(),
                emp.getName(),
                emp.getEmail(),
                emp.getCountry(),
                emp.getMobileNumber(),
                emp.getRole(),
                payout,
                pendingPayout,
                totalReferrals,
                totalHired,
                declined,
                pending,
                incentiveEarned,
                0.0,
                0L
        );
    }


    private Long safeLong(Long value) {
        return value != null ? value : 0L;
    }



}
