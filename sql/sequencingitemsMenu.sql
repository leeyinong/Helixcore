-- 菜单 SQL
insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('测序实验信息', '2024', '1', '/sequencing/sequencingItems', 'C', '0', 'sequencing:sequencingItems:view', '#', 'admin', sysdate(), '', null, '测序实验信息菜单');

-- 按钮父菜单ID
SELECT @parentId := LAST_INSERT_ID();

-- 按钮 SQL
insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('测序实验信息查询', @parentId, '1',  '#',  'F', '0', 'sequencing:sequencingItems:list',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('测序实验信息新增', @parentId, '2',  '#',  'F', '0', 'sequencing:sequencingItems:add',          '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('测序实验信息修改', @parentId, '3',  '#',  'F', '0', 'sequencing:sequencingItems:edit',         '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('测序实验信息删除', @parentId, '4',  '#',  'F', '0', 'sequencing:sequencingItems:remove',       '#', 'admin', sysdate(), '', null, '');

insert into sys_menu (menu_name, parent_id, order_num, url, menu_type, visible, perms, icon, create_by, create_time, update_by, update_time, remark)
values('测序实验信息导出', @parentId, '5',  '#',  'F', '0', 'sequencing:sequencingItems:export',       '#', 'admin', sysdate(), '', null, '');
