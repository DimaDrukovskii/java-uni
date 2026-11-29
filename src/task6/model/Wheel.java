package task6.model;

public final class Wheel {
    public static final int MIN_DIAMETER_INCH = 10;
    public static final int MAX_DIAMETER_INCH = 40;
    public static final int MIN_COUNT = 1;
    public static final int MAX_COUNT = 2;

    private final int diameterInch;
    private final int count;

    public Wheel(int diameterInch, int count) {
        if (diameterInch < MIN_DIAMETER_INCH || diameterInch > MAX_DIAMETER_INCH) {
            throw new IllegalArgumentException("Диаметр колеса вне диапазона "
                    + MIN_DIAMETER_INCH + ".." + MAX_DIAMETER_INCH);
        }
        if (count < MIN_COUNT || count > MAX_COUNT) {
            throw new IllegalArgumentException("Количество колёс вне диапазона "
                    + MIN_COUNT + ".." + MAX_COUNT);
        }
        this.diameterInch = diameterInch;
        this.count = count;
    }

    public int getDiameterInch() {
        return diameterInch;
    }

    public int getCount() {
        return count;
    }
}