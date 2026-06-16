-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('数据分析任务', '2025', '1', '/analysis/analysisitems', 'C', '0', 'analysis:analysisitems:view', '#', 'admin', sysdate(), '', null, '数据分析任务菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('数据分析任务查询', @parentId, '1',  '#',  'F', '0', 'analysis:analysisitems:list',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('数据分析任务新增', @parentId, '2',  '#',  'F', '0', 'analysis:analysisitems:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('数据分析任务修改', @parentId, '3',  '#',  'F', '0', 'analysis:analysisitems:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('数据分析任务删除', @parentId, '4',  '#',  'F', '0', 'analysis:analysisitems:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('数据分析任务导出', @parentId, '5',  '#',  'F', '0', 'analysis:analysisitems:export',       '#', 'admin', sysdate(), '', null, '');
