drop database if exists campus_market;
create database campus_market default character set utf8mb4 collate utf8mb4_general_ci;
use campus_market;

create table user (
  id bigint primary key auto_increment,
  username varchar(64) not null unique,
  password varchar(100) not null,
  nickname varchar(64) not null,
  phone varchar(32),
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
  price decimal(10,2) not null,
  image_url varchar(255),
  status varchar(32) not null default 'ON_SALE',
  create_time datetime not null,
  update_time datetime not null,
  index idx_product_category(category_id),
  index idx_product_status(status),
  index idx_product_user(user_id),
  constraint fk_product_user foreign key(user_id) references user(id),
  constraint fk_product_category foreign key(category_id) references category(id)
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
  create_time datetime not null,
  index idx_order_buyer(buyer_id),
  index idx_order_seller(seller_id),
  index idx_order_create_time(create_time),
  constraint fk_order_product foreign key(product_id) references product(id),
  constraint fk_order_buyer foreign key(buyer_id) references user(id),
  constraint fk_order_seller foreign key(seller_id) references user(id)
) engine=InnoDB default charset=utf8mb4;

insert into user(username,password,nickname,phone,role,enabled,create_time) values
('admin', '{noop}123456', '管理员', '13800000000', 'ROLE_ADMIN', 1, now()),
('alice', '{noop}123456', '小艾', '13800000001', 'ROLE_USER', 1, now()),
('bob', '{noop}123456', '小博', '13800000002', 'ROLE_USER', 1, now());

insert into category(name,sort,enabled) values
('数码电子', 1, 1),
('教材资料', 2, 1),
('生活用品', 3, 1),
('运动户外', 4, 1),
('服饰箱包', 5, 1);

insert into product(user_id,category_id,title,description,price,image_url,status,create_time,update_time) values
(2,1,'九成新蓝牙耳机','宿舍自用，续航正常，配件齐全。',89.00,'','ON_SALE',now(),now()),
(2,2,'高等数学教材','无缺页，有少量笔记，适合期末复习。',18.00,'','ON_SALE',now(),now()),
(3,3,'折叠收纳箱','搬宿舍闲置，容量大。',25.00,'','ON_SALE',now(),now());
