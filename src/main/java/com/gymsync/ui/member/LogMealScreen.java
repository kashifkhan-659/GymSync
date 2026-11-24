package com.gymsync.ui.member;

import com.gymsync.bl.controller.MealController;
import com.gymsync.bl.domain.Food;
import com.gymsync.bl.domain.NutritionInfo;
import com.gymsync.ui.Dialogs;
import com.gymsync.ui.Form;
import com.gymsync.ui.Format;
import com.gymsync.ui.Theme;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * UC-04 screen: meal type, recent foods + search, food details, portion, running meal totals, confirm
 * with the day's total against the target (12a). "New food" adds an unknown food (6a).
 */
public class LogMealScreen extends JPanel {

    private final MealController controller;
    private final List<Food> shown = new ArrayList<>();
    private final DefaultListModel<String> foodNames = new DefaultListModel<>();
    private final JList<String> foodList = new JList<>(foodNames);
    private final JLabel listTitle = new JLabel("Recent foods");
    private final JLabel details = new JLabel(" ");
    private final JLabel mealTotals = new JLabel("This meal: 0 kcal");
    private final JTextField portion = new JTextField("1", 5);
    private final JTextField keyword = new JTextField(16);
    private final List<JComponent> logging = new ArrayList<>();

    public LogMealScreen(MealController controller) {
        super(new BorderLayout());
        this.controller = controller;
        controller.selectLogMeal(); // steps 1-2

        JComboBox<String> mealType = new JComboBox<>(MealController.MEAL_TYPES.toArray(String[]::new));
        JButton start = new JButton("Start meal");
        JButton search = new JButton("Search");
        JButton newFood = new JButton("New food...");
        JButton add = new JButton("Add food");
        JButton confirm = Theme.primary(new JButton("Confirm meal"));
        JScrollPane listPane = new JScrollPane(foodList);
        listPane.setPreferredSize(new Dimension(320, 150));
        logging.addAll(List.of(keyword, search, newFood, foodList, portion, add, confirm));
        logging.forEach(c -> c.setEnabled(false));

        start.addActionListener(e -> Dialogs.attempt(this, () -> {
            show("Recent foods", controller.selectMealType(mealType.getItemAt(mealType.getSelectedIndex()))); // steps 3-4
            logging.forEach(c -> c.setEnabled(true));
            mealType.setEnabled(false);
            start.setEnabled(false);
        }));
        search.addActionListener(e -> Dialogs.attempt(this, () -> {
            List<Food> found = controller.searchFood(keyword.getText()); // steps 5-6
            show("Search results", found);
            if (found.isEmpty()) {
                Dialogs.info(this, "No food found. Use 'New food...' to add it with approximate values.");
            }
        }));
        keyword.addActionListener(e -> search.doClick());
        foodList.addListSelectionListener(e -> {
            int i = foodList.getSelectedIndex();
            if (!e.getValueIsAdjusting() && i >= 0) {
                Dialogs.attempt(this, () -> {
                    controller.selectFood(shown.get(i).getFoodId()); // steps 7-8
                    details.setText(controller.getDetails());
                });
            }
        });
        add.addActionListener(e -> Dialogs.attempt(this, () -> {
            int i = foodList.getSelectedIndex();
            if (i < 0) {
                Dialogs.error(this, "Select a food first.");
                return;
            }
            NutritionInfo n = controller.addFood(shown.get(i).getFoodId(), Form.number(portion, "the portion")); // 9-10
            mealTotals.setText("This meal: " + Format.number(n.getCalories()) + " kcal, protein "
                    + Format.number(n.getProtein()) + " g, carbs " + Format.number(n.getCarbs()) + " g, fat "
                    + Format.number(n.getFat()) + " g");
        }));
        newFood.addActionListener(e -> newFood());
        confirm.addActionListener(e -> Dialogs.attempt(this, () -> {
            NutritionInfo day = controller.confirmMeal(); // steps 11-12
            logging.forEach(c -> c.setEnabled(false));
            String text = "Meal saved.\nToday: " + Format.number(day.getCalories()) + " kcal of your "
                    + Format.number(controller.getCalorieTarget()) + " kcal target.";
            Dialogs.info(this, controller.isOverTarget()
                    ? text + "\nNotice: you are over your daily calorie target." : text); // 12a
        }));

        JPanel meal = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        meal.add(mealType);
        meal.add(start);
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        searchRow.add(keyword);
        searchRow.add(search);
        searchRow.add(newFood);
        add(Form.title("Log Meals - " + LocalDate.now()), BorderLayout.NORTH);
        add(new Form().add("Meal type", meal).add("Find food", searchRow).row(listTitle).row(listPane).row(details)
                .add("Portion (servings)", portion).row(add).row(mealTotals).row(confirm), BorderLayout.CENTER);
    }

    private void show(String title, List<Food> foods) {
        listTitle.setText(title);
        shown.clear();
        shown.addAll(foods);
        foodNames.clear();
        foods.forEach(f -> foodNames.addElement(f.getName()));
        details.setText(" ");
    }

    private void newFood() { // 6a
        JTextField name = new JTextField(keyword.getText(), 16);
        JTextField serving = new JTextField("1 serving", 10);
        JTextField kcal = new JTextField("0", 6);
        JTextField protein = new JTextField("0", 6);
        JTextField carbs = new JTextField("0", 6);
        JTextField fat = new JTextField("0", 6);
        Form form = new Form().add("Name", name).add("Serving size", serving).add("Calories (kcal)", kcal)
                .add("Protein (g)", protein).add("Carbs (g)", carbs).add("Fat (g)", fat);
        if (JOptionPane.showConfirmDialog(this, form, "New food (approximate values)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) {
            return;
        }
        Dialogs.attempt(this, () -> {
            Food food = controller.addNewFood(name.getText(), serving.getText(), Form.number(kcal, "calories"),
                    Form.number(protein, "protein"), Form.number(carbs, "carbs"), Form.number(fat, "fat"));
            show("New food", List.of(food));
            foodList.setSelectedIndex(0);
        });
    }
}
