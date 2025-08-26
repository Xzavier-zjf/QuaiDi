package com.quaidi.smartlocker.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.quaidi.smartlocker.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper接口
 * 
 * @author QuaiDi
 * @since 2025-08-26
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {

}