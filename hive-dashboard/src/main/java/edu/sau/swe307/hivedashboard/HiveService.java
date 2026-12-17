package edu.sau.swe307.hivedashboard;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class HiveService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final Set<String> ALLOWED_TABLES = Set.of("emp", "dept", "expense");

    @Value("${hive.jdbc.url}")
    private String jdbcUrl;

    @Value("${hive.jdbc.username}")
    private String username;

    @Value("${hive.jdbc.password}")
    private String password;

    private Connection openConnection() throws SQLException {
        try {
            Class.forName("org.apache.hive.jdbc.HiveDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("HiveDriver not found on classpath", e);
        }
        Connection conn = DriverManager.getConnection(jdbcUrl, username, password);
        try (Statement st = conn.createStatement()) {
            st.execute("SET hive.execution.engine=mr");
            st.execute("SET mapreduce.framework.name=local");
            st.execute("SET hive.auto.convert.join=false");
            st.execute("SET mapreduce.task.io.sort.mb=16");
        }
        return conn;
    }

    /**
     * Auto-detects whether big25.expense uses the official GitHub CSV schema
     * (type, payment) or the fallback sample schema (category, amount).
     */
    private ExpenseSchema detectExpenseSchema(Connection conn) {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("DESCRIBE expense")) {
            Set<String> cols = new HashSet<>();
            while (rs.next()) {
                String c = rs.getString(1);
                if (c != null) cols.add(c.trim().toLowerCase());
            }
            if (cols.contains("payment") && cols.contains("type")) {
                return new ExpenseSchema("type", "payment", true);
            }
        } catch (SQLException ignored) {
        }
        return new ExpenseSchema("category", "amount", false);
    }

    private record ExpenseSchema(String typeCol, String amountCol, boolean officialSchema) {}

    public Map<String, Object> getStatus() {
        long start = System.nanoTime();
        Map<String, Object> status = new LinkedHashMap<>();
        status.put("jdbcUrl", jdbcUrl);
        try (Connection conn = openConnection()) {
            List<String> tables = new ArrayList<>();
            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SHOW TABLES")) {
                while (rs.next()) {
                    tables.add(rs.getString(1));
                }
            }
            ExpenseSchema schema = detectExpenseSchema(conn);
            long ms = (System.nanoTime() - start) / 1_000_000;
            status.put("connected", true);
            status.put("database", "big25");
            status.put("tables", tables);
            status.put("expenseSchema", schema.officialSchema() ? "official (type/payment)" : "sample (category/amount)");
            status.put("durationMs", ms);
            status.put("checkedAt", LocalTime.now().format(TIME_FMT));
        } catch (Exception e) {
            long ms = (System.nanoTime() - start) / 1_000_000;
            status.put("connected", false);
            status.put("durationMs", ms);
            status.put("error", e.getMessage());
        }
        return status;
    }

    public QueryResult executeQuery(String title, String rawSql) {
        String sql = rawSql == null ? "" : rawSql.trim();
        while (sql.endsWith(";")) {
            sql = sql.substring(0, sql.length() - 1).trim();
        }
        if (sql.isEmpty()) {
            return new QueryResult(false, title, sql, List.of(), List.of(), 0, 0,
                    LocalTime.now().format(TIME_FMT), "Query cannot be empty.");
        }

        long start = System.nanoTime();
        try (Connection conn = openConnection();
             Statement st = conn.createStatement()) {
            boolean hasResultSet = st.execute(sql);
            List<String> columns = new ArrayList<>();
            List<Map<String, Object>> rows = new ArrayList<>();

            if (hasResultSet) {
                try (ResultSet rs = st.getResultSet()) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();
                    for (int i = 1; i <= colCount; i++) {
                        String label = meta.getColumnLabel(i);
                        int dot = label.lastIndexOf('.');
                        columns.add(dot >= 0 ? label.substring(dot + 1) : label);
                    }
                    while (rs.next()) {
                        Map<String, Object> row = new LinkedHashMap<>();
                        for (int i = 1; i <= colCount; i++) {
                            row.put(columns.get(i - 1), rs.getObject(i));
                        }
                        rows.add(row);
                    }
                }
            }
            long ms = (System.nanoTime() - start) / 1_000_000;
            return new QueryResult(true, title, sql, columns, rows, rows.size(), ms,
                    LocalTime.now().format(TIME_FMT), null);
        } catch (Exception e) {
            long ms = (System.nanoTime() - start) / 1_000_000;
            return new QueryResult(false, title, sql, List.of(), List.of(), 0, ms,
                    LocalTime.now().format(TIME_FMT), e.getMessage());
        }
    }

    public QueryResult getTablePreview(String tableName) {
        String clean = tableName == null ? "" : tableName.trim().toLowerCase();
        if (!ALLOWED_TABLES.contains(clean)) {
            return new QueryResult(false, "Table Preview", "", List.of(), List.of(), 0, 0,
                    LocalTime.now().format(TIME_FMT), "Unknown table: " + tableName);
        }
        return executeQuery("Table: big25." + clean, "SELECT * FROM " + clean + " LIMIT 100");
    }

    public QueryResult getFoodAppliances() {
        try (Connection conn = openConnection()) {
            ExpenseSchema s = detectExpenseSchema(conn);
            String sql = """
                    SELECT
                        e.empno,
                        e.ename,
                        LOWER(TRIM(x.%s)) AS category,
                        ROUND(SUM(x.%s), 2) AS total_spent
                    FROM emp e
                    JOIN expense x ON e.empno = x.empno
                    WHERE LOWER(TRIM(x.%s)) IN ('food', 'appliances')
                    GROUP BY e.empno, e.ename, LOWER(TRIM(x.%s))
                    ORDER BY total_spent DESC
                    """.formatted(s.typeCol(), s.amountCol(), s.typeCol(), s.typeCol());
            return executeQuery("Q1: Food & Appliances Spending by Employee", sql);
        } catch (Exception e) {
            return new QueryResult(false, "Q1: Food & Appliances Spending by Employee", "",
                    List.of(), List.of(), 0, 0, LocalTime.now().format(TIME_FMT), e.getMessage());
        }
    }

    public QueryResult getTopDepartment() {
        try (Connection conn = openConnection()) {
            ExpenseSchema s = detectExpenseSchema(conn);
            String sql = """
                    SELECT
                        d.deptno,
                        d.dname,
                        d.loc,
                        COUNT(*) AS num_purchases,
                        ROUND(SUM(x.%s), 2) AS total_spent
                    FROM dept d
                    JOIN emp e ON d.deptno = e.deptno
                    JOIN expense x ON e.empno = x.empno
                    GROUP BY d.deptno, d.dname, d.loc
                    ORDER BY num_purchases DESC, total_spent DESC
                    """.formatted(s.amountCol());
            return executeQuery("Q2: Purchases & Spend by Department", sql);
        } catch (Exception e) {
            return new QueryResult(false, "Q2: Purchases & Spend by Department", "",
                    List.of(), List.of(), 0, 0, LocalTime.now().format(TIME_FMT), e.getMessage());
        }
    }

    public QueryResult getTopSpender() {
        try (Connection conn = openConnection()) {
            ExpenseSchema s = detectExpenseSchema(conn);
            String sql = """
                    SELECT
                        e.empno,
                        e.ename,
                        e.job,
                        d.dname,
                        COUNT(*) AS num_purchases,
                        ROUND(SUM(x.%s), 2) AS total_spent
                    FROM emp e
                    JOIN dept d ON e.deptno = d.deptno
                    JOIN expense x ON e.empno = x.empno
                    GROUP BY e.empno, e.ename, e.job, d.dname
                    ORDER BY total_spent DESC
                    LIMIT 5
                    """.formatted(s.amountCol());
            return executeQuery("Q3: Highest-Spending Employees", sql);
        } catch (Exception e) {
            return new QueryResult(false, "Q3: Highest-Spending Employees", "",
                    List.of(), List.of(), 0, 0, LocalTime.now().format(TIME_FMT), e.getMessage());
        }
    }
}
