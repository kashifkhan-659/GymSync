/*
 * ResearchAssistant.java
 * Research assistant. Extra data: research fund and overtime.
 * A research assistant has no tax or pension, so net salary is equal
 * to gross salary.
 */
public class ResearchAssistant extends Employee {
    private double researchFund;
    private double overtime;

    public ResearchAssistant(int empno, String name, String address, String city,
                             double salary, String jobtitle,
                             double researchFund, double overtime) {
        super(empno, name, address, city, salary, jobtitle);
        this.researchFund = researchFund;
        this.overtime = overtime;
    }

    @Override
    public String getCategory() {
        return "Research Assistant";
    }

    @Override
    public double calcGross() {
        return salary + researchFund + overtime;
    }

    @Override
    public double calcNet() {
        return calcGross();
    }

    @Override
    public void display() {
        super.display();
        System.out.println("Research Fund: " + format(researchFund));
        System.out.println("Overtime: " + format(overtime));
        System.out.println("Gross Salary: " + format(calcGross()));
        System.out.println("Net Salary: " + format(calcNet()));
    }
}
