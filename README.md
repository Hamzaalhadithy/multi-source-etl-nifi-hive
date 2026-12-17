# SWE 307 Project 5 — Live Demo Runbook

> Replace `<EC2-MONGO-IP>`, `<EC2-MYSQL-IP>`, and key paths with your actual AWS values.

---

## 1. Connect to AWS EC2 Instances & Show Databases

### EC2-1 — MongoDB (`big25.expense`)
```bash
ssh -i ~/.ssh/mongodb_aws_key.pem ubuntu@<EC2-MONGO-IP>
```
```bash
mongosh --quiet --eval "show dbs"
mongosh --quiet --eval "db.getSiblingDB('big25').getCollectionNames()"
mongosh --quiet --eval "db.getSiblingDB('big25').expense.countDocuments()"
mongosh --quiet --eval "db.getSiblingDB('big25').expense.find().limit(3).toArray()"
```

### EC2-2 — MySQL (`big25.emp` & `big25.dept`)
```bash
ssh -i ~/.ssh/mysql_aws_key.pem ubuntu@<EC2-MYSQL-IP>
```
```bash
sudo mysql -e "SHOW DATABASES; USE big25; SHOW TABLES; SELECT * FROM dept; SELECT * FROM emp LIMIT 5;"
```

---

## 2. Start Local Services & Show Apache NiFi

```bash
# Local MySQL (Hive Metastore) + Hadoop (HDFS & YARN) + HiveServer2 + NiFi
sudo systemctl start mysql
su - hadoop -c "start-dfs.sh && start-yarn.sh"
nohup hiveserver2 > ~/hive/hiveserver2.log 2>&1 &
nifi.sh start
nifi.sh status
```

Open NiFi in browser:
- **URL:** `https://localhost:8443/nifi`
- **Login:** `admin` / `admin12345678`

---

## 3. Show Hadoop HDFS Folders Empty

```bash
# Clear previous run (if any) and verify all 3 target folders are empty
hdfs dfs -rm -f /user/big25/emp/* /user/big25/dept/* /user/big25/expense/* 2>/dev/null || true
hdfs dfs -ls -R /user/big25
```

---

## 4. Run the NiFi ETL Pipeline

In the NiFi UI (`https://localhost:8443/nifi`):
1. Ensure all `ConvertRecord`, `UpdateAttribute`, and `PutHDFS` processors are **Started** (green ▶).
2. Right-click each source processor and click **Run Once**:
   - `GetMongo` (`big25.expense`)
   - `ExecuteSQL` (`big25.emp`)
   - `ExecuteSQL` (`big25.dept`)

---

## 5. Show Hadoop HDFS Folders Full & Inspect JSON Content

```bash
hdfs dfs -ls -R /user/big25
hdfs dfs -cat /user/big25/dept/dept.json
hdfs dfs -cat /user/big25/emp/emp.json | head -n 3
hdfs dfs -cat /user/big25/expense/expense.json | head -n 3
```

---

## 6. Connect via Hive JDBC (`beeline`) & Show `big25` JSON Tables

```bash
# (First time / after changing schema) create/refresh tables & run all 3 queries:
beeline -u "jdbc:hive2://localhost:10000" -n hamza -f proj5/hive_analytics.hql

# Interactive Hive JDBC check:
beeline -u "jdbc:hive2://localhost:10000" -n hamza
```
Inside `beeline`:
```sql
SHOW DATABASES;
USE big25;
SHOW TABLES;
SHOW CREATE TABLE expense;
SELECT COUNT(*) FROM emp;
SELECT COUNT(*) FROM dept;
SELECT COUNT(*) FROM expense;
!quit
```

---

## 7. Launch & Open the Spring Boot Web Dashboard

```bash
java -jar proj5/hive-dashboard/target/hive-dashboard-1.0.0.jar
```
Open in browser: **`http://localhost:8090`**

- Displays live data from `big25` (`emp`, `dept`, `expense`), all **3 required HiveQL analytical queries** with **execution times**, individual & global **Replay** buttons, and a **Live HiveQL Workbench**.

---

## Shutdown After Demo

```bash
# Ctrl+C on the Spring Boot terminal, then:
nifi.sh stop
pkill -f HiveServer2
su - hadoop -c "stop-yarn.sh && stop-dfs.sh"
sudo systemctl stop mysql
```
