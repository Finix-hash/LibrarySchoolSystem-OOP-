package Logic;
import model.Book;
import Data.FileHandler;
import model.LibraryMember;
import java.util.List;
import java.util.Scanner;


public class Features
{
    //--------------------------------------MEMBERS--------------------------------------
    public static void removeMember(Scanner scanner) {
        System.out.print("Enter the Member ID of the member to remove: ");
        String memberId = scanner.nextLine();
        List<LibraryMember> members = FileHandler.loadMembers();
        boolean found = members.removeIf(member -> member.getMemberID().equals(memberId));
        if (found) {
            FileHandler.rewriteMembers(members);
            System.out.println("Member removed successfully!");
        } else {
            System.out.println("Member with ID " + memberId + " not found.");
        }
    }
    public static void addNewMember(Scanner scanner) {
        System.out.print("Enter member name: ");
        String name = scanner.nextLine();
        System.out.print("Enter member ID: ");
        String memberId = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        List<LibraryMember> members = FileHandler.loadMembers();
        members.add(new LibraryMember(name, memberId, password, 0.0));
        FileHandler.saveMember(members);
        System.out.println("Member added successfully!");
    }
    
    public static void viewAllMembers() {
        List<LibraryMember> members = FileHandler.loadMembers();
        if (members.isEmpty()) {
            System.out.println("No members available.");
            return;
        }
        System.out.println("\nRegistered Members:");
        for (LibraryMember member : members) {
            System.out.printf("Name: %s, Member ID: %s%n", member.getName(), member.getMemberID());
        }
    }
    //--------------------------------------BOOKS--------------------------------------
    public static void addNewBook(Scanner scanner) {
        System.out.print("Enter book title: ");
        String title = scanner.nextLine();
        System.out.print("Enter book author: ");
        String author = scanner.nextLine();
        System.out.print("Enter book ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Enter number of available copies: ");
        int availableCopies = Integer.parseInt(scanner.nextLine());

        FileHandler.saveBook(title, author, isbn, availableCopies);
        System.out.println("Book added successfully!");
        
    }

    public static void viewAllBooks() {
        List<Book> books = FileHandler.loadBooks();
        if (books.isEmpty()) {
            System.out.println("No books available.");
            return;
        }
        System.out.println("\nAvailable Books:");
        for (Book book : books) {
            System.out.printf("Title: %s, Author: %s, ISBN: %s, Available Copies: %d%n",
                    book.getTitle(), book.getAuthor(), book.getIsbn(), book.getAvailableCopies());
        }
    }
    public static void removeBook(Scanner scanner) {
        System.out.print("Enter the ISBN of the book to remove: ");
        String isbn = scanner.nextLine();
        List<Book> books = FileHandler.loadBooks();
        boolean found = books.removeIf(book -> book.getIsbn().equals(isbn));
        if (found) {
            FileHandler.rewriteBooks(books);
            System.out.println("Book removed successfully!");
        } else {
            System.out.println("Book with ISBN " + isbn + " not found.");
        }
    }
    


}