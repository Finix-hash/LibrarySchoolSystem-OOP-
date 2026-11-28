package model;

public class Book
{
    private String title;
    private String author;
    private String isbn;
    private int availableCopies;
    private int totalCopies;

    public Book(String title, String author, String isbn, int availableCopies, int totalCopies)
    {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.availableCopies = availableCopies;
        this.totalCopies = totalCopies;
    }
    
    public String getTitle()
    {
        return title;
    }

    public String getAuthor()
    {
        return author;
    }

    public String getIsbn()
    {
        return isbn;
    }

    public int getAvailableCopies()
    {
        return availableCopies;
    }

    public int getTotalCopies()
    {
        return totalCopies;
    }

    public void setAvailableCopies(int availableCopies)
    {
        this.availableCopies = availableCopies;
    }

    public void setTotalCopies(int totalCopies)
    {
        this.totalCopies = totalCopies;
    }

    public void addCopy(int count)
    {
        if(count >= 0)
        {
            totalCopies += count;
        }
    }
}