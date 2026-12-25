package com.denezo.client;

import net.minecraft.client.gui.GuiGraphics;

/** Menü açılış animasyonu: yumuşak ölçek + kayma. */
final class Anim {
    private Anim() {}

    static float p(long openedNs, float seconds) {
        if (!Cfg.anim) return 1f;   // Animasyon paketi kapalı
        return Math.max(0f, Math.min(1f, (System.nanoTime() - openedNs) / 1e9f / seconds));
    }

    static float outCubic(float t) { float u = 1f - t; return 1f - u * u * u; }

    static float outBack(float t) {
        float c1 = 1.70158f, c3 = c1 + 1f, u = t - 1f;
        return 1f + c3 * u * u * u + c1 * u * u;
    }

    /** Ekranın ortasına göre ölçekler; end() ile kapat. */
    static void begin(GuiGraphics g, int cx, int cy, float scale) {
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().scale(scale, scale);
        g.pose().translate(-cx, -cy);
    }

    static void end(GuiGraphics g) { g.pose().popMatrix(); }
}
