package model;

public class Book
{
    private String title;
    private String author;
    private String isbn;
    private int availableCopies;

    public Book(String title, String author, String isbn, int availableCopies)
    {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.availableCopies = availableCopies;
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

    public boolean borrowCopy()
    {
        if(availableCopies > 0)
        {
            availableCopies--;
            return true;
        }
        return false;
    }

    public void returnCopy()
    {
        availableCopies++;
    }

    public void addCopy(int count)
    {
        if(count >= 0)
        {
            availableCopies += count;
        }
    }
}