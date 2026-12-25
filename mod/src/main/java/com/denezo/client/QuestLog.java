package com.denezo.client;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

/** Günlük görevler: yürü, zıpla, oyna, tıkla. Her gün sıfırlanır; ödül D Point. (Yerel dosya, imzasız.) */
public final class QuestLog {
    public static final String[] NAMES = {"Gezgin", "Zıpzıp", "Oyuncu", "Tıkla"};
    public static final String[] DESC = {"1000 blok yürü", "100 kez zıpla", "30 dakika oyna", "500 kez tıkla"};
    public static final long[] GOAL = {1000, 100, 1800, 500};          // blok, sayı, saniye, sayı
    public static final long[] REWARD = {150, 100, 200, 100};

    private static final double[] prog = new double[4];
    private static final boolean[] claimed = new boolean[4];
    private static String date = "";
    private static int ticks;

    private QuestLog() {}

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("denezoclient-quests.properties"); }

    public static void load() {
        Properties p = new Properties();
        try { if (Files.exists(file())) p.load(Files.newBufferedReader(file())); } catch (Exception ignored) { }
        date = p.getProperty("date", "");
        for (int i = 0; i < 4; i++) {
            try { prog[i] = Double.parseDouble(p.getProperty("p" + i, "0")); } catch (Exception e) { prog[i] = 0; }
            claimed[i] = Boolean.parseBoolean(p.getProperty("c" + i, "false"));
        }
        rollover();
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("date", date);
        for (int i = 0; i < 4; i++) { p.setProperty("p" + i, Double.toString(prog[i])); p.setProperty("c" + i, Boolean.toString(claimed[i])); }
        try { Files.createDirectories(file().getParent()); p.store(Files.newBufferedWriter(file()), "Denezo gunluk gorevler"); } catch (Exception ignored) { }
    }

    private static void rollover() {
        String today = LocalDate.now().toString();
        if (!today.equals(date)) {
            date = today;
            for (int i = 0; i < 4; i++) { prog[i] = 0; claimed[i] = false; }
        }
    }

    // ---- sayaçlar
    public static void walk(double blocks) { prog[0] += blocks; }
    public static void jump() { prog[1] += 1; }
    public static void click() { prog[3] += 1; }

    /** Her tick: oyun süresi (sn) ve periyodik kayıt / gün değişimi kontrolü. */
    public static void tick() {
        prog[2] += 1.0 / 20.0;
        if (++ticks >= 1200) { ticks = 0; rollover(); save(); }
    }

    public static long value(int i) { return (long) Math.min(GOAL[i], Math.floor(prog[i])); }
    public static boolean done(int i) { return prog[i] >= GOAL[i]; }
    public static boolean claimed(int i) { return claimed[i]; }

    public static boolean claim(int i) {
        rollover();
        if (!done(i) || claimed[i]) return false;
        claimed[i] = true;
        Profile.reward(REWARD[i]);
        save();
        return true;
    }
}
