-- 本地开发用：依据当前 Java 实体和 MyBatis 映射推导，非原始数据库备份。
-- 只用于新建空库；如果 tlias 已存在，本脚本会停止，避免覆盖现有数据。
CREATE DATABASE tlias CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE tlias;

CREATE TABLE dept (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    create_time DATETIME, update_time DATETIME
);

CREATE TABLE emp (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(100) NOT NULL UNIQUE,
    -- BCrypt 哈希固定 60 个字符，这里留 255 以便将来更换算法（例如 Argon2）
    password VARCHAR(255) NOT NULL, name VARCHAR(100), gender TINYINT,
    phone VARCHAR(30), job TINYINT, salary INT, image VARCHAR(1000),
    entry_date DATE, dept_id INT, create_time DATETIME, update_time DATETIME
);

CREATE TABLE emp_expr (
    id INT PRIMARY KEY AUTO_INCREMENT,
    emp_id INT NOT NULL, `begin` DATE, `end` DATE,
    company VARCHAR(255), job VARCHAR(100)
);

CREATE TABLE emp_log (
    id INT PRIMARY KEY AUTO_INCREMENT, operate_time DATETIME, info TEXT
);

CREATE TABLE clazz (
    id INT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(100) NOT NULL,
    room VARCHAR(100), begin_date DATE, end_date DATE, master_id INT,
    subject TINYINT, create_time DATETIME, update_time DATETIME
);

CREATE TABLE student (
    id INT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(100) NOT NULL,
    no VARCHAR(100), gender TINYINT, phone VARCHAR(30), id_card VARCHAR(30),
    is_college TINYINT, address VARCHAR(255), degree TINYINT,
    graduation_date DATE, clazz_id INT, violation_count SMALLINT DEFAULT 0,
    violation_score SMALLINT DEFAULT 0, create_time DATETIME, update_time DATETIME
);

CREATE TABLE operate_log (
    id INT PRIMARY KEY AUTO_INCREMENT, operate_emp_id INT, operate_time DATETIME,
    class_name VARCHAR(255), method_name VARCHAR(255), method_params TEXT,
    return_value TEXT, cost_time BIGINT
);

-- 以下两张表按当前开发库中的实际结构补充，保留字段、默认值、索引、外键和 CHECK 约束。
CREATE TABLE `course` (
  `id` int NOT NULL AUTO_INCREMENT COMMENT '课程ID',
  `name` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '课程名称',
  `description` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '简介',
  `teacher_id` int DEFAULT NULL COMMENT '讲师员工ID',
  `capacity` int NOT NULL COMMENT '容量',
  `enrolled_count` int NOT NULL DEFAULT '0' COMMENT '已报名人数',
  `status` tinyint NOT NULL DEFAULT '0' COMMENT '0草稿 1开放 2停止',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '修改时间',
  PRIMARY KEY (`id`),
  KEY `teacher_id` (`teacher_id`),
  CONSTRAINT `course_ibfk_1` FOREIGN KEY (`teacher_id`) REFERENCES `emp` (`id`),
  CONSTRAINT `chk_course_capacity` CHECK ((`capacity` > 0)),
  CONSTRAINT `chk_course_status` CHECK ((`status` in (0,1,2))),
  CONSTRAINT `chk_enrolled_count` CHECK (((`enrolled_count` >= 0) and (`enrolled_count` <= `capacity`)))
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE `course_enrollment` (
  `id` int NOT NULL AUTO_INCREMENT,
  `course_id` int NOT NULL,
  `student_id` int NOT NULL,
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `course_id` (`course_id`,`student_id`),
  KEY `student_id` (`student_id`),
  CONSTRAINT `course_enrollment_ibfk_1` FOREIGN KEY (`course_id`) REFERENCES `course` (`id`),
  CONSTRAINT `course_enrollment_ibfk_2` FOREIGN KEY (`student_id`) REFERENCES `student` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
