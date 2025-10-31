import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter; // Added for CSV
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.PrintWriter; // Added for CSV
import java.io.Serializable;
import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.Scanner;

/**
 * Main class for the Library Book Issuing System.
 * This class handles the main logic, user interface, and data persistence.
 */
public class LibrarySystem {

    // Static lists to hold the application's data
    private static ArrayList<Book> books = new ArrayList<>();
    private static ArrayList<Member> members = new ArrayList<>();
    private static ArrayList<Librarian> librarians = new ArrayList<>();
    private static Librarian currentLibrarian = null;

    // Scanner for user input
    private static final Scanner scanner = new Scanner(System.in);

    // File paths for data persistence
    private static final String BOOKS_FILE = "books.dat";
    private static final String MEMBERS_FILE = "members.dat";
    private static final String LIBRARIANS_FILE = "librarians.dat";

    // File paths for CSV export
    private static final String BOOKS_CSV_FILE = "books.csv";
    private static final String MEMBERS_CSV_FILE = "members.csv";

    /**
     * Main method - the entry point of the application.
     */
    public static void main(String[] args) {
        System.out.println("--- Welcome to the Library Book Issuing System ---");

        // Load all data from files at startup
        loadAllData();

        // Check if any librarian is registered
        if (librarians.isEmpty()) {
            System.out.println("No librarians found. Please register the first librarian.");
            registerLibrarian();
        }

        // Start the login process
        while (currentLibrarian == null) {
            login();
        }

        // Show the main menu after successful login
        mainMenu();
    }

    /**
     * Displays the main menu and handles user navigation.
     */
    private static void mainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Add Member");
            System.out.println("4. View All Members");
            System.out.println("5. Issue Book");
            System.out.println("6. Return Book");
            System.out.println("7. Register New Librarian");
            System.out.println("8. Export Data to CSV"); // New option
            System.out.println("9. Save and Exit"); // Changed from 8 to 9
            System.out.print("Enter your choice: ");

            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline

                switch (choice) {
                    case 1:
                        addBook();
                        break;
                    case 2:
                        viewAllBooks();
                        break;
                    case 3:
                        addMember();
                        break;
                    case 4:
                        viewAllMembers();
                        break;
                    case 5:
                        issueBook();
                        break;
                    case 6:
                        returnBook();
                        break;
                    case 7:
                        registerLibrarian();
                        break;
                    case 8: // New case
                        exportAllDataToCSV();
                        break;
                    case 9: // Changed from 8 to 9
                        saveAllData();
                        System.out.println("Data saved. Exiting...");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input. Please enter a number.");
                scanner.nextLine(); // Clear the invalid input
            }
        }
    }

    /**
     * Handles the librarian login process.
     */
    private static void login() {
        System.out.println("\n--- Librarian Login ---");
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        for (Librarian lib : librarians) {
            if (lib.getUsername().equals(username) && lib.getPassword().equals(password)) {
                currentLibrarian = lib;
                System.out.println("Login successful. Welcome, " + currentLibrarian.getName() + "!");
                return;
            }
        }
        System.out.println("Invalid username or password.");
    }

    /**
     * Registers a new librarian.
     */
    private static void registerLibrarian() {
        try {
            System.out.println("\n--- New Librarian Registration ---");
            System.out.print("Enter name: ");
            String name = scanner.nextLine();
            System.out.print("Enter ID: ");
            String id = scanner.nextLine();
            System.out.print("Enter username: ");
            String username = scanner.nextLine();
            System.out.print("Enter password: ");
            String password = scanner.nextLine();

            Librarian newLibrarian = new Librarian(name, id, username, password);
            librarians.add(newLibrarian);
            System.out.println("Librarian registered successfully!");
            // Automatically save after registering a new librarian
            saveData(librarians, LIBRARIANS_FILE);
        } catch (Exception e) {
            System.out.println("An error occurred during registration: " + e.getMessage());
        }
    }

    /**
     * Adds a new book to the library.
     */
    private static void addBook() {
        try {
            System.out.println("\n--- Add New Book ---");
            System.out.print("Enter Book Title: ");
            String title = scanner.nextLine();
            System.out.print("Enter Book Author: ");
            String author = scanner.nextLine();
            System.out.print("Enter Book ISBN: ");
            String isbn = scanner.nextLine();

            // Check for duplicate ISBN
            if (findBookByIsbn(isbn) != null) {
                System.out.println("Error: A book with this ISBN already exists.");
                return;
            }

            Book newBook = new Book(title, author, isbn);
            books.add(newBook);
            System.out.println("Book added successfully!");
        } catch (Exception e) {
            System.out.println("An error occurred while adding the book: " + e.getMessage());
        }
    }

    /**
     * Displays all books in the library.
     */
    private static void viewAllBooks() {
        System.out.println("\n--- All Books ---");
        if (books.isEmpty()) {
            System.out.println("No books in the library.");
            return;
        }
        for (Book book : books) {
            book.displayDetails();
            System.out.println("---------------");
        }
    }

    /**
     * Adds a new member to the library.
     */
    private static void addMember() {
        try {
            System.out.println("\n--- Add New Member ---");
            System.out.print("Enter Member Name: ");
            String name = scanner.nextLine();
            System.out.print("Enter Member ID: ");
            String id = scanner.nextLine();

            // Check for duplicate Member ID
            if (findMemberById(id) != null) {
                System.out.println("Error: A member with this ID already exists.");
                return;
            }

            Member newMember = new Member(name, id);
            members.add(newMember);
            System.out.println("Member added successfully!");
        } catch (Exception e) {
            System.out.println("An error occurred while adding the member: " + e.getMessage());
        }
    }

    /**
     * Displays all registered members.
     */
    private static void viewAllMembers() {
        System.out.println("\n--- All Members ---");
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }
        for (Member member : members) {
            member.displayDetails();
            System.out.println("---------------");
        }
    }

    /**
     * Issues a book to a member.
     */
    private static void issueBook() {
        System.out.println("\n--- Issue Book ---");
        try {
            System.out.print("Enter Member ID: ");
            String memberId = scanner.nextLine();
            Member member = findMemberById(memberId);

            if (member == null) {
                System.out.println("Member not found.");
                return;
            }

            System.out.print("Enter Book ISBN: ");
            String isbn = scanner.nextLine();
            Book book = findBookByIsbn(isbn);

            if (book == null) {
                System.out.println("Book not found.");
                return;
            }

            if (book.isIssued()) {
                System.out.println("Book is already issued.");
            } else {
                member.issueBook(book);
                book.setIssued(true);
                System.out.println("Book '" + book.getTitle() + "' issued to " + member.getName() + ".");
            }
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    /**
     * Records the return of a book from a member.
     */
    private static void returnBook() {
        System.out.println("\n--- Return Book ---");
        try {
            System.out.print("Enter Member ID: ");
            String memberId = scanner.nextLine();
            Member member = findMemberById(memberId);

            if (member == null) {
                System.out.println("Member not found.");
                return;
            }

            System.out.print("Enter Book ISBN: ");
            String isbn = scanner.nextLine();
            Book book = findBookByIsbn(isbn);

            if (book == null) {
                System.out.println("Book not found.");
                return;
            }

            if (!book.isIssued()) {
                System.out.println("This book is not currently issued.");
            } else {
                // Check if this member has this book
                if (member.returnBook(book)) {
                    book.setIssued(false);
                    System.out.println("Book '" + book.getTitle() + "' returned by " + member.getName() + ".");
                } else {
                    System.out.println("Error: This member does not have this book issued.");
                }
            }
        } catch (Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
        }
    }

    // --- CSV Export Methods ---

    /**
     * Main method to trigger exporting all data to CSV files.
     */
    private static void exportAllDataToCSV() {
        System.out.println("\n--- Exporting Data to CSV ---");
        try {
            exportBooksToCSV();
            exportMembersToCSV();
            System.out.println("Successfully exported data to " + BOOKS_CSV_FILE + " and " + MEMBERS_CSV_FILE);
        } catch (IOException e) {
            System.out.println("An error occurred during CSV export: " + e.getMessage());
        }
    }

    /**
     * Exports the 'books' list to books.csv.
     * @throws IOException if an error occurs during file writing.
     */
    private static void exportBooksToCSV() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(BOOKS_CSV_FILE))) {
            // Write CSV Header
            writer.println("ISBN,Title,Author,IsIssued");

            // Write data
            for (Book book : books) {
                // We wrap title and author in quotes to handle potential commas
                writer.println(
                    book.getIsbn() + "," +
                    "\"" + book.getTitle() + "\"," +
                    "\"" + book.getAuthor() + "\"," +
                    book.isIssued()
                );
            }
        }
    }

    /**
     * Exports the 'members' list to members.csv.
     * @throws IOException if an error occurs during file writing.
     */
    private static void exportMembersToCSV() throws IOException {
        try (PrintWriter writer = new PrintWriter(new FileWriter(MEMBERS_CSV_FILE))) {
            // Write CSV Header
            writer.println("MemberID,Name,BooksIssuedCount");

            // Write data
            for (Member member : members) {
                // We wrap name in quotes
                writer.println(
                    member.getId() + "," +
                    "\"" + member.getName() + "\"," +
                    member.getBooksIssued().size()
                );
            }
        }
    }


    // --- Helper Methods ---

    /**
     * Finds a book by its ISBN.
     * @param isbn The ISBN to search for.
     * @return The Book object if found, otherwise null.
     */
    private static Book findBookByIsbn(String isbn) {
        for (Book book : books) {
            if (book.getIsbn().equals(isbn)) {
                return book;
            }
        }
        return null;
    }

    /**
     * Finds a member by their ID.
     * @param id The ID to search for.
     * @return The Member object if found, otherwise null.
     */
    private static Member findMemberById(String id) {
        for (Member member : members) {
            if (member.getId().equals(id)) {
                return member;
            }
        }
        return null;
    }

    // --- File Handling Methods ---

    /**
     * Saves all data lists to their respective files.
     */
    private static void saveAllData() {
        saveData(books, BOOKS_FILE);
        saveData(members, MEMBERS_FILE);
        saveData(librarians, LIBRARIANS_FILE);
    }

    /**
     * Loads all data from their respective files.
     */
    private static void loadAllData() {
        // Fix: Remove the external casts. The generic type <T> in loadData
        // will be inferred from the type of the variable being assigned to.
        books = loadData(BOOKS_FILE);
        members = loadData(MEMBERS_FILE);
        librarians = loadData(LIBRARIANS_FILE);
    }

    /**
     * A generic method to save a list of objects to a file.
     * @param list The list of objects to save.
     * @param filename The file to save to.
     */
    private static <T> void saveData(ArrayList<T> list, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
        } catch (IOException e) {
            System.out.println("Error saving data to " + filename + ": " + e.getMessage());
        }
    }

    /**
     * A generic method to load a list of objects from a file.
     * @param filename The file to load from.
     * @return The loaded list of objects, or a new empty list if an error occurs.
     */
    @SuppressWarnings("unchecked")
    private static <T> ArrayList<T> loadData(String filename) {
        ArrayList<T> list = new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            list = (ArrayList<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            // If file not found or is empty, just return an empty list
            // This is expected on first run
            if (!(e instanceof java.io.FileNotFoundException)) {
                System.out.println("Error loading data from " + filename + ": " + e.getMessage());
            }
        }
        return list;
    }
}

/**
 * Interface for User Actions (Abstraction example).
 */
interface UserActions {
    void displayDetails();
}

/**
 * Base class Person (Inheritance example).
 * Implements Serializable to allow objects to be written to files.
 */
class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Encapsulated fields
    private String name;
    private String id;

    public Person(String name, String id) {
        this.name = name;
        this.id = id;
    }

    // Getters for encapsulated fields
    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    /**
     * Basic method to display details.
     * This will be overridden by subclasses (Polymorphism).
     */
    public void displayDetails() {
        System.out.println("Name: " + name);
        System.out.println("ID: " + id);
    }
}

/**
 * Member class, inheriting from Person.
 */
class Member extends Person implements UserActions {
    private static final long serialVersionUID = 1L;
    private ArrayList<Book> booksIssued;

    public Member(String name, String id) {
        super(name, id);
        this.booksIssued = new ArrayList<>();
    }

    public void issueBook(Book book) {
        booksIssued.add(book);
    }

    public boolean returnBook(Book book) {
        return booksIssued.remove(book);
    }

    public ArrayList<Book> getBooksIssued() {
        return booksIssued;
    }

    /**
     * Overridden method to display specific Member details (Polymorphism).
     */
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Role: Member");
        System.out.println("Books Issued: " + booksIssued.size());
        if (!booksIssued.isEmpty()) {
            System.out.println("Issued Book Titles:");
            for (Book book : booksIssued) {
                System.out.println("- " + book.getTitle());
            }
        }
    }
}

/**
 * Librarian class, inheriting from Person.
 */
class Librarian extends Person implements UserActions {
    private static final long serialVersionUID = 1L;
    
    // Encapsulated fields for login
    private String username;
    private String password;

    public Librarian(String name, String id, String username, String password) {
        super(name, id);
        this.username = username;
        this.password = password;
    }

    // Getters for login
    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    /**
     * Overridden method to display specific Librarian details (Polymorphism).
     */
    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Role: Librarian");
        System.out.println("Username: " + username);
    }
}

/**
 * Book class (Encapsulation example).
 * Implements Serializable to be saved to a file.
 */
class Book implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Encapsulated fields
    private String title;
    private String author;
    private String isbn;
    private boolean isIssued;

    public Book(String title, String author, String isbn) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.isIssued = false; // By default, a new book is not issued
    }

    // Getters and Setters for encapsulated fields
    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getIsbn() {
        return isbn;
    }

    public boolean isIssued() {
        return isIssued;
    }

    public void setIssued(boolean issued) {
        isIssued = issued;
    }

    /**
     * Method to display book details.
     * This is an example of Method Overloading (if we had another displayDetails with parameters).
     */
    public void displayDetails() {
        System.out.println("Title: " + title);
        System.out.println("Author: " + author);
        System.out.println("ISBN: " + isbn);
        System.out.println("Status: " + (isIssued ? "Issued" : "Available"));
    }

    // This makes sure the book is correctly identified in lists
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Book book = (Book) obj;
        return isbn.equals(book.isbn);
    }

    @Override
    public int hashCode() {
        return isbn.hashCode();
    }
}


