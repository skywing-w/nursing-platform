package com.care.nursing.service;

import java.util.List;

import com.care.nursing.domain.NursingPlan;
import com.care.nursing.domain.NursingProjectPlan;

/**
 * 护理计划 Service 接口。
 *
 * @author wwty
 * @date 2026-10-21
 */
public interface INursingPlanService {

    /**
     * 查询护理计划详情（含项目明细）。
     *
     * @param id 主键
     * @return 护理计划，projectPlans 已填充；不存在返回 null
     */
    NursingPlan selectNursingPlanById(Long id);

    /**
     * 查询护理计划列表（不含明细）。
     *
     * @param nursingPlan 查询条件
     * @return 护理计划集合
     */
    List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan);

    /**
     * 查询所有启用的护理计划（下拉用）。
     *
     * @return 护理计划集合
     */
    List<NursingPlan> selectNursingPlanAll();

    /**
     * 新增护理计划，同时保存项目明细。
     *
     * @param nursingPlan 护理计划（含 projectPlans）
     * @return 影响行数
     */
    int insertNursingPlan(NursingPlan nursingPlan);

    /**
     * 修改护理计划，明细整体覆盖。
     *
     * @param nursingPlan 护理计划（含 projectPlans）
     * @return 影响行数
     */
    int updateNursingPlan(NursingPlan nursingPlan);

    /**
     * 批量删除护理计划及其明细。
     *
     * @param ids 主键数组
     * @return 影响行数
     */
    int deleteNursingPlanByIds(Long[] ids);

    /**
     * 查询某个计划的明细列表。
     *
     * @param planId 计划 id
     * @return 明细集合
     */
    List<NursingProjectPlan> selectProjectsByPlanId(Long planId);

    /**
     * 统计引用了指定计划的护理等级数量。
     *
     * @param planId 计划 id
     * @return 引用数量
     */
    int countLevelsByPlanId(Long planId);
}
