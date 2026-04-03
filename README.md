# 💰 Expense Tracker

A secure desktop budget management application built with **Java Swing**, **MySQL**, and **OOP design principles**.

---

## 🚀 Features

- 🔐 **Secure Authentication** — SHA-256 hashed passwords, register/login system
- 💸 **Expense & Income Management** — Full CRUD with category tagging
- 🏷️ **Category Manager** — Custom income/expense categories with defaults seeded on first login
- 🎯 **Budget Tracking** — Set monthly limits per category with over-budget alerts
- 📈 **Monthly Reports** — Income vs expense breakdown by category
- 📊 **Dashboard Overview** — Summary cards + recent transactions at a glance

---

## 🛠️ Tech Stack

| Layer     | Technology              |
|-----------|-------------------------|
| Frontend  | Java Swing (Nimbus L&F) |
| Backend   | Java 17+, OOP patterns  |
| Database  | MySQL 8+                |
| Security  | SHA-256 password hashing|

---

## 📁 Project Structure

```
ExpenseTracker/
├── src/com/expensetracker/
│   ├── Main.java
│   ├── model/          # User, Expense, Category, Budget
│   ├── db/             # DBConnection, UserDAO, ExpenseDAO, CategoryDAO, BudgetDAO
│   ├── ui/             # LoginFrame, DashboardFrame, OverviewPanel,
│   │                   # ExpensePanel, CategoryPanel, BudgetPanel, ReportPanel
│   └── util/           # UITheme, PasswordUtil
├── database/
│   └── schema.sql
├── lib/
│   └── mysql-connector-j-*.jar   ← place here
├── .gitignore
└── README.md
```

---

## ⚙️ Setup Instructions

### 1. Database Setup
```sql
-- Run in MySQL Workbench or CLI
source database/schema.sql
```

### 2. MySQL Connector
Download [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) and place the `.jar` in the `lib/` folder.

### 3. Configure DB Credentials
Edit `src/com/expensetracker/db/DBConnection.java`:
```java
private static final String USER     = "root";      // your MySQL username
private static final String PASSWORD = "";           // your MySQL password
```

### 4. Compile & Run

**Using terminal:**
```bash
# Compile
javac -cp "lib/*" -d bin -sourcepath src src/com/expensetracker/Main.java

# Run
java -cp "bin;lib/*" com.expensetracker.Main
```

**Using IntelliJ IDEA:**
1. Open project → Mark `src` as Sources Root
2. Add `lib/mysql-connector-j-*.jar` to Project Libraries
3. Run `Main.java`

---

## 🎨 UI Design

- Clean, professional color scheme (Blue `#0066CC` + Teal `#00B894`)
- Sidebar navigation with hover effects
- Responsive card-based layout
- Color-coded income (green) vs expense (red) indicators

---

## 🏗️ OOP Design

- **Encapsulation** — All model fields private with getters/setters
- **Inheritance** — Panels extend `JPanel` for reusable UI components
- **Abstraction** — DAO layer abstracts all SQL from UI
- **Separation of Concerns** — Model / DAO / UI / Util layers

---

## 📸 Screens

| Screen | Description |
|--------|-------------|
| Login / Register | Secure auth with validation |
| Dashboard | Monthly summary + recent transactions |
| Expenses | Add/Edit/Delete income & expenses |
| Categories | Manage custom categories |
| Budgets | Set monthly limits with status tracking |
| Reports | Category-wise monthly breakdown |

---

## 👨‍💻 Author

Built as a portfolio project demonstrating Java Swing, SQL, and OOP design patterns.
