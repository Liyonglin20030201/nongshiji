-- 创建数据库
CREATE DATABASE IF NOT EXISTS nongshiji DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE nongshiji;

-- 用户表
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    phone VARCHAR(20),
    email VARCHAR(100),
    province VARCHAR(50),
    city VARCHAR(50),
    district VARCHAR(50),
    latitude DOUBLE,
    longitude DOUBLE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 节气表
CREATE TABLE IF NOT EXISTS solar_terms (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(20) NOT NULL,
    year INT NOT NULL,
    date DATE NOT NULL,
    sequence INT NOT NULL,
    description VARCHAR(255),
    INDEX idx_year (year),
    INDEX idx_date (date),
    UNIQUE KEY uk_year_name (year, name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 农事建议表
CREATE TABLE IF NOT EXISTS farming_advice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    solar_term VARCHAR(20) NOT NULL,
    province VARCHAR(50),
    city VARCHAR(50),
    title VARCHAR(255) NOT NULL,
    content TEXT NOT NULL,
    category VARCHAR(50),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_solar_term (solar_term),
    INDEX idx_province (province),
    INDEX idx_city (city)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 商品表
CREATE TABLE IF NOT EXISTS products (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    farmer_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    stock INT NOT NULL,
    unit VARCHAR(20) DEFAULT '斤',
    description TEXT,
    expected_ship_date DATE NOT NULL,
    origin_province VARCHAR(50),
    origin_city VARCHAR(50),
    origin_district VARCHAR(50),
    status VARCHAR(20) DEFAULT 'AVAILABLE',
    image_url VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_farmer_id (farmer_id),
    INDEX idx_status (status),
    INDEX idx_name (name),
    FOREIGN KEY (farmer_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 购物车表
CREATE TABLE IF NOT EXISTS cart_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    consumer_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_consumer_id (consumer_id),
    INDEX idx_product_id (product_id),
    UNIQUE KEY uk_consumer_product (consumer_id, product_id),
    FOREIGN KEY (consumer_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    consumer_id BIGINT NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    payment_method VARCHAR(20),
    paid_at DATETIME,
    shipped_at DATETIME,
    delivered_at DATETIME,
    receiver_name VARCHAR(50),
    receiver_phone VARCHAR(20),
    receiver_address VARCHAR(500),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_order_no (order_no),
    INDEX idx_consumer_id (consumer_id),
    INDEX idx_status (status),
    FOREIGN KEY (consumer_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 订单项表
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    product_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(10, 2) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id),
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
    FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 插入默认农事建议数据
INSERT INTO farming_advice (solar_term, title, content, category) VALUES
('立春', '春季管理开始', '立春是春季的开始，要做好春播准备工作。北方地区要做好冬小麦的返青管理，南方地区开始准备春播作物。注意倒春寒对作物的影响。', '作物管理'),
('雨水', '降水增多', '雨水节气气温回升、降水增多，是春耕春种的好时机。要做好清沟排水，防止渍害。油菜、小麦要适时追肥。', '作物管理'),
('惊蛰', '春雷惊醒冬眠动物', '惊蛰前后气温回升快，要注意防治病虫害。早稻开始播种，春播作物要加强管理。注意预防倒春寒。', '作物管理'),
('春分', '昼夜平分', '春分时节是春播的大忙季节。小麦进入拔节期，要加强肥水管理。早稻育秧要注意保温。果树进入花期，要做好保花保果。', '作物管理'),
('清明', '祭祖扫墓', '清明时节气温升高，雨量增多，适宜春耕春种。春茶开始采摘，要注意防治茶树病虫害。小麦要防治锈病。', '作物管理'),
('谷雨', '雨生百谷', '谷雨是春季最后一个节气，降水明显增多。早稻移栽，棉花播种。要注意防治水稻螟虫、小麦赤霉病。', '作物管理'),
('立夏', '夏季开始', '立夏时节气温显著升高，雷雨增多。夏收作物进入成熟期，要做好收割准备。早稻返青分蘖，中稻播种育秧。', '作物管理'),
('小满', '夏熟作物籽粒开始饱满', '小满时节夏熟作物籽粒开始灌浆饱满。北方小麦要防止干热风，南方水稻要防治病虫害。注意防汛排涝。', '作物管理'),
('芒种', '麦类等有芒作物成熟', '芒种是麦类等有芒作物成熟收割的时节。夏收夏种大忙季节，要抢收抢种。晚稻开始插秧，棉花中耕培土。', '作物管理'),
('夏至', '白天最长', '夏至是一年中白天最长的一天，气温高、湿度大。早稻孕穗抽穗，要加强肥水管理。防治水稻纹枯病、稻飞虱。', '作物管理'),
('小暑', '开始炎热', '小暑时节天气炎热，降水增多。早稻灌浆成熟，中稻分蘖末期要晒田控苗。棉花要整枝打顶。注意抗旱排涝。', '作物管理'),
('大暑', '最炎热', '大暑是一年中最热的时期。早稻收割，晚稻移栽。要做好抗旱和防暑降温工作。防治水稻、棉花病虫害。', '作物管理'),
('立秋', '秋季开始', '立秋标志着秋季开始，气温逐渐下降。中稻进入抽穗灌浆期，晚稻返青分蘖。棉花进入吐絮期，要及时采摘。', '作物管理'),
('处暑', '炎热结束', '处暑时节炎热天气结束，气温下降明显。夏玉米开始成熟，要适时收获。晚稻要加强肥水管理，防治病虫害。', '作物管理'),
('白露', '天气转凉', '白露时节天气转凉，昼夜温差大。中晚稻进入灌浆成熟期，要保持田间湿润。棉花要及时采摘，秋播准备开始。', '作物管理'),
('秋分', '昼夜平分', '秋分时节秋高气爽，是秋收秋种的大忙季节。中晚稻收割，冬小麦播种。油菜移栽。要注意抢农时。', '作物管理'),
('寒露', '气温更低', '寒露时节气温下降明显，北方开始出现霜冻。晚稻要适时收获，防止寒露风影响。冬小麦播种，油菜定植。', '作物管理'),
('霜降', '开始降霜', '霜降是秋季最后一个节气，开始出现霜冻。晚稻收割完毕，冬小麦播种收尾。要做好秋收作物的晾晒入库。', '作物管理'),
('立冬', '冬季开始', '立冬标志着冬季开始，气温继续下降。北方地区要做好冬灌和保温工作。南方冬小麦、油菜要加强田间管理。', '作物管理'),
('小雪', '开始下雪', '小雪时节气温下降，北方开始降雪。冬小麦要做好防冻措施。南方油菜要施冬肥。注意畜禽防寒保暖。', '作物管理'),
('大雪', '雪量增大', '大雪时节气温更低，北方积雪增多。要做好冬小麦、油菜的防冻工作。设施农业要加强管理，注意保温。', '作物管理'),
('冬至', '白天最短', '冬至是一年中白天最短的一天，进入数九寒天。要做好农作物防寒防冻。冬季积肥，为来年春耕做准备。', '作物管理'),
('小寒', '开始寒冷', '小寒时节进入一年中最冷的时期。要做好冬小麦、油菜的防冻工作。加强大棚蔬菜管理。做好畜禽保暖。', '作物管理'),
('大寒', '最寒冷', '大寒是一年中最冷的时节。要加强农作物防寒防冻。做好春耕准备工作，积肥、选种、农具检修等。', '作物管理');
