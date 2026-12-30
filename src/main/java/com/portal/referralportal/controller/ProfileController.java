package com.portal.referralportal.controller;


import com.portal.referralportal.dto.custom.EmployeeRankingResult;
import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.request.UserProfileUpdateRequest;
import com.portal.referralportal.dto.response.EmployeeUnifiedResponse;
import com.portal.referralportal.dto.response.UserResponse;
import com.portal.referralportal.exception.EntityNotFoundException;
import com.portal.referralportal.service.ProfileService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.*;

@RestController
@RequestMapping("/users")
@Validated
public class ProfileController {

    private final ProfileService profileService;


    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }


    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
    @GetMapping
    public ResponseEntity<?> getUserDetails(
            @RequestParam @NotNull @Positive Long id,
            @RequestParam @NotBlank String role) {
        try {
            Object user = profileService.getUserDetails(id, role);
            return ResponseEntity.ok(user);
        } catch (EntityNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/list")
    public PagedResponse<UserResponse> getAllUsers(
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createdDate") String sortBy,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String status
    ) {
        Sort.Direction direction = ascending ? Sort.Direction.ASC : Sort.Direction.DESC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
        return profileService.getAllUsers(search,status,pageable);
    }

    @PreAuthorize("hasRole('ADMIN')")
	@PostMapping
	public ResponseEntity<?> createUser(@RequestParam @NotBlank String name,
										@RequestParam @NotBlank String email,
										@RequestParam @NotBlank String role,
										@RequestParam @NotBlank String country) {
        return profileService.createUser(name, email, role, country);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{role}")
    public ResponseEntity<?> updateUser(
            @PathVariable @NotBlank String role,
            @RequestParam @NotNull @Positive Long id,
            @RequestBody @Valid UserProfileUpdateRequest request
    ) {
        return profileService.updateUser(role, id, request);
    }


    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/employee/ranking")
    public ResponseEntity<EmployeeRankingResult> getEmployeeRanking(
            @RequestParam(required = false) String reqId,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String search,
            @RequestParam(required = false,defaultValue = "0") int page,
            @RequestParam(required = false,defaultValue = "20") int size,
            @RequestParam(required = false,defaultValue = "rank") String sortBy,
            @RequestParam(required = false,defaultValue = "true") boolean ascending,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date start,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date end
    ) {
        EmployeeRankingResult result = profileService.getEmployeeRanking(reqId, country, search, page, size, start,end,sortBy,ascending);
        return ResponseEntity.ok(result);
    }


    //EMPLOYEE PAYOUT LIST
    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/employee/tracker")
    public ResponseEntity<PagedResponse<EmployeeUnifiedResponse>> getEmployeeTrack(
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(defaultValue = "createdDate") String sortBy,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String period) {
        return ResponseEntity.ok(profileService.getEmployeeTracking(period, search,page,pageSize,sortBy,ascending));
    }

    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/employee/details/{employeeId}")
    public ResponseEntity<EmployeeUnifiedResponse> getEmployeeDetails(@PathVariable @NotNull @Positive Long employeeId){
        EmployeeUnifiedResponse response = profileService.getEmployeeDetails(employeeId);
        return ResponseEntity.ok(response);
    }


    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/employee/payout")
    public ResponseEntity<PagedResponse<EmployeeUnifiedResponse>> getEmployeePayout(
            @RequestParam(defaultValue = "true") boolean ascending,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(defaultValue = "createdDate") String sortBy,
            @RequestParam(required = false) String payoutStatus) {

        return ResponseEntity.ok(profileService.getEmployeePayout(payoutStatus ,page,pageSize,sortBy,ascending));
    }



}
