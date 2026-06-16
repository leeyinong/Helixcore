-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('研究项目信息', '2024', '1', '/project/projectItems', 'C', '0', 'project:projectItems:view', '#', 'admin', sysdate(), '', null, '研究项目信息菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('研究项目信息查询', @parentId, '1',  '#',  'F', '0', 'project:projectItems:list',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('研究项目信息新增', @parentId, '2',  '#',  'F', '0', 'project:projectItems:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('研究项目信息修改', @parentId, '3',  '#',  'F', '0', 'project:projectItems:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('研究项目信息删除', @parentId, '4',  '#',  'F', '0', 'project:projectItems:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('研究项目信息导出', @parentId, '5',  '#',  'F', '0', 'project:projectItems:export',       '#', 'admin', sysdate(), '', null, '');
