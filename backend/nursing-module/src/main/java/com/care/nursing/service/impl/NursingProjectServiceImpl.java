package com.care.nursing.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.care.common.utils.DateUtils;
import com.care.nursing.domain.NursingProject;
import com.care.nursing.mapper.NursingProjectMapper;
import com.care.nursing.service.INursingProjectService;

/**
 * 护理项目 Service 业务层处理。
 * <p>
 * 业务规则：新增/修改时由服务端统一填充时间字段，避免依赖前端传入；
 * 删除与查询对空入参做防御，避免生成非法 SQL。
 *
 * @author wwty
 * @date 2026-10-21
 */
@Service
public class NursingProjectServiceImpl implements INursingProjectService {

    /** 说明：项目未引入 Lombok，这里使用 SLF4J 原生方式声明日志对象 */
    private static final Logger log = LoggerFactory.getLogger(NursingProjectServiceImpl.class);

    @Autowired
    private NursingProjectMapper nursingProjectMapper;

    /**
     * 查询护理项目。
     *
     * @param id 护理项目主键
     * @return 护理项目；入参为空或记录不存在时返回 null
     */
    @Override
    public NursingProject selectNursingProjectById(Long id) {
        if (id == null) {
            log.warn("查询护理项目失败：主键为空");
            return null;
        }
        return nursingProjectMapper.selectNursingProjectById(id);
    }

    /**
     * 查询护理项目列表。
     *
     * @param nursingProject 查询条件，可为空（表示无条件查询）
     * @return 护理项目集合
     */
    @Override
    public List<NursingProject> selectNursingProjectList(NursingProject nursingProject) {
        return nursingProjectMapper.selectNursingProjectList(nursingProject);
    }

    /**
     * 查询所有启用的护理项目。
     *
     * @return 启用的护理项目集合
     */
    @Override
    public List<NursingProject> selectNursingProjectAll() {
        return nursingProjectMapper.selectNursingProjectAll();
    }

    /**
     * 新增护理项目。
     *
     * @param nursingProject 护理项目
     * @return 影响行数
     */
    @Override
    public int insertNursingProject(NursingProject nursingProject) {
        nursingProject.setCreateTime(DateUtils.getNowDate());
        int rows = nursingProjectMapper.insertNursingProject(nursingProject);
        log.info("新增护理项目 name={} rows={}", nursingProject.getName(), rows);
        return rows;
    }

    /**
     * 修改护理项目。
     *
     * @param nursingProject 护理项目，必须携带主键
     * @return 影响行数
     */
    @Override
    public int updateNursingProject(NursingProject nursingProject) {
        nursingProject.setUpdateTime(DateUtils.getNowDate());
        int rows = nursingProjectMapper.updateNursingProject(nursingProject);
        log.info("修改护理项目 id={} rows={}", nursingProject.getId(), rows);
        return rows;
    }

    /**
     * 批量删除护理项目。
     *
     * @param ids 需要删除的主键数组
     * @return 影响行数；入参为空时返回 0
     */
    @Override
    public int deleteNursingProjectByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            // 空数组会让 XML 生成 in () 造成 SQL 语法错误
            log.warn("批量删除护理项目失败：主键集合为空");
            return 0;
        }
        int rows = nursingProjectMapper.deleteNursingProjectByIds(ids);
        log.info("批量删除护理项目 count={} rows={}", ids.length, rows);
        return rows;
    }

    /**
     * 删除单个护理项目。
     *
     * @param id 护理项目主键
     * @return 影响行数；入参为空时返回 0
     */
    @Override
    public int deleteNursingProjectById(Long id) {
        if (id == null) {
            log.warn("删除护理项目失败：主键为空");
            return 0;
        }
        int rows = nursingProjectMapper.deleteNursingProjectById(id);
        log.info("删除护理项目 id={} rows={}", id, rows);
        return rows;
    }
}
