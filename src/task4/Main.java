package task4;

class Main {
    public static void main(String[] args) {
        int[] expenses = {1500, 2000, 1200, 2500, 1800, 2200, 1600,
                2100, 1900, 2300, 1700, 2400, 2600, 1400,
                2800, 1300, 2100, 1950, 2200, 2000, 1800,
                2500, 1600, 2100, 1900, 2300, 2100, 1700,
                2400, 2200};

        int dailyBudget = 2000;

        int totalExcess = analyzeExpenses(expenses, dailyBudget);

        System.out.print("История ежедневных трат: [");
        for (int i = 0; i < expenses.length; i++) {
            System.out.print(expenses[i]);
            if (i < expenses.length - 1) {
                System.out.print(", ");
            }
        }
        System.out.println("]");
        System.out.println("Общая сумма превышения бюджета за месяц: " + totalExcess + " руб.");
    }

    public static boolean isOverspending(int expense, int dailyBudget) {
        return expense > dailyBudget;
    }

    public static int calculateExcessAmount(int expense, int dailyBudget) {
        if (isOverspending(expense, dailyBudget)) {
            return expense - dailyBudget;
        }
        return 0;
    }

    public static int analyzeExpenses(int[] expenses, int dailyBudget) {
        int totalExcess = 0;

        for (int expense : expenses) {
            if (isOverspending(expense, dailyBudget)) {
                totalExcess += calculateExcessAmount(expense, dailyBudget);
            }
        }

        return totalExcess;
    }
}
