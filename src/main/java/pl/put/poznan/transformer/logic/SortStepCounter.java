package pl.put.poznan.transformer.logic;

/** Shared by all recursive calls of one algorithm execution. */
public final class SortStepCounter {
    private final int limit;
    private int steps;

    public SortStepCounter(int limit) {
        this.limit = limit;
    }

    public boolean hasNext() {
        return limit <= 0 || steps < limit;
    }

    /** Reserves one complete step, leaving the count unchanged if the limit was reached. */
    public boolean tryStep() {
        if (!hasNext()) {
            return false;
        }
        steps++;
        return true;
    }

    public int getSteps() {
        return steps;
    }
}
