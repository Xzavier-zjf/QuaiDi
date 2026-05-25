package com.quaidi.smartlocker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.quaidi.smartlocker.dto.PackageDepositRequest;
import com.quaidi.smartlocker.dto.PackagePickupRequest;
import com.quaidi.smartlocker.entity.ExpressPackage;
import com.quaidi.smartlocker.entity.LockerCompartment;
import com.quaidi.smartlocker.mapper.ExpressPackageMapper;
import com.quaidi.smartlocker.service.ExpressPackageService;
import com.quaidi.smartlocker.service.LockerCompartmentService;
import com.quaidi.smartlocker.service.NotificationRecordService;
import com.quaidi.smartlocker.util.PickupCodeUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 快递包裹Service实现类
 * 
 * @author QuaiDi
 * @since 2025-08-26
 */
@Service
public class ExpressPackageServiceImpl extends ServiceImpl<ExpressPackageMapper, ExpressPackage> implements ExpressPackageService {

    @Autowired
    private ExpressPackageMapper expressPackageMapper;

    @Autowired
    private LockerCompartmentService lockerCompartmentService;

    @Autowired
    private NotificationRecordService notificationRecordService;

    @Override
    @Transactional
    public ExpressPackage depositPackage(PackageDepositRequest request) {
        // 检查快递单号是否已存在
        ExpressPackage existingPackage = getByTrackingNumber(request.getTrackingNumber());
        if (existingPackage != null) {
            throw new RuntimeException("快递单号已存在");
        }

        // 分配柜格
        LockerCompartment compartment = lockerCompartmentService.allocateSmartCompartment(request.getPackageSize());
        if (compartment == null) {
            throw new RuntimeException("没有可用的" + request.getPackageSize() + "尺寸兼容柜格");
        }

        // 创建包裹记录
        ExpressPackage expressPackage = new ExpressPackage();
        expressPackage.setTrackingNumber(request.getTrackingNumber());
        expressPackage.setPickupCode(PickupCodeUtil.generatePickupCode());
        expressPackage.setSenderName(request.getSenderName());
        expressPackage.setSenderPhone(request.getSenderPhone());
        expressPackage.setRecipientName(request.getRecipientName());
        expressPackage.setRecipientPhone(request.getRecipientPhone());
        expressPackage.setRecipientAddress(request.getRecipientAddress());
        expressPackage.setExpressCompanyId(request.getExpressCompanyId());
        expressPackage.setCompartmentId(compartment.getId());
        expressPackage.setPackageSize(request.getPackageSize());
        expressPackage.setPackageStatus("DEPOSITED");
        expressPackage.setNotificationStatus("PENDING");
        expressPackage.setReminderCount(0);
        expressPackage.setDepositTime(LocalDateTime.now());
        // 设置过期时间为3天后
        expressPackage.setExpireTime(LocalDateTime.now().plusDays(3));

        expressPackageMapper.insert(expressPackage);
        notificationRecordService.createPackageNotification(
                expressPackage,
                "DEPOSIT",
                "您的快递已存入柜格" + compartment.getCompartmentCode() + "，取件码：" + expressPackage.getPickupCode()
        );
        expressPackage.setNotificationStatus("SENT");
        expressPackageMapper.updateById(expressPackage);
        return expressPackage;
    }

    @Override
    @Transactional
    public ExpressPackage pickupPackage(PackagePickupRequest request) {
        // 根据取件码和电话查找包裹
        ExpressPackage expressPackage = getByPickupCodeAndPhone(request.getPickupCode(), request.getRecipientPhone());
        if (expressPackage == null) {
            throw new RuntimeException("包裹不存在或取件码/电话号码错误");
        }

        // 检查包裹状态
        if (!"DEPOSITED".equals(expressPackage.getPackageStatus())) {
            throw new RuntimeException("包裹已被取走或状态异常");
        }

        // 检查是否过期
        if (expressPackage.getExpireTime() != null && LocalDateTime.now().isAfter(expressPackage.getExpireTime())) {
            throw new RuntimeException("包裹已过期");
        }

        // 更新包裹状态
        expressPackage.setPackageStatus("PICKED_UP");
        expressPackage.setPickupTime(LocalDateTime.now());
        expressPackageMapper.updateById(expressPackage);

        // 释放柜格
        if (expressPackage.getCompartmentId() != null) {
            lockerCompartmentService.releaseCompartment(expressPackage.getCompartmentId());
        }

        return expressPackage;
    }

    @Override
    public ExpressPackage getByTrackingNumber(String trackingNumber) {
        return expressPackageMapper.findByTrackingNumber(trackingNumber);
    }

    @Override
    public ExpressPackage getByPickupCodeAndPhone(String pickupCode, String recipientPhone) {
        return expressPackageMapper.findByPickupCodeAndPhone(pickupCode, recipientPhone);
    }

    @Override
    public ExpressPackage getByPickupCode(String pickupCode) {
        return expressPackageMapper.findByPickupCode(pickupCode);
    }

    @Override
    @Transactional
    public Map<String, Object> scanExpiredPackages() {
        LocalDateTime now = LocalDateTime.now();
        List<ExpressPackage> depositedPackages = lambdaQuery()
                .eq(ExpressPackage::getPackageStatus, "DEPOSITED")
                .list();

        int expiredCount = 0;
        int warningCount = 0;

        for (ExpressPackage expressPackage : depositedPackages) {
            if (expressPackage.getExpireTime() == null) {
                continue;
            }

            if (now.isAfter(expressPackage.getExpireTime())) {
                expressPackage.setPackageStatus("EXPIRED");
                expressPackage.setReminderCount(safeReminderCount(expressPackage) + 1);
                expressPackage.setNotificationStatus("SENT");
                expressPackageMapper.updateById(expressPackage);
                notificationRecordService.createPackageNotification(
                        expressPackage,
                        "EXPIRED",
                        "您的快递已超期，请尽快联系管理员处理，单号：" + expressPackage.getTrackingNumber()
                );
                expiredCount++;
            } else if (!now.plusHours(24).isBefore(expressPackage.getExpireTime())) {
                if (notificationRecordService.hasPackageNotification(expressPackage.getId(), "EXPIRING")) {
                    continue;
                }
                expressPackage.setReminderCount(safeReminderCount(expressPackage) + 1);
                expressPackage.setNotificationStatus("SENT");
                expressPackageMapper.updateById(expressPackage);
                notificationRecordService.createPackageNotification(
                        expressPackage,
                        "EXPIRING",
                        "您的快递将在24小时内到期，请及时取件，取件码：" + expressPackage.getPickupCode()
                );
                warningCount++;
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("expiredCount", expiredCount);
        result.put("warningCount", warningCount);
        result.put("scanTime", now);
        return result;
    }

    @Override
    @Transactional
    public ExpressPackage markException(Long id, String reason) {
        ExpressPackage expressPackage = getById(id);
        if (expressPackage == null) {
            throw new RuntimeException("包裹不存在");
        }
        if ("PICKED_UP".equals(expressPackage.getPackageStatus())) {
            throw new RuntimeException("已取件包裹不能标记为异常件");
        }

        expressPackage.setPackageStatus("EXCEPTION");
        expressPackage.setExceptionReason(reason);
        expressPackage.setNotificationStatus("SENT");
        expressPackageMapper.updateById(expressPackage);
        notificationRecordService.createPackageNotification(
                expressPackage,
                "EXCEPTION",
                "您的快递被标记为异常件，原因：" + reason
        );
        return expressPackage;
    }

    @Override
    @Transactional
    public ExpressPackage completeException(Long id, boolean releaseCompartment) {
        ExpressPackage expressPackage = getById(id);
        if (expressPackage == null) {
            throw new RuntimeException("包裹不存在");
        }
        if (!"EXCEPTION".equals(expressPackage.getPackageStatus())) {
            throw new RuntimeException("只有异常件可以执行处理完成操作");
        }

        expressPackage.setExceptionReason(appendExceptionAction(expressPackage.getExceptionReason(), releaseCompartment));
        if (releaseCompartment && expressPackage.getCompartmentId() != null) {
            lockerCompartmentService.releaseCompartment(expressPackage.getCompartmentId());
            expressPackage.setCompartmentId(null);
            expressPackage.setPackageStatus("PICKED_UP");
            expressPackage.setPickupTime(LocalDateTime.now());
        }
        expressPackageMapper.updateById(expressPackage);
        return expressPackage;
    }

    @Override
    public Map<String, Object> getDashboardOverview() {
        Map<String, Object> overview = new HashMap<>();
        Map<String, Long> compartmentStats = lockerCompartmentService.getCompartmentStatusStatistics();
        long total = compartmentStats.getOrDefault("TOTAL", 0L);
        long occupied = compartmentStats.getOrDefault("OCCUPIED", 0L);
        BigDecimal usageRate = total == 0 ? BigDecimal.ZERO :
                BigDecimal.valueOf(occupied * 100.0 / total).setScale(2, RoundingMode.HALF_UP);

        LocalDate today = LocalDate.now();
        LocalDateTime start = today.atStartOfDay();
        LocalDateTime end = today.plusDays(1).atStartOfDay();

        overview.put("compartmentStats", compartmentStats);
        overview.put("usageRate", usageRate);
        overview.put("todayDeposits", countByTimeRange("depositTime", start, end));
        overview.put("todayPickups", countByTimeRange("pickupTime", start, end));
        overview.put("expiredPackages", lambdaQuery().eq(ExpressPackage::getPackageStatus, "EXPIRED").count());
        overview.put("exceptionPackages", lambdaQuery().eq(ExpressPackage::getPackageStatus, "EXCEPTION").count());
        overview.put("expiringSoonPackages", lambdaQuery()
                .eq(ExpressPackage::getPackageStatus, "DEPOSITED")
                .le(ExpressPackage::getExpireTime, LocalDateTime.now().plusHours(24))
                .gt(ExpressPackage::getExpireTime, LocalDateTime.now())
                .count());
        overview.put("availableBySize", getAvailableBySize());
        return overview;
    }

    private long countByTimeRange(String column, LocalDateTime start, LocalDateTime end) {
        LambdaQueryWrapper<ExpressPackage> wrapper = new LambdaQueryWrapper<>();
        if ("depositTime".equals(column)) {
            wrapper.ge(ExpressPackage::getDepositTime, start).lt(ExpressPackage::getDepositTime, end);
        } else {
            wrapper.ge(ExpressPackage::getPickupTime, start).lt(ExpressPackage::getPickupTime, end);
        }
        return count(wrapper);
    }

    private Map<String, Long> getAvailableBySize() {
        Map<String, Long> result = new HashMap<>();
        result.put("SMALL", lockerCompartmentService.lambdaQuery()
                .eq(LockerCompartment::getCompartmentStatus, "AVAILABLE")
                .eq(LockerCompartment::getCompartmentSize, "SMALL").count());
        result.put("MEDIUM", lockerCompartmentService.lambdaQuery()
                .eq(LockerCompartment::getCompartmentStatus, "AVAILABLE")
                .eq(LockerCompartment::getCompartmentSize, "MEDIUM").count());
        result.put("LARGE", lockerCompartmentService.lambdaQuery()
                .eq(LockerCompartment::getCompartmentStatus, "AVAILABLE")
                .eq(LockerCompartment::getCompartmentSize, "LARGE").count());
        return result;
    }

    private int safeReminderCount(ExpressPackage expressPackage) {
        return expressPackage.getReminderCount() == null ? 0 : expressPackage.getReminderCount();
    }

    private String appendExceptionAction(String reason, boolean releaseCompartment) {
        String action = releaseCompartment ? "处理完成，柜格已释放" : "处理完成，柜格保持占用";
        if (reason == null || reason.trim().isEmpty()) {
            return action;
        }
        return reason + "；" + action;
    }
}
