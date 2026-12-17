-- 1. Hive Metastore database (matches W13 slide 14-15)
CREATE DATABASE IF NOT EXISTS metastore_db;

-- 2. Source database for Project 5 ETL (must be named big25 per requirement e)
CREATE DATABASE IF NOT EXISTS big25;
USE big25;

CREATE TABLE IF NOT EXISTS dept (
    deptno INT PRIMARY KEY,
    dname  VARCHAR(50),
    loc    VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS emp (
    empno    INT PRIMARY KEY,
    ename    VARCHAR(50),
    job      VARCHAR(50),
    mgr      INT NULL,
    hiredate VARCHAR(20),
    sal      DECIMAL(10, 2),
    comm     DECIMAL(10, 2) NULL,
    deptno   INT,
    img      VARCHAR(100)
);

INSERT IGNORE INTO dept (deptno, dname, loc) VALUES
(10, 'ACCOUNTING', 'NEW YORK'),
(20, 'RESEARCH',   'DALLAS'),
(30, 'SALES',      'CHICAGO'),
(40, 'OPERATIONS', 'BOSTON');

INSERT IGNORE INTO emp (empno, ename, job, mgr, hiredate, sal, comm, deptno, img) VALUES
(7369, 'SMITH',  'CLERK',     7902, '17-DEC-1980',  800, NULL, 20, 'smith.jpg'),
(7499, 'ALLEN',  'SALESMAN',  7698, '20-FEB-1981', 1600,  300, 30, 'allen.jpg'),
(7521, 'WARD',   'SALESMAN',  7698, '22-FEB-1981', 1250,  500, 30, 'ward.jpg'),
(7566, 'JONES',  'MANAGER',   7839, '2-APR-1981',  2975, NULL, 20, 'jones.jpg'),
(7654, 'MARTIN', 'SALESMAN',  7698, '28-SEP-1981', 1250, 1400, 30, 'martin.jpg'),
(7698, 'BLAKE',  'MANAGER',   7839, '1-MAY-1981',  2850, NULL, 30, 'blake.jpg'),
(7782, 'CLARK',  'MANAGER',   7839, '9-JUN-1981',  2450, NULL, 10, 'clark.jpg'),
(7788, 'SCOTT',  'ANALYST',   7566, '09-DEC-1982', 3000, NULL, 20, 'scott.jpg'),
(7839, 'KING',   'PRESIDENT', NULL, '17-NOV-1981', 5000, NULL, 10, 'king.jpg'),
(7844, 'TURNER', 'SALESMAN',  7698, '8-SEP-1981',  1500,    0, 30, 'turner.jpg'),
(7876, 'ADAMS',  'CLERK',     7788, '12-JAN-1983', 1100, NULL, 20, 'adams.jpg'),
(7900, 'JAMES',  'CLERK',     7698, '3-DEC-1981',   950, NULL, 30, 'james.jpg'),
(7902, 'FORD',   'ANALYST',   7566, '3-DEC-1981',  3000, NULL, 20, 'ford.jpg'),
(7934, 'MILLER', 'CLERK',     7782, '23-JAN-1982', 1300, NULL, 10, 'miller.jpg');
