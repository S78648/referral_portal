package com.portal.referralportal.util;

import com.portal.referralportal.repository.helper.DynamicSortHelper;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class DynamicSortUtil {

    /**
     * Map DTO property name → actual entity field name
     */
    private static final Map<String, String> DTO_TO_EMPLOYEE_ENTITY_FIELD_MAP = Map.of(
            "employeeName", "name",
            "email", "email",
            "country", "country",
            "totalReferralsMade", "totalReferrals",
            "successfulReferrals", "totalHired",
            "creditedAmount","payout",
            "pendingAmount","pendingPayout",
            "incentiveEarned", "incentiveEarned", // computed field, not in Employee
            "rank", "rank" // computed field
    );

    private static final Map<String, String> DTO_TO_CANDIDATE_ENTITY_FIELD_MAP = Map.ofEntries(
            Map.entry("candidateName", "name"),
            Map.entry("email", "email"),
            Map.entry("location", "location"),
            Map.entry("country", "location"),
            Map.entry("referredDate", "dateReferred"),
            Map.entry("position", "position"), // since job name is fetched via reqId join// computed via transaction
            Map.entry("currentStatus", "status"),
            Map.entry("employmentStatus", "status"),
            Map.entry("currentStage", "stage"),
            Map.entry("stage", "stage")
    );

    /**
     * Resolves entity field name from DTO field name.
     * Chooses correct mapping based on entity class type.
     */
    public static String resolveEntityField(Class<?> entityClass, String dtoField) {
        if (entityClass == null || dtoField == null) return dtoField;

        // 🔹 Check if it's Employee-like
        if (entityClass.getSimpleName().equalsIgnoreCase("Employee")) {
            return DTO_TO_EMPLOYEE_ENTITY_FIELD_MAP.getOrDefault(dtoField, dtoField);
        }

        // 🔹 Check if it's Candidate-like
        if (entityClass.getSimpleName().equalsIgnoreCase("Candidate")) {
            return DTO_TO_CANDIDATE_ENTITY_FIELD_MAP.getOrDefault(dtoField, dtoField);
        }

        // Default fallback
        return dtoField;
    }

    /**
     * Generic method for safe pageable fetch and sorting
     */
    public <E, R> Page<R> fetchWithConditionalSorting(
            JpaSpecificationExecutor<E> repository,
            Specification<E> spec,
            Pageable pageable,
            Class<E> entityClass,
            Function<E, R> mapper,
            Map<String, Function<R, Comparable>> fieldExtractors,
            DynamicSortHelper<E> sortHelper
    ) {
        // Step 1️⃣ Extract sort details from DTO
        String sortByDto = pageable.getSort().isSorted()
                ? pageable.getSort().iterator().next().getProperty()
                : "createdDate";

        Sort.Direction direction = pageable.getSort().isSorted()
                ? pageable.getSort().iterator().next().getDirection()
                : Sort.Direction.DESC;

        // Step 2️⃣ Resolve to entity field dynamically
        String sortByEntity = resolveEntityField(entityClass, sortByDto);

        // Step 3️⃣ Check if field exists in entity
        boolean isEntityField = isFieldInEntity(entityClass, sortByEntity);

        // Step 4️⃣ Build Pageable with resolved field
        Pageable fetchPageable = isEntityField
                ? PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), Sort.by(direction, sortByEntity))
                : PageRequest.of(pageable.getPageNumber(), pageable.getPageSize());

        // Step 5️⃣ Fetch from repository
        Page<E> entityPage = repository.findAll(spec, fetchPageable);

        // Step 6️⃣ Map entities → DTOs
        List<R> mappedList = entityPage.stream().map(mapper).collect(Collectors.toList());
        Page<R> dtoPage = new PageImpl<>(mappedList, pageable, entityPage.getTotalElements());

        // Step 7️⃣ In-memory sort if computed
        return isEntityField
                ? dtoPage
                : sortHelper.applyInMemorySort(dtoPage, pageable, entityClass, fieldExtractors);
    }

    /**
     * Checks if field exists in entity class, using correct mapping
     */
    public static boolean isFieldInEntity(Class<?> entityClass, String dtoField) {
        String entityField = resolveEntityField(entityClass, dtoField);
        if (entityField == null || entityField.isBlank()) return false;

        Class<?> current = entityClass;
        while (current != null && current != Object.class) {
            for (Field f : current.getDeclaredFields()) {
                if (f.getName().equalsIgnoreCase(entityField)) {
                    return true;
                }
            }
            current = current.getSuperclass();
        }
        return false;
    }
}

