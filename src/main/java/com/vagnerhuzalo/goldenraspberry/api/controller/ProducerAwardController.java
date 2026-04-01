package com.vagnerhuzalo.goldenraspberry.api.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vagnerhuzalo.goldenraspberry.api.dto.ProducerIntervalResponse;
import com.vagnerhuzalo.goldenraspberry.api.service.ProducerAwardIntervalService;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/producers")
@RequiredArgsConstructor
public class ProducerAwardController {

    private final ProducerAwardIntervalService producerAwardIntervalService;

    @GetMapping("/intervals")
    public ProducerIntervalResponse getAwardIntervals() {
        return producerAwardIntervalService.getProducerAwardIntervals();
    }
}