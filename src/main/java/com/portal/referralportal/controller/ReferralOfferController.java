package com.portal.referralportal.controller;


import com.portal.referralportal.dto.custom.PagedResponse;
import com.portal.referralportal.dto.request.ReferralOfferRequest;
import com.portal.referralportal.dto.response.ReferralOfferResponse;
import com.portal.referralportal.model.Merchandise;
import com.portal.referralportal.model.ReferralOffer;
import com.portal.referralportal.service.ReferralOfferService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.validation.annotation.Validated;

import java.util.*;

@PreAuthorize("hasAnyRole('ADMIN','RECRUITER')")
@RestController
@RequestMapping("/offers")
@Validated
public class ReferralOfferController {

    private final ReferralOfferService referralOfferService;

    public ReferralOfferController(ReferralOfferService referralOfferService) {
        this.referralOfferService = referralOfferService;
    }



    @PostMapping
    public ResponseEntity<?> createReferralOffer(@Valid @RequestBody ReferralOfferRequest request) {
        String type = request.offerType().name();
        return switch (type.toLowerCase()) {
            case "normal" -> ResponseEntity.ok(referralOfferService.createNormalReferralOffer(request));
            case "promotional" -> ResponseEntity.ok(referralOfferService.createPromotionalReferralOffer(request));
            default -> ResponseEntity.badRequest().body("Unsupported referral type: " + type);
        };
    }


    @PutMapping("/{offerId}")
    public ResponseEntity<Map<String, Object>> updateExistingOffers(
            @PathVariable Long offerId,
            @RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date endDate) {
        Map<String, Object> response = referralOfferService.updateOfferEndDate(offerId, endDate);
        return ResponseEntity.ok(response);
    }


    @GetMapping("/details/{offerId}")
    public ResponseEntity<Map<String, Object>> getReferralOfferDetails(@PathVariable Long offerId) {
        Map<String, Object> details = referralOfferService.getReferralOfferDetails(offerId);
        return ResponseEntity.ok(details);
    }


    @GetMapping("/card/{offerId}")
    public PagedResponse<ReferralOfferResponse> getReferralOfferCardDetails(@PathVariable Long offerId) {
        return referralOfferService.getReferralOfferCardDetails(offerId);
    }


    @GetMapping("/list/{recruiterId}")
    public ResponseEntity<?> getPastOffersList(@PathVariable Long recruiterId,
                                               @RequestParam String type,
                                               @RequestParam String subType,
                                               @RequestParam String incentiveType) {

        return ResponseEntity.ok(
                referralOfferService.getOffersByRecruiter(recruiterId, type, subType, incentiveType)
        );
    }

    // POST: Add a new merchandise


    @PostMapping("/merchandise")
    public ResponseEntity<Merchandise> addMerchandise(@RequestParam String name) {
        Merchandise saved = referralOfferService.addMerchandise(name);
        return ResponseEntity.ok(saved);
    }

    // GET: Fetch all merchandise


    @GetMapping("/merchandise")
    public ResponseEntity<List<Map<String,Object>>> getMerchandiseList() {
        List<Map<String,Object>> list = referralOfferService.getAllMerchandise();
        return ResponseEntity.ok(list);
    }

}
