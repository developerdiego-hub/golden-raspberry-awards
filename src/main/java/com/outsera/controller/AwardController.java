package com.outsera.controller;

import com.outsera.dto.IntervalResponseDto;
import com.outsera.service.AwardService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/awards")
public class AwardController {

    private final AwardService service;

    public AwardController(AwardService service) {
        this.service = service;
    }

    @GetMapping("/intervals")
    public ResponseEntity<IntervalResponseDto> getIntervals() {
        return ResponseEntity.ok(service.getProducerWinIntervals());
    }
}
