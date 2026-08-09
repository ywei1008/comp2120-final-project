package librarymanagementsystem;

import java.util.InputMismatchException;
import java.util.List;
import java.util.Scanner;

// public class: used to display menu and handle user interaction with Library management system
public class LMS {
	public static void main(String[] args) {

        //Create the main Library object that store all book and users
		Library lib = new Library();

        //scan for user input
        Scanner scanner = new Scanner(System.in);
        
        //Background thread that automaticlly saves overdue book reports every 30 seconds(in real time it would not be 30 sec!)
        Thread reportThread = new Thread(() -> {
            while (true) {
                try {
                    lib.saveOverdueBooksReport();  //generate overdue report
                    Thread.sleep(30000);    //wait 30 sec
                } catch (InterruptedException e) {
                    break;   //stop thread if interrupted
                }
            }
        });

        reportThread.setDaemon(true);   //deamon thread : ends when program ends - low priority thread 
        reportThread.start();    //start background reporting

		int choice = 0;

        System.out.println("=== Welcome to the Library Management System ===");
        
        // main menu loop (running until exit)
        do {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Register User");
            System.out.println("2. Add Book");
            System.out.println("3. Update Book");
            System.out.println("4. Remove Book");
            System.out.println("5. Search Book");
			System.out.println("6. Checkout Book");
			System.out.println("7. Return Book");
			System.out.println("8. Generate Report");
            System.out.println("9. Exit");
			
            System.out.print("Choose an option (1-9): ");

            try{
                choice = scanner.nextInt();
			    scanner.nextLine();  

                switch (choice) {
                    case 1:                 // Case 1: registering a user
                        System.out.println("\n--- Register New User ---");
                        System.out.print("Please enter your name: "); 
                        String name = scanner.nextLine();
                        String id = lib.generateUserID();  //generate unique user ID  

                        int usrType;    // will be used to store whether user is librarian or member
                        System.out.println("\n--- Choose if user is 1 or 2: ---");

                        do {    // loops until user is valid
                            System.out.println("1. Librarian");
                            System.out.println("2. Member");
                            usrType = scanner.nextInt();
                            scanner.nextLine(); 

                            if (usrType == 1) {
                                Librarian libUsr = new Librarian(id, name);
                                lib.addUser(libUsr);
                                System.out.println("--- Librarian added ---");
                                System.out.println(libUsr);

                            } else if (usrType == 2) {
                                Member memUsr = new Member(id, name);
                                lib.addUser(memUsr);
                                System.out.println("--- Member added ---");
                                System.out.println(memUsr);
                            } else {
                                System.out.println("Invalid number. Type 1 or 2:");
                            }
                        } while (usrType != 1 && usrType != 2);

                        break;

                    case 2:                 // Case 2: adding a book (can only be done by the librarian)
                        System.out.print("\nPlease enter your user ID: "); 
                        id = scanner.nextLine();
                
                        //check if the user is librarian (returns boolean value)
                        boolean isLibrarian = (lib.findUserByID(id) instanceof Librarian);  

                        if (!isLibrarian) {
                            System.out.println("You do not have permission to add a book to the system.");
                        } else {        // add book by attributes
                            System.out.println("\n--- Add a New Book ---");
                            System.out.print("Enter Title: "); String title = scanner.nextLine();
                            System.out.print("Enter Author: "); String author = scanner.nextLine();
                            System.out.print("Enter Genre: "); String genre = scanner.nextLine();
                            System.out.print("Enter ISBN: "); String isbn = scanner.nextLine();

                            if (lib.isbnExists(isbn)) {
                                throw new DuplicateISBNException("This ISBN already exists.");
                            } else {
                                // Uses 4-parameter constructor (automatically sets availability to true)
                                lib.addBook(new Book(title, author, genre, isbn));
                                System.out.println("--- Book added successfully! ---");
                            }
                        }
                        break;
                    
                    case 3:                 // Case 3: updating book information (can only be done by the librarian)
                        System.out.print("\nPlease enter your user ID: "); 
                        id = scanner.nextLine();
                        
                        //check if the user is librarian (returns boolean value)
                        isLibrarian = (lib.findUserByID(id) instanceof Librarian);  
                        int updateChoice;

                        if (!isLibrarian) { 
                            System.out.println("You do not have permission to update a book in the system.");
                        } else {        // update book
                            System.out.println("\n--- Update a Book from Inventory: ---");
                            System.out.print("Enter ISBN: ");
                            String isbn = scanner.nextLine();

                            do {    // loop until updateChoice is valid (1-4)
                                System.out.println("\n--- Enter Property to be Updated: ---");
                                System.out.println("1. Title");
                                System.out.println("2. Author");
                                System.out.println("3. Genre");
                                System.out.println("4. ISBN");
                                updateChoice = scanner.nextInt();
                                scanner.nextLine();
        
                                if (updateChoice == 1) {            // update title
                                    System.out.print("Enter new title: ");
                                    String title = scanner.nextLine();

                                    lib.updateBook(updateChoice, isbn, title);     
                                } else if (updateChoice == 2) {     // update author
                                    System.out.print("Enter new author: ");
                                    String author = scanner.nextLine();

                                    lib.updateBook(updateChoice, isbn, author);  
                                } else if (updateChoice == 3) {     // update genre
                                    System.out.print("Enter new genre: ");
                                    String genre = scanner.nextLine();

                                    lib.updateBook(updateChoice, isbn, genre);  
                                } else if (updateChoice == 4) {     // update isbn
                                    System.out.print("Enter new ISBN: ");
                                    String newIsbn = scanner.nextLine();

                                    lib.updateBook(updateChoice, isbn, newIsbn);  
                                } else {
                                    System.out.print("Invalid number. Type 1, 2, 3, or 4: ");
                                }
                            } while (updateChoice != 1 && updateChoice != 2 && updateChoice != 3 && updateChoice != 4);

                            System.out.println("--- Book updated successfully! ---");
                        }
                        
                        break;

                    case 4:                 // Case 4: removing book (can only be done by the librarian)
                        System.out.print("\nPlease enter your user ID: "); 
                        id = scanner.nextLine();
                        
                        //check if the user is librarian (boolean)
                        isLibrarian = (lib.findUserByID(id) instanceof Librarian);  
                        int removeChoice;

                        if (!isLibrarian) {
                            System.out.println("You do not have permission to remove a book from the system.");
                        } else {        // remove book
                            System.out.println("\n--- Remove a Book from Inventory By: ---");

                            do {    // loop until user is valid
                                System.out.println("1. Title and Author");
                                System.out.println("2. ISBN");
                                removeChoice = scanner.nextInt();
                                scanner.nextLine();
        
                                if (removeChoice == 1) {        // remove by title and author
                                    System.out.print("Enter title of book: ");
                                    String title = scanner.nextLine();
                                    System.out.print("Enter author of book: ");
                                    String author = scanner.nextLine();

                                    lib.removeBook(title, author);      // method overloading 
                                } else if (removeChoice == 2) {    // remove by isbn
                                    System.out.print("Enter isbn of book: ");
                                    String isbn = scanner.nextLine();

                                    lib.removeBook(isbn);           // method overloading
                                } else {
                                    System.out.println("Invalid number. Type 1 or 2: ");
                                }
                            } while (removeChoice != 1 && removeChoice != 2);

                            System.out.println("--- Book removed successfully! ---");
                        }
                        
                        break;

                    case 5:                 // Case 5: searching for a book
                        System.out.println("\n--- Enter Property to be Searched For: ---");
                        int searchChoice;
                        List<Book> matches = null;

                        do {    // loop until searchChoice is valid (1-4)
                            System.out.println("1. Title");
                            System.out.println("2. Author");
                            System.out.println("3. Genre");
                            System.out.println("4. ISBN");
                            searchChoice = scanner.nextInt();
                            scanner.nextLine();

                            if (searchChoice == 1) {            // search title
                                System.out.print("Enter title: ");
                                String title = scanner.nextLine();
                                matches = lib.searchBook(searchChoice, title);
                            } else if (searchChoice == 2) {     // search author
                                System.out.print("Enter author: ");
                                String author = scanner.nextLine();
                                matches = lib.searchBook(searchChoice, author);                                        
                            } else if (searchChoice == 3) {     // search genre
                                System.out.print("Enter genre: ");
                                String genre = scanner.nextLine();
                                matches = lib.searchBook(searchChoice, genre);               
                            } else if (searchChoice == 4) {     // search isbn -> only returns one unique book
                                System.out.print("Enter ISBN: ");
                                String isbn = scanner.nextLine();
                                Book match = lib.searchBook(isbn); 
                                System.out.print("--- Book Found: ---\n" + match);    
                            } else {
                                System.out.println("Invalid number. Type 1, 2, 3, or 4:");
                            }
                        } while (searchChoice != 1 && searchChoice != 2 && searchChoice != 3 && searchChoice != 4);

                        if (searchChoice == 1 || searchChoice == 2 || searchChoice == 3) {  // for search by: title, author or genre
                            System.out.println("--- Books Found ---");
                            for (Book book : matches) { // loops matched book list
                                System.out.println(book);
                                System.out.println("---");
                            }     
                        }

                        break;

                    case 6:         // Case 6: checkout for a book
                        System.out.println("\n--- Book Checkout ---");

                        // get id, title and author
                        System.out.print("Enter your ID: "); id = scanner.nextLine();   
                        System.out.print("Enter Title: "); String title = scanner.nextLine();                       
                        System.out.print("Enter Author: "); String author = scanner.nextLine();
                        
                        lib.checkoutBook(id, title, author);
                        System.out.println("Book succesfully checked out!");

                        break;
                    case 7:                 // Case 7: returning a book
                        System.out.println("\n--- Book Return ---");

                        // get id, title and author
                        System.out.print("Enter your ID: "); id = scanner.nextLine();
                        System.out.print("Enter Title: "); title = scanner.nextLine();
                        System.out.print("Enter Author: "); author = scanner.nextLine();

                        lib.returnBook(id, title, author);
                        System.out.println("Book succesfully returned!");
                        
                        break;
                    case 8:              // Case 8: generating a report (all books, all users, books for 1 user)
                        System.out.println("\n--- Report Menu ---");
                        System.out.println("1. List all books");
                        System.out.println("2. List all users");
                        System.out.println("3. List all my borrowed books");
                        System.out.print("Choose an option: ");
                        int reportChoice; 

                        do {
                            reportChoice = scanner.nextInt();
                            scanner.nextLine();   //clear buffer

                            switch (reportChoice){
                                case 1:  // list all books, show status
                                    lib.listAllBooks();
                                    break;        
                                case 2: // list all users, and their role
                                    lib.listAllUsers();
                                    break;
                                case 3: // list all borrowed books for specific user
                                    System.out.print("Enter your user id: ");
                                    id = scanner.nextLine();
                                    lib.listBorrowedBooksByUser(id);
                                    break;
                                default:
                                    System.out.print("Invalid option. Please choose 1, 2 or 3: ");
                                    break;
                            }
                        } while(reportChoice != 1 && reportChoice != 2 && reportChoice != 3);

                        break;
                
                    case 9:   //exit program
                        System.out.println("Goodbye!");
                        break;

                    default:
                        System.out.println("Invalid option. Please try again.");
                }
                
            } catch (BookNotFoundException e) {
                System.out.println(e.getMessage());

            } catch (BookUnavailableException e) {
                System.out.println(e.getMessage());

            } catch (UserNotFoundException e) {
                System.out.println(e.getMessage());

            } catch (InputMismatchException e) {
                System.out.println("Invalid input.");
                scanner.nextLine(); //clear buffer
 
            } catch (DuplicateISBNException e) {
                System.out.println(e.getMessage());
                
            } catch (Exception e) {
                System.out.println(e.getMessage());
            }
            
        } while(choice != 9);

        scanner.close();
    }
}