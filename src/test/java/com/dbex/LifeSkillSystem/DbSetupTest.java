package com.dbex.LifeSkillSystem;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
public class DbSetupTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    public void setupNotificationTable() {
        String sql = "CREATE TABLE IF NOT EXISTS notification (" +
                     "notification_id BIGSERIAL PRIMARY KEY, " +
                     "user_id INT8 NOT NULL, " +
                     "content_id INT8, " +
                     "type VARCHAR(50) NOT NULL, " +
                     "title VARCHAR(200) NOT NULL, " +
                     "message TEXT NOT NULL, " +
                     "is_read INT2 DEFAULT 0, " +
                     "create_time TIMESTAMP DEFAULT NOW()" +
                     ")";

        System.out.println("[DbSetupTest] Starting database table creation DDL...");
        try {
            jdbcTemplate.execute(sql);
            System.out.println("[DbSetupTest] Notification table created successfully or already exists!");
        } catch (Exception e) {
            System.err.println("[DbSetupTest] Failed to create notification table. Exception: " + e.getMessage());
            throw e;
        }

        System.out.println("[DbSetupTest] Dropping synchronous trigger_check_sensitive_words to enable async MQ review...");
        try {
            jdbcTemplate.execute("DROP TRIGGER IF EXISTS trigger_check_sensitive_words ON content");
            System.out.println("[DbSetupTest] Synchronous trigger dropped successfully!");
        } catch (Exception e) {
            System.err.println("[DbSetupTest] Failed to drop synchronous trigger. Exception: " + e.getMessage());
        }
    }

    @Test
    public void setupOperationLogTable() {
        String sql = "CREATE TABLE IF NOT EXISTS operation_log (" +
                     "log_id BIGSERIAL PRIMARY KEY, " +
                     "operator VARCHAR(100) NOT NULL, " +
                     "operation_time TIMESTAMP NOT NULL, " +
                     "interface_path VARCHAR(255) NOT NULL, " +
                     "operation_type VARCHAR(100) NOT NULL, " +
                     "request_params TEXT, " +
                     "execution_result TEXT" +
                     ")";

        System.out.println("[DbSetupTest] Starting operation_log table creation DDL...");
        try {
            jdbcTemplate.execute(sql);
            System.out.println("[DbSetupTest] OperationLog table created successfully or already exists!");
        } catch (Exception e) {
            System.err.println("[DbSetupTest] Failed to create operation_log table. Exception: " + e.getMessage());
            throw e;
        }
    }

    @Test
    public void inspectContentTable() {
        System.out.println("[DbSetupTest] Inspecting content table triggers...");
        try {
            // 查询triggers
            java.util.List<java.util.Map<String, Object>> triggers = jdbcTemplate.queryForList(
                "SELECT tgname, tgfoid::regproc as tgfunction FROM pg_trigger WHERE tgrelid = 'content'::regclass"
            );
            System.out.println("[DbSetupTest] Triggers on content: " + triggers);
            
            for (java.util.Map<String, Object> tg : triggers) {
                String tgname = (String) tg.get("tgname");
                Object tgfunction = tg.get("tgfunction");
                if (tgfunction != null) {
                    System.out.println("[DbSetupTest] Trigger function name: " + tgfunction);
                    try {
                        java.util.List<java.util.Map<String, Object>> funcDef = jdbcTemplate.queryForList(
                            "SELECT definition FROM pg_get_functiondef((SELECT oid FROM pg_proc WHERE proname = ?))",
                            tgfunction.toString()
                        );
                        System.out.println("[DbSetupTest] Trigger function definition: " + funcDef);
                    } catch (Exception e) {
                        // try other way to query function definition
                        try {
                            java.util.List<java.util.Map<String, Object>> funcSrc = jdbcTemplate.queryForList(
                                "SELECT prosrc FROM pg_proc WHERE proname = ?",
                                tgfunction.toString()
                            );
                            System.out.println("[DbSetupTest] Trigger function source: " + funcSrc);
                        } catch (Exception ex) {
                            System.err.println("[DbSetupTest] Failed to query function def: " + ex.getMessage());
                        }
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("[DbSetupTest] Failed to query triggers: " + e.getMessage());
        }

        try {
            // 查询约束
            java.util.List<java.util.Map<String, Object>> constraints = jdbcTemplate.queryForList(
                "SELECT conname, pg_get_constraintdef(oid) FROM pg_constraint WHERE conrelid = 'content'::regclass"
            );
            System.out.println("[DbSetupTest] Constraints on content: " + constraints);
        } catch (Exception e) {
            System.err.println("[DbSetupTest] Failed to query constraints: " + e.getMessage());
        }
    }
}

