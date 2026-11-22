
package model;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Loan
{
    private String memberId;
    private String isbn;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    
    public Loan(String memberId, String isbn, LocalDate borrowDate, LocalDate dueDate)
    {
        this.memberId = memberId;
        this.isbn = isbn;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = null; 
        
    }
    
    public Loan(String memberId, String isbn, LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate)
    {
        this.memberId = memberId;
        this.isbn = isbn;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }
    
    public String getMemberId()
    {
        return memberId;
    }
    
    public String getIsbn()
    {
        return isbn;
    }
    
    public LocalDate getBorrowDate()
    {
        return borrowDate;
    }

    public LocalDate getDueDate()
    {
        return dueDate;
    }

    public LocalDate getReturnDate()
    {
        return returnDate;
    }

    public boolean IsActive()
    {
        return returnDate == null;
    }

    public void markReturned(LocalDate date) 
    {
        this.returnDate = date;
    }

    public Long daysOverdue(LocalDate onDate) 
    {
        LocalDate end = (returnDate != null) ? returnDate : onDate;
        if (!end.isAfter(dueDate)) 
        {
            return 0L;
        }
        return ChronoUnit.DAYS.between(dueDate, end);
    }
}

