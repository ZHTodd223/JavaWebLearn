-- 本地开发演示数据，所有人物及联系方式均为虚构。
-- 仅供空的开发库使用；重复执行会生成重复记录。
START TRANSACTION;

INSERT INTO dept (name, create_time, update_time) VALUES
('示例-教学部', NOW(), NOW()), ('示例-学工部', NOW(), NOW()), ('示例-咨询部', NOW(), NOW());

-- 示例员工统一使用项目约定的默认初始密码，脚本中只保存 BCrypt 哈希，不写明文。
INSERT INTO emp (username, password, name, gender, phone, job, salary, entry_date, dept_id, create_time, update_time) VALUES
('demo_teacher', '$2a$10$q2k9YiIlrggTCmg8vRdYkOTWNIqhphyslljSrcPWntCsN5sjlTiHq', '示例-张老师', 1, '00000000001', 2, 8000, '2024-03-01', (SELECT id FROM dept WHERE name='示例-教学部' LIMIT 1), NOW(), NOW()),
('demo_master', '$2a$10$58pDLZ9TzyUG0CeuTkREQe2p4eBTutZKv/.6YLPezdqKkYvoQ8vu6', '示例-李老师', 2, '00000000002', 1, 7500, '2024-06-01', (SELECT id FROM dept WHERE name='示例-学工部' LIMIT 1), NOW(), NOW()),
('demo_consultant', '$2a$10$iWJDPQX1XXwcUw0jrFWs7Oa/LvBuzTFoFUvDEiGCbGTbf6HUej96q', '示例-王老师', 1, '00000000003', 5, 7000, '2025-01-01', (SELECT id FROM dept WHERE name='示例-咨询部' LIMIT 1), NOW(), NOW());

INSERT INTO clazz (name, room, begin_date, end_date, master_id, subject, create_time, update_time) VALUES
('示例-Java基础班', '示例教室101', '2026-01-01', '2027-06-30', (SELECT id FROM emp WHERE username='demo_master'), 1, NOW(), NOW()),
('示例-Web进阶班', '示例教室102', '2025-01-01', '2025-12-31', (SELECT id FROM emp WHERE username='demo_master'), 2, NOW(), NOW());

INSERT INTO student (name, no, gender, phone, id_card, is_college, address, degree, graduation_date, clazz_id, create_time, update_time) VALUES
('示例-小明', 'DEMO001', 1, '00000000101', 'DEMO-ID-001', 1, '示例地址', 4, '2025-06-30', (SELECT id FROM clazz WHERE name='示例-Java基础班' LIMIT 1), NOW(), NOW()),
('示例-小红', 'DEMO002', 2, '00000000102', 'DEMO-ID-002', 1, '示例地址', 3, '2025-06-30', (SELECT id FROM clazz WHERE name='示例-Java基础班' LIMIT 1), NOW(), NOW()),
('示例-小林', 'DEMO003', 1, '00000000103', 'DEMO-ID-003', 0, '示例地址', 4, '2024-06-30', (SELECT id FROM clazz WHERE name='示例-Web进阶班' LIMIT 1), NOW(), NOW()),
('示例-小雨', 'DEMO004', 2, '00000000104', 'DEMO-ID-004', 1, '示例地址', 5, '2024-06-30', (SELECT id FROM clazz WHERE name='示例-Web进阶班' LIMIT 1), NOW(), NOW());

COMMIT;
