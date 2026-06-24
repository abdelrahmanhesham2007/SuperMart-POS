SuperMart POS - Run Instructions
==================================
REQUIREMENTS: Java 11 or newer

TO RUN THE JAR:
  java -jar SuperMartPOS.jar

TO COMPILE FROM SOURCE:
  java --add-modules jdk.compiler Compiler.java
  java -cp out Main

FILES:
  Main.java         - Window, tabs, app entry point
  Store.java        - All file read/write (data layer)
  Item.java         - Item data class
  DashboardTab.java - KPI cards + bar chart
  InventoryTab.java - View/add/edit items
  CheckoutTab.java  - Cart, receipt, tax calculation
  RestockTab.java   - Increase stock levels

DATA: Stored in ~/.pos/ as CSV files 
  items.csv  - product catalog
  sales.csv  - all transactions
