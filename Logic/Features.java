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
    //--------------------------------------MEMBERS FEATURES--------------------------------------
    public static void viewAvailableBooks()
    {
        List <Book> books = FileHandler.loadBooks();
        List <Book> availableBooks = new ArrayList<>();
        for (Book b : books)
        {
            if (b.getAvailableCopies() > 0)
            {
                availableBooks.add(b);
            }
        }

        if (availableBooks.isEmpty())
        {
            System.out.println("\nNo books are currently available for borrowing.");
            return;
        }
        
        System.out.println("\n----- AVAILABLE BOOKS FOR BORROWING -----");
        for (Book b : availableBooks)
        {
            System.out.printf("Title: %s | Author: %s | ISBN: %s | Available Copies: %d%n",
            b.getTitle(), b.getAuthor(), b.getIsbn(), b.getAvailableCopies());
        }
    }


    public static List<Book> findBooks(String keyword, boolean availableOnly)
    {
        List<Book> matches = new ArrayList<>();
        String query = keyword == null ? "" : keyword.trim().toLowerCase();

        for (Book book : FileHandler.loadBooks())
        {
            if (availableOnly && book.getAvailableCopies() <= 0)
            {
                continue;
            }

            boolean matchesQuery = query.isEmpty()
                    || book.getTitle().toLowerCase().contains(query)
                    || book.getAuthor().toLowerCase().contains(query)
                    || book.getIsbn().toLowerCase().contains(query);

            if (matchesQuery)
            {
                matches.add(book);
            }
        }
        return matches;
    }


    public static String memberType(LibraryMember member)
    {
        if (member instanceof StudentMember)
        {
            return "Student";
        }
        if (member instanceof FacultyMember)
        {
            return "Faculty";
        }
        return "Member";
    }


    public static int borrowLimit(LibraryMember member)
    {
        if (member instanceof StudentMember)
        {
            return ((StudentMember) member).getMaxBorrowLimit();
        }
        if (member instanceof FacultyMember)
        {
            return ((FacultyMember) member).getBorrowLimit();
        }
        return 3;
    }


    public static List<String[]> currentBorrowRecords(LibraryMember member)
    {
        List<String[]> currentRecords = new ArrayList<>();
        if (member == null)
        {
            return currentRecords;
        }

        for (String[] record : FileHandler.loadBorrowRecords())
        {
            if (record.length >= 4
                    && record[0].equalsIgnoreCase(member.getMemberID())
                    && record[3].equalsIgnoreCase("BORROWED"))
            {
                currentRecords.add(record);
            }
        }
        return currentRecords;
    }


    public static List<String[]> returnedBorrowRecords(LibraryMember member)
    {
        List<String[]> history = new ArrayList<>();
        if (member == null)
        {
            return history;
        }

        for (String[] record : FileHandler.loadBorrowRecords())
        {
            if (record.length >= 4
                    && record[0].equalsIgnoreCase(member.getMemberID())
                    && record[3].equalsIgnoreCase("RETURNED"))
            {
                history.add(record);
            }
        }
        return history;
    }


    public static int currentBorrowCount(LibraryMember member)
    {
        return currentBorrowRecords(member).size();
    }


    public static int remainingBorrows(LibraryMember member)
    {
        return Math.max(0, borrowLimit(member) - currentBorrowCount(member));
    }


    public static LibraryMember updatePassword(LibraryMember currentMember, String newPassword)
    {
        if (currentMember == null || newPassword == null || newPassword.trim().isEmpty())
        {
            return null;
        }

        List<LibraryMember> members = allMembers();
        for (int i = 0; i < members.size(); i++)
        {
            LibraryMember member = members.get(i);
            if (member.getMemberID().equalsIgnoreCase(currentMember.getMemberID()))
            {
                LibraryMember updatedMember;
                if (member instanceof StudentMember)
                {
                    updatedMember = new StudentMember(member.getName(), member.getMemberID(),
                            newPassword, member.getPenaltyBalance());
                }
                else if (member instanceof FacultyMember)
                {
                    updatedMember = new FacultyMember(member.getName(), member.getMemberID(),
                            newPassword, member.getPenaltyBalance());
                }
                else
                {
                    updatedMember = new LibraryMember(member.getName(), member.getMemberID(),
                            newPassword, member.getPenaltyBalance());
                }

                members.set(i, updatedMember);
                FileHandler.rewriteMembers(members);
                return updatedMember;
            }
        }
        return null;
    }


    public static void viewProfile(LibraryMember member)
    {
        String type = memberType(member);
        int maxLimit = borrowLimit(member);
        int currentBorrowedCount = currentBorrowCount(member);
        int remaining = remainingBorrows(member);

        System.out.println("\n----- MEMBER PROFILE -----");
        System.out.println("Name: " + member.getName());
        System.out.println("Member ID: " + member.getMemberID());
        System.out.println("Member Type: " + type);
        System.out.printf("Borrowing Limit: %d/%d borrowed (%d available borrows remaining)%n", currentBorrowedCount, maxLimit, remaining);
        System.out.println("Penalty Balance: P" + member.getPenaltyBalance());
    }


    public static void viewActivity(LibraryMember member)
    {
        List<String[]> records = FileHandler.loadBorrowRecords();
        List<String[]> memberRecords = new ArrayList<>();

        for (String[] record : records)
        {
            if (record.length >= 4 && record[0].equalsIgnoreCase(member.getMemberID()))
            {
                memberRecords.add(record);
            }
        }

        if (memberRecords.isEmpty())
        {
            System.out.println("\nNo activity records found for member: " + member.getName());
            return;
        }

        System.out.println("\n----- CURRENTLY BORROWED BOOKS -----");
        boolean hasCurrent = false;
        for (String[] record : memberRecords)
        {
            if (record[3].equalsIgnoreCase("BORROWED"))
            {
                System.out.printf("Title: %s (ISBN: %s) [Status: BORROWED]%n", record[2], record[1]);
                hasCurrent = true;
            }
        }
        if (!hasCurrent)
        {
            System.out.println("No currently borrowed books.");
        }

        System.out.println("\n----- BORROWING HISTORY -----");
        boolean hasHistory = false;
        for (String[] record : memberRecords)
        {
            if (record[3].equalsIgnoreCase("RETURNED"))
            {
                System.out.printf("Title: %s (ISBN: %s) [Status: RETURNED]%n", record[2], record[1]);
                hasHistory = true;
            }
        }
        if (!hasHistory)
        {
            System.out.println("No past returned books.");
        }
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

        LibraryMember updatedCurrentMember = updatePassword(member, newPassword);
        if (updatedCurrentMember == null)
        {
            System.out.println("Member account not found. Password change failed.");
            return member;
        }
        System.out.println("Password updated successfully!");
        return updatedCurrentMember;
    }

    //--------------------------------------STAFF FEATURES--------------------------------------

    public static List<LibraryMember> allMembers()
    {
        return FileHandler.loadMembers();
    }


    public static boolean addMember(LibraryMember newMember)
    {
        if (newMember == null || !isSafeMemberField(newMember.getName())
                || !isSafeMemberField(newMember.getMemberID())
                || !isSafeMemberField(newMember.getPassword()))
        {
            return false;
        }

        List<LibraryMember> members = allMembers();
        for (LibraryMember member : members)
        {
            if (member.getMemberID().equalsIgnoreCase(newMember.getMemberID().trim()))
            {
                return false;
            }
        }

        members.add(newMember);
        FileHandler.rewriteMembers(members);
        return true;
    }


    public static boolean removeMember(String memberId)
    {
        if (memberId == null || memberId.trim().isEmpty())
        {
            return false;
        }

        String id = memberId.trim();
        for (String[] record : FileHandler.loadBorrowRecords())
        {
            if (record.length >= 4 && record[0].equalsIgnoreCase(id)
                    && record[3].equalsIgnoreCase("BORROWED"))
            {
                return false;
            }
        }

        List<LibraryMember> members = allMembers();
        boolean removed = members.removeIf(member -> member.getMemberID().equalsIgnoreCase(id));
        if (removed)
        {
            FileHandler.rewriteMembers(members);
        }
        return removed;
    }


    public static boolean addPenalty(String memberId, double amount)
    {
        if (memberId == null || memberId.trim().isEmpty()
                || !Double.isFinite(amount) || amount <= 0.0)
        {
            return false;
        }

        List<LibraryMember> members = allMembers();
        for (LibraryMember member : members)
        {
            if (member.getMemberID().equalsIgnoreCase(memberId.trim()))
            {
                member.setPenaltyBalance(member.getPenaltyBalance() + amount);
                FileHandler.rewriteMembers(members);
                return true;
            }
        }
        return false;
    }


    public static boolean clearPenalty(String memberId)
    {
        if (memberId == null || memberId.trim().isEmpty())
        {
            return false;
        }

        List<LibraryMember> members = allMembers();
        for (LibraryMember member : members)
        {
            if (member.getMemberID().equalsIgnoreCase(memberId.trim()))
            {
                member.setPenaltyBalance(0.0);
                FileHandler.rewriteMembers(members);
                return true;
            }
        }
        return false;
    }


    private static boolean isSafeMemberField(String value)
    {
        return value != null && !value.trim().isEmpty()
                && !value.contains("|") && !value.contains("\n") && !value.contains("\r");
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

        if (addMember(newMember))
        {
            System.out.println("Member added successfully!");
        }
        else
        {
            System.out.println("Member details are invalid or the ID is already in use.");
        }
    }


    public static void removeMember(Scanner scanner)
    {
        System.out.print("\nEnter the Member ID of the member to remove: ");
        String memberId = scanner.nextLine();

        if (removeMember(memberId))
        {
            System.out.println("Member removed successfully!");
        }
        else
        {
            System.out.println("Member not found or cannot be removed while books are borrowed.");
        }
    }


    public static void viewAllMembers()
    {
        List<LibraryMember> members = allMembers();
        List<String[]> borrowRecords = FileHandler.loadBorrowRecords();
        
        if (members.isEmpty())
        {
            System.out.println("No members available.");
            return;
        }

        System.out.println("\n----- REGISTERED MEMBERS -----");
        for (LibraryMember member : members)
        {
            String type = "Member";

            if (member instanceof StudentMember)
            {
                type = "Student";
            }
            else if (member instanceof FacultyMember)
            {
                type = "Faculty";
            }

            List<String> borrowedBooks = new ArrayList<>();
            for (String[] record : borrowRecords)
            {
                if (record.length >= 4 && record[0].equalsIgnoreCase(member.getMemberID()) && record[3].equalsIgnoreCase("BORROWED"))
                {
                    borrowedBooks.add(record[2]);
                }
            }

            String borrowedStr;
            if (borrowedBooks.isEmpty())
            {
                borrowedStr = "None";
            }
            else
            {
                borrowedStr = String.join(", ", borrowedBooks);
            }

            String penaltyStr;
            if (member.getPenaltyBalance() > 0)
            {
                penaltyStr = String.format("P%.2f", member.getPenaltyBalance());
            }
            else
            {
                penaltyStr = "P0.00";
            }
            
            System.out.printf("Name: %s | ID: %s | Type: %s | Penalty: %s%n -> Currently Borrowed: %s%n%n",
            member.getName(), member.getMemberID(), type, penaltyStr, borrowedStr);
        }
    }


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
        for (LibraryMember member : allMembers())
        {
            if (member.getMemberID().toLowerCase().contains(key) || member.getName().toLowerCase().contains(key))
            {
                results.add(member);
            }
        }
        return results;
    }


    public static void searchMembers(Scanner scanner)
    {
        System.out.print("\nEnter member ID or name to search: ");
        String keyword = scanner.nextLine();
        List<LibraryMember> results = searchMembers(keyword);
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


    public static void manageMembers(Scanner scanner)
    {
        System.out.println("\n----- MANAGE MEMBERS -----");
        System.out.println("1. Assign Book Borrow to Member");
        System.out.println("2. Assign Penalty to Member");
        System.out.println("3. Change Status of Penalty");
        System.out.print("Choice: ");
        String choice = scanner.nextLine().trim();

        if (choice.equals("1"))
        {
            System.out.print("\nEnter Member ID: ");
            String memberId = scanner.nextLine().trim();
            System.out.print("Enter Book ISBN to borrow: ");
            String isbn = scanner.nextLine().trim();
            
            List<Book> books = FileHandler.loadBooks();
            Book targetBook = null;
            for (Book book : books)
            {
                if (book.getIsbn().equalsIgnoreCase(isbn))
                {
                    targetBook = book;
                    break;
                }
            }

            if (targetBook == null || targetBook.getAvailableCopies() <= 0)
            {
                System.out.println("\nBook unavailable or ISBN invalid.");
                return;
            }
            
            targetBook.setAvailableCopies(targetBook.getAvailableCopies() - 1);
            FileHandler.rewriteBooks(books);
            FileHandler.addBorrowRecord(memberId, targetBook.getIsbn(), targetBook.getTitle(), "BORROWED");
            System.out.println("Successfully assigned borrow of \"" + targetBook.getTitle() + "\" to Member " + memberId);
        }
        else if (choice.equals("2"))
        {
            System.out.print("\nEnter Member ID: ");
            String memberId = scanner.nextLine().trim();
            System.out.print("Enter Penalty Amount to Add (P): ");
            double penaltyAmount;
            try
            {
                penaltyAmount = Double.parseDouble(scanner.nextLine().trim());
            }
            catch (NumberFormatException e)
            {
                System.out.println("\nInvalid penalty amount.");
                return;
            }

            if (addPenalty(memberId, penaltyAmount))
            {
                System.out.println("Successfully assigned penalty of P" + penaltyAmount + " to Member " + memberId);
            }
            else
            {
                System.out.println("Member ID not found or penalty amount is invalid.");
            }
        }
        else if (choice.equals("3"))
        {
            System.out.print("\nEnter Member ID: ");
            String memberId = scanner.nextLine().trim();

            if (clearPenalty(memberId))
            {
                System.out.println("\nSuccessfully changed penalty status for Member " + memberId);
            }
            else
            {
                System.out.println("\nMember ID not found.");
            }
        }
        else
        {
            System.out.println("Invalid choice.");
        }
    }


    //--------------------------------------BOOKS FEATURES--------------------------------------
    public static void addNewBook(Scanner scanner)
    {
        System.out.print("\nEnter book title: ");
        String title = scanner.nextLine();
        System.out.print("Enter book author: ");
        String author = scanner.nextLine();
        System.out.print("Enter book ISBN: ");
        String isbn = scanner.nextLine();
        System.out.print("Enter total number of copies: ");
        int totalCopies;
        try
        {
            totalCopies = Integer.parseInt(scanner.nextLine().trim());
        }
        catch (NumberFormatException e)
        {
            System.out.println("Invalid number of total copies. Book not added.");
            return;
        }

        FileHandler.saveBook(title, author, isbn, totalCopies);
        System.out.println("Book added successfully!");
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


    public static void viewAllBooks()
    {
        List<Book> books = FileHandler.loadBooks();
        if (books.isEmpty())
        {
            System.out.println("No books in library system.");
            return;
        }
        System.out.println("\n----- All Library Books -----");
        for (Book book : books)
        {
            System.out.printf("Title: %s | Author: %s | ISBN: %s | Total Copies: %d | Available Copies: %d%n",
            book.getTitle(), book.getAuthor(), book.getIsbn(), book.getTotalCopies(), book.getAvailableCopies());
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
            System.out.printf("Title: %s, Author: %s, ISBN: %s, Total Copies: %d, Available Copies: %d%n",
            book.getTitle(), book.getAuthor(), book.getIsbn(), book.getTotalCopies(), book.getAvailableCopies());
        }
    }


    public static void manageBooks(Scanner scanner)
    {
        System.out.println("\n----- MANAGE BOOKS -----");
        System.out.println("1. Return a Borrowed Book");
        System.out.println("2. Edit Total Physical Copies of a Book");
        System.out.print("Choice: ");
        String choice = scanner.nextLine().trim();

        if (choice.equals("1"))
        {
            System.out.print("\nEnter Member ID returning book: ");
            String memberId = scanner.nextLine().trim();
            System.out.print("Enter Book ISBN returned: ");
            String isbn = scanner.nextLine().trim();

            List<String[]> records = FileHandler.loadBorrowRecords();
            boolean found = false;
            for (String[] record : records)
            {
                if (record.length >= 4 && record[0].equalsIgnoreCase(memberId) &&
                record[1].equalsIgnoreCase(isbn) && record[3].equalsIgnoreCase("BORROWED"))
                {
                    record[3] = "RETURNED";
                    found = true;
                    break;
                }
            }

            if (found)
            {
                FileHandler.rewriteBorrowRecords(records);
                List<Book> allBooks = FileHandler.loadBooks();
                for (Book book : allBooks)
                {
                    if (book.getIsbn().equalsIgnoreCase(isbn))
                    {
                        book.setAvailableCopies(Math.min(book.getTotalCopies(), book.getAvailableCopies() + 1));
                        break;
                    }
                }
                FileHandler.rewriteBooks(allBooks);
                System.out.println("Book returned successfully.");
            }
            else
            {
                System.out.println("No matching borrow record found for Member ID " + memberId + " and Book ISBN " + isbn);
            }
        }
        else if (choice.equals("2"))
        {
            System.out.print("\nEnter Book ISBN to edit: ");
            String isbn = scanner.nextLine().trim();
            
            List<Book> books = FileHandler.loadBooks();
            Book targetBook = null;
            for (Book book : books)
            {
                if (book.getIsbn().equalsIgnoreCase(isbn))
                {
                    targetBook = book;
                    break;
                }
            }

            if (targetBook == null)
            {
                System.out.println("Book with ISBN " + isbn + " not found.");
                return;
            }

            System.out.println("Current Total Copies: " + targetBook.getTotalCopies() + " | Available Copies: " + targetBook.getAvailableCopies());
            System.out.print("Enter New Total Copies Count: ");
            try
            {
                int newTotal = Integer.parseInt(scanner.nextLine().trim());
                int diff = newTotal - targetBook.getTotalCopies();
                targetBook.setTotalCopies(newTotal);
                targetBook.setAvailableCopies(Math.max(0, targetBook.getAvailableCopies() + diff));
                FileHandler.rewriteBooks(books);
                System.out.println("Book inventory updated successfully!");
            }
            catch (Exception e)
            {
                System.out.println("Invalid number.");
            }
        }
    }
}
