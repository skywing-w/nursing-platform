-- =============================================================
-- 护理计划 / 护理等级 后端模块配套脚本
-- 说明：护理项目菜单已在旧脚本中创建，这里补充另外两个模块的菜单与字典
-- 执行顺序：先跑历史脚本（含护理项目菜单与建表），再执行本文件
-- =============================================================

-- ----------------------------
-- 1. 护理计划菜单
-- ----------------------------
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划', '2000', '2', 'plan', 'nursing/nursingPlan/index', 1, 0, 'C', '0', '0', 'nursing:nursingPlan:list', '#', 'admin', sysdate(), '', null, '护理计划菜单');

SELECT @planMenuId := LAST_INSERT_ID();

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划查询', @planMenuId, '1', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingPlan:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划新增', @planMenuId, '2', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingPlan:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划修改', @planMenuId, '3', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingPlan:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划删除', @planMenuId, '4', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingPlan:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理计划导出', @planMenuId, '5', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingPlan:export', '#', 'admin', sysdate(), '', null, '');

-- ----------------------------
-- 2. 护理等级菜单
-- ----------------------------
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理等级', '2000', '3', 'level', 'nursing/nursingLevel/index', 1, 0, 'C', '0', '0', 'nursing:nursingLevel:list', '#', 'admin', sysdate(), '', null, '护理等级菜单');

SELECT @levelMenuId := LAST_INSERT_ID();

insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理等级查询', @levelMenuId, '1', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingLevel:query', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理等级新增', @levelMenuId, '2', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingLevel:add', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理等级修改', @levelMenuId, '3', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingLevel:edit', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理等级删除', @levelMenuId, '4', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingLevel:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu (menu_name, parent_id, order_num, path, component, is_frame, is_cache, menu_type, visible, status, perms, icon, create_by, create_time, update_by, update_time, remark)
values('护理等级导出', @levelMenuId, '5', '#', '', 1, 0, 'F', '0', '0', 'nursing:nursingLevel:export', '#', 'admin', sysdate(), '', null, '');

-- ----------------------------
-- 3. 字典
-- ----------------------------
delete from sys_dict_data where dict_type in ('nursing_plan_status', 'nursing_level_status');
delete from sys_dict_type where dict_type in ('nursing_plan_status', 'nursing_level_status');

insert into sys_dict_type(dict_name, dict_type, status, create_by, create_time, remark)
values('护理计划状态', 'nursing_plan_status', '0', 'admin', sysdate(), '护理计划状态列表');
insert into sys_dict_type(dict_name, dict_type, status, create_by, create_time, remark)
values('护理等级状态', 'nursing_level_status', '0', 'admin', sysdate(), '护理等级状态列表');

insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
values(1, '禁用', '0', 'nursing_plan_status', '', 'danger', 'N', '0', 'admin', sysdate(), '');
insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
values(2, '启用', '1', 'nursing_plan_status', '', 'success', 'Y', '0', 'admin', sysdate(), '');
insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
values(1, '禁用', '0', 'nursing_level_status', '', 'danger', 'N', '0', 'admin', sysdate(), '');
insert into sys_dict_data(dict_sort, dict_label, dict_value, dict_type, css_class, list_class, is_default, status, create_by, create_time, remark)
values(2, '启用', '1', 'nursing_level_status', '', 'success', 'Y', '0', 'admin', sysdate(), '');
