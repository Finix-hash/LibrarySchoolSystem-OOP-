package Console;
import Data.FileHandler;
import Logic.Features;
import java.util.Scanner;
import model.LibraryMember;

public class Main
{
    //--------------------------------------MAIN--------------------------------------
    //--------------------------------------MAIN--------------------------------------
    //--------------------------------------MAIN--------------------------------------
    public static void main(String[] args)
    {
        Scanner scanner = new Scanner(System.in);

        while (true)
        {
            printMainMenu();

            switch (scanner.nextLine())
            {
                case "1":
                    if (staffLogin(scanner))
                    {
                        StaffMenu(scanner);
                    }
                    break;
                case "2":
                    LibraryMember member = memberLogin(scanner);
                    if (member != null)
                    {
                        handleMemberFeatures(scanner, member);
                    }
                    break;
                case "3":
                    System.out.println("Exiting...");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }

    private static void printMainMenu()
    {
        System.out.println();
        System.out.println("----- MAIN MENU -----");
        System.out.println("1. Staff login");
        System.out.println("2. Member login");
        System.out.println("3. Exit");
    }

    private static void printStaffMenu()
    {
        System.out.println("\n----- STAFF MENU -----");
        System.out.println("1. Add new member");
        System.out.println("2. Remove member");
        System.out.println("3. View all members");
        System.out.println("------------------------");
        System.out.println("4. Add new book");
        System.out.println("5. View all books");
        System.out.println("6. Remove book");
        System.out.println("7. Search books");
        System.out.println("8. Search members");
        System.out.println("9. Logout");
    }

    private static void printMemberMenu()
    {
        System.out.println("\n----- MEMBER MENU -----");
        System.out.println("1. View available books");
        System.out.println("2. Search for a book");
        System.out.println("3. View profile");
        System.out.println("4. Change password");
        System.out.println("5. Logout");
    }


    //--------------------------------------STAFF FEATURES--------------------------------------
    //--------------------------------------STAFF FEATURES--------------------------------------
    //--------------------------------------STAFF FEATURES--------------------------------------
    private static boolean staffLogin(Scanner scanner)
    {
        System.out.print("Enter Staff ID: ");
        String staffId = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();
        for (String[] staff : FileHandler.loadStaff())
        {
            if (staff.length < 3)
            {
                System.out.println("[File Warning] Skipping malformed staff row: " + String.join("|", staff));
                continue;
            }
            if (staff[1].equals(staffId) && staff[2].equals(password))
            {
                System.out.println("Login successful! Welcome, " + staff[0] + ".");
                return true;
            }
        }
        System.out.println("Invalid Staff ID or Password. Access denied.");
        return false;
    }

    public static void StaffMenu(Scanner scanner)
    {
        while (true)
        {
            printStaffMenu();
            String choice = scanner.nextLine();
            switch (choice)
            {
                case "1":
                    Features.addNewMember(scanner);
                    break;
                case "2":
                    Features.removeMember(scanner);
                    break;
                case "3":
                    Features.viewAllMembers();
                    break;
                case "4":
                    Features.addNewBook(scanner);
                    break;
                case "5":
                    Features.viewAllBooks();
                    break;
                case "6":
                    Features.removeBook(scanner);
                    break;
                case "7":
                    Features.searchBooks(scanner);
                    break;
                case "8":
                    Features.searchMembers(scanner);
                    break;
                case "9":
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }


    //--------------------------------------MEMBER FEATURES--------------------------------------
    //--------------------------------------MEMBER FEATURES--------------------------------------
    //--------------------------------------MEMBER FEATURES--------------------------------------
    private static LibraryMember memberLogin(Scanner scanner)
    {
        System.out.print("Enter Member ID: ");
        String memberId = scanner.nextLine();
        System.out.print("Enter Password: ");
        String password = scanner.nextLine();

        LibraryMember member = FileHandler.loadMembers(memberId, password);
        if (member != null)
        {
            System.out.println("Login successful! Welcome, " + member.getName() + ".");
            return member;
        }
        System.out.println("Invalid Member ID or Password. Access denied.");
        return null;
    }

    public static void handleMemberFeatures(Scanner scanner, LibraryMember member)
    {
        while (true)
        {
            printMemberMenu();
            String choice = scanner.nextLine();
            switch (choice)
            {
                case "1":
                    Features.viewAllBooks();
                    break;
                case "2":
                    Features.searchBooks(scanner);
                    break;
                case "3":
                    Features.viewProfile(member);
                    break;
                case "4":
                    member = Features.changePassword(scanner, member);
                    break;
                case "5":
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
            }
        }
    }
}