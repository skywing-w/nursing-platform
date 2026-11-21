package com.care.nursing.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.care.common.annotation.Log;
import com.care.common.core.controller.BaseController;
import com.care.common.core.domain.AjaxResult;
import com.care.common.core.page.TableDataInfo;
import com.care.common.enums.BusinessType;
import com.care.common.utils.poi.ExcelUtil;
import com.care.nursing.domain.NursingPlan;
import com.care.nursing.service.INursingPlanService;

/**
 * 护理计划 Controller。
 * <p>
 * 护理计划由「计划头 + 项目明细」组成，详情接口会连带返回明细，
 * 新增/修改接口则整体接收并覆盖明细。
 *
 * @author wwty
 * @date 2026-10-21
 */
@RestController
@RequestMapping("/nursing/nursingPlan")
public class NursingPlanController extends BaseController {

    @Autowired
    private INursingPlanService nursingPlanService;

    /**
     * 查询护理计划列表（分页，不含明细）。
     *
     * @param nursingPlan 查询条件：名称模糊、状态精确
     * @return 分页列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingPlan:list')")
    @GetMapping("/list")
    public TableDataInfo list(NursingPlan nursingPlan) {
        startPage();
        List<NursingPlan> list = nursingPlanService.selectNursingPlanList(nursingPlan);
        return getDataTable(list);
    }

    /**
     * 查询所有启用的护理计划，供护理等级下拉选择使用（不分页）。
     *
     * @return 计划列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingPlan:list')")
    @GetMapping("/all")
    public AjaxResult all() {
        return success(nursingPlanService.selectNursingPlanAll());
    }

    /**
     * 获取护理计划详情（含项目明细）。
     *
     * @param id 主键
     * @return 计划信息，明细在 projectPlans 字段中
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingPlan:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(nursingPlanService.selectNursingPlanById(id));
    }

    /**
     * 新增护理计划及其明细。
     *
     * @param nursingPlan 计划信息（含 projectPlans）
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingPlan:add')")
    @Log(title = "护理计划", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody NursingPlan nursingPlan) {
        return toAjax(nursingPlanService.insertNursingPlan(nursingPlan));
    }

    /**
     * 修改护理计划，明细整体覆盖。
     *
     * @param nursingPlan 计划信息（含 projectPlans），必须携带主键
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingPlan:edit')")
    @Log(title = "护理计划", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody NursingPlan nursingPlan) {
        if (nursingPlan.getId() == null) {
            return error("护理计划主键不能为空");
        }
        return toAjax(nursingPlanService.updateNursingPlan(nursingPlan));
    }

    /**
     * 批量删除护理计划（被护理等级引用的计划不允许删除）。
     *
     * @param ids 主键数组
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingPlan:remove')")
    @Log(title = "护理计划", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        if (ids == null || ids.length == 0) {
            return error("请选择要删除的护理计划");
        }
        return toAjax(nursingPlanService.deleteNursingPlanByIds(ids));
    }

    /**
     * 导出护理计划列表。
     *
     * @param response    响应流
     * @param nursingPlan 查询条件
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingPlan:export')")
    @Log(title = "护理计划", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, NursingPlan nursingPlan) {
        List<NursingPlan> list = nursingPlanService.selectNursingPlanList(nursingPlan);
        ExcelUtil<NursingPlan> util = new ExcelUtil<>(NursingPlan.class);
        util.exportExcel(response, list, "护理计划数据");
    }
}
