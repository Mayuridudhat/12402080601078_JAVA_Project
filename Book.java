import java.util.*;
import java.io.*;

// Interface
interface LibraryOperations {
    void addBook(Book book);
    void viewBooks();
    Book searchBook(int id);
    void issueBook(int id);
    void returnBook(int id);
}

// Book Class
class Book implements Serializable {
    private int bookId;
    private String title;
    private String author;
    private boolean isIssued;

    public Book(int bookId, String title, String author) {
        this.bookId = bookId;
        this.title = title;
        this.author = author;
        this.isIssued = false;
    }

    public int getBookId() { return bookId; }
    public String getTitle() { return title; }
    public boolean isIssued() { return isIssued; }

    public void issueBook() { isIssued = true; }
    public void returnBook() { isIssued = false; }

    public void displayBook() {
        System.out.println("ID: " + bookId +
                " | Title: " + title +
                " | Author: " + author +
                " | Status: " + (isIssued ? "Issued" : "Available"));
    }
}

// Library Class implementing Interface
class Library implements LibraryOperations {
    private ArrayList<Book> books = new ArrayList<>();
    private final String FILE_NAME = "books.dat";

    public Library() {
        loadFromFile(); // load data when program starts
    }

    // Save books to file
    private void saveToFile() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(FILE_NAME))) {
            oos.writeObject(books);
        } catch (IOException e) {
            System.out.println("Error saving file!");
        }
    }

    // Load books from file
    private void loadFromFile() {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(FILE_NAME))) {
            books = (ArrayList<Book>) ois.readObject();
        } catch (Exception e) {
            books = new ArrayList<>(); // if file not found
        }
    }

    // Add Book
    public void addBook(Book book) {
        books.add(book);
        saveToFile();
        System.out.println("Book added successfully!");
    }

    // View Books
    public void viewBooks() {
        if (books.isEmpty()) {
            System.out.println("No books available.");
            return;
        }
        for (Book b : books) {
            b.displayBook();
        }
    }

    // Search Book
    public Book searchBook(int id) {
        for (Book b : books) {
            if (b.getBookId() == id) return b;
        }
        return null;
    }

    // Issue Book
    public void issueBook(int id) {
        Book b = searchBook(id);
        if (b == null) {
            System.out.println("Book not found!");
        } else if (b.isIssued()) {
            System.out.println("Already issued!");
        } else {
            b.issueBook();
            saveToFile();
            System.out.println("Book issued!");
        }
    }

    // Return Book
    public void returnBook(int id) {
        Book b = searchBook(id);
        if (b == null) {
            System.out.println("Book not found!");
        } else if (!b.isIssued()) {
            System.out.println("Book was not issued!");
        } else {
            b.returnBook();
            saveToFile();
            System.out.println("Book returned!");
        }
    }
}

// Main Class
public class LibraryManagement {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        LibraryOperations lib = new Library(); // interface reference

        while (true) {
            System.out.println("\n===== Library Menu =====");
            System.out.println("1. Add Book");
            System.out.println("2. View Books");
            System.out.println("3. Issue Book");
            System.out.println("4. Return Book");
            System.out.println("5. Search Book");
            System.out.println("6. Exit");

            System.out.print("Enter choice: ");
            int choice = sc.nextInt();

            switch (choice) {
                case 1:
                    System.out.print("Enter Book ID: ");
                    int id = sc.nextInt();
                    sc.nextLine();

                    System.out.print("Enter Title: ");
                    String title = sc.nextLine();

                    System.out.print("Enter Author: ");
                    String author = sc.nextLine();

                    lib.addBook(new Book(id, title, author));
                    break;

                case 2:
                    lib.viewBooks();
                    break;

                case 3:
                    System.out.print("Enter Book ID to issue: ");
                    lib.issueBook(sc.nextInt());
                    break;

                case 4:
                    System.out.print("Enter Book ID to return: ");
                    lib.returnBook(sc.nextInt());
                    break;

                case 5:
                    System.out.print("Enter Book ID to search: ");
                    Book b = lib.searchBook(sc.nextInt());
                    if (b != null) b.displayBook();
                    else System.out.println("Book not found!");
                    break;

                case 6:
                    System.out.println("Exiting...");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }
}