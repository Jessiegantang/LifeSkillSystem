-- LifeSkillSystem demo seed data
-- Public-safe sample records only. Do not put real accounts, emails, or logs here.

BEGIN;

INSERT INTO "admin" ("admin_id", "admin_name", "password", "phone", "email") VALUES
  (1, 'admin', '$2a$10$/B82PpEeA5spCMZsia8PSOaUL/JqxTw9sum87TGemUCnBF4HM5XMO', '10000000000', 'admin@example.com');

INSERT INTO "users" ("user_id", "username", "password", "email", "register_time", "role", "account_status") VALUES
  (0, '系统推荐', '000000', 'system@example.com', '2026-01-01 00:00:00', 'author', 'normal'),
  (1, 'demo_author', '$2a$10$/B82PpEeA5spCMZsia8PSOaUL/JqxTw9sum87TGemUCnBF4HM5XMO', 'author@example.com', '2026-01-01 00:00:00', 'author', 'normal');

INSERT INTO "content" ("content_id", "user_id", "status", "title", "body", "category", "views", "admin_id", "review_time", "reject_reason") VALUES
  (1, 0, '已发布', '电饭煲蛋糕入门', '准备鸡蛋、面粉、牛奶和白糖，分离蛋清蛋黄，打发后混合，放入电饭煲加热即可。', '美食烹饪', 32, 1, '2026-01-01 10:00:00', NULL),
  (2, 1, '已发布', '通勤路线优化', '提前收藏常用线路，结合实时路况和公交到站信息，预留十分钟缓冲时间。', '交通出行', 18, 1, '2026-01-01 10:05:00', NULL),
  (3, 1, '待审核', '家居收纳清单', '按使用频率分区整理，常用物品放在视线高度，低频物品统一收纳并贴标签。', '家居生活', 0, NULL, NULL, NULL);

INSERT INTO "sensitiveword" ("word_id", "status", "word", "word_type") VALUES
  (1, '启用', '测试敏感词', '其他');

INSERT INTO "announcement" ("announcement_id", "type", "title", "body", "views", "status") VALUES
  (1, '系统公告', '欢迎使用 LifeSkillSystem', '这是公开演示环境的示例公告，可用于验证公告展示和后台管理功能。', 0, '发布中');

SELECT setval('admin_admin_id_seq', 1, true);
SELECT setval('users_user_id_seq', 1, true);
SELECT setval('content_content_id_seq', 3, true);
SELECT setval('sensitiveword_word_id_seq', 1, true);
SELECT setval('announcement_announcement_id_seq', 1, true);

COMMIT;
