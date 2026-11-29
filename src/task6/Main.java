package task6;

import task6.test.TrainerTest;
import task6.ui.TrainerUI;

public class Main {
    public static void main(String[] args) {
        TrainerTest.runAll();
        new TrainerUI().start();
    }
}