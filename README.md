# Library Management System

A Java Swing desktop application for managing a library's books, members, and borrowing transactions. Built with a clean, modern UI following a professional design system.

## Features

- **Dashboard** - Overview with statistics (total books, active members, checked-out books, overdue items) and recent activity feed
- **Book Catalog** - Browse, search, filter, add, edit, and delete books with category and status filtering
- **Member Management** - Register, edit, and manage library members with auto-generated member IDs
- **Borrowing & Returns** - Process book issues and returns, view active borrowings, return history, and overdue queue

## Tech Stack

- **Java 17** with **Swing** for the GUI
- **SQLite** for the embedded database (via sqlite-jdbc)
- **FlatLaf** for modern Look & Feel
- **Maven** for build management

## Prerequisites

- Java 17 or higher
- Maven 3.6+

## Building & Running

```bash
# Build the project
mvn clean package

# Run the application
java -jar target/library-management-system-1.0-SNAPSHOT.jar
```

Or run directly with Maven:

```bash
mvn compile exec:java -Dexec.mainClass="com.lms.Main"
```

## Database

The application uses SQLite and automatically creates a `library.db` file in the working directory on first run. Sample data is seeded automatically if the database is empty.

## Screenshots

The UI follows a clean, professional design with:
- Left sidebar navigation with active state indicators
- Statistics cards with color-coded metrics
- Styled data tables with status badges
- Modal dialogs for CRUD operations
