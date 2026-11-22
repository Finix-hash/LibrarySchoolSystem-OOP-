package model;
public class FacultyMember extends LibraryMember
{
    public FacultyMember (String name, String memberId, String password, double penaltyBalance)
    {
        super(name, memberId, password, penaltyBalance);
    }

    
    public int getBorrowLimit()
    {
        return 10;
    }
}