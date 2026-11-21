package com.care.nursing.domain;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.care.common.core.domain.BaseEntity;

/**
 * 护理计划项目明细对象 nursing_project_plan
 * <p>
 * 描述「某个护理项目在某计划中的执行规则」：执行时间点、执行周期（天/周/月）与频次。
 * 一个计划下可有多个明细，计划保存时整体覆盖写入。
 *
 * @author wwty
 * @date 2026-10-21
 */
public class NursingProjectPlan extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键 */
    private Long id;

    /** 计划id */
    @NotNull(message = "护理计划不能为空")
    private Long planId;

    /** 项目id */
    @NotNull(message = "护理项目不能为空")
    private Long projectId;

    /** 计划执行时间（如 08:00、12:30，按字符串存储以兼容多种格式） */
    @Size(max = 50, message = "执行时间长度不能超过50个字符")
    private String executeTime;

    /** 执行周期（0：天，1：周，2：月） */
    @NotNull(message = "执行周期不能为空")
    @Min(value = 0, message = "执行周期取值只能为0、1、2")
    private Integer executeCycle;

    /** 执行频次（每个周期执行几次） */
    @NotNull(message = "执行频次不能为空")
    @Min(value = 1, message = "执行频次至少为1")
    private Integer executeFrequency;

    /** 项目名称（非数据库字段，联表带出用于前端展示） */
    private String projectName;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setPlanId(Long planId) {
        this.planId = planId;
    }

    public Long getPlanId() {
        return planId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setExecuteTime(String executeTime) {
        this.executeTime = executeTime;
    }

    public String getExecuteTime() {
        return executeTime;
    }

    public void setExecuteCycle(Integer executeCycle) {
        this.executeCycle = executeCycle;
    }

    public Integer getExecuteCycle() {
        return executeCycle;
    }

    public void setExecuteFrequency(Integer executeFrequency) {
        this.executeFrequency = executeFrequency;
    }

    public Integer getExecuteFrequency() {
        return executeFrequency;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public String getProjectName() {
        return projectName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("planId", getPlanId())
                .append("projectId", getProjectId())
                .append("executeTime", getExecuteTime())
                .append("executeCycle", getExecuteCycle())
                .append("executeFrequency", getExecuteFrequency())
                .toString();
    }
}
