package com.quaidi.smartlocker.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.quaidi.smartlocker.entity.ExpressCompany;

import java.util.List;

/**
 * 快递公司Service接口
 * 
 * @author QuaiDi
 * @since 2025-08-26
 */
public interface ExpressCompanyService extends IService<ExpressCompany> {

    /**
     * 获取所有启用的快递公司
     * 
     * @return 快递公司列表
     */
    List<ExpressCompany> getAllActiveCompanies();

    /**
     * 根据公司编码获取快递公司
     * 
     * @param companyCode 公司编码
     * @return 快递公司
     */
    ExpressCompany getByCompanyCode(String companyCode);
}