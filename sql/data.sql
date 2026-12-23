-- =====================================================================
-- 农产品溯源系统 演示数据
-- 说明：密码字段先写明文，farm-auth-service 首次启动时会自动转成 BCrypt 密文
-- 演示账号：admin / 123456（管理员）、lvyuan / 123456（企业）
-- 演示溯源码：FT2026000001
-- =====================================================================
USE farm_trace;
SET NAMES utf8mb4;

-- ---------------- 角色与用户 ----------------
INSERT INTO sys_role (id, role_code, role_name, remark) VALUES
  (1, 'ADMIN', '系统管理员', '拥有全部权限'),
  (2, 'ENTERPRISE', '企业管理员', '维护加工、仓储、物流信息'),
  (3, 'FARMER', '农户', '维护农事操作记录');

INSERT INTO sys_user (id, username, password, real_name, phone, ent_id, role_code, status) VALUES
  (1, 'admin', '123456', '系统管理员', '13800000001', NULL, 'ADMIN', 1),
  (2, 'lvyuan', '123456', '李经理', '13800000002', 1, 'ENTERPRISE', 1);

INSERT INTO sys_user_role (id, user_id, role_id) VALUES (1, 1, 1), (2, 2, 2);

-- ---------------- 生产主体 ----------------
INSERT INTO t_farmer (id, farmer_code, farmer_name, phone, id_card, address, credit_level) VALUES
  (1, 'F001', '张大山', '13900000001', '410521199001011234', '河南省安阳市林州市姚村镇', 'A');

INSERT INTO t_enterprise (id, ent_code, ent_name, ent_type, legal_person, phone, address, license_no) VALUES
  (1, 'ENT001', '林州绿源果业有限公司', '加工', '李国强', '13800000002', '河南省安阳市林州市产业集聚区', '91410581MA1234567X');

INSERT INTO t_base (id, base_code, base_name, farmer_id, province, city, county, address, area, soil_type, lng, lat) VALUES
  (1, 'BASE001', '太行山红富士苹果种植基地', 1, '河南省', '安阳市', '林州市', '林州市姚村镇东侧山坡', 120.50, '褐土', '113.8123', '36.0561');

INSERT INTO t_plot (id, plot_code, base_id, plot_name, area, crop) VALUES
  (1, 'PLOT001', 1, '东区一号地块', 40.00, '红富士苹果'),
  (2, 'PLOT002', 1, '东区二号地块', 35.50, '红富士苹果');

INSERT INTO t_category (id, category_code, category_name, parent_id, remark) VALUES
  (1, 'C01', '水果', NULL, '鲜食水果'),
  (2, 'C0101', '苹果', 1, '苹果类');

INSERT INTO t_product (id, product_code, product_name, category_id, unit, shelf_life, remark) VALUES
  (1, 'P001', '红富士苹果（5kg 礼盒）', 2, '箱', 90, '产地直发，冷链运输');

-- ---------------- 批次与农事 ----------------
INSERT INTO t_batch (id, batch_no, product_id, base_id, farmer_id, plant_date, harvest_date, quantity, unit, status, remark) VALUES
  (1, 'BATCH2026001', 1, 1, 1, '2026-03-15 08:00:00', '2026-09-20 07:30:00', 12000.00, 'kg', '已加工', '2026 年秋季首批采收');

INSERT INTO t_input_material (id, material_code, material_name, material_type, brand, supplier, safe_interval) VALUES
  (1, 'M001', '商品有机肥', '化肥', '沃土', '安阳农资配送中心', 0),
  (2, 'M002', '苦参碱生物农药', '农药', '绿盾', '河南植保服务站', 7);

INSERT INTO t_farming_record (id, batch_id, record_type, operation_date, operator, content, material_name, dosage) VALUES
  (1, 1, '施肥', '2026-03-20 09:00:00', '张大山', '春季萌芽前施基肥，环状沟施后覆土', '商品有机肥', '每株 5kg'),
  (2, 1, '灌溉', '2026-06-10 06:30:00', '张大山', '果实膨大期滴灌一次，配合水肥一体化', NULL, '约 30 立方米'),
  (3, 1, '用药', '2026-08-05 17:00:00', '张大山', '使用生物农药防治蚜虫，采收前 45 天停止用药', '苦参碱生物农药', '800 倍液'),
  (4, 1, '采收', '2026-09-20 07:30:00', '张大山', '人工分批采收，当天运至分选车间', NULL, '12000kg');

INSERT INTO t_input_usage (id, batch_id, material_id, usage_date, dosage, operator, remark) VALUES
  (1, 1, 1, '2026-03-20 09:00:00', '每株 5kg', '张大山', '基肥'),
  (2, 1, 2, '2026-08-05 17:00:00', '800 倍液', '张大山', '安全间隔期 7 天');

INSERT INTO t_inspection (id, batch_id, report_no, inspect_org, inspect_date, result, item_json, report_url) VALUES
  (1, 1, 'JC20260925-01', '安阳市农产品质量检测中心', '2026-09-25 10:00:00', '合格',
   '{"农药残留":"未检出","重金属":"符合标准","可溶性固形物":"14.6%"}', '/files/report/JC20260925-01.pdf');

-- ---------------- 加工与流通 ----------------
INSERT INTO t_process_batch (id, process_no, batch_id, enterprise_id, process_date, process_type, spec, quantity, operator) VALUES
  (1, 'JH2026001', 1, 1, '2026-09-25 14:00:00', '清洗分级包装', '5kg/箱', 2000.00, '王师傅');

INSERT INTO t_package (id, package_no, process_id, spec, unit, quantity, qr_url) VALUES
  (1, 'PK2026001', 1, '5kg/箱', '箱', 2000.00, 'http://localhost:8080/index.html?code=FT2026000001');

INSERT INTO t_warehouse (id, warehouse_code, warehouse_name, enterprise_id, address) VALUES
  (1, 'WH001', '林州冷链一号仓', 1, '林州市产业集聚区 3 号库');

INSERT INTO t_stock_record (id, warehouse_id, package_id, stock_type, quantity, stock_date, operator) VALUES
  (1, 1, 1, 'IN', 2000.00, '2026-09-25 18:00:00', '王师傅');

INSERT INTO t_dealer (id, dealer_code, dealer_name, contact, phone, address) VALUES
  (1, 'D001', '郑州鲜果连锁超市', '刘经理', '13700000001', '河南省郑州市金水区花园路 88 号');

INSERT INTO t_sale_order (id, order_no, dealer_id, package_id, quantity, amount, sale_date) VALUES
  (1, 'SO2026001', 1, 1, 200.00, 6000.00, '2026-09-27 09:00:00');

INSERT INTO t_logistics (id, logistics_no, enterprise_id, dealer_id, send_date, receive_date, status, car_no) VALUES
  (1, 'LG2026001', 1, 1, '2026-09-27 10:00:00', '2026-09-28 08:30:00', '已签收', '豫A12345');

INSERT INTO t_logistics_node (id, logistics_id, node_time, node_type, location, operator, remark) VALUES
  (1, 1, '2026-09-27 10:00:00', '出库', '林州冷链一号仓', '王师傅', '装车完毕，全程 0-4℃ 冷链'),
  (2, 1, '2026-09-27 16:30:00', '中转', '安阳物流分拨中心', '张司机', '中转分拨'),
  (3, 1, '2026-09-28 08:30:00', '到达', '郑州鲜果连锁超市（花园路店）', '刘经理', '门店签收，包装完好');

-- ---------------- 溯源码与事件 ----------------
INSERT INTO t_trace_code (id, trace_code, batch_id, package_id, qr_content, status, scan_count) VALUES
  (1, 'FT2026000001', 1, 1, 'http://localhost:8080/index.html?code=FT2026000001', '正常', 0);

INSERT INTO t_trace_event (id, trace_code, event_type, event_time, title, content, link_id) VALUES
  (1, 'FT2026000001', '生产', '2026-03-15 08:00:00', '批次建立', '批次 BATCH2026001 在太行山红富士苹果种植基地建立，种植面积 120.5 亩', 1),
  (2, 'FT2026000001', '生产', '2026-09-20 07:30:00', '完成采收', '人工分批采收 12000kg，当天运至分选车间', 1),
  (3, 'FT2026000001', '检测', '2026-09-25 10:00:00', '质量检测合格', '安阳市农产品质量检测中心检测：农药残留未检出，重金属符合标准', 1),
  (4, 'FT2026000001', '加工', '2026-09-25 14:00:00', '清洗分级包装', '林州绿源果业完成清洗、分级、5kg 礼盒包装，共 2000 箱', 1),
  (5, 'FT2026000001', '仓储', '2026-09-25 18:00:00', '入冷链仓', '入林州冷链一号仓，温度 0-4℃', 1),
  (6, 'FT2026000001', '物流', '2026-09-27 10:00:00', '发往郑州', '冷链车 豫A12345 发出，预计次日到达', 1),
  (7, 'FT2026000001', '销售', '2026-09-28 08:30:00', '门店签收', '郑州鲜果连锁超市花园路店签收 200 箱', 1);

-- 第二个溯源码：用于验证“下游服务不可用时的降级”场景，演示页不主动展示
INSERT INTO t_trace_code (id, trace_code, batch_id, package_id, qr_content, status, scan_count) VALUES
  (2, 'FT2026000002', 1, 1, 'http://localhost:8080/index.html?code=FT2026000002', '正常', 0);

-- ---------------- 压测用数据：100 个溯源码 FT2026T001 ~ FT2026T100 ----------------
-- 它们指向同一个批次，便于在 JMeter 中对比“冷缓存 / 热缓存”两组数据
INSERT INTO t_trace_code (trace_code, batch_id, package_id, qr_content, status, scan_count)
WITH RECURSIVE seq(n) AS (
  SELECT 1
  UNION ALL
  SELECT n + 1 FROM seq WHERE n < 100
)
SELECT CONCAT('FT2026T', LPAD(n, 3, '0')),
       1,
       1,
       CONCAT('http://localhost:8080/index.html?code=FT2026T', LPAD(n, 3, '0')),
       '正常',
       0
FROM seq;

-- ---------------- 数据字典 ----------------
INSERT INTO t_dict (dict_type, dict_code, dict_label, sort_no, status) VALUES
  ('record_type', '播种', '播种', 1, 1),
  ('record_type', '施肥', '施肥', 2, 1),
  ('record_type', '用药', '用药', 3, 1),
  ('record_type', '灌溉', '灌溉', 4, 1),
  ('record_type', '采收', '采收', 5, 1),
  ('batch_status', '种植中', '种植中', 1, 1),
  ('batch_status', '已采收', '已采收', 2, 1),
  ('batch_status', '已加工', '已加工', 3, 1),
  ('logistics_status', '运输中', '运输中', 1, 1),
  ('logistics_status', '已签收', '已签收', 2, 1),
  ('recall_status', '进行中', '进行中', 1, 1),
  ('recall_status', '已完成', '已完成', 2, 1),
  ('event_type', '生产', '生产', 1, 1),
  ('event_type', '检测', '检测', 2, 1),
  ('event_type', '加工', '加工', 3, 1),
  ('event_type', '仓储', '仓储', 4, 1),
  ('event_type', '物流', '物流', 5, 1),
  ('event_type', '销售', '销售', 6, 1),
  ('event_type', '溯源', '溯源', 7, 1),
  ('event_type', '召回', '召回', 8, 1);

-- ---------------- 召回记录（演示） ----------------
INSERT INTO t_recall (id, recall_no, batch_id, trace_code, reason, quantity, unit, recall_time, status, operator, remark) VALUES
  (1, 'RC2026001', 1, NULL, '外包装标签印刷字迹模糊，主动召回更换标签', 20.00, '箱', '2026-09-29 15:00:00', '已完成', '李经理', '召回商品已更换标签并重新入库');
