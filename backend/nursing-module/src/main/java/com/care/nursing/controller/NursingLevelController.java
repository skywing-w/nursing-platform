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
import com.care.nursing.domain.NursingLevel;
import com.care.nursing.service.INursingLevelService;

/**
 * 护理等级 Controller。
 * <p>
 * 护理等级把「护理计划 + 费用」组合成可售卖的护理套餐，是护理项目之上的一层业务概念。
 *
 * @author wwty
 * @date 2026-10-21
 */
@RestController
@RequestMapping("/nursing/nursingLevel")
public class NursingLevelController extends BaseController {

    @Autowired
    private INursingLevelService nursingLevelService;

    /**
     * 查询护理等级列表（分页）。
     *
     * @param nursingLevel 查询条件：名称模糊、状态精确
     * @return 分页列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingLevel:list')")
    @GetMapping("/list")
    public TableDataInfo list(NursingLevel nursingLevel) {
        startPage();
        List<NursingLevel> list = nursingLevelService.selectNursingLevelList(nursingLevel);
        return getDataTable(list);
    }

    /**
     * 查询所有启用的护理等级，供下拉选择使用（不分页）。
     *
     * @return 等级列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingLevel:list')")
    @GetMapping("/listAll")
    public AjaxResult listAll() {
        return success(nursingLevelService.selectNursingLevelAll());
    }

    /**
     * 获取护理等级详情。
     *
     * @param id 主键
     * @return 等级信息
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingLevel:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(nursingLevelService.selectNursingLevelById(id));
    }

    /**
     * 新增护理等级。
     *
     * @param nursingLevel 等级信息
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingLevel:add')")
    @Log(title = "护理等级", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody NursingLevel nursingLevel) {
        return toAjax(nursingLevelService.insertNursingLevel(nursingLevel));
    }

    /**
     * 修改护理等级。
     *
     * @param nursingLevel 等级信息，必须携带主键
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingLevel:edit')")
    @Log(title = "护理等级", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody NursingLevel nursingLevel) {
        if (nursingLevel.getId() == null) {
            return error("护理等级主键不能为空");
        }
        return toAjax(nursingLevelService.updateNursingLevel(nursingLevel));
    }

    /**
     * 批量删除护理等级。
     *
     * @param ids 主键数组
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingLevel:remove')")
    @Log(title = "护理等级", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        if (ids == null || ids.length == 0) {
            return error("请选择要删除的护理等级");
        }
        return toAjax(nursingLevelService.deleteNursingLevelByIds(ids));
    }

    /**
     * 导出护理等级列表。
     *
     * @param response     响应流
     * @param nursingLevel 查询条件
     */
    @PreAuthorize("@ss.hasPermi('nursing:nursingLevel:export')")
    @Log(title = "护理等级", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, NursingLevel nursingLevel) {
        List<NursingLevel> list = nursingLevelService.selectNursingLevelList(nursingLevel);
        ExcelUtil<NursingLevel> util = new ExcelUtil<>(NursingLevel.class);
        util.exportExcel(response, list, "护理等级数据");
    }
}
