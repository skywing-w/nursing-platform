package com.care.nursing.service.impl;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import com.care.common.exception.ServiceException;
import com.care.common.utils.DateUtils;
import com.care.nursing.domain.NursingLevel;
import com.care.nursing.mapper.NursingLevelMapper;
import com.care.nursing.service.INursingLevelService;

/**
 * 护理等级 Service 业务层处理。
 *
 * @author wwty
 * @date 2026-10-21
 */
@Service
public class NursingLevelServiceImpl implements INursingLevelService {

    private static final Logger log = LoggerFactory.getLogger(NursingLevelServiceImpl.class);

    @Autowired
    private NursingLevelMapper nursingLevelMapper;

    @Override
    public NursingLevel selectNursingLevelById(Long id) {
        if (id == null) {
            return null;
        }
        return nursingLevelMapper.selectNursingLevelById(id);
    }

    @Override
    public List<NursingLevel> selectNursingLevelList(NursingLevel nursingLevel) {
        return nursingLevelMapper.selectNursingLevelList(nursingLevel);
    }

    @Override
    public List<NursingLevel> selectNursingLevelAll() {
        return nursingLevelMapper.selectNursingLevelAll();
    }

    /**
     * 新增护理等级。
     * <p>
     * 表上 name 有唯一索引，重复名称会抛 {@code DuplicateKeyException}，
     * 这里转换成业务异常，让前端拿到「等级名称已存在」而不是「系统异常」。
     */
    @Override
    public int insertNursingLevel(NursingLevel nursingLevel) {
        nursingLevel.setCreateTime(DateUtils.getNowDate());
        try {
            int rows = nursingLevelMapper.insertNursingLevel(nursingLevel);
            log.info("新增护理等级 name={} rows={}", nursingLevel.getName(), rows);
            return rows;
        } catch (DuplicateKeyException e) {
            throw new ServiceException("等级名称已存在：" + nursingLevel.getName());
        }
    }

    @Override
    public int updateNursingLevel(NursingLevel nursingLevel) {
        nursingLevel.setUpdateTime(DateUtils.getNowDate());
        try {
            int rows = nursingLevelMapper.updateNursingLevel(nursingLevel);
            log.info("修改护理等级 id={} rows={}", nursingLevel.getId(), rows);
            return rows;
        } catch (DuplicateKeyException e) {
            throw new ServiceException("等级名称已存在：" + nursingLevel.getName());
        }
    }

    @Override
    public int deleteNursingLevelByIds(Long[] ids) {
        if (ids == null || ids.length == 0) {
            log.warn("批量删除护理等级失败：主键集合为空");
            return 0;
        }
        int rows = nursingLevelMapper.deleteNursingLevelByIds(ids);
        log.info("批量删除护理等级 count={} rows={}", ids.length, rows);
        return rows;
    }
}
