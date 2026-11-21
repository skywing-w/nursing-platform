package com.care.nursing.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.care.nursing.domain.NursingProjectPlan;

/**
 * 护理计划项目明细 Mapper 接口。
 * <p>
 * 明细只随计划整体维护（保存时先删后插），因此不提供单条更新方法。
 *
 * @author wwty
 * @date 2026-10-21
 */
public interface NursingProjectPlanMapper {

    /**
     * 批量写入明细。
     *
     * @param list 明细集合，调用方需保证非空
     * @return 影响行数
     */
    int batchInsert(@Param("list") List<NursingProjectPlan> list);

    /**
     * 按计划 id 删除其全部明细。
     *
     * @param planId 计划 id
     * @return 影响行数
     */
    int deleteByPlanId(Long planId);

    /**
     * 按计划 id 批量删除明细。
     *
     * @param planIds 计划 id 数组
     * @return 影响行数
     */
    int deleteByPlanIds(Long[] planIds);
}
