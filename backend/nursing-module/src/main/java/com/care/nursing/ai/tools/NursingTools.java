package com.care.nursing.ai.tools;

import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

/**
 * 供大模型调用的护理业务工具集（Spring AI Tool Calling）。
 * <p>
 * 设计原则：
 * 1. 只暴露真实存在的数据表，查不到就明确回「未查到」，不让模型凭空编；
 * 2. 每个方法都要有上限（LIMIT），避免模型一次拉全表；
 * 3. 全部使用参数化查询，禁止把模型传进来的字符串拼进 SQL。
 *
 * @author wwty
 * @date 2026-11-28
 */
@Component
public class NursingTools {

    private static final Logger log = LoggerFactory.getLogger(NursingTools.class);

    private final JdbcTemplate jdbcTemplate;

    public NursingTools(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Tool(description = "按姓名或身份证号查询老人档案，返回入住情况、床位、护理等级、健康备注、监护人联系方式。keyword 可以是姓名的一部分或完整身份证号")
    public String queryElderInfo(@ToolParam(description = "老人姓名或身份证号") String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return "未提供查询关键词。";
        }
        String sql = "SELECT elder_name, gender, age, floor_no, room_no, bed_no, check_in_status, "
                + "nursing_level_name, health_note, guardian_name, guardian_phone "
                + "FROM elder_info WHERE elder_name LIKE ? OR id_card = ? LIMIT 5";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, "%" + keyword.trim() + "%", keyword.trim());
        if (rows.isEmpty()) {
            return "未查到符合条件的老人档案。";
        }
        StringBuilder sb = new StringBuilder("查到 ").append(rows.size()).append(" 条老人档案：\n");
        for (Map<String, Object> r : rows) {
            sb.append("- ").append(r.get("elder_name"))
              .append("，").append(blankTo(r.get("gender"), "性别不详"))
              .append("，").append(blankTo(r.get("age"), "年龄不详")).append("岁")
              .append("，住 ").append(blankTo(r.get("floor_no"), "")).append(" ").append(blankTo(r.get("room_no"), "")).append(" 房 ").append(blankTo(r.get("bed_no"), "")).append(" 床")
              .append("，入住情况：").append(blankTo(r.get("check_in_status"), "未知"))
              .append("，护理等级：").append(blankTo(r.get("nursing_level_name"), "未评级"))
              .append("；健康备注：").append(blankTo(r.get("health_note"), "无"))
              .append("；监护人：").append(blankTo(r.get("guardian_name"), "无")).append(" ").append(blankTo(r.get("guardian_phone"), ""))
              .append("\n");
        }
        return sb.toString();
    }

    @Tool(description = "查询设备告警记录。可按老人姓名过滤，不传则返回最近的未处理告警。返回报警类型、触发数据值、报警时间、处理状态与处理结果")
    public String queryAlertRecords(@ToolParam(description = "老人姓名，可为空；为空时查最近未处理告警") String elderName,
                                    @ToolParam(description = "返回条数，默认 5，最多 10") Integer limit) {
        int size = (limit == null || limit <= 0 || limit > 10) ? 5 : limit;
        String name = (elderName == null) ? "" : elderName.trim();
        String sql;
        Object[] args;
        if (name.isEmpty()) {
            sql = "SELECT elder_name, device_name, type, alert_reason, data_value, time_data, status, processing_result "
                    + "FROM alert_record WHERE status = 0 ORDER BY time_data DESC LIMIT ?";
            args = new Object[]{size};
        } else {
            sql = "SELECT elder_name, device_name, type, alert_reason, data_value, time_data, status, processing_result "
                    + "FROM alert_record WHERE elder_name LIKE ? ORDER BY time_data DESC LIMIT ?";
            args = new Object[]{"%" + name + "%", size};
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, args);
        if (rows.isEmpty()) {
            return "未查到告警记录。";
        }
        StringBuilder sb = new StringBuilder("查到 ").append(rows.size()).append(" 条告警：\n");
        for (Map<String, Object> r : rows) {
            Object status = r.get("status");
            String statusText = "0".equals(String.valueOf(status)) ? "未处理" : ("1".equals(String.valueOf(status)) ? "已处理" : "已忽略");
            sb.append("- ").append(blankTo(r.get("elder_name"), "未知老人"))
              .append("，").append(blankTo(r.get("type"), "未知类型"))
              .append("（").append(blankTo(r.get("device_name"), "未知设备")).append("）")
              .append("，触发值 ").append(blankTo(r.get("data_value"), "无"))
              .append("，时间 ").append(blankTo(r.get("time_data"), "未知"))
              .append("，状态 ").append(statusText)
              .append("，处理结果：").append(blankTo(r.get("processing_result"), "暂无"))
              .append("\n");
        }
        return sb.toString();
    }

    @Tool(description = "查询老人最近一次健康评估，返回健康评分、评估进度、核心建议与推荐护理等级")
    public String queryHealthAssessment(@ToolParam(description = "老人姓名") String elderName) {
        if (elderName == null || elderName.isBlank()) {
            return "未提供老人姓名。";
        }
        String sql = "SELECT elder_name, health_score, evaluation_progress, core_suggestion, "
                + "nursing_level_name, check_in_status, create_time FROM health_assessment "
                + "WHERE elder_name LIKE ? ORDER BY create_time DESC LIMIT 3";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, "%" + elderName.trim() + "%");
        if (rows.isEmpty()) {
            return "未查到该老人的健康评估记录。";
        }
        StringBuilder sb = new StringBuilder("查到 ").append(rows.size()).append(" 条健康评估：\n");
        for (Map<String, Object> r : rows) {
            sb.append("- ").append(blankTo(r.get("elder_name"), "未知"))
              .append("，健康评分 ").append(blankTo(r.get("health_score"), "未评"))
              .append("，进度 ").append(blankTo(r.get("evaluation_progress"), "未知"))
              .append("，推荐护理等级 ").append(blankTo(r.get("nursing_level_name"), "未定"))
              .append("，核心建议：").append(blankTo(r.get("core_suggestion"), "无"))
              .append("，评估时间 ").append(blankTo(r.get("create_time"), "未知"))
              .append("\n");
        }
        return sb.toString();
    }

    @Tool(description = "查询护理等级及其包含的护理项目。返回等级名称、费用、级别描述，以及该等级绑定的护理计划下的护理项目清单（含执行周期与频次）。levelName 可为等级名称的一部分，如 一级护理")
    public String queryNursingLevel(@ToolParam(description = "护理等级名称，如 一级护理") String levelName) {
        if (levelName == null || levelName.isBlank()) {
            return "未提供护理等级名称。";
        }
        // 真实结构：nursing_level.lplan_id -> nursing_plan.id -> nursing_project_plan.plan_id -> nursing_project.id
        String levelSql = "SELECT id, name, fee, description, lplan_id FROM nursing_level WHERE name LIKE ? LIMIT 3";
        List<Map<String, Object>> levels = jdbcTemplate.queryForList(levelSql, "%" + levelName.trim() + "%");
        if (levels.isEmpty()) {
            return "未查到该护理等级。";
        }
        StringBuilder sb = new StringBuilder();
        for (Map<String, Object> lv : levels) {
            sb.append("护理等级：").append(lv.get("name"))
              .append("，费用：").append(blankTo(lv.get("fee"), "未设置"));
            if (lv.get("description") != null) {
                sb.append("，说明：").append(lv.get("description"));
            }
            sb.append("\n");
            Object planId = lv.get("lplan_id");
            if (planId == null) {
                sb.append("  该等级未绑定护理计划\n");
                continue;
            }
            String planSql = "SELECT plan_name FROM nursing_plan WHERE id = ?";
            List<Map<String, Object>> plans = jdbcTemplate.queryForList(planSql, planId);
            if (!plans.isEmpty()) {
                sb.append("  绑定护理计划：").append(plans.get(0).get("plan_name")).append("\n");
            }
            String itemSql = "SELECT pj.name, pj.unit, pj.price, pp.execute_time, pp.execute_cycle, pp.execute_frequency "
                    + "FROM nursing_project_plan pp JOIN nursing_project pj ON pj.id = pp.project_id "
                    + "WHERE pp.plan_id = ? LIMIT 30";
            List<Map<String, Object>> items = jdbcTemplate.queryForList(itemSql, planId);
            if (items.isEmpty()) {
                sb.append("  计划下暂无护理项目\n");
            } else {
                sb.append("  包含 ").append(items.size()).append(" 个护理项目：\n");
                for (Map<String, Object> it : items) {
                    sb.append("   - ").append(it.get("name"));
                    if (it.get("execute_time") != null) {
                        sb.append("，执行时间 ").append(it.get("execute_time"));
                    }
                    if (it.get("execute_cycle") != null) {
                        sb.append("，周期 ").append(it.get("execute_cycle"));
                    }
                    if (it.get("execute_frequency") != null) {
                        sb.append("，频次 ").append(it.get("execute_frequency"));
                    }
                    sb.append("\n");
                }
            }
        }
        return sb.toString();
    }

    @Tool(description = "查询护理项目清单，按名称模糊匹配，返回项目名称、计价单位、价格与护理要求")
    public String queryNursingProject(@ToolParam(description = "护理项目名称，如 助浴 翻身 口腔清洁") String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return "未提供查询关键词。";
        }
        String sql = "SELECT name, unit, price, nursing_requirement FROM nursing_project WHERE name LIKE ? LIMIT 8";
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(sql, "%" + keyword.trim() + "%");
        if (rows.isEmpty()) {
            return "未查到符合条件的护理项目。";
        }
        StringBuilder sb = new StringBuilder("查到 ").append(rows.size()).append(" 个护理项目：\n");
        for (Map<String, Object> r : rows) {
            sb.append("- ").append(r.get("name"));
            if (r.get("price") != null) {
                sb.append("，价格 ").append(r.get("price"));
            }
            if (r.get("unit") != null) {
                sb.append(" 元/").append(r.get("unit"));
            }
            if (r.get("nursing_requirement") != null) {
                sb.append("，护理要求：").append(r.get("nursing_requirement"));
            }
            sb.append("\n");
        }
        return sb.toString();
    }

    private String blankTo(Object v, String def) {
        if (v == null) {
            return def;
        }
        String s = String.valueOf(v).trim();
        return s.isEmpty() ? def : s;
    }
}
