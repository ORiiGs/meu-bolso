package com.meubolso.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.meubolso.dto.DashboardResponseDTO;
import com.meubolso.security.AuthenticatedUser;
import com.meubolso.service.DashboardService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    // Exemplo: GET /dashboard?month=2026-12
    @GetMapping
    public DashboardResponseDTO getDashboard(
            @RequestParam(required = false) String month,
            Authentication authentication
    ) {
        return dashboardService.getDashboard(month, AuthenticatedUser.from(authentication));
    }
}
