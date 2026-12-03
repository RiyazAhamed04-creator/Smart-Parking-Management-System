PARKING MANAGEMENT SYSTEM - LIVE DEMO
=====================================

Requirements:
1. JDK 17 or newer
2. MySQL Server
3. MySQL Connector/J (JDBC driver) JAR

STEP 1 - Create the database
Open MySQL Workbench (or MySQL command line) and run setup.sql.

STEP 2 - Set your MySQL password
Open DB.java. Change USER and PASSWORD to match your MySQL login.
Default in this project: user=root, password=password.
If your MySQL root account has no password, set PASSWORD = "".

STEP 3 - Add the JDBC driver
Download MySQL Connector/J from the official MySQL website.
In your IDE, add the downloaded mysql-connector-j JAR to the project's Libraries/Build Path.
In VS Code, you can compile with the JAR on the classpath.

STEP 4 - Run
Compile and run ParkingUI.java (with all Java files in the same source folder).
From a terminal, on Windows, if the JAR is in the same folder:
  javac -cp ".;mysql-connector-j-<version>.jar" *.java
  java -cp ".;mysql-connector-j-<version>.jar" ParkingUI

On macOS/Linux, replace ; with : in the classpath.

LIVE DEMO:
1. Enter vehicle number e.g. TS09AB1234
2. Choose Car or Bike and click Park Vehicle
3. A free matching slot is assigned and marked OCCUPIED.
4. Select the same vehicle number and click Exit & Pay.
5. The fee is calculated at Rs. 20 per started hour, the slot becomes FREE,
   and the ticket is saved in MySQL.
6. Click Refresh Dashboard to see slot status and today's report.

Note: The application uses real elapsed time. To demonstrate billing quickly,
park a vehicle, wait a little, and exit. The minimum charge is Rs. 20.
