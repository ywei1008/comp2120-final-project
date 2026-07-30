package librarymanagementsystem;

import java.util.ArrayList;
import java.util.List;

// User Superclass - represents a user in the library management system
public class User {
	private String userID;
	private String name;
	private List<Book> booksBorrowed;

	// Constructor 
	public User (String userID, String name) {
		this.userID = userID;
		this.name = name;
		booksBorrowed = new ArrayList<>();	// empty ready to use list 
	}
	
	// Getters for the private fields
	public String getUserID() { return userID; }
	
	public String getName() { return name; }

    public List<Book> getBooksBorrowed() {
        return booksBorrowed;
    }
	
	// Setters for the private fields
	public void setUserID(String userID) { this.userID = userID; }
	
	public void setName(String name) { this.name = name; }

	// Method to add a book to user's list of borrowed books
	public void addBorrowedBook(Book b) {
		booksBorrowed.add(b);
	}

	// Method to remove a book from user's list of borrowed books
	public void removeBorrowedBook(Book b) {
		booksBorrowed.remove(b);
	}

	// Printing a user's borrowed books list (format: Name of user, UserID, and the list of borrowed books' isbns)
	@Override
	public String toString() { 
		if (booksBorrowed.isEmpty()) { //Checking first if the user has borrowed any books, if not it will only print the user's info
			return "Name: " + this.getName() + "\nUserID: " + this.getUserID(); 
		} else {
			StringBuilder sb = new StringBuilder(); //building a dynamic string inside a loop
			for (int i = 0; i < booksBorrowed.size(); i++) {
				//writes the book's borrowed isbn to the list of user's borrowed books at each index
				sb.append(booksBorrowed.get(i).getISBN());

				if (i < booksBorrowed.size() - 1) {
					sb.append(", ");	// skip for last item
				}
			}

			return "Name: " + this.getName() + "\nUserID: " + this.getUserID() 
					+ "\nBooks borrowed (ISBN): " + sb;
		}
	}
}

//Subclass: Librarian 
class Librarian extends User {
	public Librarian (String userID, String name) {
		super(userID, name);
	}
}

//Subclass: Member
class Member extends User {
	public Member (String userID, String name) {
		super(userID, name);
	}
}