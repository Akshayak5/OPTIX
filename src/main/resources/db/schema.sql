-- OPTIX database schema (MySQL 8+)
-- Run once:  mysql -u root -p < schema.sql
-- (The app also runs these CREATE TABLE IF NOT EXISTS statements at startup via DatabaseInitializer.)

CREATE DATABASE IF NOT EXISTS optix CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE optix;

CREATE TABLE IF NOT EXISTS users (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  full_name   VARCHAR(100) NOT NULL,
  email       VARCHAR(150) NOT NULL UNIQUE,
  phone       VARCHAR(15)  NOT NULL UNIQUE,
  username    VARCHAR(50)  NOT NULL UNIQUE,
  password    VARCHAR(255) NOT NULL,
  role        VARCHAR(10)  NOT NULL DEFAULT 'USER',
  created_at  TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS products (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  brand           VARCHAR(80)  NOT NULL,
  name            VARCHAR(120) NOT NULL,
  category        VARCHAR(30)  NOT NULL DEFAULT 'eyeglasses',  -- eyeglasses | sunglasses | contact-lenses | accessories
  price           INT          NOT NULL,                       -- selling price in rupees
  original_price  INT          NULL,                           -- optional strike-through price
  rating          DECIMAL(2,1) NOT NULL DEFAULT 4.0,
  flag            VARCHAR(20)  NOT NULL DEFAULT 'NEW',         -- NEW | BESTSELLER | SALE | (blank)
  shape           VARCHAR(20)  NOT NULL DEFAULT 'round',       -- round | square | rect | aviator | cateye
  gender          VARCHAR(10)  NOT NULL DEFAULT 'unisex',      -- men | women | unisex
  color           VARCHAR(7)   NOT NULL DEFAULT '#1D1633',
  stock           INT          NOT NULL DEFAULT 0,
  description     TEXT         NULL,
  image_url       VARCHAR(500) NULL,
  image_data      MEDIUMBLOB   NULL,
  image_type      VARCHAR(60)  NULL,
  featured        TINYINT(1)   NOT NULL DEFAULT 0,             -- shown in "Trending now" on the home page
  active          TINYINT(1)   NOT NULL DEFAULT 1,             -- 0 = hidden from the storefront
  created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  INDEX idx_products_category (category),
  INDEX idx_products_active (active)
);

CREATE TABLE IF NOT EXISTS orders (
  id              INT AUTO_INCREMENT PRIMARY KEY,
  order_code      VARCHAR(20)  NOT NULL UNIQUE,
  user_id         INT          NULL,
  customer_name   VARCHAR(100) NOT NULL,
  phone           VARCHAR(15)  NULL,
  address         VARCHAR(300) NULL,
  city            VARCHAR(80)  NULL,
  district        VARCHAR(80)  NULL,
  state           VARCHAR(60)  NULL,
  pincode         VARCHAR(10)  NULL,
  payment_method  VARCHAR(20)  NOT NULL DEFAULT 'COD',
  subtotal        INT          NOT NULL,
  discount        INT          NOT NULL DEFAULT 0,
  shipping        INT          NOT NULL DEFAULT 0,
  total           INT          NOT NULL,
  status          VARCHAR(20)  NOT NULL DEFAULT 'PLACED',      -- PLACED | PROCESSING | SHIPPED | DELIVERED | CANCELLED
  created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE TABLE IF NOT EXISTS order_items (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  order_id      INT          NOT NULL,
  product_id    INT          NULL,
  product_name  VARCHAR(220) NOT NULL,                         -- snapshot, survives product deletion
  price         INT          NOT NULL,
  qty           INT          NOT NULL,
  has_power     TINYINT(1)   NOT NULL DEFAULT 0,                -- 1 when the customer entered an eye power
  power_type    VARCHAR(40)  NULL,                              -- Myopia | Hypermetropia | Astigmatism ...
  r_sph         DECIMAL(4,2) NULL,                              -- right eye sphere  (minus = myopia, plus = hypermetropia)
  r_cyl         DECIMAL(4,2) NULL,                              -- right eye cylinder (astigmatism)
  r_axis        SMALLINT     NULL,                              -- right eye axis 1-180
  l_sph         DECIMAL(4,2) NULL,
  l_cyl         DECIMAL(4,2) NULL,
  l_axis        SMALLINT     NULL,
  pd            DECIMAL(4,1) NULL,                              -- pupillary distance (mm), optional
  CONSTRAINT fk_items_order   FOREIGN KEY (order_id)   REFERENCES orders(id)   ON DELETE CASCADE,
  CONSTRAINT fk_items_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE SET NULL
);

-- Admin-managed frame shapes and colours (Admin panel > Frame options).
-- products.shape holds frame_shapes.code and products.color holds frame_colors.hex.
CREATE TABLE IF NOT EXISTS frame_shapes (
  id     INT AUTO_INCREMENT PRIMARY KEY,
  code   VARCHAR(20) NOT NULL UNIQUE,                          -- lowercase letters/digits, e.g. cateye
  label  VARCHAR(40) NOT NULL                                  -- shown to customers, e.g. Cat Eye
);

CREATE TABLE IF NOT EXISTS frame_colors (
  id     INT AUTO_INCREMENT PRIMARY KEY,
  hex    VARCHAR(7)  NOT NULL UNIQUE,                          -- #RRGGBB, upper case
  label  VARCHAR(30) NOT NULL UNIQUE                           -- e.g. Black
);

-- Default values (the app inserts these on first start if the tables are empty).
INSERT IGNORE INTO frame_shapes (code, label) VALUES
  ('round','Round'),('square','Square'),('rect','Rectangle'),('aviator','Aviator'),('cateye','Cat Eye');
INSERT IGNORE INTO frame_colors (hex, label) VALUES
  ('#1D1633','Black'),('#B23A3A','Red'),('#3A5CB2','Blue'),('#5F3AF0','Violet'),
  ('#C79A3B','Gold'),('#8A8A8A','Grey'),('#FFFFFF','White');