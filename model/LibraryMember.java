package model;

public class LibraryMember
{
    private String name;
    private String memberID;
    private String password;
    private double penaltyBalance;

    public LibraryMember(String name, String memberID, String password, double penaltyBalance)
    {
        this.name = name;
        this.memberID = memberID;
        this.password = password;
        this.penaltyBalance = penaltyBalance;
    }
    
    public String getName()
    {
        return name;
    }

    public String getMemberID()
    {
        return memberID;
    }

    public String getPassword()
    {
        return password;
    }

    public double getPenaltyBalance()
    {
        return penaltyBalance;
    }

    public void setPenaltyBalance(double penaltyBalance)
    {
        this.penaltyBalance = penaltyBalance;
    }

    public boolean verifyPassword (String inputPassword)
    {
        return this.password.equals(inputPassword);
    }
}