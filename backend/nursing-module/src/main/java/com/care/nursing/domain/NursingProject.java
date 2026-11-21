package com.care.nursing.domain;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import com.care.common.annotation.Excel;
import com.care.common.core.domain.BaseEntity;

/**
 * 护理项目对象 nursing_project
 * <p>
 * 字段校验说明：仅对「传了值但取值非法」的情况做拦截（长度、数值范围），
 * 不强制要求全部字段必填，以免影响部分字段更新的场景；
 * 名称与状态是业务必填项，因此使用 {@code @NotBlank} / {@code @Min} 约束。
 *
 * @author wwty
 * @date 2026-10-21
 */
public class NursingProject extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /** 编号（主键，新增时为空） */
    private Long id;

    /** 名称 */
    @NotBlank(message = "护理项目名称不能为空")
    @Size(max = 50, message = "护理项目名称长度不能超过50个字符")
    @Excel(name = "名称")
    private String name;

    /** 排序号，越小越靠前 */
    @Min(value = 0, message = "排序号不能为负数")
    @Excel(name = "排序号")
    private Integer orderNo;

    /** 单位（如 次、小时、天） */
    @Size(max = 20, message = "单位长度不能超过20个字符")
    @Excel(name = "单位")
    private String unit;

    /** 价格，单位元，允许两位小数 */
    @DecimalMin(value = "0", message = "价格不能为负数")
    @Excel(name = "价格")
    private BigDecimal price;

    /** 图片地址 */
    @Size(max = 255, message = "图片地址长度不能超过255个字符")
    @Excel(name = "图片")
    private String image;

    /** 护理要求 */
    @Size(max = 500, message = "护理要求长度不能超过500个字符")
    @Excel(name = "护理要求")
    private String nursingRequirement;

    /**
     * 状态（0：禁用，1：启用）
     * <p>
     * 格式遵循 RuoYi 约定 {@code 值=文案,值=文案}（英文逗号分隔），写错会导致导出 Excel 显示错乱。
     */
    @Min(value = 0, message = "状态取值只能为0或1")
    @Max(value = 1, message = "状态取值只能为0或1")
    @Excel(name = "状态", readConverterExp = "0=禁用,1=启用")
    private Integer status;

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

    public void setOrderNo(Integer orderNo) {
        this.orderNo = orderNo;
    }

    public Integer getOrderNo() {
        return orderNo;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getUnit() {
        return unit;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getImage() {
        return image;
    }

    public void setNursingRequirement(String nursingRequirement) {
        this.nursingRequirement = nursingRequirement;
    }

    public String getNursingRequirement() {
        return nursingRequirement;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this, ToStringStyle.MULTI_LINE_STYLE)
                .append("id", getId())
                .append("name", getName())
                .append("orderNo", getOrderNo())
                .append("unit", getUnit())
                .append("price", getPrice())
                .append("image", getImage())
                .append("nursingRequirement", getNursingRequirement())
                .append("status", getStatus())
                .append("createBy", getCreateBy())
                .append("updateBy", getUpdateBy())
                .append("remark", getRemark())
                .append("createTime", getCreateTime())
                .append("updateTime", getUpdateTime())
                .toString();
    }
}
