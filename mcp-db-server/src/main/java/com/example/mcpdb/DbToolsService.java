package com.example.mcpdb;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DbToolsService {
    private final JdbcTemplate jdbc;
    public DbToolsService(JdbcTemplate jdbc){ this.jdbc = jdbc; }

    @Tool(name = "db.schema", description = "Return a compact description of available tables and columns")
    public String schema() {
        Map<String, List<String>> schemaMap = new LinkedHashMap<>();

        jdbc.query("""
        SELECT table_name, column_name
        FROM information_schema.columns
        WHERE table_schema = 'public'
        ORDER BY table_name, ordinal_position
        """, rs -> {
            String table = rs.getString("table_name");
            String column = rs.getString("column_name");
            schemaMap.computeIfAbsent(table, k -> new ArrayList<>()).add(column);
        });

        StringBuilder sb = new StringBuilder();
        schemaMap.forEach((table, columns) -> {
            sb.append("table: ").append(table)
                    .append(", columns: ").append(columns)
                    .append("\n");
        });

        return sb.toString();
    }

    @Tool(name = "sql.query", description = "Execute a READ-ONLY SQL SELECT and return rows as JSON (limit 200)")
    public List<Map<String,Object>> sqlQuery(@ToolParam(description = "A safe SELECT statement. No writes allowed.") String sql) {
        String upper = sql.trim().toUpperCase();
        if (!upper.startsWith("SELECT")) throw new IllegalArgumentException("Only SELECT is allowed");
        String safe = sql + " LIMIT 200";
        return jdbc.queryForList(safe);
    }
}
