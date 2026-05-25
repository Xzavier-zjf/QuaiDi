package com.quaidi.smartlocker.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.quaidi.smartlocker.entity.ExpressPackage;
import com.quaidi.smartlocker.entity.NotificationRecord;
import com.quaidi.smartlocker.mapper.NotificationRecordMapper;
import com.quaidi.smartlocker.service.NotificationRecordService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 通知记录Service实现类
 *
 * @author QuaiDi
 * @since 2026-05-25
 */
@Service
public class NotificationRecordServiceImpl extends ServiceImpl<NotificationRecordMapper, NotificationRecord>
        implements NotificationRecordService {

    @Override
    public NotificationRecord createPackageNotification(ExpressPackage expressPackage, String type, String content) {
        NotificationRecord record = new NotificationRecord();
        record.setPackageId(expressPackage.getId());
        record.setTrackingNumber(expressPackage.getTrackingNumber());
        record.setRecipientPhone(expressPackage.getRecipientPhone());
        record.setNotificationType(type);
        record.setNotificationContent(content);
        record.setSendStatus("SENT");
        record.setSendTime(LocalDateTime.now());
        save(record);
        return record;
    }

    @Override
    public boolean hasPackageNotification(Long packageId, String type) {
        LambdaQueryWrapper<NotificationRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(NotificationRecord::getPackageId, packageId)
                .eq(NotificationRecord::getNotificationType, type);
        return count(wrapper) > 0;
    }
}
