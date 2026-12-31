package com.portal.referralportal.controller;

import com.portal.referralportal.configuration.SecurityUtils;
import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.response.CandidateTrackResponse;
import com.portal.referralportal.service.TrackService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.*;


@PreAuthorize("hasAnyRole('ADMIN','RECRUITER','EMPLOYEE')")
@RestController
@RequestMapping("/track")
@Validated
public class TrackController {


    private final TrackService trackService;

    public TrackController(TrackService trackService) {
        this.trackService = trackService;
    }


    @GetMapping("/count/{employeeId}")
    public ResponseEntity<Map<String, Integer>> getCandidateCount(@PathVariable Long employeeId) {
        SecurityUtils.assertEmployeeAccess(employeeId);
        return trackService.getCandidateCount(employeeId);
    }


    @GetMapping("/{employeeId}")
    public ResponseEntity<PagedResponse<CandidateTrackResponse>> getCandidateTrackList(
            @PathVariable Long employeeId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String position,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String program,
            @RequestParam(required = false) String stage,
            @RequestParam(required = false,defaultValue = "0") int page,
            @RequestParam(required = false,defaultValue = "10") int size,
            @RequestParam(required = false,defaultValue = "createdDate") String sortBy,
            @RequestParam(required = false,defaultValue = "false") boolean ascending
    ) {
        SecurityUtils.assertEmployeeAccess(employeeId);
        PagedResponse<CandidateTrackResponse> trackList = trackService.getCandidateTracks(
                employeeId,
                status,
                location,
                position,
                search,
                program,
                 page,
                 size,
                 sortBy,
                 ascending,
                stage
        );
        return ResponseEntity.ok(trackList);
    }



    @PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
    @GetMapping("/employees")
    public ResponseEntity<List<Map<String, Object>>> getEmployeeTrackList(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String email) {
        return trackService.getEmployeeList(name, email);
    }


    @GetMapping("/employees/{employeeId}")
    public ResponseEntity<Map<String, Object>> getEmployeeTrackingDetails(@PathVariable Long employeeId) {
        SecurityUtils.assertEmployeeAccess(employeeId);
        Map<String, Object> response = trackService.getEmployeeDetails(employeeId);
        return ResponseEntity.ok(response);
    }


}
