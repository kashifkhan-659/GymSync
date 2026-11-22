/*
 * Main.java
 * Test program. It stores 2 Faculty, 2 Staff and 3 Research Assistants in
 * one Employee array and displays them category by category.
 */
public class Main {
    public static void main(String[] args) {
        Employee[] emp = new Employee[7];
        emp[0] = new Faculty(1, "Umar Ali", "House 12, Satellite Town", "Rawalpindi",
                450000, "Professor", 40000, 95000, 10000, 30000);
        emp[1] = new Faculty(2, "Sara Khan", "Street 5, F-8", "Islamabad",
                300000, "Assistant Professor", 25000, 130000, 8000, 20000);
        emp[2] = new Staff(3, "Muhammad Ahmad", "House 7, Saddar", "Rawalpindi",
                120000, "Accountant", 6000, 60000, 5000, 25000);
        emp[3] = new Staff(4, "Bilal Hussain", "Block B, Gulberg", "Lahore",
                90000, "Clerk", 3000, 40000, 4000, 50000);
        emp[4] = new ResearchAssistant(5, "Ayesha Noor", "Flat 3, Bahria Town", "Islamabad",
                80000, "Research Assistant", 20000, 8000);
        emp[5] = new ResearchAssistant(6, "Hamza Tariq", "House 21, Chaklala", "Rawalpindi",
                75000, "Research Assistant", 15000, 5000);
        emp[6] = new ResearchAssistant(7, "Fatima Zahra", "Street 9, G-10", "Islamabad",
                85000, "Research Assistant", 25000, 12000);

        String lastCategory = "";
        for (Employee e : emp) {
            if (!e.getCategory().equals(lastCategory)) {
                System.out.println();
                System.out.println("Category: " + e.getCategory());
                lastCategory = e.getCategory();
            }
            e.display();
            System.out.println("------------------------------------");
        }
    }
}
