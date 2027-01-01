package ru.bedwarstraining;

public final class TrainingStats {
    public static String mode = "Нет";
    public static String difficulty = "Обычная";
    public static int hits, misses, blocksPlaced, blocksBroken, combo;
    public static long startedAt;
    public static boolean running;
    private TrainingStats() {}
    public static void start(String name) { mode = name; hits = misses = blocksPlaced = blocksBroken = combo = 0; startedAt = System.currentTimeMillis(); running = true; }
    public static void stop() { running = false; }
    public static long seconds() { return running ? (System.currentTimeMillis() - startedAt) / 1000L : 0L; }
    public static void reset() { running = false; mode = "Нет"; hits = misses = blocksPlaced = blocksBroken = combo = 0; startedAt = 0L; }
}
