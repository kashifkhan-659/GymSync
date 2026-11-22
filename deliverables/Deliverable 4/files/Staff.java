/*
 * Staff.java
 * Staff member. Extra data: tax, medical allowance, pension and bonus.
 * The medical allowance can not be more than 115,000 per year and the
 * bonus can not be more than 40,000 per year.
 */
public class Staff extends Employee {
    private double maxMedical = 115000;
    private double maxBonus = 40000;
    private double tax;
    private double medicalAllowance;
    private double pension;
    private double bonus;

    public Staff(int empno, String name, String address, String city,
                 double salary, String jobtitle, double tax,
                 double medicalAllowance, double pension, double bonus) {
        super(empno, name, address, city, salary, jobtitle);
        this.tax = tax;
        this.pension = pension;
        if (medicalAllowance > maxMedical)
            this.medicalAllowance = maxMedical;
        else
            this.medicalAllowance = medicalAllowance;
        if (bonus > maxBonus)
            this.bonus = maxBonus;
        else
            this.bonus = bonus;
    }

    @Override
    public String getCategory() {
        return "Staff";
    }

    @Override
    public double calcGross() {
        return salary + medicalAllowance + bonus;
    }

    @Override
    public double calcNet() {
        return calcGross() - tax - pension;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Medical Allowance: " + format(medicalAllowance));
        System.out.println("Bonus: " + format(bonus));
        System.out.println("Gross Salary: " + format(calcGross()));
        System.out.println("Net Salary: " + format(calcNet()));
        System.out.println("Pension: " + format(pension));
    }
}
