package com.quaidi.smartlocker.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.quaidi.smartlocker.entity.LockerCompartment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 智能柜格Mapper接口
 * 
 * @author QuaiDi
 * @since 2025-08-26
 */
@Mapper
public interface LockerCompartmentMapper extends BaseMapper<LockerCompartment> {

    /**
     * 根据尺寸和状态查找可用柜格
     */
    @Select("SELECT * FROM locker_compartment WHERE compartment_size = #{size} AND compartment_status = 'AVAILABLE' AND deleted = 0 LIMIT 1")
    LockerCompartment findAvailableCompartmentBySize(@Param("size") String size);

    /**
     * 根据候选尺寸智能查找可用柜格
     */
    @Select({
            "<script>",
            "SELECT * FROM locker_compartment",
            "WHERE compartment_status = 'AVAILABLE' AND deleted = 0",
            "AND compartment_size IN",
            "<foreach collection='sizes' item='size' open='(' separator=',' close=')'>",
            "#{size}",
            "</foreach>",
            "ORDER BY FIELD(compartment_size,",
            "<foreach collection='sizes' item='size' separator=','>",
            "#{size}",
            "</foreach>",
            "), floor_number, position_number",
            "LIMIT 1",
            "</script>"
    })
    LockerCompartment findBestAvailableCompartment(@Param("sizes") List<String> sizes);

    /**
     * 仅当柜格仍可用时占用，避免并发存件抢占同一柜格
     */
    @Update("UPDATE locker_compartment SET compartment_status = 'OCCUPIED' WHERE id = #{id} AND compartment_status = 'AVAILABLE' AND deleted = 0")
    int occupyIfAvailable(@Param("id") Long id);

    /**
     * 获取按楼层分组的柜格列表
     */
    @Select("SELECT * FROM locker_compartment WHERE deleted = 0 ORDER BY floor_number, position_number")
    List<LockerCompartment> findAllGroupByFloor();
}
