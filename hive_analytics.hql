-- ============================================================
-- SWE 307 Big Data — Project 5: Analytical Work with HiveQL
-- ============================================================
-- Matches requirements (e), (f), and (g) + official GitHub CSVs:
--   - Database name: big25
--   - Tables: emp, dept, expense (from ozmen54/SWE307-2026)
--   - Format: JSON (NDJSON / One Line Per Object from NiFi JsonRecordSetWriter)
--   - HDFS locations:
--       /user/big25/emp/
--       /user/big25/dept/
--       /user/big25/expense/
--
-- Usage:
--   beeline -u "jdbc:hive2://localhost:10000" -n hamza -f proj5/hive_analytics.hql
-- ============================================================

SET hive.execution.engine=mr;
SET mapreduce.framework.name=local;
SET hive.auto.convert.join=false;
SET mapreduce.task.io.sort.mb=16;

CREATE DATABASE IF NOT EXISTS big25;
USE big25;

-- 1. External JSON table for Employees (from MySQL big25.emp -> NiFi -> HDFS)
DROP TABLE IF EXISTS emp;
CREATE EXTERNAL TABLE emp (
    empno    INT,
    ename    STRING,
    job      STRING,
    mgr      INT,
    hiredate STRING,
    sal      DOUBLE,
    comm     DOUBLE,
    deptno   INT,
    img      STRING
)
STORED AS JSONFILE
LOCATION '/user/big25/emp';

-- 2. External JSON table for Departments (from MySQL big25.dept -> NiFi -> HDFS)
DROP TABLE IF EXISTS dept;
CREATE EXTERNAL TABLE dept (
    deptno INT,
    dname  STRING,
    loc    STRING
)
STORED AS JSONFILE
LOCATION '/user/big25/dept';

-- 3. External JSON table for Expenses (from MongoDB big25.expense -> NiFi -> HDFS)
-- Official GitHub expense.csv columns: empno, date_time, description, type, count, payment
DROP TABLE IF EXISTS expense;
CREATE EXTERNAL TABLE expense (
    empno       INT,
    date_time   STRING,
    description STRING,
    type        STRING,
    count       INT,
    payment     DOUBLE
)
STORED AS JSONFILE
LOCATION '/user/big25/expense';

-- ============================================================
-- Sanity Check: Verify all 3 JSON tables loaded properly
-- ============================================================
SELECT 'EMP_COUNT'     AS tbl, COUNT(*) AS cnt FROM emp
UNION ALL
SELECT 'DEPT_COUNT'    AS tbl, COUNT(*) AS cnt FROM dept
UNION ALL
SELECT 'EXPENSE_COUNT' AS tbl, COUNT(*) AS cnt FROM expense;

-- ============================================================
-- Query 1 (Requirement g-1):
-- "Who (with name) spends how much for food or appliances?"
-- ============================================================
SELECT
    e.empno,
    e.ename,
    LOWER(TRIM(x.type))      AS category,
    ROUND(SUM(x.payment), 2) AS total_spent
FROM emp e
JOIN expense x ON e.empno = x.empno
WHERE LOWER(TRIM(x.type)) IN ('food', 'appliances')
GROUP BY e.empno, e.ename, LOWER(TRIM(x.type))
ORDER BY total_spent DESC;

-- ============================================================
-- Query 2 (Requirement g-2):
-- "Which department made the most purchases?"
-- ============================================================
SELECT
    d.deptno,
    d.dname,
    d.loc,
    COUNT(*)                 AS num_purchases,
    SUM(x.count)             AS total_items,
    ROUND(SUM(x.payment), 2) AS total_spent
FROM dept d
JOIN emp e     ON d.deptno = e.deptno
JOIN expense x ON e.empno  = x.empno
GROUP BY d.deptno, d.dname, d.loc
ORDER BY num_purchases DESC, total_spent DESC
LIMIT 1;

-- ============================================================
-- Query 3 (Requirement g-3):
-- "Who spent the most?"
-- ============================================================
SELECT
    e.empno,
    e.ename,
    e.job,
    d.dname,
    COUNT(*)                 AS num_purchases,
    ROUND(SUM(x.payment), 2) AS total_spent
FROM emp e
JOIN dept d    ON e.deptno = d.deptno
JOIN expense x ON e.empno  = x.empno
GROUP BY e.empno, e.ename, e.job, d.dname
ORDER BY total_spent DESC
LIMIT 1;
