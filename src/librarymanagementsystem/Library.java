
package librarymanagementsystem;

import java.time.LocalDate;
import java.util.LinkedList;
import java.util.List;
import java.io.*;

// USER DEFINED EXCEPTIONS 

// exception thrown if a given book does not exist in the list
class BookNotFoundException extends Exception {
    public BookNotFoundException(String message) {
        super(message);
    }
}

// exception thrown if a book has been borrowed, and there's an attempt to borrow it 
//   by someone else
class BookUnavailableException extends Exception {
	public BookUnavailableException(String message) {
		super(message);
	}
}

// exception thrown if a user does not exist in the list
class UserNotFoundException extends Exception {
	public UserNotFoundException(String message) {
		super(message);
	}
}

class DuplicateISBNException extends Exception {
	public DuplicateISBNException(String message) {
		super(message);
	}
}

// LIBRARY CLASS

// public class, used to manage the books and users of a library, facilitating
//   library management, borrowing/returning of books, and report generation
public class Library {
	private static int userCounter = 1000; // used to generate user id
	private List<Book> books;
    private List<User> users;

	// constructor
	public Library() {
		books = new LinkedList<>();
		users = new LinkedList<>();

		loadBooksFromFile(); 
		loadUsersFromFile();
		syncUserCounter();
	}
	
	// generate ID, based on number of existing users
    public static String generateUserID() {
        userCounter++;
        return "u" + userCounter; 
    }

	// used to generate unique ID's for each new user upon each run of the program
	private void syncUserCounter() {
		int maxID = 1000; // since userCounter = 1000 at the beginning
	
		for (User user : users) {	// iterates through existing users to get highest ID
			String id = user.getUserID();
			String numericPart = id.replaceAll("[^0-9]", ""); // remove "u"
	
			if (!numericPart.isEmpty()) {
				int number = Integer.parseInt(numericPart);	// change to an int
				if (number > maxID) {
					maxID = number;	// get the largest id in the list
				}
			}
		}
	
		userCounter = maxID;	// update usercounter
	}

	// BOOK MANAGEMENT
	
	// method to add a book to the library
	public void addBook(Book book) { 
		books.add(book);	
		saveBooksToFile();
	}

	// method to update a book's: title, author, ISBN, or genre
	public void updateBook(int choice, String isbn, String newProperty) throws BookNotFoundException, DuplicateISBNException { 
		for (Book book : books) {	// loops books list until matching isbn is found
			if (book.getISBN().equals(isbn)) {
				if (choice == 1) {
					book.setTitle(newProperty);
				} else if (choice == 2) {
					book.setAuthor(newProperty);
				} else if (choice == 3) {
					book.setGenre(newProperty);
				} else {
					if (isbnExists(newProperty)) {
						throw new DuplicateISBNException("This ISBN already exists.");
					} else {
						book.setISBN(newProperty);
					}
				}

				saveBooksToFile();	// update books file with new properties
				return;
			}
		}

		throw new BookNotFoundException("This book is not found in our Library.");	// if book wasn't found
	}

	// method to check if an isbn already exists in the library
	public boolean isbnExists(String isbn) {
		for (Book book : books) {
			if (book.getISBN().equals(isbn)) {
				return true;
			}
		}

		return false;
	}

	// method to remove book from the library
	public void removeBook(String title, String author) throws BookNotFoundException, BookUnavailableException { 
		for (Book book : books) {	// loops books list until matching title and author name is found
			if (book.getTitle().equals(title) && book.getAuthor().equals(author)) {
				if (book.isAvail()) {
					books.remove(book);
					saveBooksToFile();		// update book list file
				} else {		// cannot remove book if it has already been checked out
					throw new BookUnavailableException("This book has been checked out. Cannot be removed.");
				}
				return;
			}
		}

		throw new BookNotFoundException("This book is not found in our Library.");	// if book wasn't found
	}

	// method overloading: also method to remove book from library, this time using isbn to do so
	public void removeBook(String isbn) throws BookNotFoundException, BookUnavailableException {
		for (Book book : books) {	// loops books list until matching isbn is found
			if (book.getISBN().equals(isbn)) {
				if (book.isAvail()) {
					books.remove(book);
					saveBooksToFile();	// update book list file
				} else {		// cannot remove book if it is being checked out
					throw new BookUnavailableException("This book has been checked out. Cannot be removed.");
				}
				return;
			}
		}

		throw new BookNotFoundException("This book is not found in our Library."); // if book wasn't found
	}
	
	// method used to search for list of books that match either: title, author, or genre
	//  returns the list of books that match those properties
	public List<Book> searchBook(int choice, String property) throws BookNotFoundException {
		List<Book> matches = new LinkedList<>();	// list of books that match title/id/author/isbn

		if (choice == 1) {		// title
			for (Book book : books) {
				if (book.getTitle().equals(property)) {
					matches.add(book);
				}
			}
		} else if (choice == 2) { 	// author
			for (Book book : books) {
				if (book.getAuthor().equals(property)) {
					matches.add(book);
				}
			}
		} else if (choice == 3) {	// genre
			for (Book book : books) {
				if (book.getGenre().equals(property)) {
					matches.add(book);
				}
			}
		}
			
		if (matches.isEmpty()) {	// no matching books found in list
			throw new BookNotFoundException("No books found that matches: " + property);
		} else {
			return matches;
		}
	}

	// method overloading: returns the single book matching the given ISBN
	public Book searchBook(String ISBN) throws BookNotFoundException {
		for (Book book : books) {
			if (book.getISBN().equals(ISBN)) {
				return book;
			}
		}

		throw new BookNotFoundException("No books found that matches: " + ISBN);	// book not found in list
	}
	
	// method that allows users to check out (borrow) a book from the library, using title and author to 
	//  search for the book
	public void checkoutBook(String id, String title, String author) 
						throws BookNotFoundException, UserNotFoundException, BookUnavailableException {

		User usr = findUserByID(id);	// get's user's ID to know who wants to borrow the book
		if (usr == null) {
			throw new UserNotFoundException("This user does not exist.");	// user not found in list
		}

		for (Book book : books) {	// loops book list until matching title and author are found
			if (book.getTitle().equals(title) && book.getAuthor().equals(author)) {
				if (book.isAvail()) {	// if book has not been borrowed yet, this user can borrow it
					book.markAsBorrowed();	
					usr.addBorrowedBook(book);	// add to user's booksBorrowed list

					saveBooksToFile();	// update both user and book files
					saveUsersToFile();
				} else {
					throw new BookUnavailableException("This book is currently checked out.");	// book was unavailable
				}
				return;
			}
		}

		throw new BookNotFoundException("This book is not found in our Library."); // book does not exist 
	}
	
	// method that allows a user to return a book they have borrowed
	public void returnBook(String id, String title, String author) throws BookNotFoundException, UserNotFoundException {
		User usr = findUserByID(id);	// checks uid to make sure user exists
		if (usr == null) {
			throw new UserNotFoundException("This user does not exist.");
		}

		for (Book book : usr.getBooksBorrowed()) {	// loops user's borrowed books until title and author matches
			if (book.getTitle().equals(title) && book.getAuthor().equals(author)) {
				book.markAsReturned();
				usr.removeBorrowedBook(book);

				saveBooksToFile();	// update user and book files
				saveUsersToFile();

				return;
			}
		}

		throw new BookNotFoundException("This book has not been borrowed by this user.");	// book did not exist in usr's list
	}

	// USER MANAGEMENT

	// method to add user to management system
	public void addUser(User usr) {
		users.add(usr);
		saveUsersToFile();	// update user file
	}
	
	// method to find user using their given uid
	public User findUserByID(String userID) {
		for (User user : users) {	// loops through user list to get matching uid
			if (user.getUserID().equals(userID)) {
				return user;
			}
		}

		return null;	// no user found
	}
	
	// FILE HANDLING

	// method to load books list in from "books_report.txt" on instantiation of Library
	public void loadBooksFromFile() {
		try (BufferedReader reader = new BufferedReader(new FileReader("comp2120FinalProject/books_report.txt"))) {	// open file for reading
			String line;
	
			while ((line = reader.readLine()) != null) {	// reads in each line
				String[] parts = line.split("\\|");	// each property split by '|' placed in array
	
				String title = parts[0];
				String author = parts[1];
				String genre = parts[2];
				String isbn = parts[3];
				boolean isAvail = Boolean.parseBoolean(parts[4]);
				LocalDate dueDate = parts[5].equals("null") ? null : LocalDate.parse(parts[5]);
	
				books.add(new Book(title, author, genre, isbn, isAvail, dueDate));	// add new book to books list
			}
		} catch (IOException e) {
			System.out.println("Error reading from books file.");	// error with file handling
		}
	}

	// method to load books list in from "users_report.txt" on instantiation of Library
	public void loadUsersFromFile() {
		try (BufferedReader reader = new BufferedReader(new FileReader("comp2120FinalProject/users_report.txt"))) { // open file for reading
			String line;
	
			while ((line = reader.readLine()) != null) {
				String[] parts = line.split("\\|");
	
				String userID = parts[0];
				String name = parts[1];
				String role = parts[2];

				User user;
	
				if (role.equals("Member")) {	// gets whether user is Member or Librarian
					user = new Member(userID, name);	// create new Member
				} else {		
					user = new Librarian(userID, name);	// create new Librarian
				}

				if (parts.length > 3 && !parts[3].isEmpty()) {	// for booksBorrowed list generation
					String[] borrowedBookISBNs = parts[3].split(",");

					for (String bookISBN : borrowedBookISBNs) {	// loop ISBN's in the file
						try {
							Book borrowedBook = searchBook(bookISBN);	// search book using ISBN, then add to user's booksBorrowed list
							user.addBorrowedBook(borrowedBook);
						} catch (BookNotFoundException e) {
							System.out.println("Book not found");	// if book wasn't found, print this
						}
					}
				}
				users.add(user);		// add user to user list of library
			}
		} catch (IOException e) {
			System.out.println("Error reading from users file.");	// error file handling
		}
	}

	// method used to save books list to file, upon adding, removing, updating, borrowing or returning
	public void saveBooksToFile() {
		String bookFile = "comp2120FinalProject/books_report.txt";
		try (PrintWriter writer = new PrintWriter(new FileWriter(bookFile))) { // open file for writing

			for (Book b : books) {		// loop through linked list and format using "|" to separate properties
				writer.println(
					b.getTitle() + "|" +
					b.getAuthor() + "|" +
					b.getGenre() + "|" +
					b.getISBN() + "|" +
					b.isAvail() + "|" +
					(b.getDueDate() == null ? "null" : b.getDueDate().toString()) // prints null if book is available, else prints duedate
				);
			}

       		// System.out.println("Report saved to " + bookFile); 	// for testing purposes

    	} catch (IOException e) {
        	System.out.println("Error saving report: " + e.getMessage());	// error file handling
    	}
	}
	
	// method used to save users list to file, upon adding new users, or borrowing or returning books
	public void saveUsersToFile() {
		String userFile = "comp2120FinalProject/users_report.txt";
		try (PrintWriter writer = new PrintWriter(new FileWriter(userFile))) { // open file for writing

			for (User u : users) {	// loop through linked list and format using "|" to separate properties
				StringBuilder borrowedList = new StringBuilder();

				for (Book b : u.getBooksBorrowed()) {	// loop through user's books borrowed list
					borrowedList.append(b.getISBN()).append(",");	// add the ISBN of that book to the stringbuilder
				}

				String borrowedBooks = borrowedList.length() > 0
						? borrowedList.substring(0, borrowedList.length() - 1)
						: "";	//if they do have books borrowed, then build a list of ISBN's, otherwise string is empty

				String role = (u instanceof Librarian) ? "Librarian" : "Member"; // determine role

				writer.println(	// write everything to file
					u.getUserID() + "|" +
					u.getName() + "|" +
					role + "|" +
					borrowedBooks
				);
			}

			// System.out.println("Report saved to " + userFile); 		// used for testing

		} catch (IOException e) {
			System.out.println("Error saving report: " + e.getMessage());	// error file handling
		}
	}

	// method used to save list of overdue books to file overduebooks_report.txt
	public void saveOverdueBooksReport() {
		
		// name of the file where the overdue report will be saved
		String fileName = "comp2120FinalProject/overduebooks_report.txt";
		
		// create a writer that writes directly into the report file
		try(PrintWriter writer = new PrintWriter(new FileWriter(fileName))) {
		
			//header of the report
			writer.println("==================================================");
			writer.println("            ALL OVERDUE BOOKS REPORT              ");
			writer.println("==================================================");

			boolean foundAnyOverdue = false;     //tracks if any overdue book exists(at least one)
			LocalDate today = LocalDate.now();     //today'a date to check

			// a loop which goes through every user in the system
			for (User usr : users) {
				// skip the users that don't have any brrowed books
				if (usr.getBooksBorrowed() == null || usr.getBooksBorrowed().isEmpty()) {
					continue;
				}

				// check all borrowed books for overdue status-
				for (Book book : usr.getBooksBorrowed()) {

					//condition of overdue: it has a overdue date && that date is before today
					if (book.getDueDate() != null && book.getDueDate().isBefore(today)) {

						//wirte overdue books details into the report file
						writer.println("User ID:     " + usr.getUserID());
						writer.println("User Name:   " + usr.getName());
						writer.println("Book Title:  " + book.getTitle());
						writer.println("Author:      " + book.getAuthor());
						writer.println("ISBN:        " + book.getISBN());
						writer.println("Due Date:    " + book.getDueDate());
						writer.println("--------------------------------------------------");
						foundAnyOverdue = true;
					}	
				}
			}

			//if there is no overdue book
			if (!foundAnyOverdue) {
				writer.println("No overdue books found across all users.");
				writer.println("--------------------------------------------------");
			}

			//System.out.println("Overdue books report saved to " + fileName); // for testing
		
		
		} catch (IOException e){
			//if the file cannot be written, give an error
			System.out.println("Error saving overdue report: " + e.getMessage());
		}
	}

	// generate report (print every book that is in the library)
	public void listAllBooks() {	
		
		//if the library has no book
		if (books.isEmpty()) {
			System.out.println("No books currently in the library.");
		}
		
		//total number of books
		System.out.println("--- All Books: " + books.size() + " ---");
		
		//print each book
		for (Book b : books){
			System.out.println(b);
			System.out.println("---");
		}
	}

	//print every user registered in system
	public void listAllUsers() {

		//if there is no user
		if (users.isEmpty()) {
			System.out.println("No users currently in the library.");
		}

		//number of users
		System.out.println("--- All Users: " + users.size() + "  ---");
		
		//print each user
		for (User usr : users ){
			System.out.println(usr);
			System.out.println("---");
		}
	}
	
	//print all the borrowed books
	public void listBorrowedBooksByUser(String userID) throws UserNotFoundException {
		
		//finding user by id 
		User usr = findUserByID(userID);
		
		//if there is no user, throw an exception
		if (usr == null) {
			throw new UserNotFoundException("This user does not exist.");
		}
		
		//get the list of books the user has borrowed
		List<Book> borrowed = usr.getBooksBorrowed();

		//if user has borrowed nothing
		if (borrowed.isEmpty()) {
			System.out.println("This user has not borrowed any books.");
			return;
		}
		
		//header
		System.out.println("--- Books borrowed by " + usr.getName() + " (" + usr.getUserID() + "): ---");
		
		//print each borrowed book
		for (Book b : borrowed) {
			System.out.println(b);
			System.out.println("---");
		}
	}
}