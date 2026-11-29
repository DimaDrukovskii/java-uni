package task5;

import java.util.Scanner;

public class ProjectorUI {
    private  final Scanner sc = new Scanner(System.in);
    private Projector projector;

    public void start() {
        while (true) {
            System.out.println("\n=== МЕНЮ ===");
            System.out.println("1. Создать");
            System.out.println("2. Статус");
            System.out.println("3. Вкл/Выкл");
            System.out.println("4. Презентация");
            System.out.println("0. Выход");
            System.out.print("Выбор: ");

            int choice = sc.nextInt();
            sc.nextLine();

            if (choice == 0) {
                break;
            }
            if (projector == null && choice != 1) {
                System.out.println("Ошибка: проектор выключен,\n" +
                        "трансляция невозможна.");
                continue;
            }

            switch (choice) {
                case 1:
                    createProjector();
                    break;
                case 2:
                    showStatus();
                    break;
                case 3:
                    System.out.println(projector.togglePower().getMessage());
                    break;
                case 4:
                    presentation();
                    break;
            }
        }
        sc.close();
    }

    private void createProjector() {
        System.out.print("Максимум часов: ");
        int max = sc.nextInt();
        sc.nextLine();

        OperationResult res = Projector.create(max);
        System.out.println(res.getMessage());
        if (res.isSuccess()) {
            projector = res.getProjector();
        }
    }

    private void showStatus() {
        System.out.println("Наработка: " + projector.getLampHours() + " ч.");
        System.out.println("Лимит: " + projector.getMaxLampHours() + " ч.");
        System.out.println("Статус: " + (projector.isPoweredOn() ? "Включен" : "Выключен"));
    }

    private void presentation() {
        System.out.print("Часы: ");
        int hours = sc.nextInt();
        sc.nextLine();
        OperationResult res = projector.runPresentation(hours);
        System.out.println(res.getMessage());
    }
}