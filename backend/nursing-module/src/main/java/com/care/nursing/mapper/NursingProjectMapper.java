package com.care.nursing.mapper;

import java.util.List;

import com.care.nursing.domain.NursingProject;

/**
 * 护理项目 Mapper 接口。
 * <p>
 * 对应 XML：{@code resources/mapper/nursing/NursingProjectMapper.xml}。
 *
 * @author wwty
 * @date 2026-10-21
 */
public interface NursingProjectMapper {

    /**
     * 查询护理项目。
     *
     * @param id 护理项目主键
     * @return 护理项目；不存在时返回 null
     */
    NursingProject selectNursingProjectById(Long id);

    /**
     * 查询护理项目列表。
     *
     * @param nursingProject 查询条件（名称模糊、状态精确）
     * @return 护理项目集合，无数据时返回空集合
     */
    List<NursingProject> selectNursingProjectList(NursingProject nursingProject);

    /**
     * 查询所有启用的护理项目（下拉选择用）。
     *
     * @return 护理项目集合
     */
    List<NursingProject> selectNursingProjectAll();

    /**
     * 新增护理项目。
     *
     * @param nursingProject 护理项目（插入后回填主键）
     * @return 影响行数
     */
    int insertNursingProject(NursingProject nursingProject);

    /**
     * 修改护理项目（仅更新非空字段）。
     *
     * @param nursingProject 护理项目，必须携带主键
     * @return 影响行数
     */
    int updateNursingProject(NursingProject nursingProject);

    /**
     * 删除单个护理项目。
     *
     * @param id 护理项目主键
     * @return 影响行数
     */
    int deleteNursingProjectById(Long id);

    /**
     * 批量删除护理项目。
     *
     * @param ids 需要删除的主键数组
     * @return 影响行数
     */
    int deleteNursingProjectByIds(Long[] ids);
}
