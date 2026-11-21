package com.care.nursing.mapper;

import java.util.List;

import com.care.nursing.domain.NursingPlan;
import com.care.nursing.domain.NursingProjectPlan;

/**
 * 护理计划 Mapper 接口。
 *
 * @author wwty
 * @date 2026-10-21
 */
public interface NursingPlanMapper {

    /**
     * 查询护理计划（不含明细）。
     *
     * @param id 主键
     * @return 护理计划；不存在返回 null
     */
    NursingPlan selectNursingPlanById(Long id);

    /**
     * 查询护理计划列表。
     *
     * @param nursingPlan 查询条件（名称模糊、状态精确）
     * @return 护理计划集合
     */
    List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan);

    /**
     * 查询所有启用的护理计划，供下拉选择。
     *
     * @return 护理计划集合
     */
    List<NursingPlan> selectNursingPlanAll();

    /**
     * 新增护理计划。
     *
     * @param nursingPlan 护理计划
     * @return 影响行数
     */
    int insertNursingPlan(NursingPlan nursingPlan);

    /**
     * 修改护理计划。
     *
     * @param nursingPlan 护理计划
     * @return 影响行数
     */
    int updateNursingPlan(NursingPlan nursingPlan);

    /**
     * 批量删除护理计划。
     *
     * @param ids 主键数组
     * @return 影响行数
     */
    int deleteNursingPlanByIds(Long[] ids);

    /**
     * 查询计划下的项目明细（联表带出项目名称）。
     *
     * @param planId 计划 id
     * @return 明细集合
     */
    List<NursingProjectPlan> selectProjectsByPlanId(Long planId);
}
