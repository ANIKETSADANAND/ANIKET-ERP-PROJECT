# **Working app — “How to run” + credentials**

## 

1. ## Prerequisites:



* **JDK 17 installed and JAVA\_HOME set.**



* **MySQL running with two databases: erp\_auth and erp\_main.**



* **Maven 3.x installed and on PATH.**



* **Project root folder (contains pom.xml and src/).**



* **VS Code (optional) — terminal works fine (PowerShell / cmd / bash)**

## 

## **2.How to build \& run (commands from project root):**



* ##### **Build: mvn -q clean package**

###### 

* ###### **Run using exec plugin (recommended): mvn -q exec:java "-Dexec.mainClass=edu.univ.erp.Main"**



* ###### **classpath method (if exec plugin problematic)**
* 
**###### mvn dependency:copy-dependencies -DoutputDirectory=target/dependency**

###### **java -cp "target/classes:target/dependency/\*" edu.univ.erp.Main**





#### **3.Default application.properties (place under src/main/resources/application.properties):**

###### 

###### **erp.auth.jdbcUrl=jdbc:mysql://127.0.0.1:3306/erp\_auth?serverTimezone=UTC\&useSSL=false**

###### **erp.main.jdbcUrl=jdbc:mysql://127.0.0.1:3306/erp\_main?serverTimezone=UTC\&useSSL=false**

###### **erp.db.user=erp\_user\_here**

###### **erp.db.password=erp\_password\_here**

###### 

###### 

###### **Replace erp\_user\_here / erp\_password\_here with your MySQL user that can access both DBs.**





#### **4.Login credentials (demo seed below seeds these)**



###### **Admin: admin1 / admin123**

###### 

###### **Instructor: inst1 / inst123**

###### 

###### **Student A: stu1 / stu123**

###### 

###### **Student B: stu2 / stu123**

###### 

###### **(If you used different usernames when seeding, use those.)**





#### **5.Quick verification**

###### 

* ###### **Start MySQL.**

###### 

* ###### **Ensure erp\_auth and erp\_main exist and have tables (seed SQL below).**

###### 

* ###### **Build and run app as above.**

###### 

* ###### **Login via GUI (or TestLogin CLI) using admin1/admin123, verify Admin dashboard opens; try inst1 and stu1.**
