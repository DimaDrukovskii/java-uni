package task6.test;

import task6.model.Handlebar;
import task6.model.Load;
import task6.model.OperationResult;
import task6.model.Pedals;
import task6.model.Trainer;
import task6.model.Wheel;

public final class TrainerTest {
    private static int passed;
    private static int failed;

    private TrainerTest() {
    }

    public static void runAll() {
        passed = 0;
        failed = 0;

        testPedalsDefault();
        testPedalsClamp();
        testHandlebarDefaultAndNull();
        testTrainerDefaults();
        testTrainerParameterizedConstructor();
        testWorkoutDistance();
        testWorkoutAccumulates();
        testWorkoutRejectsBadTime();
        testWorkoutWithZeroRpm();
        testChangeLoad();
        testChangeLoadRejectsNull();
        testTrainersAreIndependent();
        testBuildFromParts();
        testReplacePartsAfterBuild();
        testReplaceWithNullRejected();
        testBuildRejectsWheelCount();

        System.out.println("Итого: прошло " + passed + ", упало " + failed);
    }

    private static void check(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[OK]   " + name);
        } else {
            failed++;
            System.out.println("[FAIL] " + name);
        }
    }

    private static void testPedalsDefault() {
        check("Педали по умолчанию: 60 об/мин", new Pedals().getRpm() == 60);
    }

    private static void testPedalsClamp() {
        Pedals pedals = new Pedals();
        pedals.setRpm(-5);
        boolean lowOk = pedals.getRpm() == 0;
        pedals.setRpm(500);
        boolean highOk = pedals.getRpm() == 150;
        check("Педали: значения вне диапазона приводятся к границам", lowOk && highOk);
    }

    private static void testHandlebarDefaultAndNull() {
        check("Руль по умолчанию: нагрузка MEDIUM", new Handlebar().getLoad() == Load.MEDIUM);
        check("Руль: null не принимается, остаётся MEDIUM", new Handlebar(null).getLoad() == Load.MEDIUM);
    }

    private static void testTrainerDefaults() {
        Trainer trainer = new Trainer.Builder().build();
        check("Тренажёр по умолчанию: 0 км, MEDIUM",
                trainer.getTotalDistanceKm() == 0.0 && trainer.getLoad() == Load.MEDIUM);
    }

    private static void testTrainerParameterizedConstructor() {
        Trainer trainer = new Trainer.Builder().rpm(100).load(Load.LOW).build();
        check("Builder с параметрами задаёт обороты и нагрузку",
                trainer.getRpm() == 100 && trainer.getLoad() == Load.LOW);
    }

    private static void testWorkoutDistance() {
        // 60 об/мин × 0.3 км/ч на 1 об/мин = 18 км/ч; 60 мин = 18 км
        Trainer trainer = new Trainer.Builder().build();
        trainer.startWorkout(60);
        // Сравнение double через == ненадёжно из-за погрешности, поэтому берём допуск 1e-9.
        check("Тренировка 60 мин при 18 км/ч даёт 18 км",
                Math.abs(trainer.getTotalDistanceKm() - 18.0) < 1e-9);
    }

    private static void testWorkoutAccumulates() {
        Trainer trainer = new Trainer.Builder().build();
        trainer.startWorkout(30);
        trainer.startWorkout(30);
        check("Две тренировки по 30 мин суммируются в 18 км",
                Math.abs(trainer.getTotalDistanceKm() - 18.0) < 1e-9);
    }

    private static void testWorkoutRejectsBadTime() {
        Trainer trainer = new Trainer.Builder().build();
        trainer.startWorkout(0);
        trainer.startWorkout(-5);
        check("Тренировка с временем 0 или меньше не меняет дистанцию",
                trainer.getTotalDistanceKm() == 0.0);
    }

    private static void testWorkoutWithZeroRpm() {
        Trainer trainer = new Trainer.Builder().rpm(0).load(Load.HIGH).build();
        trainer.startWorkout(30);
        check("Педали не вращаются: тренировка не засчитана",
                trainer.getTotalDistanceKm() == 0.0);
    }

    private static void testChangeLoad() {
        Trainer trainer = new Trainer.Builder().build();
        trainer.changeLoad(Load.HIGH);
        check("changeLoad меняет нагрузку", trainer.getLoad() == Load.HIGH);
    }

    private static void testChangeLoadRejectsNull() {
        Trainer trainer = new Trainer.Builder().build();
        OperationResult result = trainer.changeLoad(null);
        check("changeLoad(null) возвращает ошибку и не меняет нагрузку",
                !result.isSuccess() && trainer.getLoad() == Load.MEDIUM);
    }

    private static void testTrainersAreIndependent() {
        // Поля не static: иначе дистанция была бы общей для всех тренажёров.
        Trainer first = new Trainer.Builder().build();
        Trainer second = new Trainer.Builder().build();
        first.startWorkout(60);
        check("Два тренажёра независимы: дистанция одного не влияет на другой",
                second.getTotalDistanceKm() == 0.0);
    }

    private static void testBuildFromParts() {
        Trainer trainer = new Trainer.Builder()
                .pedals(new Pedals(90))
                .handlebar(new Handlebar(Load.HIGH))
                .wheel(new Wheel(28, 2))
                .build();
        trainer.startWorkout(60); // 90 × 0.4 × 1 = 36 км
        check("Сборка из своих деталей: 90 об/мин, HIGH, 60 мин дают 36 км",
                Math.abs(trainer.getTotalDistanceKm() - 36.0) < 1e-9);
    }

    private static void testReplacePartsAfterBuild() {
        Trainer trainer = new Trainer.Builder().build();
        OperationResult r1 = trainer.replacePedals(new Pedals(90));
        OperationResult r2 = trainer.replaceHandlebar(new Handlebar(Load.HIGH));
        trainer.startWorkout(60); // 90 × 0.4 = 36 км
        check("Педали и руль заменяются после сборки: 36 км",
                r1.isSuccess() && r2.isSuccess() && Math.abs(trainer.getTotalDistanceKm() - 36.0) < 1e-9);
    }

    private static void testReplaceWithNullRejected() {
        Trainer trainer = new Trainer.Builder().build();
        OperationResult result = trainer.replaceHandlebar(null);
        check("Руль = null не принимается, нагрузка осталась MEDIUM",
                result.getStatus() == OperationResult.Status.PART_MISSING
                        && trainer.getLoad() == Load.MEDIUM);
    }

    private static void testBuildRejectsWheelCount() {
        boolean thrown = false;
        try {
            new Trainer.Builder().wheel(new Wheel(28, 5)).build();
        } catch (IllegalArgumentException e) {
            thrown = true;
        }
        check("Сборка с 5 колёсами запрещена", thrown);
    }

}