package com.care.nursing.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.care.common.exception.ServiceException;
import com.care.common.utils.DateUtils;
import com.care.nursing.domain.NursingPlan;
import com.care.nursing.domain.NursingProjectPlan;
import com.care.nursing.mapper.NursingLevelMapper;
import com.care.nursing.mapper.NursingPlanMapper;
import com.care.nursing.mapper.NursingProjectPlanMapper;
import com.care.nursing.service.INursingPlanService;

/**
 * 护理计划 Service 业务层处理。
 * <p>
 * 计划头与项目明细是一个整体：保存时先写头、再整体覆盖明细；
 * 删除时先判断是否已被护理等级引用，避免产生「等级指向已删除计划」的脏数据。
 *
 * @author wwty
 * @date 2026-10-21
 */
@Service
public class NursingPlanServiceImpl implements INursingPlanService {

    private static final Logger log = LoggerFactory.getLogger(NursingPlanServiceImpl.class);

    @Autowired
    private NursingPlanMapper nursingPlanMapper;

    @Autowired
    private NursingProjectPlanMapper nursingProjectPlanMapper;

    @Autowired
    private NursingLevelMapper nursingLevelMapper;

    @Override
    public NursingPlan selectNursingPlanById(Long id) {
        if (id == null) {
            return null;
        }
        NursingPlan plan = nursingPlanMapper.selectNursingPlanById(id);
        if (plan != null) {
            // 明细随详情一起返回，前端编辑弹窗需要回显
            plan.setProjectPlans(nursingPlanMapper.selectProjectsByPlanId(id));
        }
        return plan;
    }

    @Override
    public List<NursingPlan> selectNursingPlanList(NursingPlan nursingPlan) {
        return nursingPlanMapper.selectNursingPlanList(nursingPlan);
    }

    @Override
    public List<NursingPlan> selectNursingPlanAll() {
        return nursingPlanMapper.selectNursingPlanAll();
    }

    /**
     * 新增护理计划并写入明细。
     *
     * @param nursingPlan 计划（含 projectPlans）
     * @return 影响行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int insertNursingPlan(NursingPlan nursingPlan) {
        nursingPlan.setCreateTime(DateUtils.getNowDate());
        int rows;
        try {
            rows = nursingPlanMapper.insertNursingPlan(nursingPlan);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("护理计划名称已存在：" + nursingPlan.getPlanName());
        }
        saveProjectPlans(nursingPlan);
        log.info("新增护理计划 id={} name={} 明细={}条", nursingPlan.getId(), nursingPlan.getPlanName(),
                sizeOf(nursingPlan.getProjectPlans()));
        return rows;
    }

    /**
     * 修改护理计划，明细整体覆盖（先删后插）。
     *
     * @param nursingPlan 计划（含 projectPlans）
     * @return 影响行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int updateNursingPlan(NursingPlan nursingPlan) {
        if (nursingPlan.getId() == null) {
            throw new ServiceException("护理计划主键不能为空");
        }
        nursingPlan.setUpdateTime(DateUtils.getNowDate());
        int rows;
        try {
            rows = nursingPlanMapper.updateNursingPlan(nursingPlan);
        } catch (DuplicateKeyException e) {
            throw new ServiceException("护理计划名称已存在：" + nursingPlan.getPlanName());
        }
        // 明细以本次提交为准：先清空再写入，避免残留被删掉的项目
        nursingProjectPlanMapper.deleteByPlanId(nursingPlan.getId());
        saveProjectPlans(nursingPlan);
        log.info("修改护理计划 id={} 明细={}条", nursingPlan.getId(), sizeOf(nursingPlan.getProjectPlans()));
        return rows;
    }

    /**
     * 批量删除护理计划及其明细。
     * <p>
     * 被护理等级引用的计划不允许删除，否则等级会指向不存在的计划。
     *
     * @param ids 主键数组
     * @return 影响行数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int deleteNursingPlanByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            log.warn("批量删除护理计划失败：主键集合为空");
            return 0;
        }
        for (Long id : ids) {
            int used = nursingLevelMapper.countByPlanId(id);
            if (used > 0) {
                throw new ServiceException("护理计划（id=" + id + "）已被 " + used + " 个护理等级引用，无法删除");
            }
        }
        nursingProjectPlanMapper.deleteByPlanIds(ids);
        int rows = nursingPlanMapper.deleteNursingPlanByIds(ids);
        log.info("批量删除护理计划 count={} rows={}", ids.length, rows);
        return rows;
    }

    @Override
    public List<NursingProjectPlan> selectProjectsByPlanId(Long planId) {
        if (planId == null) {
            return List.of();
        }
        return nursingPlanMapper.selectProjectsByPlanId(planId);
    }

    @Override
    public int countLevelsByPlanId(Long planId) {
        return planId == null ? 0 : nursingLevelMapper.countByPlanId(planId);
    }

    /**
     * 写入计划明细。
     *
     * @param nursingPlan 计划对象，主键需已存在
     */
    private void saveProjectPlans(NursingPlan nursingPlan) {
        List<NursingProjectPlan> details = nursingPlan.getProjectPlans();
        if (details == null || details.isEmpty()) {
            return;
        }
        for (NursingProjectPlan detail : details) {
            // 明细的 planId 以计划头为准，避免前端漏传或传错
            detail.setPlanId(nursingPlan.getId());
        }
        nursingProjectPlanMapper.batchInsert(details);
    }

    private int sizeOf(List<NursingProjectPlan> list) {
        return list == null ? 0 : list.size();
    }
}
