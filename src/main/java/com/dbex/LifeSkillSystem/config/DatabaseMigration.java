package com.dbex.LifeSkillSystem.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class DatabaseMigration implements InitializingBean {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void afterPropertiesSet() throws Exception {
        try {
            // Check if column 'reject_reason' exists in table 'content'
            String checkSql = "SELECT COUNT(*) FROM information_schema.columns WHERE table_name = 'content' AND column_name = 'reject_reason'";
            Integer count = jdbcTemplate.queryForObject(checkSql, Integer.class);
            if (count == null || count == 0) {
                jdbcTemplate.execute("ALTER TABLE content ADD COLUMN reject_reason VARCHAR(1000)");
                System.out.println("[DatabaseMigration] Added reject_reason column to content table successfully.");
            } else {
                System.out.println("[DatabaseMigration] reject_reason column already exists in content table.");
            }
        } catch (Exception e) {
            System.err.println("[DatabaseMigration] Failed to migrate database: " + e.getMessage());
        }
    }
}
