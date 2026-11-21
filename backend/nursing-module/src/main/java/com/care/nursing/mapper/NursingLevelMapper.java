package com.care.nursing.mapper;

import java.util.List;

import com.care.nursing.domain.NursingLevel;

/**
 * 护理等级 Mapper 接口。
 *
 * @author wwty
 * @date 2026-10-21
 */
public interface NursingLevelMapper {

    /**
     * 查询护理等级。
     *
     * @param id 主键
     * @return 护理等级；不存在返回 null
     */
    NursingLevel selectNursingLevelById(Long id);

    /**
     * 查询护理等级列表（联表带出护理计划名称）。
     *
     * @param nursingLevel 查询条件（名称模糊、状态精确）
     * @return 护理等级集合
     */
    List<NursingLevel> selectNursingLevelList(NursingLevel nursingLevel);

    /**
     * 查询所有启用的护理等级，供下拉选择。
     *
     * @return 护理等级集合
     */
    List<NursingLevel> selectNursingLevelAll();

    /**
     * 新增护理等级。
     *
     * @param nursingLevel 护理等级
     * @return 影响行数
     */
    int insertNursingLevel(NursingLevel nursingLevel);

    /**
     * 修改护理等级。
     *
     * @param nursingLevel 护理等级
     * @return 影响行数
     */
    int updateNursingLevel(NursingLevel nursingLevel);

    /**
     * 批量删除护理等级。
     *
     * @param ids 主键数组
     * @return 影响行数
     */
    int deleteNursingLevelByIds(Long[] ids);

    /**
     * 统计引用了指定护理计划的等级数量，用于删除计划前的占用校验。
     *
     * @param planId 护理计划 id
     * @return 引用数量
     */
    int countByPlanId(Long planId);
}
