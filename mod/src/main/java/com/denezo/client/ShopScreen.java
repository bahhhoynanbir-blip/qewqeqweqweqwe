package com.denezo.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** D Market (Alt+P): kartlı mağaza. Alınan kozmetik burada tak/çıkar yapılır. */
public final class ShopScreen extends Screen {
    public static final String WINGS = "wings", EARS = "ears", AURA = "aura";
    public static final long WINGS_PRICE = 1500, EARS_PRICE = 900, AURA_PRICE = 1200;

    private record Item(String id, String name, String desc, long price, boolean limited, int c1, int c2) {}

    private static final Item[] ITEMS = {
            new Item(WINGS, "Şeytan Kanatları", "Siyah-kızıl kanatlar", WINGS_PRICE, true, 0xFF5A0F1E, 0xFFE0243A),
            new Item(EARS, "Neon Kulaklar", "Kafanda mor kulaklar", EARS_PRICE, false, 0xFF9D5CFF, 0xFFD65CFF),
            new Item(AURA, "Mor Aura", "Ayağında nabız gibi halkalar", AURA_PRICE, false, 0xFF6A3AC8, 0xFFB07CFF),
    };
    private static final int COMING = 2;   // "Yakında" kartı sayısı
    private static final int CW = 86, CH = 128, GAP = 10;

    private final Screen parent;
    private final long openedAt = System.nanoTime();
    private String msg = "";
    private int px, py, pw, ph;

    public ShopScreen(Screen parent) {
        super(Component.literal("D Market"));
        this.parent = parent;
    }

    private boolean equipped(String id) {
        return switch (id) { case WINGS -> Cfg.wings; case EARS -> Cfg.ears; default -> Cfg.aura; };
    }

    private void toggle(String id) {
        switch (id) { case WINGS -> Cfg.wings = !Cfg.wings; case EARS -> Cfg.ears = !Cfg.ears; default -> Cfg.aura = !Cfg.aura; }
        Cfg.save();
    }

    private int cardX(int i) { return px + 16 + i * (CW + GAP); }
    private int cardY() { return py + 62; }

    @Override
    protected void init() {
        Profile.load();
        int n = ITEMS.length + COMING;
        pw = 32 + n * CW + (n - 1) * GAP;
        ph = 62 + CH + 46;
        px = (this.width - pw) / 2;
        py = (this.height - ph) / 2;
        for (int i = 0; i < ITEMS.length; i++) {
            Item it = ITEMS[i];
            addWidget(Button.builder(Component.empty(), b -> {
                if (Profile.owns(it.id())) { toggle(it.id()); msg = (equipped(it.id()) ? "Takıldı: " : "Çıkarıldı: ") + it.name(); }
                else if (Profile.buy(it.id(), it.price())) { msg = "Satın alındı: " + it.name(); if (!equipped(it.id())) toggle(it.id()); }
                else msg = "Yetersiz D Point (" + Math.max(0, it.price() - Profile.dp()) + " D eksik)";
            }).bounds(cardX(i), cardY(), CW, CH).build());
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
        g.fill(px + 14, py + 44, px + pw - 14, py + 45, 0x33B07CFF);
        g.drawString(this.font, "D MARKET", px + 16, py + 14, 0xFFFFFFFF, true);
        g.drawString(this.font, "Alt + P ile aç", px + 16, py + 28, 0xFF7E7699, false);
        String bal = Profile.dp() + " D";
        Ui.rr(g, px + pw - 16 - this.font.width(bal) - 18, py + 12, this.font.width(bal) + 18, 20, 8, 0xFF2A1B4D);
        g.drawString(this.font, bal, px + pw - 16 - this.font.width(bal) - 9, py + 18, 0xFFE6C9FF, true);
        double sec = System.nanoTime() / 1e9;

        for (int i = 0; i < ITEMS.length + COMING; i++) {
            float st = Anim.outCubic(Math.max(0f, Math.min(1f, (Anim.p(openedAt, 1f) * 1f - i * 0.08f) / 0.4f)));
            int x = cardX(i), y = cardY() + Math.round((1f - st) * 24f);
            boolean over = Ui.in(mx, my, x, cardY(), CW, CH);
            if (over && i < ITEMS.length) y -= 3;
            if (i >= ITEMS.length) { comingCard(g, x, y, sec, i); continue; }
            Item it = ITEMS[i];
            boolean own = Profile.owns(it.id()), can = Profile.dp() >= it.price();
            int edge = own ? (equipped(it.id()) ? 0xFF3DDC97 : 0xFF2E8F6A) : can ? 0xFF35C8E8 : 0xFFE0B83A;
            Ui.rr(g, x - 1, y - 1, CW + 2, CH + 2, 9, edge);
            Ui.rr(g, x, y, CW, CH, 8, own ? 0xFF10261F : can ? 0xFF0F2430 : 0xFF241E0E);
            // ikon alanı: iki renkli degrade kutu + baş harf
            Ui.rr(g, x + 10, y + 10, CW - 20, 46, 8, it.c1());
            Ui.rr(g, x + 10, y + 34, CW - 20, 22, 8, Ui.mix(it.c1(), it.c2(), 0.7f + 0.3f * (float) Math.sin(sec * 2 + i)));
            g.drawCenteredString(this.font, it.name().substring(0, 1), x + CW / 2, y + 28, 0xFFFFFFFF);
            if (it.limited()) g.drawCenteredString(this.font, "SINIRLI", x + CW / 2, y + 60, 0xFFFF5A6A);
            g.drawCenteredString(this.font, it.name().length() > 13 ? it.name().substring(0, 12) + "." : it.name(), x + CW / 2, y + 72, 0xFFFFFFFF);
            g.drawCenteredString(this.font, it.desc().length() > 15 ? it.desc().substring(0, 14) + "." : it.desc(), x + CW / 2, y + 84, 0xFF8E86B0);
            String badge = own ? (equipped(it.id()) ? "Takılı  (çıkar)" : "Tak") : can ? "Al  " + it.price() + " D" : it.price() + " D";
            Ui.rr(g, x + 8, y + CH - 24, CW - 16, 16, 6, own ? 0xFF1F6B4D : can ? 0xFF1B7E96 : 0xFF5E4C12);
            g.drawCenteredString(this.font, badge, x + CW / 2, y + CH - 20, 0xFFFFFFFF);
            if (!own && !can) g.drawCenteredString(this.font, "Kilitli", x + CW / 2, y + 96, 0xFFE0B83A);
        }
        if (!msg.isEmpty()) g.drawCenteredString(this.font, msg, this.width / 2, py + ph - 44, 0xFFB07CFF);
        super.render(g, mx, my, delta);
        Anim.end(g);
    }

    private void comingCard(GuiGraphics g, int x, int y, double sec, int i) {
        Ui.rr(g, x - 1, y - 1, CW + 2, CH + 2, 9, 0xFF2A2538);
        Ui.rr(g, x, y, CW, CH, 8, 0xFF13101C);
        int a = 0x70 + (int) (0x50 * (0.5 + 0.5 * Math.sin(sec * 2 + i)));
        g.drawCenteredString(this.font, "?", x + CW / 2, y + 40, (a << 24) | 0xB07CFF);
        g.drawCenteredString(this.font, "Yakında", x + CW / 2, y + CH - 40, (a << 24) | 0xC9B8FF);
    }
}
