package gg.kvas.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.List;

public final class KvasClickGui extends Screen {
    private static final int WHITE = 0xFFF4F5F7;
    private static final int MUTED = 0xFF9BA0A8;
    private static final int PANEL = 0xF20A0B0D;
    private static final int CARD = 0xE817191D;
    private static final String[] CATEGORIES = {"Combat", "Movement", "Player", "Visuals", "Render", "World", "Mining", "Automation", "Inventory", "HUD", "Network", "Chat", "Misc", "Customize", "KVAS"};
    private String selected = "Visuals";
    private long openedAt;
    private int panelX, panelY, panelW, panelH, sideY, scroll;

    public KvasClickGui() { super(Text.literal("KVAS Client")); }
    @Override protected void init() { openedAt = System.currentTimeMillis(); scroll = 0; }

    private void layout() {
        panelW = Math.min(790, Math.max(270, width - 18));
        panelH = Math.min(570, Math.max(240, height - 18));
        panelX = (width - panelW) / 2;
        panelY = (height - panelH) / 2;
        sideY = panelY + 82;
    }

    @Override public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        layout();
        float appear = MathHelper.clamp((System.currentTimeMillis() - openedAt) / 240f, 0f, 1f);
        int slide = (int)((1f - appear) * 9);
        renderWireframe(ctx);
        ctx.fill(panelX, panelY + slide, panelX + panelW, panelY + panelH + slide, PANEL);
        ctx.fill(panelX + 1, panelY + 1 + slide, panelX + panelW - 1, panelY + 2 + slide, 0x55FFFFFF);
        ctx.fill(panelX + 12, panelY + 12 + slide, panelX + panelW - 12, panelY + 68 + slide, 0xFF101114);

        drawBottle(ctx, panelX + 23, panelY + 17 + slide, 24, 44);
        ctx.drawText(textRenderer, "KVAS", panelX + 57, panelY + 23 + slide, WHITE, true);
        ctx.drawText(textRenderer, KvasLanguage.tr("ANDROID EDITION"), panelX + 58, panelY + 39 + slide, MUTED, false);
        int langX = panelX + panelW - 55;
        ctx.fill(langX - 7, panelY + 20 + slide, langX + 34, panelY + 43 + slide, 0xFF292C31);
        ctx.drawText(textRenderer, KvasLanguage.isRussian() ? "RU" : "EN", langX + 5, panelY + 27 + slide, WHITE, true);
        ctx.drawText(textRenderer, "0.0.4  /  FABRIC 1.21.4", panelX + panelW - 145, panelY + 29 + slide, 0xFFBFC3C9, false);
        ctx.fill(panelX + 12, panelY + 75 + slide, panelX + panelW - 12, panelY + 76 + slide, 0x33FFFFFF);

        int sideX = panelX + 12, sideW = 116;
        ctx.fill(sideX, sideY + slide, sideX + sideW, panelY + panelH - 12 + slide, 0xA908090B);
        int catGap = Math.max(19, Math.min(25, (panelH - 110) / CATEGORIES.length));
        for (int i = 0; i < CATEGORIES.length; i++) {
            int cy = sideY + 6 + i * catGap;
            boolean active = selected.equals(CATEGORIES[i]);
            if (active) {
                ctx.fill(sideX + 6, cy - 4 + slide, sideX + sideW - 6, cy + 15 + slide, 0xFF292C31);
                ctx.fill(sideX + 6, cy - 4 + slide, sideX + 8, cy + 15 + slide, WHITE);
            }
            ctx.drawText(textRenderer, KvasLanguage.category(CATEGORIES[i]), sideX + 15, cy + slide, active ? WHITE : 0xFFADB2BA, false);
        }
        ctx.drawText(textRenderer, KvasLanguage.tr("PROFILE"), sideX + 13, panelY + panelH - 40 + slide, 0xFF747982, false);
        ctx.drawText(textRenderer, "discriptionaly", sideX + 13, panelY + panelH - 26 + slide, WHITE, false);

        int contentX = sideX + sideW + 16;
        int contentRight = panelX + panelW - 24;
        int contentWidth = Math.max(100, contentRight - contentX);
        ctx.drawText(textRenderer, KvasLanguage.category(selected).toUpperCase() + "  /  " + KvasLanguage.tr("MODULES"), contentX, sideY + 3 + slide, WHITE, true);
        List<KvasModule> visible = KvasModules.all().stream().filter(m -> m.category().equals(selected)).toList();
        int ready = (int) visible.stream().filter(KvasModule::implemented).count();
        ctx.drawText(textRenderer, ready + " ACTIVE FEATURES  ·  " + visible.size() + " IN CATALOG", contentX, sideY + 17 + slide, MUTED, false);

        int gap = 7, cardW = Math.max(82, (contentWidth - gap) / 2), cardH = 43, rowStep = 48;
        int startY = sideY + 42;
        int rows = (visible.size() + 1) / 2;
        int viewH = panelY + panelH - 38 - startY;
        int maxScroll = Math.max(0, rows * rowStep - viewH);
        scroll = MathHelper.clamp(scroll, 0, maxScroll);
        ctx.enableScissor(contentX, startY + slide, contentRight, panelY + panelH - 30 + slide);
        for (int i = 0; i < visible.size(); i++) {
            KvasModule module = visible.get(i);
            int col = i % 2, row = i / 2;
            int x = contentX + col * (cardW + gap), y = startY + row * rowStep - scroll;
            if (y + cardH < startY || y > panelY + panelH - 28) continue;
            ctx.fill(x, y + slide, x + cardW, y + cardH + slide, CARD);
            ctx.fill(x, y + slide, x + cardW, y + 1 + slide, 0x22FFFFFF);
            ctx.drawText(textRenderer, KvasLanguage.moduleName(module.name()), x + 8, y + 7 + slide, module.implemented() ? WHITE : 0xFF8A8F97, true);
            ctx.drawText(textRenderer, module.implemented() ? KvasLanguage.moduleDescription(module.name(), module.description()) : KvasLanguage.tr("Implementation pending"), x + 8, y + 23 + slide, 0xFF858B94, false);
            if (module.implemented()) {
                int tx = x + cardW - 25;
                ctx.fill(tx, y + 16 + slide, tx + 18, y + 25 + slide, module.enabled() ? 0xFFEDEFF2 : 0xFF44484F);
                ctx.fill(tx + (module.enabled() ? 10 : 2), y + 18 + slide, tx + (module.enabled() ? 16 : 8), y + 23 + slide, 0xFF17191D);
            } else {
                ctx.drawText(textRenderer, "SOON", x + cardW - 37, y + 8 + slide, 0xFF737982, false);
            }
        }
        ctx.disableScissor();
        ctx.drawText(textRenderer, KvasLanguage.tr("WHITE WIREFRAME  /  KVAS CLIENT"), contentX, panelY + panelH - 22 + slide, 0xFF737982, false);
        super.render(ctx, mouseX, mouseY, delta);
    }

    private void drawBottle(DrawContext ctx, int x, int y, int w, int h) {
        int cx = x + w / 2;
        ctx.fill(cx - 5, y, cx + 5, y + 7, 0xFFF4F4F2);
        ctx.fill(cx - 7, y + 7, cx + 7, y + 10, 0xFFFFB45B);
        ctx.fill(cx - 8, y + 10, cx + 8, y + 15, 0xFFF4F4F2);
        ctx.fill(cx - 11, y + 15, cx + 11, y + 24, 0xFFF4F4F2);
        ctx.fill(cx - 12, y + 22, cx + 12, y + 34, 0xFFFFE0B8);
        ctx.fill(cx - 10, y + 33, cx + 10, y + 41, 0xFFFFA33A);
        ctx.fill(cx - 7, y + 40, cx + 7, y + 44, 0xFFF4F4F2);
        ctx.fill(cx - 9, y + 15, cx - 6, y + 40, 0xFFFFFFFF);
    }

    private void renderWireframe(DrawContext ctx) {
        ctx.fill(0, 0, width, height, 0xF5060709);
        int horizon = (int)(height * .53);
        double t = System.currentTimeMillis() * 0.00018;
        // Distant angular skyline and blocky silhouettes.
        for (int i = -7; i <= 7; i++) {
            int bx = width / 2 + i * 58;
            int bh = 12 + (int)(Math.abs(Math.sin(i * 1.73)) * height * .13);
            int bw = 22 + (int)(Math.abs(Math.cos(i * 2.1)) * 20);
            int top = horizon - bh;
            line(ctx, bx - bw / 2, top, bx + bw / 2, top, 0x77FFFFFF);
            line(ctx, bx - bw / 2, top, bx - bw / 2, horizon, 0x66FFFFFF);
            line(ctx, bx + bw / 2, top, bx + bw / 2, horizon, 0x66FFFFFF);
            line(ctx, bx - bw / 2, horizon, bx + bw / 2, horizon, 0x66FFFFFF);
            line(ctx, bx - bw / 2, top, bx, top - 7, 0x66FFFFFF);
            line(ctx, bx, top - 7, bx + bw / 2, top, 0x66FFFFFF);
        }
        // Perspective terrain grid.
        for (int i = -16; i <= 16; i++) {
            int bottomX = width / 2 + i * 42;
            int topX = (int)(width / 2 + i * 8 + Math.sin(t + i * .17) * 4);
            line(ctx, topX, horizon, bottomX, height, 0x88FFFFFF);
        }
        for (int j = 0; j < 19; j++) {
            double p = (j + (t * 1.8 % 1)) / 19.0;
            int yy = horizon + (int)(p * p * (height - horizon));
            int alpha = 24 + (int)(p * 45);
            ctx.drawHorizontalLine(0, width, yy, (alpha << 24) | 0x00FFFFFF);
        }
        // A few wireframe tree-like silhouettes on both sides.
        for (int side : new int[]{-1, 1}) {
            for (int i = 0; i < 4; i++) {
                int x = width / 2 + side * (width / 3 + i * 27);
                int base = horizon + 4 + i * 5;
                int top = base - 25 - (i % 3) * 9;
                line(ctx, x, base, x, top, 0x99FFFFFF);
                line(ctx, x, top, x - 10, top + 13, 0x77FFFFFF);
                line(ctx, x, top, x + 10, top + 13, 0x77FFFFFF);
                line(ctx, x - 10, top + 13, x + 10, top + 13, 0x77FFFFFF);
            }
        }
    }

    private void line(DrawContext ctx, int x1, int y1, int x2, int y2, int color) {
        int steps = Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
        if (steps == 0) { ctx.fill(x1, y1, x1 + 1, y1 + 1, color); return; }
        for (int i = 0; i <= steps; i++) {
            int x = x1 + (x2 - x1) * i / steps;
            int y = y1 + (y2 - y1) * i / steps;
            ctx.fill(x, y, x + 1, y + 1, color);
        }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) {
        layout();
        int langX = panelX + panelW - 55;
        if (mouseX >= langX - 7 && mouseX <= langX + 34 && mouseY >= panelY + 20 && mouseY <= panelY + 43) {
            KvasLanguage.toggle();
            KvasConfig.save();
            return true;
        }
        int sideX = panelX + 12, sideW = 116;
        if (mouseX >= sideX && mouseX <= sideX + sideW && mouseY >= sideY && mouseY <= panelY + panelH - 50) {
            int gap = Math.max(19, Math.min(25, (panelH - 110) / CATEGORIES.length));
            int index = (int)((mouseY - sideY - 2) / gap);
            if (index >= 0 && index < CATEGORIES.length) { selected = CATEGORIES[index]; scroll = 0; }
            return true;
        }
        int contentX = sideX + sideW + 16, contentRight = panelX + panelW - 24;
        int contentWidth = Math.max(100, contentRight - contentX);
        int cardW = Math.max(82, (contentWidth - 7) / 2), startY = sideY + 42;
        List<KvasModule> visible = KvasModules.all().stream().filter(m -> m.category().equals(selected)).toList();
        int idx = 0;
        for (KvasModule module : visible) {
            int col = idx % 2, row = idx / 2;
            int x = contentX + col * (cardW + 7), y = startY + row * 48 - scroll;
            if (mouseX >= x && mouseX <= x + cardW && mouseY >= y && mouseY <= y + 43 && module.implemented()) {
                KvasModules.toggle(module); return true;
            }
            idx++;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll = Math.max(0, scroll - (int)(verticalAmount * 36));
        return true;
    }
    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
}
