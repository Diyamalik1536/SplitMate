# SplitMate – Group Budget Planner

SplitMate is a console-based Java application that helps groups manage shared expenses, track budgets, split bills and settle outstanding balances. It is designed for trips, college events and other group activities where multiple people contribute towards common expenses.

The application uses JDBC to store and retrieve data from MySQL and follows a layered architecture to keep business logic separate from database operations.

## Features

| Module | Functionality | Menu options |
| --- | --- | --- |
| Group management | Create groups, view groups and update budgets | 1–3 |
| Expense management | Add, view, update and delete expenses | 4–7 |
| Basic expense splitting | Calculate equal shares | 8 |
| Budget tracking | Budget summary, alerts and category reports | 9–11 |
| User management | Add users, view users and search by ID | 12–14 |
| Group membership | Add/remove members, view members and complete group details | 15–18 |
| Advanced splitting | Automatic equal, unequal and percentage-based splits; view saved shares | 19–22 |
| Settlement management | Individual balances, who owes whom, record payments and settlement history | 23–26 |
| Financial reports | Member-wise, date-wise and highest-category reports; CSV export; threaded report generation | 27–31 |
| Exit | Close the application | 32 |

## Technology Stack

- Java 24
- MySQL
- JDBC (MySQL Connector/J 9.4.0)
- Apache Maven
- Git and GitHub
- Command-line interface

## Project Structure

```text
SplitMate/
├── database/
│   └── schema.sql
├── src/
│   ├── main/java/com/splitmate/
│   │   ├── Main.java
│   │   ├── ConsoleMenu.java
│   │   ├── dao/
│   │   ├── db/
│   │   ├── demo/
│   │   ├── exception/
│   │   ├── model/
│   │   ├── service/
│   │   └── split/
│   └── test/java/com/splitmate/
├── pom.xml
├── .gitignore
└── README.md
```

### Application Architecture

```text
User → Main / ConsoleMenu → Service → DAO → JDBC → MySQL
                              ↓
                       Split strategies
```

- **Model:** Represents groups, users, expenses, splits, balances and settlements.
- **DAO:** Performs database queries and updates using JDBC.
- **Service:** Handles business rules, calculations and validations.
- **Split:** Implements different expense-splitting strategies through a common interface.
- **DB:** Manages database connections.
- **Exception:** Contains custom exception handling for settlement validation.

## Installation and Setup

### Prerequisites

Install JDK 24, Maven and MySQL Server. Ensure Java and Maven are available in the terminal:

```powershell
java -version
mvn -version
```

### 1. Open the project

Clone this repository using its GitHub clone URL, or download and extract the repository. Open a terminal in the project root (the folder containing `pom.xml`).

### 2. Set up MySQL

Start MySQL Server and execute `database/schema.sql` using MySQL Workbench or the MySQL command-line client.

The application connects to:

```text
Database: splitmate_db
URL: jdbc:mysql://localhost:3306/splitmate_db
Username: root
```

If your MySQL username or port differs, update `src/main/java/com/splitmate/db/DBConnection.java` accordingly.

The complete database requires the following tables:

| Table | Purpose |
| --- | --- |
| `groups` | Group details and budgets |
| `users` | User details |
| `group_members` | Group membership relationships |
| `expenses` | Expense details and payer information |
| `expense_splits` | Individual expense shares and split types |
| `settlements` | Payments between group members |

**Schema compatibility:** Verify that the schema includes the `settlements` table (including `settlement_date`), the `expenses.expense_date` column and sufficient decimal precision for split percentages. The earlier repository snapshot does not contain all of these requirements. Use the latest complete schema before running advanced features on a fresh database. Do not reset an existing working database.

### 3. Compile and copy dependencies

Run these commands in PowerShell:

```powershell
mvn clean compile
mvn dependency:copy-dependencies
```

### 4. Run the application

```powershell
java -cp ".\target\classes;.\target\dependency\*" com.splitmate.Main
```

Enter your MySQL password when prompted. The menu will appear after password entry. In the current Scanner-based version, the password is visible while typing; avoid exposing it during demonstrations.

For subsequent runs, use the same Java command. If source code changes, run `mvn compile` first. Copy dependencies again if the `target` folder has been cleaned or dependencies have changed.

## Example Workflow

1. Create a group and add two users.
2. Add both users as group members.
3. Record an expense of Rs. 900 paid by the first member.
4. Use options 19–21 to calculate and save different splits.
5. Use option 22 to view the latest saved split.
6. Calculate balances and determine who owes whom using options 23 and 24.
7. Record a settlement and view its history using options 25 and 26.
8. Generate or export reports using options 27–31.

### Sample Expense Splitting

| Split type | Member A | Member B | Total |
| --- | ---: | ---: | ---: |
| Equal | Rs. 450 | Rs. 450 | Rs. 900 |
| Unequal | Rs. 600 | Rs. 300 | Rs. 900 |
| Percentage (70:30) | Rs. 630 | Rs. 270 | Rs. 900 |

If Member A paid the full expense and the percentage split is saved, Member B owes Member A Rs. 270, assuming no other expenses or settlements exist.

Saving a new split replaces the previous split for the same expense.

## Java Concepts Implemented

- Object-oriented programming: classes, objects, encapsulation and abstraction.
- Interfaces and polymorphism: `SplitStrategy` with equal, unequal and percentage implementations.
- Collections: lists, maps and sets for managing members and financial data.
- `BigDecimal`: precise decimal calculations and controlled rounding for monetary values.
- JDBC: database connections, prepared statements and result sets.
- Transactions: commit and rollback while replacing saved expense splits.
- Exception handling: invalid input, SQL errors and custom settlement exceptions.
- Date handling: `LocalDate` for date-range reports.
- File handling: `FileWriter`, `FileReader` and `BufferedReader` for CSV reports.
- Multithreading: `Runnable`, `Thread.start()` and `Thread.join()` for report generation in a worker thread. Reports execute sequentially within that thread.
- Try-with-resources: automatic closing of database and file resources.

## Testing and Validation

The repository includes standalone test programs under `src/test/java/com/splitmate/`, covering budget, expense, user and equal-split functionality. These are not a JUnit test suite; review their data requirements before running them against a database.

Suggested manual test cases:

| Test | Expected behaviour |
| --- | --- |
| Equal split of Rs. 900 between two members | Rs. 450 each |
| Unequal split of Rs. 600 and Rs. 300 | Accepted |
| Unequal shares that do not total Rs. 900 | Rejected |
| Percentage split of 70% and 30% | Rs. 630 and Rs. 270 |
| Percentages that do not total 100% | Rejected |
| View saved split | Latest saved shares displayed |
| Settlement to the same user | Rejected |
| Negative settlement amount | Rejected |
| Start date after end date | Validation message |
| Invalid numeric input | Validation message |
| CSV export for a valid group | CSV file generated |
| Threaded report generation | Reports finish before the menu returns |

## CSV Export

Option 30 generates `FinancialReport_Group_<groupId>.csv` in the current working directory. It contains expense ID, member, description, category, amount and date. The file can be opened in Excel or another spreadsheet application.

## Team Contributions

| Team member | Contribution |
| --- | --- |
| Diya Malik (Team Leader) | Group management, group membership, application entry point, menu integration and coordination |
| Dhani | Expense management and advanced expense-splitting strategies |
| Pranjal | User and settlement management, balance calculation and settlement history (confirm allocation with team) |
| Gitanshi | Budget tracking, financial reports, CSV export and multithreading |

## Academic Information

Developed as a Java academic project at Chitkara University, Punjab.

SplitMate demonstrates the practical application of Java programming, relational databases and software design concepts to a real-world group expense management problem.
