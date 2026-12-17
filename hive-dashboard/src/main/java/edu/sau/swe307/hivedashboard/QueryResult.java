package edu.sau.swe307.hivedashboard;

import java.util.List;
import java.util.Map;

public record QueryResult(
        boolean success,
        String title,
        String sql,
        List<String> columns,
        List<Map<String, Object>> rows,
        int rowCount,
        long durationMs,
        String executedAt,
        String error
) {}
