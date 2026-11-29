package task3;

public class Main {

    static boolean isCube(int n) {
        long k = 0;
        while (k * k * k < n) k++;
        return k * k * k == n;
    }

    public static void main(String[] args) {
        int[] numbers = {8, 10,11,12, 27,64,13,125};
        // 8 27 64 125
        // 10 11 12 13

        int size = numbers.length;

        System.out.println("Исходный массив:");
        for (int i = 0; i < size; i++) {
            System.out.print(numbers[i] + " ");
        }
        System.out.println();

        int c = 0, n = 0;
        int lastCube = -1, lastNormal = -1;
        while (true) {
            while (c < size && !(isCube(numbers[c]) && numbers[c] > lastCube)) c++;
            while (n < size && !(!isCube(numbers[n]) && numbers[n] > lastNormal)) n++;
            if (c >= size || n >= size) break;

            lastCube = numbers[c];      // запомнили значение куба (наш новый максимум)
            lastNormal = numbers[n];    // запомнили значение обычного числа (новый максимум)
            int tmp = numbers[c];       // временно отложили куб
            numbers[c] = numbers[n];    // на место куба положили обычное число
            numbers[n] = tmp;           // на место обычного положили куб из tmp
        }

        System.out.println("Массив после попарного обмена:");
        for (int i = 0; i < size; i++) {
            System.out.print(numbers[i] + " ");
        }
        System.out.println();
    }
}
