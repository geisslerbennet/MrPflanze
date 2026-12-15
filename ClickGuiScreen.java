package dev.voidclient.gui;

import dev.voidclient.config.ConfigManager;
import dev.voidclient.module.*;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ClickGuiScreen extends Screen {
    private static final int BG = 0xF20D0B12, PANEL = 0xFF17131F, PURPLE = 0xFF9B5CFF, MUTED = 0xFFAAA1B8;
    private Category selected = Category.COMBAT;
    private int scroll;

    public ClickGuiScreen() { super(Component.literal("VoidClient")); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x99000000);
        int pw = Math.min(620, width - 24), ph = Math.min(430, height - 24);
        int x = (width - pw) / 2, y = (height - ph) / 2;
        g.fill(x, y, x + pw, y + ph, BG);
        g.fill(x, y, x + pw, y + 3, PURPLE);
        g.fill(x + 12, y + 14, x + 150, y + ph - 12, PANEL);
        g.drawString(font, "VOIDCLIENT", x + 22, y + 20, -1, false);
        g.drawString(font, "1.21.11  /  FABRIC", x + 22, y + 35, MUTED, false);

        g.drawString(font, "PROFILES", x + 165, y + 17, MUTED, false);
        profileButton(g, x + 165, y + 31, 82, "PvP", mx, my);
        profileButton(g, x + 251, y + 31, 100, "BaseFinder", mx, my);
        profileButton(g, x + 355, y + 31, 72, "Save", mx, my);
        g.drawString(font, "Active: " + ConfigManager.activeProfile(), x + 438, y + 37, PURPLE, false);

        int tabY = y + 76;
        for (Category c : Category.values()) {
            int ty = tabY + c.ordinal() * 25;
            g.fill(x + 18, ty - 4, x + 144, ty + 17, selected == c ? 0xFF352448 : PANEL);
            if (selected == c) g.fill(x + 18, ty - 4, x + 21, ty + 17, PURPLE);
            g.drawString(font, c.label(), x + 28, ty + 2, selected == c ? -1 : MUTED, false);
        }

        g.drawString(font, selected.label(), x + 165, y + 75, -1, false);
        g.drawString(font, "Toggle rows • wheel to scroll", x + 165, y + 89, MUTED, false);
        List<ClientModule> modules = ModuleManager.in(selected);
        int rowY = y + 111, visible = Math.max(1, (ph - 145) / 27);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, modules.size() - visible)));
        for (int i = scroll; i < Math.min(modules.size(), scroll + visible); i++) {
            ClientModule m = modules.get(i);
            int ry = rowY + (i - scroll) * 27;
            boolean hover = mx >= x + 160 && mx <= x + pw - 15 && my >= ry - 3 && my <= ry + 20;
            g.fill(x + 160, ry - 3, x + pw - 15, ry + 20, hover ? 0xFF292231 : PANEL);
            g.drawString(font, m.name(), x + 170, ry + 4, 0xFFEDE7F5, false);
            String state = m.enabled() ? "ON" : "OFF";
            g.drawString(font, state, x + pw - 47, ry + 4, m.enabled() ? PURPLE : MUTED, false);
        }
        g.drawString(font, "RIGHT SHIFT / ESC  •  Profile files: .minecraft/config/voidclient", x + 165, y + ph - 23, MUTED, false);
        super.render(g, mx, my, delta);
    }

    private void profileButton(GuiGraphics g, int x, int y, int w, String label, int mx, int my) {
        boolean hover = mx >= x && mx <= x + w && my >= y && my <= y + 19;
        g.fill(x, y, x + w, y + 19, hover ? 0xFF493263 : 0xFF292231);
        g.drawString(font, label, x + 7, y + 6, -1, false);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();
        int pw = Math.min(620, width - 24), ph = Math.min(430, height - 24);
        int x = (width - pw) / 2, y = (height - ph) / 2;
        if (my >= y + 31 && my <= y + 50) {
            if (mx >= x + 165 && mx <= x + 247) { ConfigManager.load("PvP"); return true; }
            if (mx >= x + 251 && mx <= x + 351) { ConfigManager.load("BaseFinder"); return true; }
            if (mx >= x + 355 && mx <= x + 427) { ConfigManager.save(ConfigManager.activeProfile()); return true; }
        }
        int tabY = y + 76;
        for (Category c : Category.values()) {
            int ty = tabY + c.ordinal() * 25;
            if (mx >= x + 18 && mx <= x + 144 && my >= ty - 4 && my <= ty + 17) {
                selected = c; scroll = 0; return true;
            }
        }
        List<ClientModule> modules = ModuleManager.in(selected);
        int rowY = y + 111, visible = Math.max(1, (ph - 145) / 27);
        for (int i = scroll; i < Math.min(modules.size(), scroll + visible); i++) {
            int ry = rowY + (i - scroll) * 27;
            if (mx >= x + 160 && mx <= x + pw - 15 && my >= ry - 3 && my <= ry + 20) {
                modules.get(i).toggle();
                ConfigManager.save(ConfigManager.activeProfile());
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override public boolean mouseScrolled(double mx, double my, double h, double v) {
        scroll = Math.max(0, scroll - (int)Math.signum(v) * 2);
        return true;
    }
    @Override public boolean isPauseScreen() { return false; }
}
