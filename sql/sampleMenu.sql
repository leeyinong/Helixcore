-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('项目实验样本信息', '2024', '1', '/view/sample', 'C', '0', 'view:sample:view', '#', 'admin', sysdate(), '', null, '项目实验样本信息菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('项目实验样本信息查询', @parentId, '1',  '#',  'F', '0', 'view:sample:list',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('项目实验样本信息新增', @parentId, '2',  '#',  'F', '0', 'view:sample:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('项目实验样本信息修改', @parentId, '3',  '#',  'F', '0', 'view:sample:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('项目实验样本信息删除', @parentId, '4',  '#',  'F', '0', 'view:sample:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('项目实验样本信息导出', @parentId, '5',  '#',  'F', '0', 'view:sample:export',       '#', 'admin', sysdate(), '', null, '');
