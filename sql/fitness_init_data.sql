-- =====================================================================
-- 基于微信小程序的学生体测成绩统计与运动指导系统
-- 初始化数据脚本 fitness_init_data.sql
-- 前置：先执行 fitness_schema.sql
-- 内容：1 个教师 + 8 条运动方案 + 30 名学生 / 60 条成绩 + 每人 5~10 条打卡
-- 说明：批量数据由存储过程生成，脚本可重复执行
-- =====================================================================

USE fitness_db;
SET NAMES utf8mb4;

TRUNCATE TABLE t_clock_record;
TRUNCATE TABLE t_fitness_record;
TRUNCATE TABLE t_action_plan;
TRUNCATE TABLE t_admin;
TRUNCATE TABLE t_student;

-- ---------------------------------------------------------------------
-- 1. 教师账号：teacher / 123456（BCrypt 密文，非明文）
-- ---------------------------------------------------------------------
INSERT INTO t_admin (username, password, real_name, phone, status, create_time, update_time)
VALUES ('teacher',
        '$2a$10$TkDLfiM7flETLefbbxJoBOGARVe1uViQvG9mfQBcidXzD8u5H0Kaq',
        '张老师', '13800000000', 1, NOW(), NOW());

-- ---------------------------------------------------------------------
-- 2. 运动方案：8 条，覆盖全部 target_tag
-- ---------------------------------------------------------------------
INSERT INTO t_action_plan (title, target_tag, gender, min_score, max_score, weekly_plan, intensity, duration_min, tips, status)
VALUES
('体重控制与有氧燃脂计划', 'BMI', 'ALL', 0, 100,
 '{"weekDays":[{"day":1,"title":"有氧基础","items":[{"name":"快走","duration":30,"sets":"1组"},{"name":"开合跳","duration":10,"sets":"3组"}]},{"day":3,"title":"全身燃脂","items":[{"name":"慢跑","duration":25,"sets":"1组"},{"name":"波比跳","duration":10,"sets":"3组"}]},{"day":5,"title":"恢复拉伸","items":[{"name":"动态拉伸","duration":15,"sets":"1组"}]}]}',
 '中', 40, '控制晚餐主食摄入，运动前后各补水 200ml，避免空腹运动。', 1),

('肺活量提升呼吸训练计划', '肺活量', 'ALL', 0, 100,
 '{"weekDays":[{"day":2,"title":"呼吸训练","items":[{"name":"腹式呼吸","duration":10,"sets":"3组"},{"name":"缩唇呼吸","duration":8,"sets":"3组"}]},{"day":4,"title":"有氧耐力","items":[{"name":"慢跑","duration":25,"sets":"1组"}]},{"day":6,"title":"游泳放松","items":[{"name":"自由泳","duration":30,"sets":"1组"}]}]}',
 '低', 30, '呼吸训练取坐姿，吸气 4 秒、呼气 6 秒，出现头晕立即停止。', 1),

('50米跑速度提升计划', '50米', 'ALL', 0, 100,
 '{"weekDays":[{"day":1,"title":"起跑技术","items":[{"name":"蹲踞式起跑","duration":15,"sets":"6组"},{"name":"30米加速跑","duration":10,"sets":"6组"}]},{"day":3,"title":"步频训练","items":[{"name":"小步跑","duration":10,"sets":"5组"},{"name":"高抬腿","duration":10,"sets":"5组"}]},{"day":5,"title":"力量补充","items":[{"name":"深蹲跳","duration":10,"sets":"4组"}]}]}',
 '高', 30, '每次冲刺前充分热身，组间休息 90 秒，避免拉伤。', 1),

('立定跳远爆发力计划', '立定跳远', 'ALL', 0, 100,
 '{"weekDays":[{"day":2,"title":"下肢爆发","items":[{"name":"立定跳远","duration":15,"sets":"5组"},{"name":"蛙跳","duration":10,"sets":"4组"}]},{"day":4,"title":"核心稳定","items":[{"name":"平板支撑","duration":10,"sets":"4组"},{"name":"臀桥","duration":10,"sets":"4组"}]},{"day":6,"title":"技术练习","items":[{"name":"摆臂起跳模拟","duration":15,"sets":"5组"}]}]}',
 '中', 30, '落地注意屈膝缓冲，选择平整软垫场地练习。', 1),

('坐位体前屈柔韧性计划', '坐位体前屈', 'ALL', 0, 100,
 '{"weekDays":[{"day":1,"title":"腘绳肌拉伸","items":[{"name":"坐姿体前屈","duration":10,"sets":"4组"},{"name":"站姿压腿","duration":10,"sets":"4组"}]},{"day":3,"title":"髋部打开","items":[{"name":"蝴蝶式拉伸","duration":10,"sets":"4组"},{"name":"弓步压腿","duration":10,"sets":"4组"}]},{"day":5,"title":"腰背放松","items":[{"name":"猫式伸展","duration":10,"sets":"3组"}]}]}',
 '低', 20, '每个动作静态保持 20~30 秒，循序渐进，不追求疼痛感。', 1),

('力量素质提升计划', '力量', 'ALL', 0, 100,
 '{"weekDays":[{"day":1,"title":"上肢力量","items":[{"name":"引体向上或弹力带划船","duration":15,"sets":"4组"},{"name":"俯卧撑","duration":10,"sets":"4组"}]},{"day":3,"title":"核心力量","items":[{"name":"仰卧起坐","duration":10,"sets":"4组"},{"name":"平板支撑","duration":10,"sets":"4组"}]},{"day":5,"title":"下肢力量","items":[{"name":"深蹲","duration":12,"sets":"4组"}]}]}',
 '中', 30, '女生可用仰卧起坐替代引体向上，动作质量优先于次数。', 1),

('耐力跑提升计划', '耐力', 'ALL', 0, 100,
 '{"weekDays":[{"day":1,"title":"有氧慢跑","items":[{"name":"慢跑","duration":30,"sets":"1组"}]},{"day":3,"title":"间歇跑","items":[{"name":"400米间歇跑","duration":20,"sets":"4组"},{"name":"慢走恢复","duration":10,"sets":"4组"}]},{"day":5,"title":"长距离耐力","items":[{"name":"持续跑","duration":35,"sets":"1组"}]}]}',
 '高', 35, '跑动中保持能说话的配速，胸闷气短立即减速或停止。', 1),

('体质综合保持方案', '综合', 'ALL', 0, 100,
 '{"weekDays":[{"day":2,"title":"综合有氧","items":[{"name":"慢跑","duration":25,"sets":"1组"},{"name":"跳绳","duration":10,"sets":"3组"}]},{"day":4,"title":"力量与柔韧","items":[{"name":"自重深蹲","duration":10,"sets":"3组"},{"name":"全身拉伸","duration":15,"sets":"1组"}]},{"day":6,"title":"兴趣运动","items":[{"name":"羽毛球或篮球","duration":40,"sets":"1组"}]}]}',
 '中', 30, '保持每周 3 次以上运动频率，注意作息与营养均衡。', 1);

-- ---------------------------------------------------------------------
-- 3. 30 名学生（存储过程）
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_init_students;
DELIMITER $$
CREATE PROCEDURE sp_init_students()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE v_group INT;
    DECLARE v_gender TINYINT;
    DECLARE v_grade VARCHAR(10);
    DECLARE v_prefix VARCHAR(20);
    DECLARE v_class VARCHAR(50);
    DECLARE v_college VARCHAR(50);

    WHILE i <= 30 DO
        -- 每 4 人一组，对应一个年级
        SET v_group = MOD(i - 1, 4) + 1;
        SET v_gender = IF(MOD(FLOOR((i - 1) / 2), 2) = 0, 1, 2);
        SET v_grade = ELT(v_group, '大一', '大二', '大三', '大四');
        SET v_prefix = ELT(v_group, '计科', '软工', '网安', '数据');
        SET v_college = ELT(v_group, '计算机学院', '软件工程学院', '网络空间安全学院', '数据科学学院');
        -- 每个年级 2 个班
        SET v_class = CONCAT(v_prefix, '230', FLOOR((i - 1) / 16) + 1);

        INSERT INTO t_student (student_no, name, gender, grade, class_name, college, openid, avatar, status, create_time, update_time)
        VALUES (CONCAT('2023', LPAD(i, 3, '0')),
                CONCAT('学生', LPAD(i, 2, '0')),
                v_gender, v_grade, v_class, v_college,
                NULL, NULL, 1, NOW(), NOW());
        SET i = i + 1;
    END WHILE;
END$$
DELIMITER ;

CALL sp_init_students();
DROP PROCEDURE sp_init_students;

-- ---------------------------------------------------------------------
-- 4. 成绩数据：30 名学生 × 2 学年 = 60 条，覆盖四档等级
--    快照字段 grade / class_name / college 在录入时写入
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_init_records;
DELIMITER $$
CREATE PROCEDURE sp_init_records()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE y INT;
    DECLARE v_tier INT;
    DECLARE v_id BIGINT;
    DECLARE v_no VARCHAR(20);
    DECLARE v_name VARCHAR(30);
    DECLARE v_gender TINYINT;
    DECLARE v_grade_now VARCHAR(10);
    DECLARE v_grade_snap VARCHAR(10);
    DECLARE v_class VARCHAR(50);
    DECLARE v_college VARCHAR(50);
    DECLARE v_year VARCHAR(20);
    DECLARE v_height DECIMAL(5, 1);
    DECLARE v_weight DECIMAL(5, 1);
    DECLARE v_bmi DECIMAL(4, 2);
    DECLARE v_vital INT;
    DECLARE v_run50 DECIMAL(4, 1);
    DECLARE v_jump INT;
    DECLARE v_sit DECIMAL(4, 1);
    DECLARE v_strength INT;
    DECLARE v_end_sec INT;
    DECLARE v_end_run VARCHAR(8);
    DECLARE v_bmi_s INT;
    DECLARE v_vital_s INT;
    DECLARE v_run50_s INT;
    DECLARE v_jump_s INT;
    DECLARE v_sit_s INT;
    DECLARE v_strength_s INT;
    DECLARE v_end_s INT;
    DECLARE v_total DECIMAL(5, 1);
    DECLARE v_level VARCHAR(10);

    WHILE i <= 30 DO
        SELECT id, student_no, name, gender, grade, class_name, college
        INTO v_id, v_no, v_name, v_gender, v_grade_now, v_class, v_college
        FROM t_student
        WHERE student_no = CONCAT('2023', LPAD(i, 3, '0'));

        -- 四档：1~4 优秀、5~12 良好、13~26 及格、27~30 不及格
        SET v_tier = CASE WHEN i <= 4 THEN 1 WHEN i <= 12 THEN 2 WHEN i <= 26 THEN 3 ELSE 4 END;

        SET y = 0;
        WHILE y < 2 DO
            SET v_year = IF(y = 0, '2024-2025', '2025-2026');
            -- 第二学年快照年级升一级（快照只在录入时写入）
            SET v_grade_snap = IF(y = 0, v_grade_now,
                                  CASE v_grade_now
                                      WHEN '大一' THEN '大二'
                                      WHEN '大二' THEN '大三'
                                      WHEN '大三' THEN '大四'
                                      ELSE '大四' END);

            -- 原始测量值（按性别与档位给出合理区间）
            SET v_height = IF(v_gender = 1, 174 - MOD(i, 5), 162 - MOD(i, 4));
            SET v_weight = IF(v_gender = 1, 66 + MOD(i, 4), 53 + MOD(i, 3));
            SET v_bmi = ROUND(v_weight / ((v_height / 100) * (v_height / 100)), 2);

            SET v_vital = IF(v_gender = 1,
                             CASE v_tier WHEN 1 THEN 5500 WHEN 2 THEN 4600 WHEN 3 THEN 3500 ELSE 2800 END + MOD(i, 3) * 10,
                             CASE v_tier WHEN 1 THEN 4000 WHEN 2 THEN 3250 WHEN 3 THEN 2350 ELSE 1900 END + MOD(i, 3) * 10);

            SET v_run50 = IF(v_gender = 1,
                             CASE v_tier WHEN 1 THEN 6.6 WHEN 2 THEN 7.2 WHEN 3 THEN 8.6 ELSE 10.3 END,
                             CASE v_tier WHEN 1 THEN 7.4 WHEN 2 THEN 8.2 WHEN 3 THEN 9.6 ELSE 11.5 END)
                          + MOD(i + y, 3) * 0.1;

            SET v_jump = IF(v_gender = 1,
                            CASE v_tier WHEN 1 THEN 280 WHEN 2 THEN 265 WHEN 3 THEN 220 ELSE 180 END + MOD(i, 5),
                            CASE v_tier WHEN 1 THEN 215 WHEN 2 THEN 200 WHEN 3 THEN 155 ELSE 125 END + MOD(i, 4));

            SET v_sit = IF(v_gender = 1,
                           CASE v_tier WHEN 1 THEN 24.0 WHEN 2 THEN 21.0 WHEN 3 THEN 8.0 ELSE 0.0 END,
                           CASE v_tier WHEN 1 THEN 25.0 WHEN 2 THEN 23.0 WHEN 3 THEN 10.0 ELSE 1.0 END)
                        + MOD(i, 2) * 0.5;

            SET v_strength = IF(v_gender = 1,
                                CASE v_tier WHEN 1 THEN 24 WHEN 2 THEN 20 WHEN 3 THEN 7 ELSE 3 END,
                                CASE v_tier WHEN 1 THEN 56 WHEN 2 THEN 50 WHEN 3 THEN 30 ELSE 18 END) + MOD(i, 3);

            SET v_end_sec = IF(v_gender = 1,
                               CASE v_tier WHEN 1 THEN 195 WHEN 2 THEN 215 WHEN 3 THEN 265 ELSE 310 END,
                               CASE v_tier WHEN 1 THEN 200 WHEN 2 THEN 220 WHEN 3 THEN 275 ELSE 320 END) + MOD(i, 3) * 2;
            SET v_end_run = CONCAT(FLOOR(v_end_sec / 60), ':', LPAD(MOD(v_end_sec, 60), 2, '0'));

            -- 单项得分（与配置化评分表的档位保持一致）
            SET v_bmi_s = CASE v_tier WHEN 1 THEN 100 WHEN 2 THEN 80 WHEN 3 THEN 80 ELSE 60 END;
            SET v_vital_s = CASE v_tier WHEN 1 THEN 95 WHEN 2 THEN 84 WHEN 3 THEN 70 ELSE 40 END + MOD(i + y, 3);
            SET v_run50_s = CASE v_tier WHEN 1 THEN 90 WHEN 2 THEN 80 WHEN 3 THEN 66 ELSE 40 END + MOD(i + y, 2);
            SET v_jump_s = CASE v_tier WHEN 1 THEN 90 WHEN 2 THEN 80 WHEN 3 THEN 69 ELSE 32 END;
            SET v_sit_s = CASE v_tier WHEN 1 THEN 86 WHEN 2 THEN 81 WHEN 3 THEN 68 ELSE 40 END + MOD(i, 2);
            SET v_strength_s = CASE v_tier WHEN 1 THEN 95 WHEN 2 THEN 81 WHEN 3 THEN 66 ELSE 30 END;
            SET v_end_s = CASE v_tier WHEN 1 THEN 95 WHEN 2 THEN 80 WHEN 3 THEN 70 ELSE 40 END;

            -- 总分按权重加权：BMI .15 + 肺活量 .15 + 50米 .20 + 坐位体前屈 .10 + 立定跳远 .10 + 力量 .10 + 耐力 .20
            SET v_total = ROUND(v_bmi_s * 0.15 + v_vital_s * 0.15 + v_run50_s * 0.20 + v_sit_s * 0.10
                                    + v_jump_s * 0.10 + v_strength_s * 0.10 + v_end_s * 0.20, 1);
            SET v_level = CASE WHEN v_total >= 90 THEN '优秀'
                               WHEN v_total >= 80 THEN '良好'
                               WHEN v_total >= 60 THEN '及格'
                               ELSE '不及格' END;

            INSERT INTO t_fitness_record (student_id, student_no, school_year, semester, test_date,
                                          grade, class_name, college, gender,
                                          height, weight, bmi, vital_capacity, vital_score,
                                          run_50m, run50_score, standing_jump, jump_score,
                                          sit_reach, sit_reach_score, strength_value, strength_score,
                                          endurance_run, endurance_seconds, endurance_score, bmi_score,
                                          total_score, grade_level, recorder_id, create_time, update_time)
            VALUES (v_id, v_no, v_year, 1, DATE_ADD(IF(y = 0, '2024-10-15', '2025-10-15'), INTERVAL MOD(i, 10) DAY),
                    v_grade_snap, v_class, v_college, v_gender,
                    v_height, v_weight, v_bmi, v_vital, v_vital_s,
                    v_run50, v_run50_s, v_jump, v_jump_s,
                    v_sit, v_sit_s, v_strength, v_strength_s,
                    v_end_run, v_end_sec, v_end_s, v_bmi_s,
                    v_total, v_level, 1, NOW(), NOW());

            SET y = y + 1;
        END WHILE;
        SET i = i + 1;
    END WHILE;
END$$
DELIMITER ;

CALL sp_init_records();
DROP PROCEDURE sp_init_records;

-- 按 fitness-standard-2014.json 由评分引擎重算的初始化成绩（保证与接口录入结果一致）
UPDATE t_fitness_record SET bmi=22.39, bmi_score=100, vital_score=100, run50_score=100, jump_score=100, sit_reach_score=95, strength_score=100, endurance_score=100, endurance_seconds=197, total_score=99.5, grade_level='优秀' WHERE student_no='2023001' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.39, bmi_score=100, vital_score=100, run50_score=90, jump_score=100, sit_reach_score=95, strength_score=100, endurance_score=90, endurance_seconds=197, total_score=95.5, grade_level='优秀' WHERE student_no='2023001' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.99, bmi_score=100, vital_score=100, run50_score=90, jump_score=100, sit_reach_score=90, strength_score=100, endurance_score=90, endurance_seconds=199, total_score=95.0, grade_level='优秀' WHERE student_no='2023002' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.99, bmi_score=100, vital_score=100, run50_score=100, jump_score=100, sit_reach_score=90, strength_score=100, endurance_score=90, endurance_seconds=199, total_score=97.0, grade_level='优秀' WHERE student_no='2023002' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=100, run50_score=100, jump_score=100, sit_reach_score=95, strength_score=90, endurance_score=90, endurance_seconds=200, total_score=96.5, grade_level='优秀' WHERE student_no='2023003' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=100, run50_score=95, jump_score=100, sit_reach_score=95, strength_score=90, endurance_score=90, endurance_seconds=200, total_score=95.5, grade_level='优秀' WHERE student_no='2023003' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.58, bmi_score=100, vital_score=100, run50_score=95, jump_score=100, sit_reach_score=95, strength_score=95, endurance_score=90, endurance_seconds=202, total_score=96.0, grade_level='优秀' WHERE student_no='2023004' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.58, bmi_score=100, vital_score=100, run50_score=90, jump_score=100, sit_reach_score=95, strength_score=95, endurance_score=90, endurance_seconds=202, total_score=95.0, grade_level='优秀' WHERE student_no='2023004' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.13, bmi_score=100, vital_score=85, run50_score=76, jump_score=90, sit_reach_score=90, strength_score=100, endurance_score=80, endurance_seconds=219, total_score=87.0, grade_level='良好' WHERE student_no='2023005' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.13, bmi_score=100, vital_score=80, run50_score=78, jump_score=85, sit_reach_score=85, strength_score=100, endurance_score=78, endurance_seconds=219, total_score=85.2, grade_level='良好' WHERE student_no='2023005' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.72, bmi_score=100, vital_score=80, run50_score=78, jump_score=85, sit_reach_score=85, strength_score=95, endurance_score=78, endurance_seconds=215, total_score=84.7, grade_level='良好' WHERE student_no='2023006' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.72, bmi_score=100, vital_score=80, run50_score=76, jump_score=85, sit_reach_score=85, strength_score=95, endurance_score=78, endurance_seconds=215, total_score=84.3, grade_level='良好' WHERE student_no='2023006' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=21.36, bmi_score=100, vital_score=85, run50_score=78, jump_score=90, sit_reach_score=90, strength_score=80, endurance_score=76, endurance_seconds=222, total_score=84.6, grade_level='良好' WHERE student_no='2023007' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=21.36, bmi_score=100, vital_score=85, run50_score=78, jump_score=90, sit_reach_score=90, strength_score=80, endurance_score=76, endurance_seconds=222, total_score=84.6, grade_level='良好' WHERE student_no='2023007' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=85, run50_score=78, jump_score=90, sit_reach_score=85, strength_score=85, endurance_score=76, endurance_seconds=224, total_score=84.6, grade_level='良好' WHERE student_no='2023008' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=85, run50_score=80, jump_score=90, sit_reach_score=85, strength_score=85, endurance_score=76, endurance_seconds=224, total_score=85.0, grade_level='良好' WHERE student_no='2023008' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=23.18, bmi_score=100, vital_score=85, run50_score=78, jump_score=95, sit_reach_score=90, strength_score=100, endurance_score=80, endurance_seconds=215, total_score=87.9, grade_level='良好' WHERE student_no='2023009' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=23.18, bmi_score=100, vital_score=80, run50_score=76, jump_score=90, sit_reach_score=85, strength_score=95, endurance_score=78, endurance_seconds=215, total_score=84.8, grade_level='良好' WHERE student_no='2023009' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.46, bmi_score=100, vital_score=80, run50_score=76, jump_score=85, sit_reach_score=85, strength_score=100, endurance_score=78, endurance_seconds=217, total_score=84.8, grade_level='良好' WHERE student_no='2023010' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.46, bmi_score=100, vital_score=80, run50_score=76, jump_score=85, sit_reach_score=85, strength_score=100, endurance_score=78, endurance_seconds=217, total_score=84.8, grade_level='良好' WHERE student_no='2023010' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=21.76, bmi_score=100, vital_score=85, run50_score=78, jump_score=90, sit_reach_score=90, strength_score=85, endurance_score=76, endurance_seconds=224, total_score=85.1, grade_level='良好' WHERE student_no='2023011' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=21.76, bmi_score=100, vital_score=85, run50_score=80, jump_score=90, sit_reach_score=90, strength_score=85, endurance_score=76, endurance_seconds=224, total_score=85.5, grade_level='良好' WHERE student_no='2023011' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.20, bmi_score=100, vital_score=85, run50_score=80, jump_score=90, sit_reach_score=85, strength_score=80, endurance_score=78, endurance_seconds=220, total_score=84.9, grade_level='良好' WHERE student_no='2023012' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.20, bmi_score=100, vital_score=85, run50_score=78, jump_score=90, sit_reach_score=85, strength_score=80, endurance_score=78, endurance_seconds=220, total_score=84.4, grade_level='良好' WHERE student_no='2023012' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.91, bmi_score=100, vital_score=66, run50_score=64, jump_score=66, sit_reach_score=66, strength_score=66, endurance_score=62, endurance_seconds=267, total_score=69.9, grade_level='及格' WHERE student_no='2023013' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.91, bmi_score=100, vital_score=64, run50_score=62, jump_score=64, sit_reach_score=64, strength_score=62, endurance_score=50, endurance_seconds=267, total_score=66.0, grade_level='及格' WHERE student_no='2023013' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=23.53, bmi_score=100, vital_score=64, run50_score=62, jump_score=66, sit_reach_score=64, strength_score=64, endurance_score=50, endurance_seconds=269, total_score=66.4, grade_level='及格' WHERE student_no='2023014' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=23.53, bmi_score=100, vital_score=64, run50_score=64, jump_score=66, sit_reach_score=64, strength_score=64, endurance_score=50, endurance_seconds=269, total_score=66.8, grade_level='及格' WHERE student_no='2023014' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=64, run50_score=66, jump_score=62, sit_reach_score=64, strength_score=60, endurance_score=50, endurance_seconds=275, total_score=66.4, grade_level='及格' WHERE student_no='2023015' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=64, run50_score=64, jump_score=62, sit_reach_score=64, strength_score=60, endurance_score=50, endurance_seconds=275, total_score=66.0, grade_level='及格' WHERE student_no='2023015' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.58, bmi_score=100, vital_score=64, run50_score=64, jump_score=60, sit_reach_score=64, strength_score=62, endurance_score=40, endurance_seconds=277, total_score=64.0, grade_level='及格' WHERE student_no='2023016' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.58, bmi_score=100, vital_score=64, run50_score=64, jump_score=60, sit_reach_score=64, strength_score=62, endurance_score=40, endurance_seconds=277, total_score=64.0, grade_level='及格' WHERE student_no='2023016' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.65, bmi_score=100, vital_score=66, run50_score=62, jump_score=66, sit_reach_score=66, strength_score=68, endurance_score=60, endurance_seconds=269, total_score=69.3, grade_level='及格' WHERE student_no='2023017' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.65, bmi_score=100, vital_score=64, run50_score=64, jump_score=64, sit_reach_score=64, strength_score=64, endurance_score=50, endurance_seconds=269, total_score=66.6, grade_level='及格' WHERE student_no='2023017' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=23.26, bmi_score=100, vital_score=64, run50_score=64, jump_score=64, sit_reach_score=64, strength_score=60, endurance_score=50, endurance_seconds=265, total_score=66.2, grade_level='及格' WHERE student_no='2023018' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=23.26, bmi_score=100, vital_score=64, run50_score=62, jump_score=64, sit_reach_score=64, strength_score=60, endurance_score=50, endurance_seconds=265, total_score=65.8, grade_level='及格' WHERE student_no='2023018' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=21.36, bmi_score=100, vital_score=64, run50_score=64, jump_score=62, sit_reach_score=64, strength_score=62, endurance_score=40, endurance_seconds=277, total_score=64.2, grade_level='及格' WHERE student_no='2023019' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=21.36, bmi_score=100, vital_score=64, run50_score=64, jump_score=62, sit_reach_score=64, strength_score=62, endurance_score=40, endurance_seconds=277, total_score=64.2, grade_level='及格' WHERE student_no='2023019' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=64, run50_score=64, jump_score=60, sit_reach_score=64, strength_score=62, endurance_score=40, endurance_seconds=279, total_score=64.0, grade_level='及格' WHERE student_no='2023020' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=64, run50_score=66, jump_score=60, sit_reach_score=64, strength_score=62, endurance_score=40, endurance_seconds=279, total_score=64.4, grade_level='及格' WHERE student_no='2023020' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.39, bmi_score=100, vital_score=66, run50_score=64, jump_score=66, sit_reach_score=66, strength_score=64, endurance_score=62, endurance_seconds=265, total_score=69.7, grade_level='及格' WHERE student_no='2023021' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.39, bmi_score=100, vital_score=64, run50_score=62, jump_score=64, sit_reach_score=64, strength_score=60, endurance_score=50, endurance_seconds=265, total_score=65.8, grade_level='及格' WHERE student_no='2023021' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.99, bmi_score=100, vital_score=64, run50_score=62, jump_score=64, sit_reach_score=64, strength_score=62, endurance_score=50, endurance_seconds=267, total_score=66.0, grade_level='及格' WHERE student_no='2023022' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.99, bmi_score=100, vital_score=64, run50_score=62, jump_score=64, sit_reach_score=64, strength_score=62, endurance_score=50, endurance_seconds=267, total_score=66.0, grade_level='及格' WHERE student_no='2023022' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=21.76, bmi_score=100, vital_score=64, run50_score=64, jump_score=62, sit_reach_score=64, strength_score=62, endurance_score=40, endurance_seconds=279, total_score=64.2, grade_level='及格' WHERE student_no='2023023' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=21.76, bmi_score=100, vital_score=64, run50_score=66, jump_score=62, sit_reach_score=64, strength_score=62, endurance_score=40, endurance_seconds=279, total_score=64.6, grade_level='及格' WHERE student_no='2023023' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.20, bmi_score=100, vital_score=64, run50_score=66, jump_score=60, sit_reach_score=64, strength_score=60, endurance_score=50, endurance_seconds=275, total_score=66.2, grade_level='及格' WHERE student_no='2023024' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.20, bmi_score=100, vital_score=64, run50_score=64, jump_score=60, sit_reach_score=64, strength_score=60, endurance_score=50, endurance_seconds=275, total_score=65.8, grade_level='及格' WHERE student_no='2023024' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.13, bmi_score=100, vital_score=66, run50_score=64, jump_score=66, sit_reach_score=66, strength_score=66, endurance_score=62, endurance_seconds=267, total_score=69.9, grade_level='及格' WHERE student_no='2023025' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.13, bmi_score=100, vital_score=64, run50_score=62, jump_score=64, sit_reach_score=64, strength_score=62, endurance_score=50, endurance_seconds=267, total_score=66.0, grade_level='及格' WHERE student_no='2023025' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.72, bmi_score=100, vital_score=64, run50_score=62, jump_score=64, sit_reach_score=64, strength_score=64, endurance_score=50, endurance_seconds=269, total_score=66.2, grade_level='及格' WHERE student_no='2023026' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.72, bmi_score=100, vital_score=64, run50_score=64, jump_score=64, sit_reach_score=64, strength_score=64, endurance_score=50, endurance_seconds=269, total_score=66.6, grade_level='及格' WHERE student_no='2023026' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=10, run50_score=0, jump_score=0, sit_reach_score=0, strength_score=0, endurance_score=0, endurance_seconds=320, total_score=16.5, grade_level='不及格' WHERE student_no='2023027' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.96, bmi_score=100, vital_score=10, run50_score=0, jump_score=0, sit_reach_score=0, strength_score=0, endurance_score=0, endurance_seconds=320, total_score=16.5, grade_level='不及格' WHERE student_no='2023027' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=20.58, bmi_score=100, vital_score=10, run50_score=0, jump_score=0, sit_reach_score=0, strength_score=10, endurance_score=0, endurance_seconds=322, total_score=17.5, grade_level='不及格' WHERE student_no='2023028' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=20.58, bmi_score=100, vital_score=10, run50_score=0, jump_score=0, sit_reach_score=0, strength_score=10, endurance_score=0, endurance_seconds=322, total_score=17.5, grade_level='不及格' WHERE student_no='2023028' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=23.18, bmi_score=100, vital_score=40, run50_score=0, jump_score=10, sit_reach_score=20, strength_score=60, endurance_score=30, endurance_seconds=314, total_score=36.0, grade_level='不及格' WHERE student_no='2023029' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=23.18, bmi_score=100, vital_score=30, run50_score=0, jump_score=0, sit_reach_score=10, strength_score=40, endurance_score=30, endurance_seconds=314, total_score=30.5, grade_level='不及格' WHERE student_no='2023029' AND school_year='2025-2026';
UPDATE t_fitness_record SET bmi=22.46, bmi_score=100, vital_score=30, run50_score=0, jump_score=0, sit_reach_score=10, strength_score=20, endurance_score=30, endurance_seconds=310, total_score=28.5, grade_level='不及格' WHERE student_no='2023030' AND school_year='2024-2025';
UPDATE t_fitness_record SET bmi=22.46, bmi_score=100, vital_score=30, run50_score=0, jump_score=0, sit_reach_score=10, strength_score=20, endurance_score=30, endurance_seconds=310, total_score=28.5, grade_level='不及格' WHERE student_no='2023030' AND school_year='2025-2026';
-- ---------------------------------------------------------------------
-- 5. 打卡记录：每人 5~10 条
-- ---------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_init_clock;
DELIMITER $$
CREATE PROCEDURE sp_init_clock()
BEGIN
    DECLARE i INT DEFAULT 1;
    DECLARE k INT;
    DECLARE v_cnt INT;
    DECLARE v_id BIGINT;
    DECLARE v_plan BIGINT;

    WHILE i <= 30 DO
        SELECT id INTO v_id FROM t_student WHERE student_no = CONCAT('2023', LPAD(i, 3, '0'));
        SET v_cnt = 5 + MOD(i, 6);
        SET k = 0;
        WHILE k < v_cnt DO
            -- 日期错开、方案轮换，保证 (student_id, plan_id, clock_date) 唯一
            SET v_plan = MOD(i + k, 8) + 1;
            INSERT INTO t_clock_record (student_id, plan_id, clock_date, duration, feeling, content, create_time)
            VALUES (v_id, v_plan, DATE_SUB(CURDATE(), INTERVAL (k * 2) DAY),
                    20 + MOD(i + k, 5) * 5, MOD(k, 3) + 1, '按计划完成训练', NOW());
            SET k = k + 1;
        END WHILE;
        SET i = i + 1;
    END WHILE;
END$$
DELIMITER ;

CALL sp_init_clock();
DROP PROCEDURE sp_init_clock;

-- ---------------------------------------------------------------------
-- 6. 结果自检
-- ---------------------------------------------------------------------
SELECT (SELECT COUNT(*) FROM t_student)         AS student_count,
       (SELECT COUNT(*) FROM t_fitness_record)  AS record_count,
       (SELECT COUNT(*) FROM t_action_plan)     AS plan_count,
       (SELECT COUNT(*) FROM t_clock_record)    AS clock_count,
       (SELECT COUNT(*) FROM t_admin)           AS admin_count;

SELECT grade_level, COUNT(*) AS cnt FROM t_fitness_record GROUP BY grade_level;
