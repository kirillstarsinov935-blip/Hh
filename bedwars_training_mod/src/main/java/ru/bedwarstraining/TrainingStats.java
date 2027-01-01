package ru.bedwarstraining;

public final class TrainingStats {
    public static String mode = "Нет";
    public static String difficulty = "Обычная";
    public static int hits, misses, blocksPlaced, blocksBroken, combo, bestCombo, errors;
    public static long startedAt, stoppedAt;
    public static boolean running;

    private TrainingStats() {}

    public static void start(String name) {
        mode = name;
        hits = misses = blocksPlaced = blocksBroken = combo = bestCombo = errors = 0;
        startedAt = System.currentTimeMillis();
        stoppedAt = 0L;
        running = true;
    }

    public static void recordHit() {
        if (!running) return;
        hits++;
        combo++;
        if (combo > bestCombo) bestCombo = combo;
    }

    public static void recordMiss() {
        if (!running) return;
        misses++;
        combo = 0;
    }

    public static void recordBlockPlaced() {
        if (running && (mode.contains("Bridge") || mode.equals("Bridging") || mode.equals("BedWars"))) {
            blocksPlaced++;
        }
    }

    public static void recordBlockBroken() {
        if (running && mode.equals("BedWars")) blocksBroken++;
    }

    public static void recordError() {
        if (running) errors++;
    }

    public static void stop() {
        if (running) stoppedAt = System.currentTimeMillis();
        running = false;
    }

    public static long seconds() {
        if (startedAt == 0L) return 0L;
        long end = running ? System.currentTimeMillis() : stoppedAt;
        return Math.max(0L, (end - startedAt) / 1000L);
    }

    public static void reset() {
        running = false;
        mode = "Нет";
        hits = misses = blocksPlaced = blocksBroken = combo = bestCombo = errors = 0;
        startedAt = stoppedAt = 0L;
    }
}
