package Data;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import model.Book;
import model.FacultyMember;
import model.LibraryMember;
import model.StudentMember;


public class FileHandler
{
    private static final String STAFF_FILE = "staff.txt";
    private static final String BOOKS_FILE = "books.txt";
    private static final String MEMBERS_FILE = "members.txt";
    private static final String DELIMITER = "\\|";


    //--------------------------------------HELPERS--------------------------------------
    private static List<String[]> loadRows(String fileName)
    {
        List<String[]> rows = new ArrayList<>();
        File file = new File(fileName);
        if (!file.exists())
        {
            return rows;
        }
        try (Scanner in = new Scanner(file, StandardCharsets.UTF_8))
        {
            while (in.hasNextLine())
            {
                String line = in.nextLine().trim();
                if (!line.isEmpty())
                {
                    rows.add(line.split(DELIMITER, -1));
                }
            }
        }
        catch (IOException e)
        {
            System.out.println("[File Error] Could not load " + fileName + ": " + e.getMessage());
        }
        return rows;
    }

    
    private static void writeLines(String fileName, List<String> lines)
    {
        try (PrintWriter out = new PrintWriter(fileName, StandardCharsets.UTF_8))
        {
            for (String line : lines)
            {
                out.println(line);
            }
        }
        catch (IOException e)
        {
            System.out.println("[File Error] Could not save " + fileName + ": " + e.getMessage());
        }
    }

    
    private static void appendRow(String fileName, String... fields)
    {
        try (FileWriter writer = new FileWriter(fileName, true))
        {
            writer.write(String.join("|", fields) + "\n");
        } catch (IOException e)
        {
            System.out.println("[File Error] Could not save " + fileName + ": " + e.getMessage());
        }
    }

    private static String safe(String s)
    {
        return s == null ? "" : s.trim();
    }


    //--------------------------------------STAFF--------------------------------------
    public static List<String[]> loadStaff()
    {
        return loadRows(STAFF_FILE);
    }


    //--------------------------------------MEMBERS--------------------------------------
    public static void saveMember(List<LibraryMember> members)
    {
        List<String> lines = new ArrayList<>();
        for (LibraryMember member : members)
        {
            lines.add(String.join("|", memberType(member), safe(member.getName()),
            safe(member.getMemberID()), safe(member.getPassword())));
        }
        writeLines(MEMBERS_FILE, lines);
    }

    public static List<LibraryMember> loadMembers()
    {
        List<LibraryMember> members = new ArrayList<>();
        for (String[] parts : loadRows(MEMBERS_FILE))
        {
            if (parts.length < 4)
            {
                System.out.println("[File Warning] Skipping malformed member row: " + String.join("|", parts));
                continue;
            }
            members.add(createMember(parts));
        }
        return members;
    }

    public static void rewriteMembers(List<LibraryMember> members)
    {
        saveMember(members);
    }

    public static LibraryMember loadMembers(String memberId, String password)
    {
        if (memberId == null || password == null)
        {
            return null;
        }
        String id = memberId.trim();
        String pass = password.trim();
        for (LibraryMember member : loadMembers())
        {
            if (member.getMemberID().equals(id) && member.verifyPassword(pass))
            {
                return member;
            }
        }
        return null;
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
        for (LibraryMember member : loadMembers())
        {
            if (member.getMemberID().toLowerCase().contains(key)
                    || member.getName().toLowerCase().contains(key))
            {
                results.add(member);
            }
        }
        return results;
    }

    private static String memberType(LibraryMember member)
    {
        if (member instanceof StudentMember)
        {
            return "STUDENT";
        }
        if (member instanceof FacultyMember)
        {
            return "FACULTY";
        }
        return "MEMBER";
    }

    private static LibraryMember createMember(String[] parts)
    {
        switch (parts[0].toUpperCase())
        {
            case "STUDENT":
                return new StudentMember(parts[1], parts[2], parts[3], 0.0);
            case "FACULTY":
                return new FacultyMember(parts[1], parts[2], parts[3], 0.0);
            default:
                return new LibraryMember(parts[1], parts[2], parts[3], 0.0);
        }
    }


    //--------------------------------------BOOKS--------------------------------------
    public static void saveBook(String title, String author, String isbn, int availableCopies)
    {
        appendRow(BOOKS_FILE, safe(title), safe(author), safe(isbn), String.valueOf(availableCopies));
    }

    public static List<Book> loadBooks()
    {
        List<Book> books = new ArrayList<>();
        for (String[] parts : loadRows(BOOKS_FILE))
        {
            if (parts.length < 4)
            {
                System.out.println("[File Warning] Skipping malformed book row: " + String.join("|", parts));
                continue;
            }
            try
            {
                books.add(new Book(parts[0], parts[1], parts[2], Integer.parseInt(parts[3])));
            }
            catch (NumberFormatException e)
            {
                System.out.println("[File Warning] Skipping malformed book row: " + String.join("|", parts));
            }
        }
        return books;
    }

    public static void rewriteBooks(List<Book> books)
    {
        List<String> lines = new ArrayList<>();
        for (Book book : books)
        {
            lines.add(String.join("|", safe(book.getTitle()), safe(book.getAuthor()),
            safe(book.getIsbn()), String.valueOf(book.getAvailableCopies())));
        }
        writeLines(BOOKS_FILE, lines);
    }

    public static List<Book> searchBooks(String keyword)
    {
        List<Book> results = new ArrayList<>();
        if (keyword == null)
        {
            return results;
        }
        String key = keyword.trim().toLowerCase();
        if (key.isEmpty())
        {
            return results;
        }
        for (Book book : loadBooks())
        {
            if (book.getTitle().toLowerCase().contains(key) || book.getAuthor().toLowerCase().contains(key)
                || book.getIsbn().toLowerCase().contains(key))
            {
                results.add(book);
            }
        }
        return results;
    }
}