package librarymanagementsystem;

import java.time.LocalDate;

public class Book {
	//attributes of book
	private String title;
	private String author;
	private String genre;
	private String ISBN;
	private Boolean isAvail;
	private LocalDate dueDate;
	
	//4-attribute constructor: used for adding a new book (from librarian)
	public Book(String title, String author, String genre, String ISBN) {
		this.title = title;
		this.author = author;
		this.genre = genre;
		this.ISBN = ISBN;
		this.isAvail = true;	
		this.dueDate = null;
	}

	//6-attribute constructor: used for initializing an already existing book (from file)
	public Book(String title, String author, String genre, String ISBN, boolean isAvail, LocalDate dueDate) {
		this.title = title;
		this.author = author;
		this.genre = genre;
		this.ISBN = ISBN;
		this.isAvail = isAvail;	
		this.dueDate = dueDate;
	}
	
	//setters for all private fields
	public void setTitle(String title) { this.title = title; }
	
	public void setAuthor(String author) { this.author = author; }
	
	public void setGenre(String genre) { this.genre = genre; }
	
	public void setISBN(String ISBN) { this.ISBN = ISBN; }

	public void setAvail(boolean isAvail) { this.isAvail = isAvail; }

	public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
	
	//getters for all private fields
	public String getTitle() { return title; }
	
	public String getAuthor() { return author; }
	
	public String getGenre() { return genre; }
	
	public String getISBN() { return ISBN; }

	public Boolean isAvail() { return isAvail; }
	
	public LocalDate getDueDate() { return dueDate; }

	// Method to Borrow  a book 
	public void markAsBorrowed() {
        	this.isAvail = false;
        	this.dueDate = LocalDate.now().plusDays(14);	// sets due date to 2 weeks from now
        }
	//Method to return a borrowed book
    public void markAsReturned() {
        	this.isAvail = true;
        	this.dueDate = null;
    }

	//Method that prints the book's info
	@Override
	public String toString() {
        	if (isAvail) {	// do not include due date if the book hasn't been borrowed
        	    return "Title: " + title +
                  	   "\nAuthor: " + author +
                	   "\nGenre: " + genre +
                	   "\nISBN: " + ISBN +
                	   "\nStatus: Available";
	  	 } else {
        	    return "Title: " + title +
               		    "\nAuthor: " + author +
                	    "\nGenre: " + genre +
               		    "\nISBN: " + ISBN +
     			        "\nStatus: Borrowed" +
                	    "\nDue Date: " + dueDate;
     	  	 }
	}
}