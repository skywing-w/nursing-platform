package com.care.nursing.domain;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.care.common.annotation.Excel;
import com.care.common.core.domain.BaseEntity;

/**
 * 护理计划对象 nursing_plan
 * <p>
 * 护理计划 = 一个「计划头」+ 若干「计划项目明细」（nursing_project_plan）。
 * 明细描述某项目多久执行一次，例如「血压测量，每 1 天 1 次」。
 *
 * @author wwty
 * @date 2026-10-21
 */
public class NursingPlan extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 编号 */
    private Long id;

    /** 排序号 */
    @Min(value = 0, message = "排序号不能为负数")
    @Excel(name = "排序号")
    private Integer sortNo;

    /** 计划名称 */
    @NotBlank(message = "护理计划名称不能为空")
    @Size(max = 255, message = "护理计划名称长度不能超过255个字符")
    @Excel(name = "护理计划名称")
    private String planName;

    /** 状态（0：禁用，1：启用） */
    @Min(value = 0, message = "状态取值只能为0或1")
    @Max(value = 1, message = "状态取值只能为0或1")
    @Excel(name = "状态", readConverterExp = "0=禁用,1=启用")
    private Integer status;

    /** 计划项目明细（非数据库字段，新增/修改时一并提交，详情查询时一并返回） */
    @Valid
    private List<NursingProjectPlan> projectPlans;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setSortNo(Integer sortNo) {
        this.sortNo = sortNo;
    }

    public Integer getSortNo() {
        return sortNo;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getPlanName() {
        return planName;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getStatus() {
        return status;
    }

    public List<NursingProjectPlan> getProjectPlans() {
        return projectPlans;
    }

    public void setProjectPlans(List<NursingProjectPlan> projectPlans) {
        this.projectPlans = projectPlans;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("sortNo", getSortNo())
                .append("planName", getPlanName())
                .append("status", getStatus())
                .append("remark", getRemark())
                .append("createTime", getCreateTime())
                .append("updateTime", getUpdateTime())
                .toString();
    }
}
