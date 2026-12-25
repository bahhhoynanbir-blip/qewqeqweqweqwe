package com.denezo.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Sağ Shift: yuvarlak kategori menüsü. Boş dilimlerde "Yakında" yazar. */
public final class WheelScreen extends Screen {
    private record Seg(String name, ItemStack icon, int cat) {}   // cat: 0-3 ayar sayfası, 4 market, 5 galeri, -1 yakında

    private static final Seg[] SEGS = {
            new Seg("Kozmetik", new ItemStack(Items.ELYTRA), 0),
            new Seg("Görüş", new ItemStack(Items.ENDER_EYE), 1),
            new Seg("Araçlar", new ItemStack(Items.COMPASS), 2),
            new Seg("Oyun", new ItemStack(Items.GRASS_BLOCK), 3),
            new Seg("Market", new ItemStack(Items.EMERALD), 4),
            new Seg("Galeri", new ItemStack(Items.PAINTING), 5),
            new Seg("Görevler", new ItemStack(Items.WRITABLE_BOOK), 6),
            new Seg("Oyuncu", new ItemStack(Items.PLAYER_HEAD), -1),
    };
    private static final int N = SEGS.length, R0 = 58, R1 = 128;

    private final long openedAt = System.nanoTime();
    private long shakeAt;
    private int shakeIdx = -1;
    private int cx, cy;

    public WheelScreen() { super(Component.literal("Denezo")); }

    /** Dilim i'nin orta noktası. */
    private int[] center(int i) {
        double a = -Math.PI / 2 + i * Math.PI * 2 / N;
        double r = (R0 + R1) / 2.0;
        return new int[]{cx + (int) Math.round(Math.cos(a) * r), cy + (int) Math.round(Math.sin(a) * r)};
    }

    private void act(int i) {
        Seg s = SEGS[i];
        Minecraft mc = this.minecraft;
        if (s.cat() < 0) { shakeAt = System.nanoTime(); shakeIdx = i; return; }
        if (s.cat() == 4) mc.setScreen(new ShopScreen(this));
        else if (s.cat() == 5) mc.setScreen(new GalleryScreen(this));
        else if (s.cat() == 6) mc.setScreen(new QuestScreen(this));
        else mc.setScreen(new ModListScreen(this, s.cat(), s.name()));
    }

    @Override
    protected void init() {
        cx = this.width / 2;
        cy = this.height / 2;
        for (int i = 0; i < N; i++) {
            int[] c = center(i);
            final int idx = i;
            addWidget(Button.builder(Component.empty(), b -> act(idx)).bounds(c[0] - 34, c[1] - 24, 68, 48).build());
        }
    }

    @Override
    public boolean isPauseScreen() { return false; }

    /** (x,y) hangi dilimde? Yoksa -1. Dilimler arasında 3° boşluk. */
    private int segAt(double dx, double dy) {
        double r = Math.sqrt(dx * dx + dy * dy);
        if (r < R0 || r > R1) return -1;
        double a = Math.atan2(dy, dx) + Math.PI / 2 + Math.PI / N;     // 0..2π, dilim 0 üstte ortalı
        a = ((a % (Math.PI * 2)) + Math.PI * 2) % (Math.PI * 2);
        double w = Math.PI * 2 / N, f = a % w;
        if (f < 0.03 || f > w - 0.03) return -1;
        return (int) (a / w) % N;
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, this.width, this.height, ((int) (0xA0 * Anim.p(openedAt, 0.25f)) << 24));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        renderBackground(g, mx, my, delta);
        float t = Anim.p(openedAt, 0.38f);
        float sc = 0.45f + 0.55f * Anim.outBack(t);
        double sec = System.nanoTime() / 1e9;
        Anim.begin(g, cx, cy, sc);
        int alpha = (int) (255 * Math.min(1f, t * 2.2f));

        // hover: tıklama alanlarıyla aynı dikdörtgenler
        int hov = -1;
        for (int i = 0; i < N; i++) { int[] c = center(i); if (Ui.in(mx, my, c[0] - 34, c[1] - 24, 68, 48)) hov = i; }

        int cell = 2;
        for (int y = -R1; y <= R1; y += cell) {
            int runStart = 0, runSeg = -2;
            for (int x = -R1; x <= R1 + cell; x += cell) {
                int seg = x > R1 ? -1 : segAt(x + 1, y + 1);
                if (seg != runSeg) {
                    if (runSeg >= 0) fillRun(g, cx + runStart, cy + y, cx + x, cy + y + cell, runSeg, hov, alpha, sec);
                    runSeg = seg; runStart = x;
                }
            }
        }
        // orta daire
        double pulse = 0.5 + 0.5 * Math.sin(sec * 2.4);
        int rr = R0 - 8;
        Ui.rr(g, cx - rr, cy - rr, rr * 2, rr * 2, rr, (alpha * 0xE0 / 255 << 24) | 0x100C1C);
        int ring = (int) ((0x70 + 0x80 * pulse) * alpha / 255);
        Ui.rr(g, cx - rr - 3, cy - rr - 3, 3, rr * 2 + 6, 1, (ring << 24) | 0xB07CFF);
        Ui.rr(g, cx + rr, cy - rr - 3, 3, rr * 2 + 6, 1, (ring << 24) | 0xB07CFF);
        Ui.rr(g, cx - rr, cy - rr - 3, rr * 2, 3, 1, (ring << 24) | 0xD65CFF);
        Ui.rr(g, cx - rr, cy + rr, rr * 2, 3, 1, (ring << 24) | 0xD65CFF);
        // logo + isim
        Ui.rr(g, cx - 16, cy - 36, 32, 32, 9, 0xFF9D5CFF);
        g.pose().pushMatrix(); g.pose().translate(cx, cy - 20); g.pose().scale(2.2f, 2.2f);
        g.drawCenteredString(this.font, "D", 0, -4, 0xFFFFFFFF); g.pose().popMatrix();
        String name = this.minecraft.getUser().getName();
        g.drawCenteredString(this.font, name, cx, cy + 2, 0xFFFFFFFF);
        g.drawCenteredString(this.font, Profile.dp() + " D", cx, cy + 14, 0xFFD9A8FF);
        if (Profile.founder()) g.drawCenteredString(this.font, "D kurucu", cx, cy + 26, 0xFFE6C9FF);

        // simge + yazı
        for (int i = 0; i < N; i++) {
            int[] c = center(i);
            boolean soon = SEGS[i].cat() < 0;
            int ox = 0;
            if (i == shakeIdx) { float k = Anim.p(shakeAt, 0.4f); if (k < 1f) ox = (int) (Math.sin(k * 30) * 4 * (1 - k)); }
            float lift = (i == hov && !soon) ? -2f : 0f;
            if (soon) {
                int a = (int) ((0x55 + 0x55 * (0.5 + 0.5 * Math.sin(sec * 2 + i))) * alpha / 255);
                g.renderItem(SEGS[i].icon(), c[0] - 8 + ox, c[1] - 18);
                g.fill(c[0] - 8 + ox, c[1] - 18, c[0] + 8 + ox, c[1] - 2, 0xA0100C1C);   // soluk görünüm
                g.drawCenteredString(this.font, SEGS[i].name(), c[0] + ox, c[1] + 2, (a << 24) | 0xFFFFFF);
                g.drawCenteredString(this.font, "Yakında", c[0] + ox, c[1] + 13, (a << 24) | 0xB07CFF);
            } else {
                g.renderItem(SEGS[i].icon(), c[0] - 8, c[1] - 18 + (int) lift);
                g.drawCenteredString(this.font, SEGS[i].name(), c[0], c[1] + 4 + (int) lift, 0xFFFFFFFF);
            }
        }
        super.render(g, mx, my, delta);
        Anim.end(g);
    }

    private void fillRun(GuiGraphics g, int x0, int y0, int x1, int y1, int seg, int hov, int alpha, double sec) {
        boolean soon = SEGS[seg].cat() < 0, h = seg == hov;
        int base = soon ? 0x15121F : h ? 0x5B33A8 : 0x1C1830;
        int a = (int) ((h ? 0xD8 : soon ? 0x88 : 0xB4) * alpha / 255f);
        g.fill(x0, y0, x1, y1, (a << 24) | base);
    }
}
