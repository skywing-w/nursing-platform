package com.care.nursing.domain;

import java.math.BigDecimal;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.care.common.annotation.Excel;
import com.care.common.core.domain.BaseEntity;

/**
 * 护理等级对象 nursing_level
 * <p>
 * 护理等级用于把「护理计划 + 费用」打包成可售卖的套餐（如一级护理、二级护理），
 * 因此等级必须绑定一个护理计划（lplanId）。
 *
 * @author wwty
 * @date 2026-10-21
 */
public class NursingLevel extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 主键ID */
    private Long id;

    /** 等级名称 */
    @NotBlank(message = "等级名称不能为空")
    @Size(max = 50, message = "等级名称长度不能超过50个字符")
    @Excel(name = "等级名称")
    private String name;

    /** 护理计划ID */
    @NotNull(message = "护理计划不能为空")
    @Excel(name = "护理计划ID")
    private Long lplanId;

    /** 护理费用（元） */
    @NotNull(message = "护理费用不能为空")
    @DecimalMin(value = "0", message = "护理费用不能为负数")
    @Excel(name = "护理费用")
    private BigDecimal fee;

    /** 状态（0：禁用，1：启用） */
    @Min(value = 0, message = "状态取值只能为0或1")
    @Max(value = 1, message = "状态取值只能为0或1")
    @Excel(name = "状态", readConverterExp = "0=禁用,1=启用")
    private Integer status;

    /** 等级说明 */
    @Size(max = 255, message = "等级说明长度不能超过255个字符")
    @Excel(name = "等级说明")
    private String description;

    /** 关联的护理计划名称（非数据库字段，列表查询时联表带出，便于前端直接展示） */
    @Excel(name = "护理计划")
    private String planName;

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setLplanId(Long lplanId) {
        this.lplanId = lplanId;
    }

    public Long getLplanId() {
        return lplanId;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getStatus() {
        return status;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public String getPlanName() {
        return planName;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("name", getName())
                .append("lplanId", getLplanId())
                .append("fee", getFee())
                .append("status", getStatus())
                .append("description", getDescription())
                .append("remark", getRemark())
                .append("createTime", getCreateTime())
                .append("updateTime", getUpdateTime())
                .toString();
    }
}
