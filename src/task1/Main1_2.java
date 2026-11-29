package task1;

import java.util.Scanner;

public class Main1_2 {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        System.out.println("ВЫЧИСЛЕНИЕ КУСОЧНОЙ ФУНКЦИИ");
        System.out.println("y = log10(x - a),      если x < b");
        System.out.println("y = arcsin(x / z),     если b <= x <= b^2");
        System.out.println("y = |a*x^2 + b|,       если x > b^2");

        System.out.print("Введите x: ");
        double x = scanner.nextDouble();

        System.out.print("Введите a: ");
        double a = scanner.nextDouble();

        System.out.print("Введите b: ");
        double b = scanner.nextDouble();

        System.out.print("Введите z: ");
        double z = scanner.nextDouble();

        double bSquared = b * b;

        if (x < b) {
            double arg = x - a;
            if (arg > 0) {
                double y = Math.log10(arg);
                System.out.printf("Ветка: log10(x-a). y = %.4f%n", y);
            } else {
                System.out.println("Ошибка: x - a должно быть > 0 (вне ОДЗ логарифма).");
            }
        } else if (x <= bSquared) {
            if (z == 0) {
                System.out.println("Ошибка: z = 0, деление на ноль.");
            } else {
                double arg = x / z;
                if (arg >= -1 && arg <= 1) {
                    double y = Math.asin(arg);
                    System.out.printf("Ветка arcsin(x / z), y = %.4f%n", y);
                } else {
                    System.out.println("Ошибка: x / z вне [-1;1] (вне ОДЗ arcsin).");
                }
            }
        } else {
            double y = Math.abs(a * x * x + b);
            System.out.printf("Ветка: |a*x^2 + b|. y = %.4f%n", y);
        }
    }
}



