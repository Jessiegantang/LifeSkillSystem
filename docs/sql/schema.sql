-- LifeSkillSystem database schema
-- Generated from local full dump with data records removed.
-- Safe for public repository: no local host, account data, or operation logs included.

-- ----------------------------
-- Sequence structure for admin_admin_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "admin_admin_id_seq";
CREATE SEQUENCE "admin_admin_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for announcement_announcement_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "announcement_announcement_id_seq";
CREATE SEQUENCE "announcement_announcement_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for content_content_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "content_content_id_seq";
CREATE SEQUENCE "content_content_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for creatorapplication_application_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "creatorapplication_application_id_seq";
CREATE SEQUENCE "creatorapplication_application_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for notification_notification_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "notification_notification_id_seq";
CREATE SEQUENCE "notification_notification_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for operation_log_log_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "operation_log_log_id_seq";
CREATE SEQUENCE "operation_log_log_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for sensitiveword_word_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "sensitiveword_word_id_seq";
CREATE SEQUENCE "sensitiveword_word_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for statistics_stat_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "statistics_stat_id_seq";
CREATE SEQUENCE "statistics_stat_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Sequence structure for users_user_id_seq
-- ----------------------------
DROP SEQUENCE IF EXISTS "users_user_id_seq";
CREATE SEQUENCE "users_user_id_seq" 
INCREMENT 1
MINVALUE  1
MAXVALUE 9223372036854775807
START 1
CACHE 1;

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS "admin";
CREATE TABLE "admin" (
  "admin_id" int8 NOT NULL DEFAULT nextval('admin_admin_id_seq'::regclass),
  "admin_name" varchar(20) COLLATE "pg_catalog"."default" NOT NULL DEFAULT '管理员'::character varying,
  "password" varchar(255) COLLATE "pg_catalog"."default" NOT NULL DEFAULT '123456'::character varying,
  "phone" varchar(20) COLLATE "pg_catalog"."default",
  "email" varchar(100) COLLATE "pg_catalog"."default"
)
;

-- ----------------------------

-- ----------------------------
-- Table structure for announcement
-- ----------------------------
DROP TABLE IF EXISTS "announcement";
CREATE TABLE "announcement" (
  "announcement_id" int8 NOT NULL DEFAULT nextval('announcement_announcement_id_seq'::regclass),
  "type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "title" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "body" text COLLATE "pg_catalog"."default" NOT NULL,
  "views" int4 NOT NULL DEFAULT 0,
  "status" varchar(10) COLLATE "pg_catalog"."default" NOT NULL DEFAULT '发布中'::character varying
)
;

-- ----------------------------

-- ----------------------------
-- Table structure for content
-- ----------------------------
DROP TABLE IF EXISTS "content";
CREATE TABLE "content" (
  "content_id" int8 NOT NULL DEFAULT nextval('content_content_id_seq'::regclass),
  "user_id" int8 NOT NULL,
  "status" varchar(10) COLLATE "pg_catalog"."default" NOT NULL DEFAULT '草稿'::character varying,
  "title" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "body" text COLLATE "pg_catalog"."default" NOT NULL,
  "category" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "views" int4 NOT NULL DEFAULT 0,
  "admin_id" int8,
  "review_time" timestamp(6),
  "reject_reason" varchar(1000) COLLATE "pg_catalog"."default"
)
;

-- ----------------------------

-- ----------------------------
-- Table structure for creatorapplication
-- ----------------------------
DROP TABLE IF EXISTS "creatorapplication";
CREATE TABLE "creatorapplication" (
  "application_id" int8 NOT NULL DEFAULT nextval('creatorapplication_application_id_seq'::regclass),
  "user_id" int8 NOT NULL,
  "type" varchar(10) COLLATE "pg_catalog"."default" NOT NULL,
  "status" varchar(10) COLLATE "pg_catalog"."default" DEFAULT '待审核'::character varying,
  "apply_time" timestamp(6) DEFAULT now()
)
;

-- ----------------------------

-- ----------------------------
-- Table structure for notification
-- ----------------------------
DROP TABLE IF EXISTS "notification";
CREATE TABLE "notification" (
  "notification_id" int8 NOT NULL DEFAULT nextval('notification_notification_id_seq'::regclass),
  "user_id" int8 NOT NULL,
  "content_id" int8,
  "type" varchar(50) COLLATE "pg_catalog"."default" NOT NULL,
  "title" varchar(200) COLLATE "pg_catalog"."default" NOT NULL,
  "message" text COLLATE "pg_catalog"."default" NOT NULL,
  "is_read" int2 DEFAULT 0,
  "create_time" timestamp(6) DEFAULT now()
)
;

-- ----------------------------

-- ----------------------------
-- Table structure for operation_log
-- ----------------------------
DROP TABLE IF EXISTS "operation_log";
CREATE TABLE "operation_log" (
  "log_id" int8 NOT NULL DEFAULT nextval('operation_log_log_id_seq'::regclass),
  "operator" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "operation_time" timestamp(6) NOT NULL,
  "interface_path" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "operation_type" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "request_params" text COLLATE "pg_catalog"."default",
  "execution_result" text COLLATE "pg_catalog"."default"
)
;

-- ----------------------------

-- ----------------------------
-- Table structure for sensitiveword
-- ----------------------------
DROP TABLE IF EXISTS "sensitiveword";
CREATE TABLE "sensitiveword" (
  "word_id" int8 NOT NULL DEFAULT nextval('sensitiveword_word_id_seq'::regclass),
  "status" varchar(10) COLLATE "pg_catalog"."default" NOT NULL DEFAULT '启用'::character varying,
  "word" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "word_type" varchar(10) COLLATE "pg_catalog"."default" NOT NULL
)
;

-- ----------------------------

-- ----------------------------
-- Table structure for statistics
-- ----------------------------
DROP TABLE IF EXISTS "statistics";
CREATE TABLE "statistics" (
  "stat_id" int8 NOT NULL DEFAULT nextval('statistics_stat_id_seq'::regclass),
  "stat_type" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "result" text COLLATE "pg_catalog"."default" NOT NULL,
  "date_range" varchar(50) COLLATE "pg_catalog"."default" NOT NULL
)
;

-- ----------------------------

-- ----------------------------
-- Table structure for users
-- ----------------------------
DROP TABLE IF EXISTS "users";
CREATE TABLE "users" (
  "user_id" int8 NOT NULL DEFAULT nextval('users_user_id_seq'::regclass),
  "username" varchar(20) COLLATE "pg_catalog"."default" NOT NULL,
  "password" varchar(255) COLLATE "pg_catalog"."default" NOT NULL,
  "email" varchar(100) COLLATE "pg_catalog"."default" NOT NULL,
  "register_time" timestamp(6) NOT NULL,
  "role" varchar(10) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'author'::character varying,
  "account_status" varchar(10) COLLATE "pg_catalog"."default" NOT NULL DEFAULT 'normal'::character varying
)
;

-- ----------------------------

-- ----------------------------
-- Function structure for check_sensitive_words
-- ----------------------------
DROP FUNCTION IF EXISTS "check_sensitive_words"();
CREATE FUNCTION "check_sensitive_words"()
  RETURNS "pg_catalog"."trigger" AS $BODY$
DECLARE
    sensitive_count INTEGER;
BEGIN
    -- 检查标题和正文是否包含敏感词
    SELECT COUNT(*) INTO sensitive_count
    FROM sensitiveword 
    WHERE status = '启用' 
      AND (NEW.title ILIKE '%' || word || '%' OR NEW.body ILIKE '%' || word || '%');
    
    -- 如果包含敏感词，自动标记为违规
    IF sensitive_count > 0 AND NEW.status = '待审核' THEN
        NEW.status := '违规';
        RAISE NOTICE '内容ID % 因包含敏感词自动标记为违规', NEW.content_id;
    END IF;
    
    RETURN NEW;
END;
$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for check_user_content_consistency
-- ----------------------------
DROP FUNCTION IF EXISTS "check_user_content_consistency"();
CREATE FUNCTION "check_user_content_consistency"()
  RETURNS "pg_catalog"."trigger" AS $BODY$
BEGIN
    -- 如果用户状态不是normal，不允许发布内容
    IF EXISTS (
        SELECT 1 FROM users 
        WHERE user_id = NEW.user_id 
        AND account_status != 'normal'
    ) AND NEW.status IN ('待审核', '已发布') THEN
        RAISE EXCEPTION '用户状态异常，无法发布或提交审核内容';
    END IF;
    
    RETURN NEW;
END;
$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for handle_user_status_change
-- ----------------------------
DROP FUNCTION IF EXISTS "handle_user_status_change"();
CREATE FUNCTION "handle_user_status_change"()
  RETURNS "pg_catalog"."trigger" AS $BODY$
BEGIN
    -- 如果用户被封禁，将其所有内容标记为违规
    IF NEW.account_status = 'banned' AND OLD.account_status != 'banned' THEN
        UPDATE content 
        SET status = '违规'
        WHERE user_id = NEW.user_id 
        AND status IN ('草稿', '待审核', '已发布');
        
        RAISE NOTICE '用户ID % 被封禁，其相关内容已标记为违规', NEW.user_id;
    
    -- 如果用户从受限恢复为正常，重新提交待审核的内容
    ELSIF NEW.account_status = 'normal' AND OLD.account_status = 'restricted' THEN
        -- 可以将之前被标记的内容重新提交审核
        UPDATE content 
        SET status = '待审核'
        WHERE user_id = NEW.user_id 
        AND status = '违规';
    END IF;
    
    RETURN NEW;
END;
$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for sp_apply_creator
-- ----------------------------
DROP FUNCTION IF EXISTS "sp_apply_creator"("p_user_id" int8, "p_application_type" varchar);
CREATE FUNCTION "sp_apply_creator"("p_user_id" int8, "p_application_type" varchar)
  RETURNS "pg_catalog"."void" AS $BODY$DECLARE
    v_user_role VARCHAR(10);
    v_existing_applications INT;
BEGIN
    -- 检查用户角色
    SELECT role INTO v_user_role FROM users WHERE user_id = p_user_id;
    
    IF v_user_role != 'author' THEN
        RAISE EXCEPTION '只有普通作者可以申请创作者认证';
    END IF;
    
    -- 检查是否已有待审核的申请
    SELECT COUNT(*) INTO v_existing_applications
    FROM creatorapplication 
    WHERE user_id = p_user_id AND status = '待审核';
    
    IF v_existing_applications > 0 THEN
        RAISE EXCEPTION '您已提交申请，请等待审核结果';
    END IF;
    
    -- 提交申请
    INSERT INTO creatorapplication (user_id, type, status, apply_time)
    VALUES (p_user_id, p_application_type, '待审核', CURRENT_TIMESTAMP);
    
    RAISE NOTICE '创作者认证申请已提交，类型: %', p_application_type;
END$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for sp_increment_views
-- ----------------------------
DROP FUNCTION IF EXISTS "sp_increment_views"("p_content_id" int8);
CREATE FUNCTION "sp_increment_views"("p_content_id" int8)
  RETURNS "pg_catalog"."void" AS $BODY$ DECLARE BEGIN
    UPDATE content 
    SET views = views + 1
    WHERE content_id = p_content_id;
    
    RAISE NOTICE '内容ID % 浏览量+1', p_content_id;
END$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for sp_publish_content
-- ----------------------------
DROP FUNCTION IF EXISTS "sp_publish_content"("p_user_id" int8, "p_title" varchar, "p_body" text, "p_category" varchar);
CREATE FUNCTION "sp_publish_content"("p_user_id" int8, "p_title" varchar, "p_body" text, "p_category" varchar)
  RETURNS "pg_catalog"."void" AS $BODY$DECLARE
    v_content_id BIGINT;
    v_user_status VARCHAR(10);
BEGIN
    -- 检查用户状态
    SELECT account_status INTO v_user_status 
    FROM users WHERE user_id = p_user_id;
    
    IF v_user_status != 'normal' THEN
        RAISE EXCEPTION '用户状态异常，无法发布内容';
    END IF;
    
    -- 插入内容（自动设为待审核）
    INSERT INTO content (user_id, title, body, category, status, views)
    VALUES (p_user_id, p_title, p_body, p_category, '待审核', 0)
    RETURNING content_id INTO v_content_id;
    
    -- 更新用户的 content_id（假设存储最新内容ID）
    UPDATE users SET content_id = v_content_id WHERE user_id = p_user_id;
    
    RAISE NOTICE '内容发布成功，进入审核队列，内容ID: %', v_content_id;
END$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for sp_register_user
-- ----------------------------
DROP FUNCTION IF EXISTS "sp_register_user"("p_username" varchar, "p_password" varchar, "p_email" varchar, "p_avatar" varchar);
CREATE FUNCTION "sp_register_user"("p_username" varchar, "p_password" varchar, "p_email" varchar, "p_avatar" varchar=NULL::character varying)
  RETURNS "pg_catalog"."void" AS $BODY$DECLARE
    v_user_id BIGINT;
BEGIN
    -- 检查用户名是否已存在
    IF EXISTS (SELECT 1 FROM users WHERE username = p_username) THEN
        RAISE EXCEPTION '用户名已存在';
    END IF;
    
    -- 检查邮箱是否已存在
    IF EXISTS (SELECT 1 FROM users WHERE email = p_email) THEN
        RAISE EXCEPTION '邮箱已被注册';
    END IF;
    
    -- 插入用户
    INSERT INTO users (username, password, email, avatar, register_time, role, account_status, content_id)
    VALUES (p_username, p_password, p_email, p_avatar, CURRENT_TIMESTAMP, 'author', 'normal', 0)
    RETURNING user_id INTO v_user_id;
    
    -- 返回用户ID
    RAISE NOTICE '用户注册成功，用户ID: %', v_user_id;
END$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for sp_review_content
-- ----------------------------
DROP FUNCTION IF EXISTS "sp_review_content"("p_content_id" int8, "p_decision" varchar, "p_admin_id" int8, "p_reason" text);
CREATE FUNCTION "sp_review_content"("p_content_id" int8, "p_decision" varchar, "p_admin_id" int8, "p_reason" text=NULL::text)
  RETURNS "pg_catalog"."void" AS $BODY$DECLARE
    v_current_status VARCHAR(10);
    v_user_id BIGINT;
BEGIN
    -- 获取当前状态和作者
    SELECT status, user_id INTO v_current_status, v_user_id
    FROM content WHERE content_id = p_content_id;
    
    IF v_current_status != '待审核' THEN
        RAISE EXCEPTION '该内容不在待审核状态';
    END IF;
    
    -- 根据决定更新状态
    IF p_decision = '通过' THEN
        UPDATE content 
        SET status = '已发布'
        WHERE content_id = p_content_id;
        
        RAISE NOTICE '内容ID % 已通过审核，正式发布', p_content_id;
    ELSE
        UPDATE content 
        SET status = '违规'
        WHERE content_id = p_content_id;
        
        
        RAISE NOTICE '内容ID % 审核不通过，原因: %', p_content_id, p_reason;
    END IF;
    
END$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for sp_simple_report
-- ----------------------------
DROP FUNCTION IF EXISTS "sp_simple_report"();
CREATE FUNCTION "sp_simple_report"()
  RETURNS "pg_catalog"."void" AS $BODY$ DECLARE v_user_count INT;
    v_content_count INT;
BEGIN
    -- 只统计总数，不按日期
    SELECT count(*) INTO v_user_count FROM users;
    SELECT count(*) INTO v_content_count FROM content WHERE status = '已发布';
    
    -- 插入统计
    INSERT INTO statistics (stat_type, result, date_range) VALUES
    ('日活跃', v_user_count::TEXT, '永久'),
    ('内容量', v_content_count::TEXT, '永久');
    
    RAISE NOTICE '统计完成: 用户%, 内容%', v_user_count, v_content_count;
END$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for sync_admin_table
-- ----------------------------
DROP FUNCTION IF EXISTS "sync_admin_table"();
CREATE FUNCTION "sync_admin_table"()
  RETURNS "pg_catalog"."trigger" AS $BODY$
BEGIN
    -- 如果角色变为admin，插入admin表
    IF NEW.role = 'admin' AND OLD.role != 'admin' THEN
        INSERT INTO admin (admin_id, last_login)
        VALUES (NEW.user_id, CURRENT_TIMESTAMP);
    
    -- 如果角色从admin变为其他，删除admin表记录
    ELSIF OLD.role = 'admin' AND NEW.role != 'admin' THEN
        DELETE FROM admin WHERE admin_id = OLD.user_id;
    END IF;
    
    RETURN NEW;
END;
$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- Function structure for update_user_role_on_approval
-- ----------------------------
DROP FUNCTION IF EXISTS "update_user_role_on_approval"();
CREATE FUNCTION "update_user_role_on_approval"()
  RETURNS "pg_catalog"."trigger" AS $BODY$
BEGIN
    -- 当申请状态变为'已通过'时，更新用户角色
    IF NEW.status = '已通过' AND OLD.status != '已通过' THEN
        UPDATE users 
        SET role = 'creator' 
        WHERE user_id = NEW.user_id;
        
        RAISE NOTICE '用户ID % 已升级为创作者', NEW.user_id;
    END IF;
    
    RETURN NEW;
END;
$BODY$
  LANGUAGE plpgsql VOLATILE
  COST 100;

-- ----------------------------
-- View structure for v_announcements_active
-- ----------------------------
DROP VIEW IF EXISTS "v_announcements_active";
CREATE VIEW "v_announcements_active" AS  SELECT announcement.announcement_id, announcement.type, announcement.title, 
    announcement.body, announcement.views
   FROM announcement
  WHERE announcement.status::text = '发布中'::text;

-- ----------------------------
-- View structure for v_user_public
-- ----------------------------
DROP VIEW IF EXISTS "v_user_public";
CREATE VIEW "v_user_public" AS  SELECT users.user_id, users.username, users.role, users.register_time
   FROM users
  WHERE users.account_status::text = 'normal'::text;

-- ----------------------------
-- View structure for v_content_published
-- ----------------------------
DROP VIEW IF EXISTS "v_content_published";
CREATE VIEW "v_content_published" AS  SELECT c.content_id, c.title, c.category, c.views, c.body, u.user_id, 
    u.username, c.status
   FROM content c
   JOIN users u ON c.user_id = u.user_id
  WHERE c.status::text = '已发布'::text AND u.account_status::text = 'normal'::text;

-- ----------------------------
-- View structure for v_content_pending
-- ----------------------------
DROP VIEW IF EXISTS "v_content_pending";
CREATE VIEW "v_content_pending" AS  SELECT c.content_id, c.title, c.category, c.body, c.views, u.username, 
    u.user_id
   FROM content c
   JOIN users u ON c.user_id = u.user_id
  WHERE c.status::text = '待审核'::text;

-- ----------------------------
-- View structure for v_skill_search
-- ----------------------------
DROP VIEW IF EXISTS "v_skill_search";
CREATE VIEW "v_skill_search" AS  SELECT c.content_id, c.title, c.category, "left"(c.body, 200) AS preview, 
    c.views, u.user_id, u.username, length(c.body) AS content_length, 
    c.review_time
   FROM content c
   JOIN users u ON c.user_id = u.user_id
  WHERE c.status::text = '已发布'::text AND u.account_status::text = 'normal'::text;

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "admin_admin_id_seq"
OWNED BY "admin"."admin_id";
SELECT setval('"admin_admin_id_seq"', 1, false);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "announcement_announcement_id_seq"
OWNED BY "announcement"."announcement_id";
SELECT setval('"announcement_announcement_id_seq"', 61, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "content_content_id_seq"
OWNED BY "content"."content_id";
SELECT setval('"content_content_id_seq"', 415, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "creatorapplication_application_id_seq"
OWNED BY "creatorapplication"."application_id";
SELECT setval('"creatorapplication_application_id_seq"', 1, false);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "notification_notification_id_seq"
OWNED BY "notification"."notification_id";
SELECT setval('"notification_notification_id_seq"', 145, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "operation_log_log_id_seq"
OWNED BY "operation_log"."log_id";
SELECT setval('"operation_log_log_id_seq"', 66, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "sensitiveword_word_id_seq"
OWNED BY "sensitiveword"."word_id";
SELECT setval('"sensitiveword_word_id_seq"', 54, true);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "statistics_stat_id_seq"
OWNED BY "statistics"."stat_id";
SELECT setval('"statistics_stat_id_seq"', 1, false);

-- ----------------------------
-- Alter sequences owned by
-- ----------------------------
ALTER SEQUENCE "users_user_id_seq"
OWNED BY "users"."user_id";
SELECT setval('"users_user_id_seq"', 62, true);

-- ----------------------------
-- Uniques structure for table admin
-- ----------------------------
ALTER TABLE "admin" ADD CONSTRAINT "unique_admin_email" UNIQUE ("email");
ALTER TABLE "admin" ADD CONSTRAINT "unique_admin_phone" UNIQUE ("phone");

-- ----------------------------
-- Primary Key structure for table admin
-- ----------------------------
ALTER TABLE "admin" ADD CONSTRAINT "admin_pkey" PRIMARY KEY ("admin_id");

-- ----------------------------
-- Indexes structure for table announcement
-- ----------------------------
CREATE INDEX "idx_announcement_cluster" ON "announcement" USING btree (
  "announcement_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
ALTER TABLE "announcement" CLUSTER ON "idx_announcement_cluster";
CREATE INDEX "idx_announcement_type_status" ON "announcement" USING btree (
  "type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "status" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Checks structure for table announcement
-- ----------------------------
ALTER TABLE "announcement" ADD CONSTRAINT "announcement_type_check" CHECK (((type)::text = ANY (ARRAY[('系统公告'::character varying)::text, ('活动通知'::character varying)::text, ('维护通知'::character varying)::text])));
ALTER TABLE "announcement" ADD CONSTRAINT "announcement_status_check" CHECK (((status)::text = ANY (ARRAY[('发布中'::character varying)::text, ('已下架'::character varying)::text])));

-- ----------------------------
-- Primary Key structure for table announcement
-- ----------------------------
ALTER TABLE "announcement" ADD CONSTRAINT "announcement_pkey" PRIMARY KEY ("announcement_id");

-- ----------------------------
-- Cluster option for table announcement
-- ----------------------------
ALTER TABLE "announcement" CLUSTER ON "idx_announcement_cluster";

-- ----------------------------
-- Indexes structure for table content
-- ----------------------------
CREATE INDEX "idx_content_category_status" ON "content" USING btree (
  "category" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "status" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_content_title_gin" ON "content" USING gin (
  to_tsvector('simple'::regconfig, title::text) "pg_catalog"."tsvector_ops"
);
CREATE INDEX "idx_content_user_id" ON "content" USING hash (
  "user_id" "pg_catalog"."int8_ops"
);
CREATE INDEX "idx_content_views" ON "content" USING btree (
  "views" "pg_catalog"."int4_ops" DESC NULLS FIRST
);

-- ----------------------------
-- Triggers structure for table content
-- ----------------------------
CREATE TRIGGER "trigger_check_user_content" BEFORE INSERT OR UPDATE ON "content"
FOR EACH ROW
EXECUTE PROCEDURE "public"."check_user_content_consistency"();

-- ----------------------------
-- Checks structure for table content
-- ----------------------------
ALTER TABLE "content" ADD CONSTRAINT "content_status_check" CHECK (((status)::text = ANY (ARRAY[('草稿'::character varying)::text, ('待审核'::character varying)::text, ('已发布'::character varying)::text, ('已删除'::character varying)::text, ('违规'::character varying)::text])));
ALTER TABLE "content" ADD CONSTRAINT "content_category_check" CHECK (((category)::text = ANY (ARRAY[('美食烹饪'::character varying)::text, ('交通出行'::character varying)::text, ('家居生活'::character varying)::text, ('健康养生'::character varying)::text, ('数码科技'::character varying)::text, ('效率提升'::character varying)::text, ('手工创意'::character varying)::text, ('理财消费'::character varying)::text])));

-- ----------------------------
-- Primary Key structure for table content
-- ----------------------------
ALTER TABLE "content" ADD CONSTRAINT "content_pkey" PRIMARY KEY ("content_id");

-- ----------------------------
-- Indexes structure for table creatorapplication
-- ----------------------------
CREATE INDEX "idx_creatorapplication_user_type" ON "creatorapplication" USING btree (
  "user_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "status" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Triggers structure for table creatorapplication
-- ----------------------------
CREATE TRIGGER "trigger_update_user_role" AFTER UPDATE OF "status" ON "creatorapplication"
FOR EACH ROW
EXECUTE PROCEDURE "public"."update_user_role_on_approval"();

-- ----------------------------
-- Checks structure for table creatorapplication
-- ----------------------------
ALTER TABLE "creatorapplication" ADD CONSTRAINT "creatorapplication_type_check" CHECK (((type)::text = ANY (ARRAY[('美食达人'::character varying)::text, ('出行专家'::character varying)::text, ('生活高手'::character varying)::text])));
ALTER TABLE "creatorapplication" ADD CONSTRAINT "creatorapplication_status_check" CHECK (((status)::text = ANY (ARRAY[('待审核'::character varying)::text, ('已通过'::character varying)::text, ('已拒绝'::character varying)::text])));

-- ----------------------------
-- Primary Key structure for table creatorapplication
-- ----------------------------
ALTER TABLE "creatorapplication" ADD CONSTRAINT "creatorapplication_pkey" PRIMARY KEY ("application_id");

-- ----------------------------
-- Primary Key structure for table notification
-- ----------------------------
ALTER TABLE "notification" ADD CONSTRAINT "notification_pkey" PRIMARY KEY ("notification_id");

-- ----------------------------
-- Primary Key structure for table operation_log
-- ----------------------------
ALTER TABLE "operation_log" ADD CONSTRAINT "operation_log_pkey" PRIMARY KEY ("log_id");

-- ----------------------------
-- Indexes structure for table sensitiveword
-- ----------------------------
CREATE INDEX "idx_sensitiveword_cluster" ON "sensitiveword" USING btree (
  "word_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "word_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
ALTER TABLE "sensitiveword" CLUSTER ON "idx_sensitiveword_cluster";
CREATE INDEX "idx_sensitiveword_word_type" ON "sensitiveword" USING btree (
  "word" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "word_type" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Checks structure for table sensitiveword
-- ----------------------------
ALTER TABLE "sensitiveword" ADD CONSTRAINT "sensitiveword_word_type_check" CHECK (((word_type)::text = ANY (ARRAY[('政治'::character varying)::text, ('广告'::character varying)::text, ('暴力'::character varying)::text, ('其他'::character varying)::text])));
ALTER TABLE "sensitiveword" ADD CONSTRAINT "sensitiveword_status_check" CHECK (((status)::text = ANY (ARRAY[('启用'::character varying)::text, ('禁用'::character varying)::text])));

-- ----------------------------
-- Primary Key structure for table sensitiveword
-- ----------------------------
ALTER TABLE "sensitiveword" ADD CONSTRAINT "sensitiveword_pkey" PRIMARY KEY ("word_id");

-- ----------------------------
-- Cluster option for table sensitiveword
-- ----------------------------
ALTER TABLE "sensitiveword" CLUSTER ON "idx_sensitiveword_cluster";

-- ----------------------------
-- Checks structure for table statistics
-- ----------------------------
ALTER TABLE "statistics" ADD CONSTRAINT "statistics_stat_type_check" CHECK (((stat_type)::text = ANY (ARRAY[('日活跃'::character varying)::text, ('内容量'::character varying)::text])));

-- ----------------------------
-- Primary Key structure for table statistics
-- ----------------------------
ALTER TABLE "statistics" ADD CONSTRAINT "statistics_pkey" PRIMARY KEY ("stat_id");

-- ----------------------------
-- Indexes structure for table users
-- ----------------------------
CREATE INDEX "idx_users_cluster" ON "users" USING btree (
  "user_id" "pg_catalog"."int8_ops" ASC NULLS LAST,
  "role" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "account_status" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
ALTER TABLE "users" CLUSTER ON "idx_users_cluster";
CREATE UNIQUE INDEX "idx_users_email" ON "users" USING btree (
  "email" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);
CREATE INDEX "idx_users_role_status" ON "users" USING btree (
  "role" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST,
  "account_status" COLLATE "pg_catalog"."default" "pg_catalog"."text_ops" ASC NULLS LAST
);

-- ----------------------------
-- Triggers structure for table users
-- ----------------------------
CREATE TRIGGER "trigger_handle_user_status" AFTER UPDATE OF "account_status" ON "users"
FOR EACH ROW
EXECUTE PROCEDURE "public"."handle_user_status_change"();
CREATE TRIGGER "trigger_sync_admin" AFTER UPDATE OF "role" ON "users"
FOR EACH ROW
EXECUTE PROCEDURE "public"."sync_admin_table"();

-- ----------------------------
-- Uniques structure for table users
-- ----------------------------
ALTER TABLE "users" ADD CONSTRAINT "users_username_key" UNIQUE ("username");
ALTER TABLE "users" ADD CONSTRAINT "users_email_key" UNIQUE ("email");

-- ----------------------------
-- Checks structure for table users
-- ----------------------------
ALTER TABLE "users" ADD CONSTRAINT "users_role_check" CHECK (((role)::text = ANY (ARRAY[('author'::character varying)::text, ('creator'::character varying)::text, ('admin'::character varying)::text])));
ALTER TABLE "users" ADD CONSTRAINT "users_account_status_check" CHECK (((account_status)::text = ANY (ARRAY[('normal'::character varying)::text, ('restricted'::character varying)::text, ('banned'::character varying)::text])));

-- ----------------------------
-- Primary Key structure for table users
-- ----------------------------
ALTER TABLE "users" ADD CONSTRAINT "users_pkey" PRIMARY KEY ("user_id");

-- ----------------------------
-- Cluster option for table users
-- ----------------------------
ALTER TABLE "users" CLUSTER ON "idx_users_cluster";

-- ----------------------------
-- Foreign Keys structure for table content
-- ----------------------------
ALTER TABLE "content" ADD CONSTRAINT "content_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "users" ("user_id") ON DELETE NO ACTION ON UPDATE NO ACTION;
ALTER TABLE "content" ADD CONSTRAINT "fk_content_admin" FOREIGN KEY ("admin_id") REFERENCES "admin" ("admin_id") ON DELETE NO ACTION ON UPDATE NO ACTION;

-- ----------------------------
-- Foreign Keys structure for table creatorapplication
-- ----------------------------
ALTER TABLE "creatorapplication" ADD CONSTRAINT "creatorapplication_user_id_fkey" FOREIGN KEY ("user_id") REFERENCES "users" ("user_id") ON DELETE NO ACTION ON UPDATE NO ACTION;
