package com.quaidi.smartlocker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.quaidi.smartlocker.entity.ExpressPackage;
import com.quaidi.smartlocker.entity.NotificationRecord;

/**
 * 通知记录Service接口
 *
 * @author QuaiDi
 * @since 2026-05-25
 */
public interface NotificationRecordService extends IService<NotificationRecord> {

    NotificationRecord createPackageNotification(ExpressPackage expressPackage, String type, String content);

    boolean hasPackageNotification(Long packageId, String type);
}
