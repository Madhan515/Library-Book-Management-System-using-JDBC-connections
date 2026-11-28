package JDBCconnections;

import java.sql.*;
import java.util.Scanner;

public class LibraryBookManagement {

    static final String URL = "jdbc:mysql://localhost:3306/library_db";
    static final String USER = "root";
    static final String PASSWORD = "MT0322152007";

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {

        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {

            int choice;

            do {
                System.out.println("\n===== LIBRARY BOOK MANAGEMENT =====");
                System.out.println("1. Add New Book");
                System.out.println("2. Display All Books");
                System.out.println("3. Search Book By ID");
                System.out.println("4. Search Books By Author");
                System.out.println("5. Display Books By Category");
                System.out.println("6. Update Available Copies");
                System.out.println("7. Display Out Of Stock Books");
                System.out.println("8. Exit");

                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {

                    case 1:
                        addBook(con);
                        break;

                    case 2:
                        displayAllBooks(con);
                        break;

                    case 3:
                        searchBookById(con);
                        break;

                    case 4:
                        searchBooksByAuthor(con);
                        break;

                    case 5:
                        displayBooksByCategory(con);
                        break;

                    case 6:
                        updateAvailableCopies(con);
                        break;

                    case 7:
                        displayOutOfStockBooks(con);
                        break;

                    case 8:
                        System.out.println("Thank you for using Library Management System!");
                        break;

                    default:
                        System.out.println("Invalid choice. Try again.");
                }

            } while (choice != 8);

        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }

    // 1. Add new book
    static void addBook(Connection con) throws SQLException {

        String query = "INSERT INTO books VALUES (?, ?, ?, ?, ?)";

        System.out.print("Enter Book ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Book Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Author Name: ");
        String author = sc.nextLine();

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        System.out.print("Enter Available Copies: ");
        int copies = sc.nextInt();

        if (copies < 0) {
            System.out.println("Copies cannot be negative.");
            return;
        }

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, id);
            pst.setString(2, name);
            pst.setString(3, author);
            pst.setString(4, category);
            pst.setInt(5, copies);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                System.out.println("Book added successfully!");
            }
        }
    }

    // 2. Display all books
    static void displayAllBooks(Connection con) throws SQLException {

        String query = "SELECT * FROM books";

        try (PreparedStatement pst = con.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            System.out.println("\n----- ALL BOOK DETAILS -----");

            while (rs.next()) {
                printBook(rs);
            }
        }
    }

    // 3. Search book using book ID
    static void searchBookById(Connection con) throws SQLException {

        String query = "SELECT * FROM books WHERE book_id = ?";

        System.out.print("Enter Book ID: ");
        int id = sc.nextInt();

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    System.out.println("\nBook Found!");
                    printBook(rs);
                } else {
                    System.out.println("Book ID " + id + " not found.");
                }
            }
        }
    }

    // 4. Search books using author name
    static void searchBooksByAuthor(Connection con) throws SQLException {

        String query = "SELECT * FROM books WHERE author LIKE ?";

        System.out.print("Enter Author Name: ");
        String author = sc.nextLine();

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setString(1, "%" + author + "%");

            try (ResultSet rs = pst.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    printBook(rs);
                    found = true;
                }

                if (!found) {
                    System.out.println("No books found for this author.");
                }
            }
        }
    }

    // 5. Display books by category
    static void displayBooksByCategory(Connection con) throws SQLException {

        String query = "SELECT * FROM books WHERE category = ?";

        System.out.print("Enter Category: ");
        String category = sc.nextLine();

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setString(1, category);

            try (ResultSet rs = pst.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    printBook(rs);
                    found = true;
                }

                if (!found) {
                    System.out.println("No books found in this category.");
                }
            }
        }
    }

    // 6. Update available copies
    static void updateAvailableCopies(Connection con) throws SQLException {

        String query =
            "UPDATE books SET available_copies = ? WHERE book_id = ?";

        System.out.print("Enter Book ID: ");
        int id = sc.nextInt();

        System.out.print("Enter New Available Copies: ");
        int copies = sc.nextInt();

        if (copies < 0) {
            System.out.println("Available copies cannot be negative.");
            return;
        }

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, copies);
            pst.setInt(2, id);

            int rows = pst.executeUpdate();

            if (rows > 0) {
                System.out.println("Available copies updated successfully!");
                System.out.println("Updated Book Details:");

                searchBookByIdUsingId(con, id);

            } else {
                System.out.println("Book ID not found.");
            }
        }
    }

    // Display updated book information
    static void searchBookByIdUsingId(Connection con, int id)
            throws SQLException {

        String query = "SELECT * FROM books WHERE book_id = ?";

        try (PreparedStatement pst = con.prepareStatement(query)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {
                    printBook(rs);
                }
            }
        }
    }

    // 7. Display books with zero available copies
    static void displayOutOfStockBooks(Connection con) throws SQLException {

        String query = "SELECT * FROM books WHERE available_copies = 0";

        try (PreparedStatement pst = con.prepareStatement(query);
             ResultSet rs = pst.executeQuery()) {

            System.out.println("\n----- OUT OF STOCK BOOKS -----");

            boolean found = false;

            while (rs.next()) {
                printBook(rs);
                found = true;
            }

            if (!found) {
                System.out.println("All books are currently available.");
            }
        }
    }

    // Common method to print book details
    static void printBook(ResultSet rs) throws SQLException {

        System.out.println("--------------------------------");
        System.out.println("Book ID: " + rs.getInt("book_id"));
        System.out.println("Book Name: " + rs.getString("book_name"));
        System.out.println("Author: " + rs.getString("author"));
        System.out.println("Category: " + rs.getString("category"));
        System.out.println("Available Copies: " +
                rs.getInt("available_copies"));
        System.out.println("--------------------------------");
    }
}
