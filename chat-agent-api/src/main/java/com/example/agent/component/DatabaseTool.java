package com.example.agent.component;


import dev.langchain4j.agent.tool.Tool;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component("databaseTool")
public class DatabaseTool {

    private static final Logger log = LoggerFactory.getLogger(DatabaseTool.class);


    private final JdbcTemplate jdbcTemplate;

    public DatabaseTool(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    @Tool("Execute a SQL query on the customer/order database and return results")
    public List<Map<String, Object>> sqlDatabaseTool(String sql) {
        System.out.println("......... " + sql);
        log.debug("Executing SQL via tool: {}", sql);
        String upper = sql == null ? "" : sql.trim().toUpperCase();
        if (!(upper.startsWith("SELECT") || upper.startsWith("WITH"))) {
            throw new IllegalArgumentException("Only read-only queries (SELECT/WITH) are allowed");
        }
        try {
         var list =     jdbcTemplate.queryForList(sql);
         System.out.println("return " + list.size() + " records");
         return list;
        } catch (DataAccessException ex) {
            log.error("DB query failed", ex);
            throw new IllegalStateException("Unable to connect or execute query against the database. Check datasource URL/credentials/network and that the DB is reachable from the container.");
        }
    }


    @Tool("Ping the database to verify connectivity (returns 'ok' on success)")
    public String pingDb() {
        try {
            jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            return "ok";
        } catch (DataAccessException ex) {
            log.error("DB ping failed", ex);
            throw new IllegalStateException("Database is not reachable from this service. Verify spring.datasource.* settings and network.");
        }
    }
}
