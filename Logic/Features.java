package Logic;
import Data.FileHandler;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.Book;
import model.FacultyMember;
import model.LibraryMember;
import model.StudentMember;


public class Features
{
    //--------------------------------------MEMBERS--------------------------------------
    public static List<LibraryMember> searchMembers(String keyword)
    {
        List<LibraryMember> results = new ArrayList<>();
        
        if (keyword == null)
        {
            return results;
        }
        String key = keyword.trim().toLowerCase();
        if (key.isEmpty())
        {
            return results;
        }
        for (LibraryMember member : FileHandler.loadMembers())
        {
            if (member.getMemberID().toLowerCase().contains(key) || member.getName().toLowerCase().contains(key))
            {
                results.add(member);
            }
        }
        return results;
    }

    public static void addNewMember(Scanner scanner)
    {
        System.out.println("\nSelect Member Type:");
        System.out.println("1. Student");
        System.out.println("2. Faculty");
        System.out.print("Enter choice: ");
        String typeChoice = scanner.nextLine().trim();

        System.out.print("\nEnter member name: ");
        String name = scanner.nextLine();
        System.out.print("Enter member ID: ");
        String memberId = scanner.nextLine();
        System.out.print("Enter password: ");
        String password = scanner.nextLine();

        LibraryMember newMember;
        if (typeChoice.equals("1"))
        {
            newMember = new StudentMember(name, memberId, password, 0.0);
        }
        else if (typeChoice.equals("2"))
        {
            newMember = new FacultyMember(name, memberId, password, 0.0);
        }
        else
        {
            System.out.println("\nInvalid type selected. Defaulting to general Library Member.");
            newMember = new LibraryMember(name, memberId, password, 0.0);
        }

        List<LibraryMember> members = FileHandler.loadMembers();
        members.add(newMember);
        FileHandler.saveMember(members);

        System.out.println("Member added successfully!");
    }

    public static void removeMember(Scanner scanner)
    {
        System.out.print("\nEnter the Member ID of the member to remove: ");
        String memberId = scanner.nextLine();

        List<LibraryMember> members = FileHandler.loadMembers();
        boolean found = members.removeIf(member -> member.getMemberID().equals(memberId));
        
        if (found)
        {
            FileHandler.rewriteMembers(members);
            System.out.println("Member removed successfully!");
        }
        else
        {
            System.out.println("Member with ID " + memberId + " not found.");
        }
    }

    public static void viewAllMembers()
    {
        List<LibraryMember> members = FileHandler.loadMembers();
        if (members.isEmpty())
        {
            System.out.println("No members available.");
            return;
        }
        System.out.println("\n----- REGISTERED MEMBERS -----");
        for (LibraryMember member : members)
        {
            String type = "Member";
            if (member instanceof StudentMember) type = "Student";
            else if (member instanceof FacultyMember) type = "Faculty";

            System.out.printf("Name: %s | Member ID: %s | Member Type: %s\n",
            member.getName(), member.getMemberID(), type);
        }
    }

    public static void searchMembers(Scanner scanner)
    {
        System.out.print("\nEnter member ID or name to search: ");
        String keyword = scanner.nextLine();
        List<LibraryMember> results = FileHandler.searchMembers(keyword);
        if (results.isEmpty())
        {
            System.out.println("\nNo members matched \"" + keyword.trim() + "\".");
            return;
        }
        System.out.println("\n----- Search Results (" + results.size() + ") -----");
        for (LibraryMember member : results)
        {
            String type = "Member";
            if (member instanceof StudentMember) type = "Student";
            else if (member instanceof FacultyMember) type = "Faculty";

            System.out.printf("Name: %s | Member ID: %s | Member Type: %s\n",
            member.getName(), member.getMemberID(), type);
        }
    }

    public static void viewProfile(LibraryMember member)
    {
        String memberType = "Member";
        if (member instanceof StudentMember)
        {
            memberType = "Student";
        }
        else if (member instanceof FacultyMember)
        {
            memberType = "Faculty";
        }

        System.out.println("\n----- MEMBER PROFILE -----");
        System.out.println("Name: " + member.getName());
        System.out.println("Member ID: " + member.getMemberID());
        System.out.println("Member Type: " + memberType);
    }

    public static LibraryMember changePassword(Scanner scanner, LibraryMember member)
    {
        System.out.print("\nEnter current password: ");
        String currentPassword = scanner.nextLine();

        if (!member.verifyPassword(currentPassword))
            {
                System.out.println("Incorrect current password. Password change failed.");
                return member;
            }
            
            System.out.print("Enter new password: ");
            String newPassword = scanner.nextLine().trim();

            if (newPassword.isEmpty())
            {
                System.out.println("Password cannot be empty.");
                return member;
            }

            List<LibraryMember> members = FileHandler.loadMembers();
            List<LibraryMember> updatedMembers = new ArrayList<>();
            LibraryMember updatedCurrentMember = member;

            for (LibraryMember m : members)
            {
                if (m.getMemberID().equals(member.getMemberID()))
                {
                    LibraryMember newM;
                    if (m instanceof StudentMember)
                    {
                        newM = new StudentMember(m.getName(), m.getMemberID(), newPassword, m.getPenaltyBalance());
                    }
                    else if (m instanceof FacultyMember)
                    {
                        newM = new FacultyMember(m.getName(), m.getMemberID(), newPassword, m.getPenaltyBalance());
                    }
                    else
                    {
                        newM = new LibraryMember(m.getName(), m.getMemberID(), newPassword, m.getPenaltyBalance());
                    }
                    updatedMembers.add(newM);
                    updatedCurrentMember = newM;
                }
                else
                {
                    updatedMembers.add(m);
                }
            }
            
        FileHandler.rewriteMembers(updatedMembers);
        System.out.println("Password updated successfully!");
        return updatedCurrentMember;
    }


    //--------------------------------------BOOKS--------------------------------------
    public static void addNewBook(Scanner scanner)
    {
        System.out.print("\nEnter book title: ");
        String title = scanner.nextLine();
        System.out.print("Enter book author: ");
        String author = scanner.nextLine();
        System.out.print("Enter book ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Enter number of available copies: ");
        int availableCopies;
        try
        {
            availableCopies = Integer.parseInt(scanner.nextLine().trim());
        }
        catch (NumberFormatException e)
        {
            System.out.println("Invalid number of available copies. Book not added.");
            return;
        }
        FileHandler.saveBook(title, author, isbn, availableCopies);
        System.out.println("Book added successfully!");
    }

    public static void viewAllBooks()
    {
        List<Book> books = FileHandler.loadBooks();
        if (books.isEmpty())
        {
            System.out.println("No books available.");
            return;
        }
        System.out.println("\n----- Available Books -----");
        for (Book book : books)
        {
            System.out.printf("Title: %s, Author: %s, ISBN: %s, Available Copies: %d%n",
            book.getTitle(), book.getAuthor(), book.getIsbn(), book.getAvailableCopies());
        }
    }

    public static void removeBook(Scanner scanner)
    {
        System.out.print("\nEnter the ISBN of the book to remove: ");
        String isbn = scanner.nextLine();
        List<Book> books = FileHandler.loadBooks();
        boolean found = books.removeIf(book -> book.getIsbn().equals(isbn));
        if (found)
        {
            FileHandler.rewriteBooks(books);
            System.out.println("Book removed successfully!");
        }
        else
        {
            System.out.println("Book with ISBN " + isbn + " not found.");
        }
    }

    public static void searchBooks(Scanner scanner)
    {
        System.out.print("\nEnter title, author, or ISBN to search: ");
        String keyword = scanner.nextLine();
        List<Book> results = FileHandler.searchBooks(keyword);
        if (results.isEmpty())
        {
            System.out.println("No books matched \"" + keyword.trim() + "\".");
            return;
        }
        System.out.println("\n----- Search Results (" + results.size() + ") -----");
        for (Book book : results)
        {
            System.out.printf("Title: %s, Author: %s, ISBN: %s, Available Copies: %d%n",
            book.getTitle(), book.getAuthor(), book.getIsbn(), book.getAvailableCopies());
        }
    }
}