package com.denezo.client;

import java.time.Duration;
import java.time.LocalDateTime;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Günlük görevler: ilerleme çubuğu, tamamlanınca "Al" ile D Point ödülü. */
public final class QuestScreen extends Screen {
    private static final int CW = 96, CH = 120, GAP = 10;
    private final Screen parent;
    private final long openedAt = System.nanoTime();
    private String msg = "";
    private int px, py, pw, ph;

    public QuestScreen(Screen parent) {
        super(Component.literal("Görevler"));
        this.parent = parent;
    }

    private int cardX(int i) { return px + 16 + i * (CW + GAP); }

    @Override
    protected void init() {
        pw = 32 + 4 * CW + 3 * GAP;
        ph = 60 + CH + 46;
        px = (this.width - pw) / 2;
        py = (this.height - ph) / 2;
        for (int i = 0; i < 4; i++) {
            final int q = i;
            addWidget(Button.builder(Component.empty(), b -> {
                if (QuestLog.claim(q)) msg = "+" + QuestLog.REWARD[q] + " D kazandın!";
                else if (QuestLog.claimed(q)) msg = "Bu görevin ödülünü aldın.";
                else msg = "Görev henüz bitmedi.";
            }).bounds(cardX(i), py + 58, CW, CH).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Geri"), b -> onClose())
                .bounds(this.width / 2 - 40, py + ph - 30, 80, 20).build());
    }

    @Override
    public void onClose() { this.minecraft.setScreen(parent); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, this.width, this.height, ((int) (0xB0 * Anim.p(openedAt, 0.25f)) << 24));
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        renderBackground(g, mx, my, delta);
        float e = Anim.outBack(Anim.p(openedAt, 0.35f));
        Anim.begin(g, this.width / 2, this.height / 2, 0.88f + 0.12f * Math.min(1.05f, e));
        Ui.rr(g, px, py, pw, ph, 12, 0xF00E0B18);
        g.drawString(this.font, "GÜNLÜK GÖREVLER", px + 16, py + 14, 0xFFFFFFFF, true);
        Duration left = Duration.between(LocalDateTime.now(), LocalDateTime.now().toLocalDate().plusDays(1).atStartOfDay());
        g.drawString(this.font, "Yenilenmeye " + left.toHours() + " sa " + (left.toMinutes() % 60) + " dk", px + 16, py + 28, 0xFF7E7699, false);
        String bal = Profile.dp() + " D";
        Ui.rr(g, px + pw - 16 - this.font.width(bal) - 18, py + 12, this.font.width(bal) + 18, 20, 8, 0xFF2A1B4D);
        g.drawString(this.font, bal, px + pw - 16 - this.font.width(bal) - 9, py + 18, 0xFFE6C9FF, true);
        double sec = System.nanoTime() / 1e9;
        for (int i = 0; i < 4; i++) {
            float st = Anim.outCubic(Math.max(0f, Math.min(1f, (Anim.p(openedAt, 1f) - i * 0.08f) / 0.4f)));
            int x = cardX(i), y = py + 58 + Math.round((1f - st) * 24f);
            boolean done = QuestLog.done(i), got = QuestLog.claimed(i);
            boolean over = Ui.in(mx, my, x, py + 58, CW, CH);
            if (over && done && !got) y -= 3;
            int edge = got ? 0xFF2E8F6A : done ? 0xFFE0B83A : 0xFF3A3354;
            Ui.rr(g, x - 1, y - 1, CW + 2, CH + 2, 9, edge);
            Ui.rr(g, x, y, CW, CH, 8, got ? 0xFF10261F : 0xFF15111F);
            g.drawCenteredString(this.font, QuestLog.NAMES[i], x + CW / 2, y + 10, 0xFFFFFFFF);
            g.drawCenteredString(this.font, QuestLog.DESC[i], x + CW / 2, y + 24, 0xFF8E86B0);
            long v = QuestLog.value(i), goal = QuestLog.GOAL[i];
            int bw = CW - 20;
            Ui.rr(g, x + 10, y + 48, bw, 8, 4, 0xFF241C38);
            int fill = (int) (bw * (v / (double) goal));
            if (fill > 1) Ui.rr(g, x + 10, y + 48, fill, 8, 4, done ? 0xFFE0B83A : Ui.mix(0xFF9D5CFF, 0xFFD65CFF, (float) (0.5 + 0.5 * Math.sin(sec * 2))));
            String pr = i == 2 ? (v / 60) + "/" + (goal / 60) + " dk" : v + "/" + goal;
            g.drawCenteredString(this.font, pr, x + CW / 2, y + 62, 0xFFCFC6EE);
            g.drawCenteredString(this.font, "Ödül: " + QuestLog.REWARD[i] + " D", x + CW / 2, y + 78, 0xFFD9A8FF);
            String btn = got ? "Alındı ✓" : done ? "Al" : "Devam ediyor";
            Ui.rr(g, x + 8, y + CH - 24, CW - 16, 16, 6, got ? 0xFF1F6B4D : done ? 0xFF8A6A0E : 0xFF2A2440);
            g.drawCenteredString(this.font, btn, x + CW / 2, y + CH - 20, 0xFFFFFFFF);
        }
        if (!msg.isEmpty()) g.drawCenteredString(this.font, msg, this.width / 2, py + ph - 44, 0xFFB07CFF);
        super.render(g, mx, my, delta);
        Anim.end(g);
    }
}
