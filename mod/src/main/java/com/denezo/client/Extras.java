package com.denezo.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayDeque;
import java.util.Deque;
import org.lwjgl.glfw.GLFW;

/** Ek modüller: Bilgi HUD, Tuş göstergesi, Otomatik koşu, Yakınlaştırma (C). Hepsi sadece istemci tarafı. */
public final class Extras {
    private static KeyMapping zoomKey, knifeKey;
    private static long knifeAt = 0;
    private static boolean sprintForced;
    private static int savedFov = -1;
    private static int waveIn = 1200;
    private static final Deque<Long> clicks = new ArrayDeque<>();
    private static boolean wasAttack, wasJump;
    private static double lastX, lastZ, speed;
    public static final int[] HUD_COLORS = {0xFFE9D8FF, 0xFF9FE8FF, 0xFFA6F5C4, 0xFFFFB3B3, 0xFFFFFFFF};
    public static final String[] HUD_COLOR_NAMES = {"Mor", "Mavi", "Yeşil", "Kırmızı", "Beyaz"};

    private Extras() {}

    public static void register() {
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.denezoclient.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, KeyMapping.Category.MISC));
        knifeKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.denezoclient.knife", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, KeyMapping.Category.MISC));
        HudRenderCallback.EVENT.register(Extras::hud);
    }

    // ---------------------------------------------------------------- tick
    public static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.options == null) { savedFov = -1; sprintForced = false; return; }

        QuestLog.tick();
        while (knifeKey.consumeClick()) {
            if (Cfg.knife && mc.screen == null && p.getMainHandItem().is(net.minecraft.world.item.Items.NETHERITE_SWORD)) knifeAt = System.currentTimeMillis();
        }
        // CPS: sol tık basılma sayısı (son 1 sn)
        boolean atk = mc.options.keyAttack.isDown();
        if (atk && !wasAttack) { clicks.addLast(System.currentTimeMillis()); QuestLog.click(); }
        wasAttack = atk;
        long now = System.currentTimeMillis();
        while (!clicks.isEmpty() && now - clicks.peekFirst() > 1000) clicks.pollFirst();
        // Hız (blok/sn, yatay)
        double dx = p.getX() - lastX, dz = p.getZ() - lastZ;
        double step = Math.sqrt(dx * dx + dz * dz);
        if (p.onGround() && step < 1.0 && !p.isPassenger()) QuestLog.walk(step);
        boolean jmp = mc.options.keyJump.isDown();
        if (jmp && !wasJump && p.onGround()) QuestLog.jump();
        wasJump = jmp;
        speed = speed * 0.8 + Math.sqrt(dx * dx + dz * dz) * 20 * 0.2;
        lastX = p.getX(); lastZ = p.getZ();

        // El sallama: boştayken ara sıra kolunu sallar (45-90 sn); saldırı/kullanma tuşu basılıysa beklemeye devam eder
        if (Cfg.wave && mc.screen == null && --waveIn <= 0) {
            if (!mc.options.keyAttack.isDown() && !mc.options.keyUse.isDown() && !p.isUsingItem()) {
                p.swing(InteractionHand.MAIN_HAND);
                waveIn = 900 + (int) (Math.random() * 900);
            } else waveIn = 100;
        }

        // Otomatik koşu: ileri tuşuna basılıyken koş tuşunu basılı tutar
        if (Cfg.autoSprint && mc.screen == null) {
            if (mc.options.keyUp.isDown() && !p.isShiftKeyDown()) {
                mc.options.keySprint.setDown(true);
                sprintForced = true;
            } else if (sprintForced) {
                mc.options.keySprint.setDown(false);
                sprintForced = false;
            }
        } else if (sprintForced) {
            mc.options.keySprint.setDown(false);
            sprintForced = false;
        }

        // Yakınlaştırma: C basılıyken FOV düşer, bırakınca eski değere döner
        boolean zoom = Cfg.zoom && zoomKey.isDown() && mc.screen == null;
        if (zoom) {
            if (savedFov < 0) savedFov = mc.options.fov().get();
            int target = Math.max(30, Math.min(110, Math.round(savedFov / (Cfg.zoomLevel / 100f))));
            if (mc.options.fov().get() != target) mc.options.fov().set(target);
        } else if (savedFov >= 0) {
            mc.options.fov().set(savedFov);
            savedFov = -1;
        }
    }

    // ---------------------------------------------------------------- HUD
    private static void hud(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options == null || mc.options.hideGui) return;
        knifeFlip(g, mc);
        if (Profile.founder() || Cfg.infoHud) {
            int by = 6;
            if (Profile.founder()) {
                // Denezo logosu (mor "D" kutusu) + "D kurucu"
                g.fill(7, by, 21, by + 14, 0xFF9D5CFF);
                g.drawString(mc.font, "D", 12, by + 3, 0xFFFFFFFF, false);
                g.drawString(mc.font, "D kurucu", 25, by + 3, 0xFFE6C9FF, true);
            }
            g.drawString(mc.font, Profile.dp() + " D", Profile.founder() ? 70 : 7, by + 3, 0xFFD9A8FF, true);
        }
        int col = HUD_COLORS[Cfg.hudColor];
        if (Cfg.infoHud) {
            LocalPlayer p = mc.player;
            String dir = switch (((int) Math.floor((p.getYRot() % 360 + 360) % 360 / 90.0 + 0.5)) % 4) {
                case 0 -> "G"; case 1 -> "B"; case 2 -> "K"; default -> "D";
            };
            java.util.List<String> lines = new java.util.ArrayList<>();
            lines.add(mc.getFps() + " FPS");
            if (Cfg.hudPing) lines.add(ping(mc) + " ms");
            if (Cfg.hudCps) lines.add(clicks.size() + " CPS");
            lines.add(String.format("XYZ %.0f %.0f %.0f", p.getX(), p.getY(), p.getZ()));
            lines.add("Yön " + dir);
            if (Cfg.hudSpeed) lines.add(String.format("%.1f blok/sn", speed));
            if (Cfg.hudDay && mc.level != null) lines.add("Gün " + (mc.level.getDayTime() / 24000L + 1));
            if (Cfg.hudClock) lines.add(java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm")));
            int y = 24;
            for (String s : lines) {
                int w = mc.font.width(s);
                g.fill(4, y - 2, 4 + w + 6, y + 10, 0x66000000);
                g.drawString(mc.font, s, 7, y, col, true);
                y += 13;
            }
        }
        if (Cfg.hudArmor) {
            LocalPlayer p = mc.player;
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
            int ax = g.guiWidth() - 44, ay = g.guiHeight() / 2 - 45;
            for (EquipmentSlot sl : slots) {
                ItemStack st = p.getItemBySlot(sl);
                if (st.isEmpty()) continue;
                g.renderItem(st, ax, ay);
                if (st.isDamageableItem()) {
                    int left = st.getMaxDamage() - st.getDamageValue();
                    int pct = Math.round(100f * left / st.getMaxDamage());
                    String t = Integer.toString(left);
                    g.drawString(mc.font, t, ax - 4 - mc.font.width(t), ay + 4, pct < 20 ? 0xFFFF6B6B : col, true);
                }
                ay += 19;
            }
        }
        // +400 D bildirimi (her 1 saatlik oyunda bir): sağdan kayar
        if (Profile.toastAt != 0) {
            float k = (System.nanoTime() - Profile.toastAt) / 1e9f;
            if (k < 5f) {
                float in = k < 0.4f ? k / 0.4f : k > 4.6f ? (5f - k) / 0.4f : 1f;
                String t = "+" + Profile.toastAmount + " D kazandın!";
                int w = mc.font.width(t) + 24, x = g.guiWidth() - (int) (w * in), y = 40;
                g.fill(x, y, x + w, y + 22, 0xDD1A1030);
                g.fill(x, y, x + 3, y + 22, 0xFFB07CFF);
                g.drawString(mc.font, t, x + 12, y + 7, 0xFFE6C9FF, true);
            }
        }
        if (Cfg.keyHud) {
            int sw = g.guiWidth(), sh = g.guiHeight();
            int bx = sw - 70, by = sh - 70;
            key(g, mc, bx + 22, by, 20, "W", mc.options.keyUp.isDown());
            key(g, mc, bx, by + 22, 20, "A", mc.options.keyLeft.isDown());
            key(g, mc, bx + 22, by + 22, 20, "S", mc.options.keyDown.isDown());
            key(g, mc, bx + 44, by + 22, 20, "D", mc.options.keyRight.isDown());
            key(g, mc, bx, by + 44, 64, "BOŞLUK", mc.options.keyJump.isDown());
        }
    }

    private static int ping(Minecraft mc) {
        try {
            var c = mc.getConnection();
            if (c == null || mc.player == null) return 0;
            var info = c.getPlayerInfo(mc.player.getUUID());
            return info == null ? 0 : info.getLatency();
        } catch (Exception e) { return 0; }
    }

    private static void key(GuiGraphics g, Minecraft mc, int x, int y, int w, String s, boolean down) {
        g.fill(x, y, x + w, y + 20, down ? 0xCC9D5CFF : 0x66000000);
        int tw = mc.font.width(s);
        g.drawString(mc.font, s, x + (w - tw) / 2, y + 6, down ? 0xFFFFFFFF : 0xFFCCBBEE, false);
    }

    /** Elde tutulan bıçağı ekranın sağ altında 3D gibi çevirir (yatay ölçek = cos, dönüş = z ekseni). */
    private static void knifeFlip(GuiGraphics g, Minecraft mc) {
        if (knifeAt == 0) return;
        float t = (System.currentTimeMillis() - knifeAt) / 1600f;
        ItemStack st = mc.player.getMainHandItem();
        if (t >= 1f || !st.is(net.minecraft.world.item.Items.NETHERITE_SWORD)) { knifeAt = 0; return; }
        float e = 1f - (float) Math.pow(1f - t, 3);
        float flip = e * (float) (Math.PI * 6);
        float cx = g.guiWidth() - 70, cy = g.guiHeight() - 70;
        float sx = (float) Math.cos(flip);
        float rot = (float) Math.sin(t * Math.PI * 4) * 0.5f + (float) (-Math.PI / 4) * (1f - t);
        float pop = 1f + 0.35f * (float) Math.sin(t * Math.PI);
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        g.pose().rotate(rot);
        g.pose().scale(6f * pop * (Math.abs(sx) < 0.06f ? 0.06f : sx), 6f * pop);
        g.renderItem(st, -8, -8);
        g.pose().popMatrix();
    }
}
