package gg.kvas.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.List;

public final class KvasClickGui extends Screen {
    private static final int ORANGE = 0xFFFF7A18, PANEL = 0xE9101216;
    private static final String[] CATEGORIES = {"Combat", "Movement", "Player", "Visuals", "Render", "World", "Mining", "Automation", "Inventory", "HUD", "Network", "Chat", "Misc", "Customize", "KVAS"};
    private String selected = "Visuals";
    private long openedAt;
    private int panelX, panelY, panelW, panelH, sideY, scroll;

    public KvasClickGui() { super(Text.literal("KVAS Client")); }
    @Override protected void init() { openedAt = System.currentTimeMillis(); scroll = 0; }

    private void layout() {
        panelW = Math.min(760, Math.max(260, width - 12));
        panelH = Math.min(560, Math.max(230, height - 12));
        panelX = (width - panelW) / 2; panelY = (height - panelH) / 2; sideY = panelY + 62;
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        layout();
        float appear = MathHelper.clamp((System.currentTimeMillis() - openedAt) / 220f, 0f, 1f);
        int slide = (int)((1f - appear) * 10);
        renderWireframe(ctx);
        ctx.fill(panelX, panelY + slide, panelX + panelW, panelY + panelH + slide, PANEL);
        ctx.fill(panelX, panelY + slide, panelX + 3, panelY + panelH + slide, ORANGE);
        ctx.fill(panelX + 10, panelY + 10 + slide, panelX + panelW - 10, panelY + 49 + slide, 0xFF111419);
        ctx.drawText(textRenderer, "KVAS", panelX + 20, panelY + 19 + slide, 0xFFFFFFFF, true);
        ctx.drawText(textRenderer, "ANDROID EDITION  /  0.0.4", panelX + 67, panelY + 21 + slide, ORANGE, false);

        int sideX = panelX + 10, sideW = 91;
        ctx.fill(sideX, sideY + slide, sideX + sideW, panelY + panelH - 10 + slide, 0xAA0C0E12);
        int catGap = Math.max(18, Math.min(22, (panelH - 85) / CATEGORIES.length));
        for (int i = 0; i < CATEGORIES.length; i++) {
            int cy = sideY + 5 + i * catGap;
            boolean active = selected.equals(CATEGORIES[i]);
            if (active) ctx.fill(sideX + 3, cy - 3 + slide, sideX + sideW - 3, cy + 14 + slide, 0x553F2515);
            ctx.drawText(textRenderer, (active ? ">" : " ") + CATEGORIES[i], sideX + 7, cy + slide, active ? ORANGE : 0xFFB7BDC6, false);
        }

        int contentX = sideX + sideW + 10;
        int contentRight = panelX + panelW - 12;
        int contentWidth = Math.max(100, contentRight - contentX);
        ctx.drawText(textRenderer, selected.toUpperCase() + "  /  MODULES", contentX, sideY + 1 + slide, 0xFFFFFFFF, true);
        List<KvasModule> visible = KvasModules.all().stream().filter(m -> m.category().equals(selected)).toList();
        int ready = (int) visible.stream().filter(KvasModule::implemented).count();
        ctx.drawText(textRenderer, ready + " READY  ·  " + visible.size() + " TOTAL", contentX, sideY + 14 + slide, 0xFF89929E, false);

        int gap = 5, cardW = Math.max(82, (contentWidth - gap) / 2), cardH = 36, rowStep = 40;
        int startY = sideY + 34;
        int rows = (visible.size() + 1) / 2;
        int viewH = panelY + panelH - 32 - startY;
        int maxScroll = Math.max(0, rows * rowStep - viewH);
        scroll = MathHelper.clamp(scroll, 0, maxScroll);
        ctx.enableScissor(contentX, startY + slide, contentRight, panelY + panelH - 27 + slide);
        for (int i = 0; i < visible.size(); i++) {
            KvasModule module = visible.get(i);
            int col = i % 2, row = i / 2;
            int x = contentX + col * (cardW + gap), y = startY + row * rowStep - scroll;
            if (y + cardH < startY || y > panelY + panelH - 25) continue;
            int bg = module.implemented() ? 0xFF191D23 : 0xFF13161B;
            ctx.fill(x, y + slide, x + cardW, y + cardH + slide, bg);
            ctx.drawText(textRenderer, module.name(), x + 5, y + 5 + slide, module.implemented() ? 0xFFF0F1F3 : 0xFF858B94, true);
            String state = module.implemented() ? (module.enabled() ? "ON" : "OFF") : "SOON";
            int stateColor = !module.implemented() ? 0xFF747B85 : (module.enabled() ? ORANGE : 0xFF8A929D);
            ctx.drawText(textRenderer, state, x + 5, y + 19 + slide, stateColor, false);
            if (module.implemented()) {
                int tx = x + cardW - 20;
                ctx.fill(tx, y + 7 + slide, tx + 14, y + 15 + slide, module.enabled() ? ORANGE : 0xFF454B55);
                ctx.fill(tx + (module.enabled() ? 8 : 1), y + 9 + slide, tx + (module.enabled() ? 13 : 6), y + 13 + slide, 0xFFFFFFFF);
            }
        }
        ctx.disableScissor();
        ctx.drawText(textRenderer, "READY = IMPLEMENTED   /   SOON = NOT IMPLEMENTED", contentX, panelY + panelH - 20 + slide, 0xFF747D88, false);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void renderWireframe(DrawContext ctx) {
        ctx.fill(0, 0, width, height, 0xE807090D);
        double time = System.currentTimeMillis() * 0.00022;
        int horizon = (int)(height * .48);
        for (int i = -12; i <= 12; i++) {
            int bottomX = width / 2 + i * 72;
            int topX = (int)(width / 2 + i * 13 + Math.sin(time + i * .2) * 5);
            drawThinLine(ctx, topX, horizon, bottomX, height, 0x443F200F);
        }
        for (int j = 0; j < 17; j++) {
            double p = (j + (time * 2 % 1)) / 17.0;
            int yy = horizon + (int)(p * p * (height - horizon));
            int alpha = 18 + (int)(p * 32);
            ctx.drawHorizontalLine(0, width, yy, (alpha << 24) | 0x00FF7A18);
        }
    }

    // DrawContext in Minecraft 1.21.4 has no drawLine method; render the diagonal as short filled segments.
    private void drawThinLine(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps == 0) {
            ctx.fill(x1, y1, x1 + 1, y1 + 1, color);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / steps;
            int y = y1 + (y2 - y1) * i / steps;
            ctx.fill(x, y, x + 1, y + 1, color);
        }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        layout();
        int sideX = panelX + 10, sideW = 91;
        if (mouseX >= sideX && mouseX <= sideX + sideW && mouseY >= sideY && mouseY <= panelY + panelH - 10) {
            int gap = Math.max(18, Math.min(22, (panelH - 85) / CATEGORIES.length));
            int index = (int)((mouseY - sideY - 2) / gap);
            if (index >= 0 && index < CATEGORIES.length) { selected = CATEGORIES[index]; scroll = 0; }
            return true;
        }
        int contentX = sideX + sideW + 10, contentRight = panelX + panelW - 12;
        int contentWidth = Math.max(100, contentRight - contentX);
        int cardW = Math.max(82, (contentWidth - 5) / 2), startY = sideY + 34;
        List<KvasModule> visible = KvasModules.all().stream().filter(m -> m.category().equals(selected)).toList();
        int idx = 0;
        for (KvasModule module : visible) {
            int col = idx % 2, row = idx / 2;
            int x = contentX + col * (cardW + 5), y = startY + row * 40 - scroll;
            int clipTop = startY;
            int clipBottom = panelY + panelH - 27;
            if (y + 36 < clipTop || y > clipBottom) { idx++; continue; }
            if (mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + 36 && module.implemented()) {
                KvasModules.toggle(module); return true;
            }
            idx++;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, scroll - (int)(verticalAmount * 32));
        return true;
    }
    @Override public boolean shouldPause() { return false; }
}
