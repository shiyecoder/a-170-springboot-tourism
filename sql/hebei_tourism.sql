-- =====================================================
-- 河北省旅游平台数据库脚本
-- 数据库: hebei_tourism
-- 编码: utf8mb4
-- =====================================================

DROP DATABASE IF EXISTS hebei_tourism;
CREATE DATABASE hebei_tourism DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE hebei_tourism;

-- =====================================================
-- 1. 用户表
-- =====================================================
CREATE TABLE sys_user (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名/账号',
  password VARCHAR(100) NOT NULL COMMENT '密码(MD5加密)',
  nickname VARCHAR(50) COMMENT '昵称',
  phone VARCHAR(20) COMMENT '手机号',
  avatar VARCHAR(255) COMMENT '头像路径',
  role VARCHAR(20) NOT NULL COMMENT 'TOURIST-游客 MERCHANT-商家 ADMIN-管理员',
  status TINYINT DEFAULT 1 COMMENT '0-禁用 1-正常 2-待审核',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) COMMENT='用户表';

-- =====================================================
-- 2. 商家信息表
-- =====================================================
CREATE TABLE merchant_info (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '关联用户ID',
  shop_name VARCHAR(100) NOT NULL COMMENT '店铺名称',
  business_type VARCHAR(20) NOT NULL COMMENT 'SCENIC-景点 HOTEL-住宿 RESTAURANT-餐饮',
  description TEXT COMMENT '店铺简介',
  business_hours VARCHAR(100) COMMENT '营业时间',
  contact VARCHAR(50) COMMENT '联系方式',
  address VARCHAR(255) COMMENT '地址',
  city VARCHAR(50) COMMENT '所在城市',
  cover_image VARCHAR(255) COMMENT '封面图',
  audit_status VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝',
  reject_reason VARCHAR(500) COMMENT '拒绝原因',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_audit_status (audit_status)
) COMMENT='商家信息表';

-- =====================================================
-- 3. 景点表
-- =====================================================
CREATE TABLE scenic_spot (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL COMMENT '景点名称',
  description TEXT COMMENT '景点介绍',
  detail LONGTEXT COMMENT '详细介绍',
  open_time VARCHAR(100) COMMENT '开放时间',
  ticket_price DECIMAL(10,2) COMMENT '门票参考价',
  location VARCHAR(255) COMMENT '地理位置',
  city VARCHAR(50) COMMENT '所在城市',
  district VARCHAR(50) COMMENT '所在区县',
  level VARCHAR(20) DEFAULT '4A' COMMENT '景区等级',
  cover_image VARCHAR(255) COMMENT '封面图',
  images TEXT COMMENT '实景图片(逗号分隔)',
  rating DECIMAL(2,1) DEFAULT 0 COMMENT '评分',
  review_count INT DEFAULT 0 COMMENT '评价数量',
  status TINYINT DEFAULT 1 COMMENT '0-下架 1-上架',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_city (city),
  INDEX idx_status (status)
) COMMENT='景点表';

-- =====================================================
-- 4. 产品表(门票/房型)
-- =====================================================
CREATE TABLE product (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  scenic_spot_id BIGINT COMMENT '关联景点ID(门票类型)',
  name VARCHAR(100) NOT NULL COMMENT '产品名称',
  type VARCHAR(20) NOT NULL COMMENT 'TICKET-门票 ROOM-房型',
  price DECIMAL(10,2) NOT NULL COMMENT '价格',
  stock INT DEFAULT 0 COMMENT '库存',
  spec VARCHAR(255) COMMENT '规格信息',
  rules TEXT COMMENT '使用规则',
  cover_image VARCHAR(255) COMMENT '封面图',
  status TINYINT DEFAULT 1 COMMENT '0-下架 1-上架',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_merchant_id (merchant_id),
  INDEX idx_type (type),
  INDEX idx_status (status)
) COMMENT='产品表';

-- =====================================================
-- 5. 订单表
-- =====================================================
CREATE TABLE orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  product_id BIGINT NOT NULL COMMENT '产品ID',
  product_name VARCHAR(100) COMMENT '产品名称',
  product_type VARCHAR(20) COMMENT '产品类型',
  quantity INT DEFAULT 1 COMMENT '数量',
  total_price DECIMAL(10,2) NOT NULL COMMENT '总价',
  visit_date DATE COMMENT '游玩日期',
  check_in_date DATE COMMENT '入住日期',
  check_out_date DATE COMMENT '离店日期',
  guest_count INT DEFAULT 1 COMMENT '人数',
  status VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING-待支付 PAID-已支付 VERIFIED-已核销 REFUNDED-已退款 CANCELLED-已取消',
  refund_reason VARCHAR(500) COMMENT '退款原因',
  pay_time DATETIME COMMENT '支付时间',
  verify_time DATETIME COMMENT '核销时间',
  refund_time DATETIME COMMENT '退款时间',
  cancel_time DATETIME COMMENT '取消时间',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_merchant_id (merchant_id),
  INDEX idx_status (status),
  INDEX idx_order_no (order_no)
) COMMENT='订单表';

-- =====================================================
-- 6. 评价表
-- =====================================================
CREATE TABLE review (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  order_id BIGINT COMMENT '订单ID',
  target_type VARCHAR(20) NOT NULL COMMENT 'SCENIC-景点 HOTEL-住宿',
  target_id BIGINT COMMENT '评价目标ID',
  merchant_id BIGINT COMMENT '商家ID',
  rating INT NOT NULL COMMENT '评分1-5',
  content TEXT COMMENT '评价内容',
  image VARCHAR(255) COMMENT '评价图片',
  status TINYINT DEFAULT 1 COMMENT '0-屏蔽 1-正常',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_target (target_type, target_id)
) COMMENT='评价表';

-- =====================================================
-- 7. 投诉表
-- =====================================================
CREATE TABLE complaint (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '投诉用户ID',
  complaint_no VARCHAR(50) NOT NULL UNIQUE COMMENT '投诉单号',
  target_type VARCHAR(20) NOT NULL COMMENT 'SCENIC-景点 MERCHANT-商家 PLATFORM-平台',
  target_id BIGINT COMMENT '投诉目标ID',
  complaint_type VARCHAR(50) NOT NULL COMMENT '投诉类型',
  content TEXT NOT NULL COMMENT '投诉内容',
  image VARCHAR(255) COMMENT '证据图片',
  status VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING-待处理 PROCESSING-处理中 COMPLETED-已完成 WITHDRAWN-已撤诉',
  result TEXT COMMENT '处理结果',
  handler_id BIGINT COMMENT '处理人ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_status (status)
) COMMENT='投诉表';

-- =====================================================
-- 8. 收藏表
-- =====================================================
CREATE TABLE collection (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  target_type VARCHAR(20) NOT NULL COMMENT 'SCENIC-景点 NEWS-资讯',
  target_id BIGINT NOT NULL COMMENT '收藏目标ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_user_target (user_id, target_type, target_id)
) COMMENT='收藏表';

-- =====================================================
-- 9. 文旅资讯表
-- =====================================================
CREATE TABLE news (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(200) NOT NULL COMMENT '标题',
  category VARCHAR(20) NOT NULL COMMENT 'POLICY-政策 EVENT-活动 GUIDE-攻略 HERITAGE-非遗',
  content LONGTEXT COMMENT '内容',
  cover_image VARCHAR(255) COMMENT '封面图',
  summary VARCHAR(500) COMMENT '摘要',
  status TINYINT DEFAULT 1 COMMENT '0-下架 1-发布',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_category (category),
  INDEX idx_status (status)
) COMMENT='文旅资讯表';

-- =====================================================
-- 10. 行程规划表
-- =====================================================
CREATE TABLE travel_plan (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  name VARCHAR(100) NOT NULL COMMENT '行程名称',
  status VARCHAR(20) DEFAULT 'DRAFT' COMMENT 'DRAFT-草稿 SAVED-已保存',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id)
) COMMENT='行程规划表';

-- =====================================================
-- 11. 行程规划项表
-- =====================================================
CREATE TABLE travel_plan_item (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  plan_id BIGINT NOT NULL COMMENT '行程ID',
  target_type VARCHAR(20) NOT NULL COMMENT 'SCENIC-景点 HOTEL-住宿',
  target_id BIGINT COMMENT '目标ID',
  target_name VARCHAR(100) COMMENT '目标名称',
  visit_date DATE COMMENT '游玩日期',
  duration INT COMMENT '游玩时长(分钟)',
  sort_order INT DEFAULT 0 COMMENT '排序',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_plan_id (plan_id)
) COMMENT='行程规划项表';

-- =====================================================
-- 12. 系统消息表
-- =====================================================
CREATE TABLE message (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id BIGINT NOT NULL COMMENT '用户ID',
  title VARCHAR(200) NOT NULL COMMENT '消息标题',
  content TEXT COMMENT '消息内容',
  type VARCHAR(20) NOT NULL COMMENT 'ORDER-订单 AUDIT-审核 COMPLAINT-投诉 SYSTEM-系统',
  is_read TINYINT DEFAULT 0 COMMENT '0-未读 1-已读',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_user_id (user_id),
  INDEX idx_is_read (is_read)
) COMMENT='系统消息表';

-- =====================================================
-- 13. 审核记录表
-- =====================================================
CREATE TABLE audit_record (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  audit_type VARCHAR(20) NOT NULL COMMENT 'REGISTER-入驻 INFO_CHANGE-信息变更 PRODUCT-产品',
  content TEXT COMMENT '审核内容JSON',
  status VARCHAR(20) DEFAULT 'PENDING' COMMENT 'PENDING-待审核 APPROVED-已通过 REJECTED-已拒绝',
  reject_reason VARCHAR(500) COMMENT '拒绝原因',
  reviewer_id BIGINT COMMENT '审核人ID',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
  update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_merchant_id (merchant_id),
  INDEX idx_status (status)
) COMMENT='审核记录表';

-- =====================================================
-- ==================== 测试数据 =======================
-- =====================================================

-- 用户数据 (密码均为123456的MD5: e10adc3949ba59abbe56e057f20f883e)
INSERT INTO sys_user (username, password, nickname, phone, avatar, role, status) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000001', NULL, 'ADMIN', 1),
('admin2', 'e10adc3949ba59abbe56e057f20f883e', '运营管理员', '13800000002', NULL, 'ADMIN', 1),
('merchant1', 'e10adc3949ba59abbe56e057f20f883e', '承德避暑山庄官方', '13900001001', NULL, 'MERCHANT', 1),
('merchant2', 'e10adc3949ba59abbe56e057f20f883e', '秦皇岛海景酒店', '13900001002', NULL, 'MERCHANT', 1),
('merchant3', 'e10adc3949ba59abbe56e057f20f883e', '正定古城美食坊', '13900001003', NULL, 'MERCHANT', 1),
('merchant4', 'e10adc3949ba59abbe56e057f20f883e', '野三坡景区管理', '13900001004', NULL, 'MERCHANT', 1),
('merchant5', 'e10adc3949ba59abbe56e057f20f883e', '北戴河民宿客栈', '13900001005', NULL, 'MERCHANT', 1),
('merchant6', 'e10adc3949ba59abbe56e057f20f883e', '白洋淀景区运营', '13900001006', NULL, 'MERCHANT', 2),
('tourist1', 'e10adc3949ba59abbe56e057f20f883e', '旅行者小明', '13600001001', NULL, 'TOURIST', 1),
('tourist2', 'e10adc3949ba59abbe56e057f20f883e', '背包客小红', '13600001002', NULL, 'TOURIST', 1),
('tourist3', 'e10adc3949ba59abbe56e057f20f883e', '自驾游老王', '13600001003', NULL, 'TOURIST', 1),
('tourist4', 'e10adc3949ba59abbe56e057f20f883e', '文艺青年小李', '13600001004', NULL, 'TOURIST', 1),
('tourist5', 'e10adc3949ba59abbe56e057f20f883e', '亲子游达人', '13600001005', NULL, 'TOURIST', 1),
('tourist6', 'e10adc3949ba59abbe56e057f20f883e', '摄影爱好者张三', '13600001006', NULL, 'TOURIST', 1),
('tourist7', 'e10adc3949ba59abbe56e057f20f883e', '美食探店小陈', '13600001007', NULL, 'TOURIST', 1),
('tourist8', 'e10adc3949ba59abbe56e057f20f883e', '历史迷老刘', '13600001008', NULL, 'TOURIST', 1),
('tourist9', 'e10adc3949ba59abbe56e057f20f883e', '户外达人阿杰', '13600001009', NULL, 'TOURIST', 1),
('tourist10', 'e10adc3949ba59abbe56e057f20f883e', '休闲游客小美', '13600001010', NULL, 'TOURIST', 1);

-- 商家信息数据
INSERT INTO merchant_info (user_id, shop_name, business_type, description, business_hours, contact, address, city, cover_image, audit_status) VALUES
(3, '承德避暑山庄', 'SCENIC', '承德避暑山庄是世界文化遗产、国家AAAAA级旅游景区，是中国现存占地最大的古代帝王宫苑，始建于1703年。', '08:00-17:30', '0314-2025918', '承德市双桥区丽正门大街22号', '承德市', NULL, 'APPROVED'),
(4, '秦皇岛海景大酒店', 'HOTEL', '秦皇岛海景大酒店位于北戴河海滨，毗邻黄金海岸，客房均可观海景，配套设施齐全，是休闲度假的理想之选。', '全天24小时', '0335-4285678', '秦皇岛市北戴河区海滨路168号', '秦皇岛市', NULL, 'APPROVED'),
(5, '正定古城美食坊', 'RESTAURANT', '正定古城美食坊汇集河北特色美食，主营正定八大碗、驴肉火烧、缸炉烧饼等地方名吃，传承百年匠心美味。', '10:00-22:00', '0311-88866688', '石家庄市正定县燕赵南大街88号', '石家庄市', NULL, 'APPROVED'),
(6, '野三坡百里峡景区', 'SCENIC', '野三坡百里峡景区被誉为"天下第一峡"，峡谷两壁如削，峰林叠翠，是北方罕见的喀斯特地貌峡谷。', '07:30-18:00', '0312-4568899', '保定市涞水县野三坡镇', '保定市', NULL, 'APPROVED'),
(7, '北戴河听涛民宿', 'HOTEL', '北戴河听涛民宿坐落于海边小镇，融合现代设计与渔村风情，推窗即海，闹中取静，适合文艺小资旅行者。', '全天24小时', '13900001005', '秦皇岛市北戴河区草厂村12号', '秦皇岛市', NULL, 'APPROVED'),
(8, '白洋淀荷花大观园', 'SCENIC', '白洋淀荷花大观园为国家AAAAA级景区，夏季荷花绽放，千亩荷塘蔚为壮观，是华北著名的湿地生态景区。', '08:00-17:00', '0312-5339988', '保定市安新县白洋淀景区内', '保定市', NULL, 'PENDING');

-- 景点数据 (河北省真实景点)
INSERT INTO scenic_spot (name, description, open_time, ticket_price, location, city, district, cover_image, rating, review_count, status) VALUES
('承德避暑山庄', '承德避暑山庄始建于1703年，历经清康熙、雍正、乾隆三朝，耗时89年建成。是中国现存占地最大的古代帝王宫苑，世界文化遗产。山庄分宫殿区、湖泊区、平原区和山峦区四大部分，集南方园林之秀美和北国山野之雄浑于一体。', '08:00-17:30', 130.00, '承德市双桥区丽正门大街22号', '承德市', '双桥区', NULL, 4.7, 328, 1),
('秦皇岛北戴河海滨', '北戴河海滨风景区位于秦皇岛市北戴河区，是闻名中外的旅游度假胜地。海岸线长约22.5公里，沙质细腻，海水清澈。鸽子窝公园、老虎石公园、联峰山等景点分布其间，是观日出、戏海水、品海鲜的绝佳去处。', '全天开放', 0.00, '秦皇岛市北戴河区海滨路', '秦皇岛市', '北戴河区', NULL, 4.5, 526, 1),
('野三坡百里峡', '野三坡百里峡由海棠峪、十悬峡、蝎子沟三条峡谷组成，总长度105华里。峡谷内奇岩耸立、绝壁万仞，植被丰茂，被誉为"天下第一峡"。是国家AAAAA级旅游景区、国家地质公园。', '07:30-18:00', 100.00, '保定市涞水县野三坡镇', '保定市', '涞水县', NULL, 4.6, 215, 1),
('正定古城', '正定古城有1600多年建城史，素有"九楼四塔八大寺"美誉。隆兴寺被誉为"京外第一名刹"，荣国府再现红楼梦盛景。古城墙保存完好，夜景璀璨辉煌，是体验千年古韵的人文圣地。', '全天开放（寺庙08:30-17:00）', 50.00, '石家庄市正定县', '石家庄市', '正定县', NULL, 4.4, 189, 1),
('白洋淀', '白洋淀素有"华北明珠"之称，总面积366平方公里，是华北平原最大的淡水湖泊。以荷花闻名天下，荷花大观园占地2000亩，夏季荷花绽放，千亩荷塘蔚为壮观，也是红色旅游经典景区。', '08:00-17:00', 40.00, '保定市安新县白洋淀景区', '保定市', '安新县', NULL, 4.3, 167, 1),
('山海关', '山海关古称榆关，是明长城的东北关隘之一，素有"天下第一关"之称。关城始建于明洪武十四年，城高14米，厚7米，城楼雄伟壮观。老龙头长城直插入海，天下奇观。', '08:00-17:00', 40.00, '秦皇岛市山海关区', '秦皇岛市', '山海关区', NULL, 4.6, 298, 1),
('西柏坡', '西柏坡是全国著名红色旅游景区，是解放战争时期中央工委、中共中央和解放军总部所在地。这里召开了中国共产党七届二中全会，被誉为"新中国从这里走来"。纪念馆展示了大量珍贵的历史文物和文献资料。', '09:00-16:30（周一闭馆）', 0.00, '石家庄市平山县西柏坡镇', '石家庄市', '平山县', NULL, 4.8, 412, 1),
('金山岭长城', '金山岭长城位于承德市滦平县，始建于明洪武元年，是万里长城的精华地段。这段长城障墙、文字砖和挡马石为三绝，保存最为完好，被专家称为"万里长城，金山独秀"。', '06:30-18:00', 65.00, '承德市滦平县巴克什营镇', '承德市', '滦平县', NULL, 4.8, 187, 1),
('崆山白云洞', '崆山白云洞是国家4A级旅游景区，溶洞全长4000余米，洞内钟乳石千姿百态，被称为"地下岩溶博物馆"。洞内有"世界罕见的地质奇观"——网状卷曲石。', '08:30-17:00', 120.00, '邢台市临城县崆山白云洞景区', '邢台市', '临城县', NULL, 4.2, 95, 1),
('吴桥杂技大世界', '吴桥是世界闻名的"杂技之乡"，杂技大世界景区再现了吴桥杂技的辉煌历史。景区内有江湖文化城、魔术迷幻宫、杂技博物馆等，可观赏精彩的杂技表演和民俗文化体验。', '08:30-17:30', 160.00, '沧州市吴桥县京福路1号', '沧州市', '吴桥县', NULL, 4.3, 78, 1),
('赵州桥', '赵州桥是世界上现存最早、保存最好的巨大石拱桥，建于隋代大业年间，距今已有1400多年历史。桥长50.82米，净跨37.02米，被誉为"华夏第一桥"，是中国古代桥梁建筑的杰出代表。', '08:00-17:30', 40.00, '石家庄市赵县赵州桥景区', '石家庄市', '赵县', NULL, 4.1, 132, 1),
('清东陵', '清东陵是中国现存规模最宏大、体系最完整的帝王陵墓建筑群，世界文化遗产。共建有皇陵5座、后陵4座、妃园寝5座，埋葬着5位皇帝、15位皇后及众多皇贵妃。', '08:30-17:00', 108.00, '唐山市遵化市清东陵镇', '唐山市', '遵化市', NULL, 4.5, 165, 1),
('娲皇宫', '娲皇宫位于邯郸市涉县，是全国五大祭祖圣地之一，始建于北齐时期，距今已有1450多年历史。建筑群嵌于半山腰绝壁之上，为全国规模最大、肇建时间最早的奉祀女娲的古代建筑群。', '08:00-17:30', 70.00, '邯郸市涉县索堡镇', '邯郸市', '涉县', NULL, 4.4, 89, 1),
('塞罕坝国家森林公园', '塞罕坝国家森林公园是中国北方最大的森林公园，总面积142.6万亩。三代塞罕坝人艰苦创业，创造了世界上最大的人工林海奇迹，荣获联合国"地球卫士奖"。', '06:00-19:00', 130.00, '承德市围场县塞罕坝机械林场', '承德市', '围场县', NULL, 4.9, 356, 1),
('广府古城', '广府古城是中国历史文化名镇，城墙周长4.5公里，是中国平原地区城墙保存最完好的古城。也是杨式太极拳和武式太极拳的发源地，被誉为"太极之乡"。', '08:00-18:00', 60.00, '邯郸市永年区广府镇', '邯郸市', '永年区', NULL, 4.2, 112, 1),
('狼牙山', '狼牙山坐落在保定市易县西部的太行山东麓，因其奇峰林立，峥嵘险峻，状若狼牙而得名。是著名的抗日战争纪念地，"狼牙山五壮士"的英雄事迹感天动地。', '08:00-17:00', 80.00, '保定市易县狼牙山镇', '保定市', '易县', NULL, 4.5, 198, 1),
('南戴河国际娱乐中心', '南戴河国际娱乐中心是集海洋、沙滩、游乐于一体的综合性旅游度假区，拥有"碧海金沙"天然海水浴场，设有滑沙、滑草、空中飞人等众多娱乐项目。', '08:00-18:00', 120.00, '秦皇岛市抚宁区南戴河旅游区', '秦皇岛市', '抚宁区', NULL, 4.1, 145, 1),
('暖泉古镇', '暖泉古镇位于张家口市蔚县，因有一年四季水温如一的泉水而得名。古镇保存了大量明清古建筑，"打树花"民俗表演驰名中外，铁水飞溅如万千星光。', '08:00-18:00', 80.00, '张家口市蔚县暖泉镇', '张家口市', '蔚县', NULL, 4.6, 134, 1);

-- 产品数据
INSERT INTO product (merchant_id, scenic_spot_id, name, type, price, stock, spec, rules, cover_image, status) VALUES
(1, 1, '避暑山庄成人票', 'TICKET', 130.00, 500, '成人票', '1. 有效期为游玩当日；2. 一人一票，凭身份证入园；3. 1.2米以下儿童免票', NULL, 1),
(1, 1, '避暑山庄学生票', 'TICKET', 65.00, 200, '学生票', '1. 需携带有效学生证；2. 有效期为游玩当日；3. 全日制大学本科及以下在校生适用', NULL, 1),
(1, 1, '避暑山庄+外八庙联票', 'TICKET', 200.00, 300, '联票', '1. 含避暑山庄+普陀宗乘之庙+须弥福寿之庙；2. 有效期2日；3. 每个景点限入园一次', NULL, 1),
(4, 3, '百里峡成人票', 'TICKET', 100.00, 400, '成人票', '1. 有效期为游玩当日；2. 含百里峡景区全程游览；3. 1.2米以下儿童免票', NULL, 1),
(4, 3, '百里峡+鱼谷洞联票', 'TICKET', 150.00, 200, '联票', '1. 含百里峡+鱼谷洞两个景点；2. 有效期2日；3. 每个景点限入园一次', NULL, 1),
(2, NULL, '海景标准双床房', 'ROOM', 488.00, 20, '双床/海景/含早', '1. 入住时间14:00，离店时间12:00；2. 含双人早餐；3. 免费WiFi+停车', NULL, 1),
(2, NULL, '豪华海景大床房', 'ROOM', 688.00, 15, '大床/海景/含早', '1. 入住时间14:00，离店时间12:00；2. 含双人早餐；3. 独立阳台观海；4. 免费WiFi+停车', NULL, 1),
(2, NULL, '亲子海景套房', 'ROOM', 888.00, 10, '套房/海景/含早', '1. 入住时间14:00，离店时间12:00；2. 含家庭早餐；3. 儿童玩具+绘本；4. 独立客厅', NULL, 1),
(5, NULL, '精品海景双人间', 'ROOM', 298.00, 8, '双人间/海景', '1. 入住时间15:00，离店时间11:00；2. 公共区域提供茶饮；3. 免费WiFi', NULL, 1),
(5, NULL, '文艺主题大床房', 'ROOM', 358.00, 6, '大床/主题', '1. 入住时间15:00，离店时间11:00；2. 手冲咖啡体验；3. 民宿管家服务', NULL, 1),
(5, NULL, '海景露台家庭房', 'ROOM', 528.00, 4, '家庭房/露台', '1. 入住时间15:00，离店时间11:00；2. 独立露台BBQ；3. 最多入住4人', NULL, 1);

-- 订单数据
INSERT INTO orders (order_no, user_id, merchant_id, product_id, product_name, product_type, quantity, total_price, visit_date, check_in_date, check_out_date, guest_count, status, pay_time, verify_time, refund_time, cancel_time, create_time) VALUES
('T202602010001', 9, 1, 1, '避暑山庄成人票', 'TICKET', 2, 260.00, '2026-02-15', NULL, NULL, 2, 'VERIFIED', '2026-02-01 10:30:00', '2026-02-15 09:15:00', NULL, NULL, '2026-02-01 10:25:00'),
('T202602010002', 10, 4, 4, '百里峡成人票', 'TICKET', 3, 300.00, '2026-02-20', NULL, NULL, 3, 'PAID', '2026-02-01 14:20:00', NULL, NULL, NULL, '2026-02-01 14:15:00'),
('H202602020001', 11, 2, 7, '豪华海景大床房', 'ROOM', 1, 1376.00, NULL, '2026-03-01', '2026-03-03', 2, 'PAID', '2026-02-02 09:00:00', NULL, NULL, NULL, '2026-02-02 08:55:00'),
('T202602030001', 12, 1, 2, '避暑山庄学生票', 'TICKET', 1, 65.00, '2026-03-10', NULL, NULL, 1, 'PENDING', NULL, NULL, NULL, NULL, '2026-02-03 16:40:00'),
('H202602040001', 13, 5, 9, '精品海景双人间', 'ROOM', 1, 596.00, NULL, '2026-02-14', '2026-02-16', 2, 'VERIFIED', '2026-02-04 20:10:00', '2026-02-14 15:30:00', NULL, NULL, '2026-02-04 20:05:00'),
('T202602050001', 14, 4, 5, '百里峡+鱼谷洞联票', 'TICKET', 2, 300.00, '2026-03-05', NULL, NULL, 2, 'PAID', '2026-02-05 11:00:00', NULL, NULL, NULL, '2026-02-05 10:55:00'),
('T202602050002', 15, 1, 1, '避暑山庄成人票', 'TICKET', 4, 520.00, '2026-02-28', NULL, NULL, 4, 'CANCELLED', NULL, NULL, NULL, '2026-02-05 15:30:00', '2026-02-05 15:00:00'),
('H202602060001', 16, 2, 8, '亲子海景套房', 'ROOM', 1, 2664.00, NULL, '2026-03-15', '2026-03-18', 3, 'PAID', '2026-02-06 19:30:00', NULL, NULL, NULL, '2026-02-06 19:25:00'),
('T202602070001', 9, 4, 4, '百里峡成人票', 'TICKET', 1, 100.00, '2026-03-20', NULL, NULL, 1, 'REFUNDED', '2026-02-07 08:30:00', NULL, '2026-02-10 10:00:00', NULL, '2026-02-07 08:25:00'),
('H202602080001', 10, 5, 10, '文艺主题大床房', 'ROOM', 1, 716.00, NULL, '2026-02-20', '2026-02-22', 2, 'VERIFIED', '2026-02-08 13:45:00', '2026-02-20 16:00:00', NULL, NULL, '2026-02-08 13:40:00'),
('T202602090001', 11, 1, 3, '避暑山庄+外八庙联票', 'TICKET', 2, 400.00, '2026-04-01', NULL, NULL, 2, 'PAID', '2026-02-09 22:15:00', NULL, NULL, NULL, '2026-02-09 22:10:00'),
('T202602100001', 17, 1, 1, '避暑山庄成人票', 'TICKET', 2, 260.00, '2026-03-25', NULL, NULL, 2, 'PAID', '2026-02-10 07:20:00', NULL, NULL, NULL, '2026-02-10 07:15:00'),
('H202602100002', 12, 2, 6, '海景标准双床房', 'ROOM', 1, 976.00, NULL, '2026-04-05', '2026-04-07', 2, 'PENDING', NULL, NULL, NULL, NULL, '2026-02-10 18:30:00'),
('T202602110001', 13, 4, 4, '百里峡成人票', 'TICKET', 5, 500.00, '2026-04-10', NULL, NULL, 5, 'PAID', '2026-02-11 09:45:00', NULL, NULL, NULL, '2026-02-11 09:40:00'),
('H202602120001', 14, 5, 11, '海景露台家庭房', 'ROOM', 1, 1584.00, NULL, '2026-04-15', '2026-04-18', 4, 'PAID', '2026-02-12 16:00:00', NULL, NULL, NULL, '2026-02-12 15:55:00');

-- 评价数据
INSERT INTO review (user_id, order_id, target_type, target_id, merchant_id, rating, content, image, status, create_time) VALUES
(9, 1, 'SCENIC', 1, 1, 5, '避暑山庄真的太壮观了！皇家园林的气派名不虚传。建议留一整天时间慢慢游览，湖区和山区景色各有千秋。导览讲解非常详细，了解了很多清朝历史。', NULL, 1, '2026-02-15 18:30:00'),
(13, 5, 'HOTEL', NULL, 5, 4, '民宿位置很好，走路5分钟就到海边。房间布置很有文艺范，老板娘人很热情。唯一不足是隔音稍差，不过总体来说性价比很高。', NULL, 1, '2026-02-16 10:00:00'),
(10, 10, 'HOTEL', NULL, 5, 5, '文艺主题大床房超出预期！房间里的手冲咖啡设备很专业，民宿管家还教我们冲咖啡。推窗就能看到海，清晨的日出美极了。', NULL, 1, '2026-02-22 09:30:00'),
(9, 9, 'SCENIC', 3, 4, 3, '景色确实不错，但当天人太多了，排队等了很久。建议避开节假日去。峡谷内的栈道还是挺刺激的，适合年轻人。', NULL, 1, '2026-02-08 17:00:00'),
(11, NULL, 'SCENIC', 4, NULL, 5, '正定古城夜景太美了！城墙上散步特别惬意，隆兴寺的大佛庄严肃穆。推荐一定要尝尝当地的八大碗和马家鸡。', NULL, 1, '2026-02-05 20:15:00'),
(12, NULL, 'SCENIC', 7, NULL, 5, '西柏坡是红色教育的好去处，带孩子来接受革命传统教育。纪念馆内容丰富，讲解员很专业，深受感动。', NULL, 1, '2026-02-06 15:00:00'),
(14, NULL, 'SCENIC', 8, NULL, 5, '金山岭长城比八达岭人少很多，拍照特别棒！日出和日落时分的光线绝美。建议穿舒适的鞋子，爬起来还是比较累的。', NULL, 1, '2026-02-07 12:30:00'),
(15, NULL, 'SCENIC', 14, NULL, 5, '塞罕坝的风景如画，秋天来最好看，满山金黄色的白桦林和落叶松。空气清新得像洗过一样，是真正的天然氧吧。', NULL, 1, '2026-02-08 16:45:00'),
(16, NULL, 'SCENIC', 6, NULL, 4, '山海关很有历史感，"天下第一关"的匾额气势磅礴。老龙头看长城入海很震撼。景区内商业化程度还好，不过周末人较多。', NULL, 1, '2026-02-09 14:20:00'),
(17, NULL, 'SCENIC', 18, NULL, 4, '暖泉古镇的打树花表演太震撼了！滚烫的铁水打在墙上变成万千火花，比烟花还好看！古镇保存得不错，商业化不重。', NULL, 1, '2026-02-10 21:00:00');

-- 投诉数据
INSERT INTO complaint (user_id, complaint_no, target_type, target_id, complaint_type, content, image, status, result, handler_id, create_time) VALUES
(9, 'CP202602010001', 'MERCHANT', 1, '服务态度', '在景区购票时，窗口工作人员态度较差，询问优惠政策时不耐烦，希望能改善服务质量。', NULL, 'COMPLETED', '已与景区方沟通，要求加强员工服务培训，对当事人进行教育。感谢您的反馈。', 1, '2026-02-01 17:00:00'),
(10, 'CP202602030001', 'SCENIC', 3, '产品质量', '百里峡景区内部分栈道有损坏，存在安全隐患，护栏松动。建议尽快维修。', NULL, 'PROCESSING', NULL, NULL, '2026-02-03 19:30:00'),
(12, 'CP202602050001', 'PLATFORM', NULL, '平台问题', '在预订门票时系统出现卡顿，提交订单后页面显示错误但实际已扣款，希望平台优化支付流程。', NULL, 'COMPLETED', '已核实您的订单情况，系统卡顿问题已修复。您的订单已正常生成，如有疑问请随时联系我们。', 1, '2026-02-05 11:20:00'),
(14, 'CP202602080001', 'MERCHANT', 2, '服务态度', '酒店前台入住登记效率较低，等了近40分钟才办理好入住，且未主动解释原因。', NULL, 'PENDING', NULL, NULL, '2026-02-08 22:00:00'),
(16, 'CP202602100001', 'SCENIC', 6, '产品质量', '山海关景区内卫生间数量不足，高峰期需要排很长的队。建议增设移动卫生间。', NULL, 'PENDING', NULL, NULL, '2026-02-10 15:40:00');

-- 收藏数据
INSERT INTO collection (user_id, target_type, target_id, create_time) VALUES
(9, 'SCENIC', 1, '2026-02-01 10:00:00'),
(9, 'SCENIC', 3, '2026-02-02 14:30:00'),
(9, 'SCENIC', 8, '2026-02-03 09:15:00'),
(9, 'NEWS', 1, '2026-02-01 11:00:00'),
(10, 'SCENIC', 2, '2026-02-01 16:00:00'),
(10, 'SCENIC', 14, '2026-02-04 20:00:00'),
(10, 'NEWS', 3, '2026-02-02 08:45:00'),
(11, 'SCENIC', 4, '2026-02-03 12:00:00'),
(11, 'SCENIC', 7, '2026-02-05 17:30:00'),
(12, 'SCENIC', 7, '2026-02-04 10:30:00'),
(12, 'SCENIC', 14, '2026-02-06 14:00:00'),
(13, 'SCENIC', 6, '2026-02-05 09:00:00'),
(14, 'SCENIC', 8, '2026-02-06 11:30:00'),
(14, 'SCENIC', 18, '2026-02-07 16:00:00'),
(15, 'SCENIC', 14, '2026-02-08 08:30:00'),
(16, 'SCENIC', 6, '2026-02-09 13:00:00'),
(17, 'SCENIC', 18, '2026-02-10 19:30:00');

-- 文旅资讯数据
INSERT INTO news (title, category, content, cover_image, summary, status, create_time) VALUES
('2026年河北省文旅惠民政策汇总', 'POLICY', '<h2>一、门票优惠政策</h2><p>2026年，河北省继续实施A级景区门票减免政策。全省所有4A级及以上景区在法定节假日对省内居民实行半价优惠，65岁以上老人、现役军人、残疾人等群体免费。</p><h2>二、文旅消费券</h2><p>省文化和旅游厅联合各市发放总额超过5000万元的文旅消费券，覆盖景区门票、酒店住宿、餐饮美食等多个领域，通过"乐享河北"平台发放领取。</p><h2>三、乡村旅游扶持</h2><p>对纳入省级乡村旅游重点村名录的村庄，给予基础设施建设补贴，鼓励发展民宿经济、农耕体验、非遗研学等乡村旅游新业态。</p>', NULL, '2026年河北省出台多项文旅惠民政策，涵盖门票减免、消费券发放、乡村旅游扶持等，助力文旅消费升级。', 1, '2026-01-10 09:00:00'),
('承德避暑山庄冰雪文化节盛大开幕', 'EVENT', '<h2>活动概况</h2><p>2026年承德避暑山庄冰雪文化节于1月18日盛大开幕。活动以"皇家冰雪·热河之冬"为主题，将持续至3月初。</p><h2>亮点活动</h2><p>本届冰雪节设置了冰雕艺术展区、雪上运动体验区、皇家冰嬉表演区等多个板块。其中，复原清代"冰嬉"盛景的实景演出最为亮眼，再现了乾隆帝观赏冰嬉的壮观场面。</p><h2>交通与票务</h2><p>冰雪节期间，承德市区开通景区直达专线巴士，冰雪节套票（含山庄门票+冰雪活动）售价188元/人，学生优惠价98元/人。</p>', NULL, '承德避暑山庄2026冰雪文化节盛大开幕，复原清代"冰嬉"盛景，设置冰雕展、雪上运动等多板块活动。', 1, '2026-01-18 10:30:00'),
('河北自驾游经典路线推荐：太行山水之旅', 'GUIDE', '<h2>路线概览</h2><p>这条自驾路线贯穿太行山脉精华段，全程约600公里，建议游玩5-7天。从石家庄出发，经野三坡、白石山、狼牙山，最终到达邯郸娲皇宫。</p><h2>第一站：野三坡百里峡</h2><p>建议游玩时间：1-2天。百里峡为太行山脉中最壮观的峡谷景观，峡谷内步道完善，适合徒步探险。</p><h2>第二站：白石山</h2><p>建议游玩时间：1天。白石山有"北方张家界"之称，玻璃栈道惊险刺激，云海日出令人陶醉。</p><h2>第三站：狼牙山</h2><p>建议游玩时间：半天-1天。缅怀先烈，感受抗战精神，山顶视野开阔。</p><h2>第四站：娲皇宫</h2><p>建议游玩时间：半天。绝壁上的千年古刹，建筑奇观令人叹为观止。</p><h2>自驾贴士</h2><p>太行山区道路多弯道，注意行车安全。沿途加油站分布较少，建议提前加满油。住宿推荐野三坡、白石山景区内民宿，提前预订。</p>', NULL, '精选河北太行山自驾路线，全程600公里，串联野三坡、白石山、狼牙山、娲皇宫四大名胜，5-7天深度游。', 1, '2026-01-25 14:00:00'),
('探秘河北非物质文化遗产：蔚县剪纸', 'HERITAGE', '<h2>千年传承</h2><p>蔚县剪纸源于明朝，至今已有500多年历史，是中国唯一一种以阴刻为主的点彩剪纸。2006年入选首批国家级非物质文化遗产名录，2009年入选联合国教科文组织人类非物质文化遗产代表作名录。</p><h2>独特工艺</h2><p>蔚县剪纸与其他剪纸最大的不同在于：不是用剪刀剪，而是用刻刀刻。一幅作品需经过设计图案、薰样、刻制、染色四道工序，每道工序都精益求精。</p><h2>传承与创新</h2><p>如今，蔚县剪纸在传统基础上融入现代审美，题材从传统戏曲人物、花鸟虫鱼扩展到世界名画、城市地标等，远销30多个国家和地区。</p><h2>体验推荐</h2><p>游客可前往蔚县剪纸文化产业园，亲手体验剪纸制作，购买精美的剪纸伴手礼。每年正月的暖泉古镇灯会期间，还可欣赏到大型剪纸灯展。</p>', NULL, '蔚县剪纸作为世界级非遗，以独特的阴刻点彩工艺闻名于世。500年传承不断，融汇传统与现代，远销海内外。', 1, '2026-02-01 08:30:00'),
('2026北戴河观鸟季即将开启', 'EVENT', '<h2>观鸟胜地</h2><p>北戴河是世界著名的观鸟胜地，位于东亚—澳大利西亚候鸟迁飞区的关键节点上。每年春秋两季，数百种候鸟在此迁徙停歇，北戴河因此被誉为"观鸟的麦加"。</p><h2>2026年春季观鸟最佳时间</h2><p>3月中旬至5月下旬为春季观鸟最佳期。其中，4月中下旬可观赏到猛禽大规模过境，5月初可看到大批鸻鹬类涉禽。</p><h2>推荐观鸟点</h2><p>鸽子窝公园、北戴河湿地公园、七里海泻湖是三大最佳观鸟地点。建议携带双筒望远镜和长焦相机。</p>', NULL, '北戴河2026年春季观鸟季即将开启，3月中旬至5月下旬最佳，鸽子窝公园、湿地公园等为绝佳观鸟点。', 1, '2026-02-10 11:00:00'),
('石家庄周末亲子游攻略', 'GUIDE', '<h2>推荐景点</h2><p>1. 正定古城：带孩子逛古城墙，在荣国府感受红楼文化，品尝正定特色小吃。</p><p>2. 西柏坡：红色教育基地，培养孩子的爱国情怀。纪念馆互动展区适合青少年。</p><p>3. 赵州桥：了解中国古代建筑智慧，感受1400年石拱桥的历史厚重。</p><h2>美食推荐</h2><p>正定八大碗、赵县雪花梨、藁城宫面都是不可错过的特色美食。</p><h2>行程安排</h2><p>建议将正定古城和赵州桥安排在周六，西柏坡安排在周日。两天行程轻松不赶，适合带孩子慢慢游玩。</p>', NULL, '石家庄周末亲子游攻略：正定古城+赵州桥+西柏坡，两天行程轻松有趣，红色教育与人文体验完美结合。', 1, '2026-02-12 09:30:00'),
('河北省2026年春节文旅活动精彩纷呈', 'EVENT', '<h2>年味河北</h2><p>2026年春节期间，河北省各地推出丰富多彩的文旅活动。石家庄正定古城灯会、承德皇家庙会、保定直隶总督署年俗展等活动吸引了众多游客。</p><h2>热门活动</h2><p>正定古城春节灯会以"千年古城·光影盛宴"为主题，上百组大型灯组点亮古城夜空。蔚县暖泉古镇"打树花"表演场场爆满，铁水如星，震撼人心。</p>', NULL, '河北省2026年春节文旅活动丰富多彩，正定灯会、承德庙会、暖泉打树花等活动精彩纷呈。', 1, '2026-02-05 08:00:00'),
('河北长城文化遗产保护成果展', 'HERITAGE', '<h2>长城遗产</h2><p>河北省是全国长城资源最丰富的省份之一，境内长城总长度超过2400公里，涵盖战国、秦、汉、北魏、北齐、唐、金、明等多个历史时期。</p><h2>保护成果</h2><p>近年来，河北省投入大量资金用于长城保护修缮工作。金山岭长城、山海关长城、大境门长城等重点段落完成了保护性修缮，建立了长城保护员制度。</p><h2>数字长城</h2><p>河北省率先开展"数字长城"项目，利用三维激光扫描、无人机航拍等技术，对省内长城进行全面数字化记录和保护。</p>', NULL, '河北省长城文化遗产保护成果丰硕，境内长城超2400公里，数字化保护走在全国前列。', 1, '2026-02-15 10:00:00');

-- 行程规划数据
INSERT INTO travel_plan (user_id, name, status, create_time) VALUES
(9, '承德三日深度游', 'SAVED', '2026-02-01 12:00:00'),
(10, '秦皇岛海滨度假之旅', 'SAVED', '2026-02-03 14:30:00'),
(11, '太行山自驾五日游', 'DRAFT', '2026-02-05 09:00:00'),
(12, '石家庄周末文化之旅', 'SAVED', '2026-02-06 10:00:00');

-- 行程规划项数据
INSERT INTO travel_plan_item (plan_id, target_type, target_id, target_name, visit_date, duration, sort_order) VALUES
(1, 'SCENIC', 1, '承德避暑山庄', '2026-03-10', 480, 1),
(1, 'SCENIC', 8, '金山岭长城', '2026-03-11', 360, 2),
(1, 'HOTEL', NULL, '承德市区酒店', '2026-03-10', NULL, 3),
(2, 'SCENIC', 2, '秦皇岛北戴河海滨', '2026-03-20', 300, 1),
(2, 'SCENIC', 6, '山海关', '2026-03-21', 240, 2),
(2, 'SCENIC', 17, '南戴河国际娱乐中心', '2026-03-22', 360, 3),
(2, 'HOTEL', NULL, '北戴河海景酒店', '2026-03-20', NULL, 4),
(3, 'SCENIC', 3, '野三坡百里峡', '2026-04-01', 480, 1),
(3, 'SCENIC', 16, '狼牙山', '2026-04-02', 300, 2),
(3, 'SCENIC', 13, '娲皇宫', '2026-04-03', 240, 3),
(4, 'SCENIC', 4, '正定古城', '2026-03-15', 360, 1),
(4, 'SCENIC', 11, '赵州桥', '2026-03-15', 120, 2),
(4, 'SCENIC', 7, '西柏坡', '2026-03-16', 240, 3);

-- 系统消息数据
INSERT INTO message (user_id, title, content, type, is_read, create_time) VALUES
(9, '订单支付成功', '您的订单T202602010001已支付成功，避暑山庄成人票x2，合计260.00元。祝您旅途愉快！', 'ORDER', 1, '2026-02-01 10:30:00'),
(9, '订单已核销', '您的订单T202602010001已成功核销，欢迎下次光临承德避暑山庄！', 'ORDER', 1, '2026-02-15 09:15:00'),
(10, '订单支付成功', '您的订单T202602010002已支付成功，百里峡成人票x3，合计300.00元。祝您旅途愉快！', 'ORDER', 1, '2026-02-01 14:20:00'),
(13, '订单已核销', '您的订单H202602040001已成功核销，感谢您入住北戴河听涛民宿！', 'ORDER', 1, '2026-02-14 15:30:00'),
(9, '投诉已处理', '您提交的投诉CP202602010001已处理完成，处理结果：已与景区方沟通，要求加强员工服务培训。', 'COMPLAINT', 1, '2026-02-02 09:00:00'),
(3, '入驻申请已通过', '恭喜！您的商家入驻申请已通过审核，可以开始运营您的店铺了。', 'AUDIT', 1, '2026-01-15 10:00:00'),
(4, '入驻申请已通过', '恭喜！您的商家入驻申请已通过审核，可以开始运营您的店铺了。', 'AUDIT', 1, '2026-01-16 10:00:00'),
(5, '入驻申请已通过', '恭喜！您的商家入驻申请已通过审核，可以开始运营您的店铺了。', 'AUDIT', 1, '2026-01-17 10:00:00'),
(8, '入驻申请待审核', '您的商家入驻申请已提交，请耐心等待管理员审核。', 'AUDIT', 0, '2026-02-01 15:00:00'),
(9, '退款成功', '您的订单T202602070001退款已成功处理，退款金额100.00元将原路退回。', 'ORDER', 1, '2026-02-10 10:00:00'),
(1, '系统通知', '系统检测到有新的商家入驻申请待审核，请及时处理。', 'SYSTEM', 0, '2026-02-01 15:05:00'),
(1, '投诉待处理', '有新的投诉待处理，请及时查看并处理。投诉单号：CP202602080001', 'COMPLAINT', 0, '2026-02-08 22:05:00');

-- 审核记录数据
INSERT INTO audit_record (merchant_id, audit_type, content, status, reject_reason, reviewer_id, create_time, update_time) VALUES
(1, 'REGISTER', '{"shop_name":"承德避暑山庄","business_type":"SCENIC","contact":"0314-2025918"}', 'APPROVED', NULL, 1, '2026-01-10 14:00:00', '2026-01-15 10:00:00'),
(2, 'REGISTER', '{"shop_name":"秦皇岛海景大酒店","business_type":"HOTEL","contact":"0335-4285678"}', 'APPROVED', NULL, 1, '2026-01-11 09:30:00', '2026-01-16 10:00:00'),
(3, 'REGISTER', '{"shop_name":"正定古城美食坊","business_type":"RESTAURANT","contact":"0311-88866688"}', 'APPROVED', NULL, 1, '2026-01-12 11:00:00', '2026-01-17 10:00:00'),
(4, 'REGISTER', '{"shop_name":"野三坡百里峡景区","business_type":"SCENIC","contact":"0312-4568899"}', 'APPROVED', NULL, 1, '2026-01-13 15:00:00', '2026-01-18 10:00:00'),
(5, 'REGISTER', '{"shop_name":"北戴河听涛民宿","business_type":"HOTEL","contact":"13900001005"}', 'APPROVED', NULL, 1, '2026-01-14 10:30:00', '2026-01-19 10:00:00'),
(6, 'REGISTER', '{"shop_name":"白洋淀荷花大观园","business_type":"SCENIC","contact":"0312-5339988"}', 'PENDING', NULL, NULL, '2026-02-01 14:00:00', '2026-02-01 14:00:00'),
(1, 'INFO_CHANGE', '{"field":"business_hours","old":"08:00-17:00","new":"08:00-17:30"}', 'APPROVED', NULL, 1, '2026-02-01 09:00:00', '2026-02-01 11:00:00'),
(2, 'INFO_CHANGE', '{"field":"description","old":"秦皇岛海景大酒店","new":"秦皇岛海景大酒店位于北戴河海滨..."}', 'APPROVED', NULL, 1, '2026-02-02 10:00:00', '2026-02-02 14:00:00');

-- 图片路径回填（本地 uploads）
UPDATE scenic_spot SET cover_image='/upload/scenic/01.jpg', images='/upload/scenic/01.jpg,/upload/scenic/02.jpg' WHERE id=1;
UPDATE scenic_spot SET cover_image='/upload/scenic/02.jpg', images='/upload/scenic/02.jpg,/upload/scenic/03.jpg' WHERE id=2;
UPDATE scenic_spot SET cover_image='/upload/scenic/03.jpg', images='/upload/scenic/03.jpg,/upload/scenic/04.jpg' WHERE id=3;
UPDATE scenic_spot SET cover_image='/upload/scenic/04.jpg', images='/upload/scenic/04.jpg,/upload/scenic/05.jpg' WHERE id=4;
UPDATE scenic_spot SET cover_image='/upload/scenic/05.jpg', images='/upload/scenic/05.jpg,/upload/scenic/06.jpg' WHERE id=5;
UPDATE scenic_spot SET cover_image='/upload/scenic/06.jpg', images='/upload/scenic/06.jpg,/upload/scenic/07.jpg' WHERE id=6;
UPDATE scenic_spot SET cover_image='/upload/scenic/07.jpg', images='/upload/scenic/07.jpg,/upload/scenic/08.jpg' WHERE id=7;
UPDATE scenic_spot SET cover_image='/upload/scenic/08.jpg', images='/upload/scenic/08.jpg,/upload/scenic/01.jpg' WHERE id=8;
UPDATE scenic_spot SET cover_image='/upload/scenic/01.jpg', images='/upload/scenic/01.jpg,/upload/scenic/02.jpg' WHERE id=9;
UPDATE scenic_spot SET cover_image='/upload/scenic/02.jpg', images='/upload/scenic/02.jpg,/upload/scenic/03.jpg' WHERE id=10;
UPDATE scenic_spot SET cover_image='/upload/scenic/08.jpg', images='/upload/scenic/08.jpg,/upload/scenic/01.jpg' WHERE id=11;
UPDATE scenic_spot SET cover_image='/upload/scenic/04.jpg', images='/upload/scenic/04.jpg,/upload/scenic/05.jpg' WHERE id=12;
UPDATE scenic_spot SET cover_image='/upload/scenic/05.jpg', images='/upload/scenic/05.jpg,/upload/scenic/06.jpg' WHERE id=13;
UPDATE scenic_spot SET cover_image='/upload/scenic/06.jpg', images='/upload/scenic/06.jpg,/upload/scenic/07.jpg' WHERE id=14;
UPDATE scenic_spot SET cover_image='/upload/scenic/07.jpg', images='/upload/scenic/07.jpg,/upload/scenic/08.jpg' WHERE id=15;
UPDATE scenic_spot SET cover_image='/upload/scenic/08.jpg', images='/upload/scenic/08.jpg,/upload/scenic/01.jpg' WHERE id=16;
UPDATE scenic_spot SET cover_image='/upload/scenic/01.jpg', images='/upload/scenic/01.jpg,/upload/scenic/02.jpg' WHERE id=17;
UPDATE scenic_spot SET cover_image='/upload/scenic/02.jpg', images='/upload/scenic/02.jpg,/upload/scenic/03.jpg' WHERE id=18;
UPDATE product SET cover_image='/upload/product/01.jpg' WHERE id=1;
UPDATE product SET cover_image='/upload/product/02.jpg' WHERE id=2;
UPDATE product SET cover_image='/upload/product/03.jpg' WHERE id=3;
UPDATE product SET cover_image='/upload/product/04.jpg' WHERE id=4;
UPDATE product SET cover_image='/upload/product/01.jpg' WHERE id=5;
UPDATE product SET cover_image='/upload/product/02.jpg' WHERE id=6;
UPDATE product SET cover_image='/upload/product/03.jpg' WHERE id=7;
UPDATE product SET cover_image='/upload/product/04.jpg' WHERE id=8;
UPDATE product SET cover_image='/upload/product/01.jpg' WHERE id=9;
UPDATE product SET cover_image='/upload/product/02.jpg' WHERE id=10;
UPDATE product SET cover_image='/upload/product/03.jpg' WHERE id=11;
UPDATE news SET cover_image='/upload/news/01.jpg' WHERE id=1;
UPDATE news SET cover_image='/upload/news/02.jpg' WHERE id=2;
UPDATE news SET cover_image='/upload/news/01.jpg' WHERE id=3;
UPDATE news SET cover_image='/upload/news/02.jpg' WHERE id=4;
UPDATE news SET cover_image='/upload/news/01.jpg' WHERE id=5;
UPDATE news SET cover_image='/upload/news/02.jpg' WHERE id=6;
UPDATE news SET cover_image='/upload/news/01.jpg' WHERE id=7;
UPDATE news SET cover_image='/upload/news/02.jpg' WHERE id=8;

-- 景点封面（按景点语义逐一映射）
UPDATE scenic_spot SET cover_image='/upload/scenic/01.jpg', images='/upload/scenic/01.jpg,/upload/scenic/02.jpg' WHERE id=1;
UPDATE scenic_spot SET cover_image='/upload/scenic/02.jpg', images='/upload/scenic/02.jpg,/upload/scenic/03.jpg' WHERE id=2;
UPDATE scenic_spot SET cover_image='/upload/scenic/03.jpg', images='/upload/scenic/03.jpg,/upload/scenic/04.jpg' WHERE id=3;
UPDATE scenic_spot SET cover_image='/upload/scenic/04.jpg', images='/upload/scenic/04.jpg,/upload/scenic/05.jpg' WHERE id=4;
UPDATE scenic_spot SET cover_image='/upload/scenic/05.jpg', images='/upload/scenic/05.jpg,/upload/scenic/06.jpg' WHERE id=5;
UPDATE scenic_spot SET cover_image='/upload/scenic/06.jpg', images='/upload/scenic/06.jpg,/upload/scenic/07.jpg' WHERE id=6;
UPDATE scenic_spot SET cover_image='/upload/scenic/07.jpg', images='/upload/scenic/07.jpg,/upload/scenic/08.jpg' WHERE id=7;
UPDATE scenic_spot SET cover_image='/upload/scenic/06.jpg', images='/upload/scenic/06.jpg,/upload/scenic/07.jpg' WHERE id=8;
UPDATE scenic_spot SET cover_image='/upload/scenic/09.jpg', images='/upload/scenic/09.jpg,/upload/scenic/10.jpg' WHERE id=9;
UPDATE scenic_spot SET cover_image='/upload/scenic/10.jpg', images='/upload/scenic/10.jpg,/upload/scenic/11.jpg' WHERE id=10;
UPDATE scenic_spot SET cover_image='/upload/scenic/08.jpg', images='/upload/scenic/08.jpg,/upload/scenic/09.jpg' WHERE id=11;
UPDATE scenic_spot SET cover_image='/upload/scenic/11.jpg', images='/upload/scenic/11.jpg,/upload/scenic/12.jpg' WHERE id=12;
UPDATE scenic_spot SET cover_image='/upload/scenic/12.jpg', images='/upload/scenic/12.jpg,/upload/scenic/13.jpg' WHERE id=13;
UPDATE scenic_spot SET cover_image='/upload/scenic/13.jpg', images='/upload/scenic/13.jpg,/upload/scenic/01.jpg' WHERE id=14;
UPDATE scenic_spot SET cover_image='/upload/scenic/04.jpg', images='/upload/scenic/04.jpg,/upload/scenic/05.jpg' WHERE id=15;
UPDATE scenic_spot SET cover_image='/upload/scenic/13.jpg', images='/upload/scenic/13.jpg,/upload/scenic/01.jpg' WHERE id=16;
UPDATE scenic_spot SET cover_image='/upload/scenic/02.jpg', images='/upload/scenic/02.jpg,/upload/scenic/03.jpg' WHERE id=17;
UPDATE scenic_spot SET cover_image='/upload/scenic/04.jpg', images='/upload/scenic/04.jpg,/upload/scenic/05.jpg' WHERE id=18;
