package task1;

import java.util.Scanner;

public class Main1 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("РАСЧЕТ СТОИМОСТИ АРЕНДЫ КОНЬКОВ");

        System.out.print("Введите колличество часов аренды: ");
        int hours = scanner.nextInt();
        System.out.print("Введите размер коньков: ");
        int size = scanner.nextInt();
        System.out.print("Выходной день? (true/false): ");
        boolean isWeekend = scanner.nextBoolean();
        System.out.print("Есть свои носки? (true/false): ");
        boolean hasOwnSocks = scanner.nextBoolean();
        System.out.print("Есть повреждение коньков (true/false): ");
        boolean isDamaged = scanner.nextBoolean();

        double rate = 200.0; // базовая цена за час аренды
        double cost;

        if (hours >= 3) { // Если дольше 3 часов
            cost = (2 * rate) + (hours - 2) * rate * 0.75; // скидка 25 процентов
        } else {
            cost = hours * rate;
        }

        if (size < 35) {
            cost *= 0.7; //скидка 30 процентов
        }
        if (isWeekend) {
            cost *= 1.2;  // на 20% дороже
        }
        if (!hasOwnSocks) {
            cost += 50;
        }
        if (isDamaged) {
            cost += 500;
        }

        System.out.printf("Стоимость аренды: %.2f руб.%n", cost);
    }
}