package com.care.nursing.controller;

import java.util.List;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Autowired;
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
import com.care.nursing.domain.NursingProject;
import com.care.nursing.service.INursingProjectService;

/**
 * 护理项目 Controller。
 * <p>
 * 提供护理项目的列表查询、导出、详情、新增、修改、删除接口，
 * 所有接口均按 RuoYi 的权限标识 {@code nursing:project:*} 做按钮级鉴权。
 *
 * @author wwty
 * @date 2026-10-21
 */
@RestController
@RequestMapping("/nursing/project")
public class NursingProjectController extends BaseController {

    @Autowired
    private INursingProjectService nursingProjectService;

    /**
     * 查询护理项目列表（分页）。
     *
     * @param nursingProject 查询条件：名称模糊匹配、状态精确匹配
     * @return 分页后的列表数据
     */
    @PreAuthorize("@ss.hasPermi('nursing:project:list')")
    @GetMapping("/list")
    public TableDataInfo list(NursingProject nursingProject) {
        startPage();
        List<NursingProject> list = nursingProjectService.selectNursingProjectList(nursingProject);
        return getDataTable(list);
    }

    /**
     * 查询所有启用的护理项目，供护理计划选择项目时使用（不分页）。
     *
     * @return 项目列表
     */
    @PreAuthorize("@ss.hasPermi('nursing:project:list')")
    @GetMapping("/all")
    public AjaxResult all() {
        return success(nursingProjectService.selectNursingProjectAll());
    }

    /**
     * 导出护理项目列表为 Excel。
     *
     * @param response        响应流，Excel 直接写入响应
     * @param nursingProject  查询条件，与列表接口一致（导出全部匹配结果，不分页）
     */
    @PreAuthorize("@ss.hasPermi('nursing:project:export')")
    @Log(title = "护理项目", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, NursingProject nursingProject) {
        List<NursingProject> list = nursingProjectService.selectNursingProjectList(nursingProject);
        ExcelUtil<NursingProject> util = new ExcelUtil<>(NursingProject.class);
        util.exportExcel(response, list, "护理项目数据");
    }

    /**
     * 获取护理项目详情。
     *
     * @param id 护理项目主键
     * @return 护理项目信息；不存在时 data 为 null
     */
    @PreAuthorize("@ss.hasPermi('nursing:project:query')")
    @GetMapping(value = "/{id}")
    public AjaxResult getInfo(@PathVariable("id") Long id) {
        return success(nursingProjectService.selectNursingProjectById(id));
    }

    /**
     * 新增护理项目。
     *
     * @param nursingProject 护理项目信息，字段校验由 {@code @Validated} 触发
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('nursing:project:add')")
    @Log(title = "护理项目", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@Validated @RequestBody NursingProject nursingProject) {
        return toAjax(nursingProjectService.insertNursingProject(nursingProject));
    }

    /**
     * 修改护理项目。
     *
     * @param nursingProject 护理项目信息，必须携带主键 id
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('nursing:project:edit')")
    @Log(title = "护理项目", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@Validated @RequestBody NursingProject nursingProject) {
        if (nursingProject.getId() == null) {
            // 提前拦截，避免生成 update ... where id = null 的空更新
            return error("护理项目主键不能为空");
        }
        return toAjax(nursingProjectService.updateNursingProject(nursingProject));
    }

    /**
     * 批量删除护理项目。
     *
     * @param ids 需要删除的主键数组，路径中以逗号分隔
     * @return 操作结果
     */
    @PreAuthorize("@ss.hasPermi('nursing:project:remove')")
    @Log(title = "护理项目", businessType = BusinessType.DELETE)
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        if (ids == null || ids.length == 0) {
            // 空数组会生成 in () 导致 SQL 语法错误，这里直接返回业务提示
            return error("请选择要删除的护理项目");
        }
        return toAjax(nursingProjectService.deleteNursingProjectByIds(ids));
    }
}
