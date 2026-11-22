package model;

public class StudentMember extends LibraryMember
{
    public StudentMember (String name, String memberId, String password, double penaltyBalance)
    {
        super(name, memberId, password, penaltyBalance);
    }

    public int getMaxBorrowLimit()
    {
        return 3;
    }   
}
