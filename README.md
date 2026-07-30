# CLI-Based Library Management System

A Java command-line Library Management System that allows users to manage books, users, borrowing, returns, and reports.

## Features

- Register users as either Librarians or Members
- Add, update, remove, and search for books
- Check out and return books
- Generate reports for:
  - all books
  - all users
  - books borrowed by a specific user
  - overdue books
- File persistence using:
  - `users_report.txt`
  - `books_report.txt`
- Background overdue report generation using multithreading

## OOP Concepts Used

- Classes and objects
- Encapsulation
- Inheritance
- Polymorphism
- Method overloading
- Exception handling

## Source Files

- `LMS.java` — main menu and user interaction
- `Library.java` — core library logic and file handling
- `Book.java` — book model
- `User.java` — user model and subclasses

## Data Files

- `users_report.txt` — stores saved user data
- `books_report.txt` — stores saved book data

## How to Run

1. Open the project in a Java IDE or terminal.
2. Compile the source files.
3. Run `LMS.java`.
4. Use the menu to interact with the system.

## Notes

- Librarians have permission to add, update, and remove books.
- Members can borrow and return books.
- Data is saved to text files so that the system can reload previous records when restarted.
- A background daemon thread is used to generate overdue book reports automatically.

## Author

Your Name Here
