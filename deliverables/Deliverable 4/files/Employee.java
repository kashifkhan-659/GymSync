/*
 * Employee.java
 * Parent class of all employees. It stores the common data (empno, name,
 * address, city, salary, jobtitle). Faculty, Staff and ResearchAssistant
 * inherit from this class and write their own salary calculations.
 */
public abstract class Employee {
    private int empno;
    private String name;
    private String address;
    private String city;
    protected double salary;
    private String jobtitle;

    public Employee(int empno, String name, String address, String city,
                    double salary, String jobtitle) {
        this.empno = empno;
        this.name = name;
        this.address = address;
        this.city = city;
        this.salary = salary;
        this.jobtitle = jobtitle;
    }

    public int getEmpno() { return empno; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getCity() { return city; }
    public double getSalary() { return salary; }
    public String getJobtitle() { return jobtitle; }

    public abstract String getCategory();
    public abstract double calcGross();
    public abstract double calcNet();

    protected String format(double amount) {
        return String.format("%,.0f", amount);
    }

    public void display() {
        System.out.println("Employee name: " + name);
        System.out.println("Job Title: " + jobtitle);
        System.out.println("Salary: " + format(salary));
    }
}
