package com.quaidi.smartlocker.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.quaidi.smartlocker.annotation.RequireRole;
import com.quaidi.smartlocker.common.Result;
import com.quaidi.smartlocker.entity.NotificationRecord;
import com.quaidi.smartlocker.enums.UserRole;
import com.quaidi.smartlocker.service.NotificationRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 通知记录Controller
 *
 * @author QuaiDi
 * @since 2026-05-25
 */
@RestController
@RequestMapping("/api/notifications")
public class NotificationRecordController {

    @Autowired
    private NotificationRecordService notificationRecordService;

    @RequireRole(UserRole.ADMIN)
    @GetMapping("/list")
    public Result<Page<NotificationRecord>> list(@RequestParam(defaultValue = "1") long page,
                                                 @RequestParam(defaultValue = "10") long size,
                                                 @RequestParam(required = false) String type,
                                                 @RequestParam(required = false) String phone) {
        LambdaQueryWrapper<NotificationRecord> wrapper = new LambdaQueryWrapper<>();
        if (type != null && !type.trim().isEmpty()) {
            wrapper.eq(NotificationRecord::getNotificationType, type.trim());
        }
        if (phone != null && !phone.trim().isEmpty()) {
            wrapper.like(NotificationRecord::getRecipientPhone, phone.trim());
        }
        wrapper.orderByDesc(NotificationRecord::getSendTime);
        return Result.success(notificationRecordService.page(new Page<>(page, size), wrapper));
    }
}
