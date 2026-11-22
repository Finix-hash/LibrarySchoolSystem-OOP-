package Logic;
import model.Book;
import Data.FileHandler;
import model.LibraryMember;
import model.Loan;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;


public class Features
{
    private static final double DAILY_FINE = 10.0;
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

    //--------------------------------------PENALTIES--------------------------------------
    public static void payPenalty(Scanner scanner) {
        System.out.print("Enter the Member ID paying in person: ");
        String memberId = scanner.nextLine().trim();

        LibraryMember member = null;
        for (LibraryMember m : FileHandler.loadMembers()) {
            if (m.getMemberID().equals(memberId)) {
                member = m;
                break;
            }
        }
        if (member == null) {
            System.out.println("Member with ID " + memberId + " not found.");
            return;
        }

        System.out.println("\n--- Penalty Check ---");
        System.out.println("Member: " + member.getName() + " (" + member.getMemberID() + ")");

        double total = 0;
        LocalDate today = LocalDate.now();
        for (Loan loan : FileHandler.loadLoans()) {
            if (!loan.getMemberId().equals(memberId) || !loan.IsActive()) {
                continue;
            }
            long days = loan.daysOverdue(today);
            if (days > 0) {
                double fine = days * DAILY_FINE;
                total += fine;
                System.out.printf("  ISBN %s | due %s | %d day(s) late | %.2f%n",
                        loan.getIsbn(), loan.getDueDate(), days, fine);
            }
        }

        if (total <= 0) {
            System.out.println("Outstanding penalty: none. Nothing to pay.");
            return;
        }

        System.out.printf("Outstanding penalty: %.2f%n", total);
        System.out.print("Record this payment as PAID? (y/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("y")) {
            System.out.println("Payment cancelled.");
            return;
        }

        FileHandler.recordPayment(member.getMemberID(), member.getName(), total);
        System.out.printf("PAID: %s paid %.2f. Payment saved to history.%n", member.getName(), total);
    }

    public static void viewPaymentHistory() {
        List<String[]> payments = FileHandler.loadPayments();
        if (payments.isEmpty()) {
            System.out.println("No payments recorded.");
            return;
        }
        System.out.println("\n--- Payment History ---");
        for (String[] p : payments) {
            System.out.printf("Member: %s (%s) | Amount: %s | Date: %s | Status: PAID%n",
                    p[1], p[0], p[2], p[3]);
        }
    }
    


}