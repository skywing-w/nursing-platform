package com.care.nursing.service;

import java.util.List;

import com.care.nursing.domain.NursingLevel;

/**
 * 护理等级 Service 接口。
 *
 * @author wwty
 * @date 2026-10-21
 */
public interface INursingLevelService {

    /**
     * 查询护理等级。
     *
     * @param id 主键
     * @return 护理等级
     */
    NursingLevel selectNursingLevelById(Long id);

    /**
     * 查询护理等级列表。
     *
     * @param nursingLevel 查询条件
     * @return 护理等级集合
     */
    List<NursingLevel> selectNursingLevelList(NursingLevel nursingLevel);

    /**
     * 查询所有启用的护理等级（下拉用）。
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
}
