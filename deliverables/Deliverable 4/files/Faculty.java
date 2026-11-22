/*
 * Faculty.java
 * Faculty member. Extra data: tax, medical allowance, pension and research
 * allowance. The medical allowance can not be more than 115,000 per year.
 */
public class Faculty extends Employee {
    private double maxMedical = 115000;
    private double tax;
    private double medicalAllowance;
    private double pension;
    private double researchAllowance;

    public Faculty(int empno, String name, String address, String city,
                   double salary, String jobtitle, double tax,
                   double medicalAllowance, double pension, double researchAllowance) {
        super(empno, name, address, city, salary, jobtitle);
        this.tax = tax;
        this.pension = pension;
        this.researchAllowance = researchAllowance;
        if (medicalAllowance > maxMedical)
            this.medicalAllowance = maxMedical;
        else
            this.medicalAllowance = medicalAllowance;
    }

    @Override
    public String getCategory() {
        return "Faculty";
    }

    @Override
    public double calcGross() {
        return salary + medicalAllowance + researchAllowance;
    }

    @Override
    public double calcNet() {
        return calcGross() - tax - pension;
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Medical Allowance: " + format(medicalAllowance));
        System.out.println("Research Allowance: " + format(researchAllowance));
        System.out.println("Gross Salary: " + format(calcGross()));
        System.out.println("Net Salary: " + format(calcNet()));
        System.out.println("Pension: " + format(pension));
    }
}
