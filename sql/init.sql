drop database if exists campus_market;
create database campus_market default character set utf8mb4 collate utf8mb4_general_ci;
use campus_market;

create table user (
  id bigint primary key auto_increment,
  username varchar(64) not null unique,
  password varchar(120) not null,
  nickname varchar(64) not null,
  phone varchar(32),
  real_name varchar(64),
  campus_no varchar(64),
  avatar varchar(255),
  bio varchar(255),
  verify_status varchar(32) not null default 'PENDING',
  role varchar(32) not null default 'ROLE_USER',
  enabled tinyint(1) not null default 1,
  create_time datetime not null
) engine=InnoDB default charset=utf8mb4;

create table category (
  id bigint primary key auto_increment,
  name varchar(64) not null unique,
  sort int not null default 0,
  enabled tinyint(1) not null default 1
) engine=InnoDB default charset=utf8mb4;

create table product (
  id bigint primary key auto_increment,
  user_id bigint not null,
  category_id bigint not null,
  title varchar(120) not null,
  description text,
  quality varchar(32),
  original_price decimal(10,2),
  price decimal(10,2) not null,
  image_url varchar(255),
  image_urls text,
  trade_place varchar(120),
  trade_method varchar(64),
  status varchar(32) not null default 'PENDING',
  audit_status varchar(32) not null default 'PENDING',
  reject_reason varchar(255),
  create_time datetime not null,
  update_time datetime not null,
  index idx_product_category(category_id),
  index idx_product_status(status),
  index idx_product_audit(audit_status),
  index idx_product_price(price),
  index idx_product_user(user_id),
  constraint fk_product_user foreign key(user_id) references user(id),
  constraint fk_product_category foreign key(category_id) references category(id)
) engine=InnoDB default charset=utf8mb4;

create table home_showcase_slot (
  id bigint primary key auto_increment,
  slot_no int not null,
  product_id bigint not null,
  create_time datetime not null,
  update_time datetime not null,
  unique key uk_home_showcase_slot_no(slot_no),
  unique key uk_home_showcase_product(product_id),
  constraint fk_home_showcase_product foreign key(product_id) references product(id)
) engine=InnoDB default charset=utf8mb4;

create table favorite (
  id bigint primary key auto_increment,
  user_id bigint not null,
  product_id bigint not null,
  create_time datetime not null,
  unique key uk_favorite_user_product(user_id, product_id),
  constraint fk_favorite_user foreign key(user_id) references user(id),
  constraint fk_favorite_product foreign key(product_id) references product(id)
) engine=InnoDB default charset=utf8mb4;

create table trade_order (
  id bigint primary key auto_increment,
  order_no varchar(64) not null unique,
  product_id bigint not null,
  buyer_id bigint not null,
  seller_id bigint not null,
  price decimal(10,2) not null,
  status varchar(32) not null,
  cancel_reason varchar(255),
  create_time datetime not null,
  index idx_order_buyer(buyer_id),
  index idx_order_seller(seller_id),
  index idx_order_status(status),
  index idx_order_create_time(create_time),
  constraint fk_order_product foreign key(product_id) references product(id),
  constraint fk_order_buyer foreign key(buyer_id) references user(id),
  constraint fk_order_seller foreign key(seller_id) references user(id)
) engine=InnoDB default charset=utf8mb4;

create table report (
  id bigint primary key auto_increment,
  user_id bigint not null,
  target_id bigint,
  target_type varchar(32) not null,
  type varchar(64) not null,
  content varchar(1000),
  image_urls text,
  status varchar(32) not null default 'PENDING',
  result varchar(1000),
  create_time datetime not null,
  index idx_report_status(status),
  constraint fk_report_user foreign key(user_id) references user(id)
) engine=InnoDB default charset=utf8mb4;

create table review (
  id bigint primary key auto_increment,
  order_id bigint not null,
  from_user_id bigint not null,
  to_user_id bigint not null,
  rating int not null,
  content varchar(1000),
  image_urls text,
  reply varchar(1000),
  create_time datetime not null,
  unique key uk_review_order_from(order_id, from_user_id),
  constraint fk_review_order foreign key(order_id) references trade_order(id),
  constraint fk_review_from foreign key(from_user_id) references user(id),
  constraint fk_review_to foreign key(to_user_id) references user(id)
) engine=InnoDB default charset=utf8mb4;

create table image_record (
  id bigint primary key auto_increment,
  object_name varchar(255) not null,
  upload_user_id bigint not null,
  goods_id bigint,
  evaluate_id bigint,
  scene varchar(32) not null,
  create_time datetime not null,
  index idx_image_user(upload_user_id),
  index idx_image_goods(goods_id),
  constraint fk_image_user foreign key(upload_user_id) references user(id)
) engine=InnoDB default charset=utf8mb4;

create table announcement (
  id bigint primary key auto_increment,
  title varchar(120) not null,
  content text not null,
  pinned tinyint(1) not null default 0,
  enabled tinyint(1) not null default 1,
  create_time datetime not null
) engine=InnoDB default charset=utf8mb4;

insert into user(username,password,nickname,phone,real_name,campus_no,verify_status,role,enabled,create_time) values
('admin', '{bcrypt}$2a$10$OSUe.4zzCm0sUMJM1MX1WOf0krRlp.W7UmuO/r1u5W8i/vpxFE6Ty', '管理员', '13800000000', '系统管理员', 'A0001', 'APPROVED', 'ROLE_ADMIN', 1, now()),
('alice', '{bcrypt}$2a$10$aT2jXU4jh.uDMCqOHj6Mne764uEv4wmJLICq0/qvPZqPIqH52jTpO', '小艾', '13800000001', '艾同学', '20260001', 'APPROVED', 'ROLE_USER', 1, now()),
('bob', '{bcrypt}$2a$10$He2dTVc/1LMg3zVY5EGli.BHTpWg5uCgPYdLjN/moc7ZNrfsgMfva', '小博', '13800000002', '博同学', '20260002', 'APPROVED', 'ROLE_USER', 1, now());

insert into category(name,sort,enabled) values
('教材书籍', 1, 1),
('电子产品', 2, 1),
('生活用品', 3, 1),
('运动器材', 4, 1),
('美妆服饰', 5, 1),
('考研公考资料', 6, 1),
('其他闲置', 7, 1);

insert into product(user_id,category_id,title,description,quality,original_price,price,image_url,image_urls,trade_place,trade_method,status,audit_status,create_time,update_time) values
(2,2,'九成新蓝牙耳机','宿舍自用，续航正常，配件齐全。','九成新',199.00,89.00,'','','图书馆门口','线下当面交易','ON_SALE','APPROVED',now(),now()),
(2,1,'高等数学教材','无缺页，有少量笔记，适合期末复习。','八成新',45.00,18.00,'','','教学楼 A 区','线下当面交易','ON_SALE','APPROVED',now(),now()),
(3,3,'折叠收纳箱','搬宿舍闲置，容量大。','七成新',59.00,25.00,'','','宿舍楼下','线下当面交易','ON_SALE','APPROVED',now(),now());

insert into home_showcase_slot(slot_no,product_id,create_time,update_time) values
(1,1,now(),now()),
(2,2,now(),now()),
(3,3,now(),now());

insert into announcement(title,content,pinned,enabled,create_time) values
('校园二手交易规则','平台仅支持校园线下当面交易，请勿发布违禁物品、虚假商品或校外交易信息。',1,1,now());
