package com.quaidi.smartlocker.controller;

import com.quaidi.smartlocker.common.Result;
import com.quaidi.smartlocker.service.ExpressPackageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 运营看板Controller
 *
 * @author QuaiDi
 * @since 2026-05-25
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired
    private ExpressPackageService expressPackageService;

    @GetMapping("/overview")
    public Result<Map<String, Object>> overview() {
        return Result.success(expressPackageService.getDashboardOverview());
    }
}
