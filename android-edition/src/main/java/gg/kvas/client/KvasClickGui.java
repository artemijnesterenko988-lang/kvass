package gg.kvas.client;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;
import gg.kvas.client.gui.Anim;
import gg.kvas.client.gui.Wireframe;

import java.util.List;

public final class KvasClickGui extends Screen {
    private static final int WHITE = 0xFFF4F5F7;
    private static final int MUTED = 0xFF9BA0A8;
    private static final int PANEL = 0xF20A0B0D;
    private static final int CARD = 0xE817191D;
    private static final String[] CATEGORIES = {"Combat", "Movement", "Player", "Visuals", "Render", "World", "Mining", "Automation", "Inventory", "HUD", "Network", "Chat", "Misc", "Customize", "KVAS"};
    private String selected = "Visuals";
    private long openedAt;
    private final Anim animation = new Anim();
    private final Wireframe wireframe = new Wireframe();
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
        ctx.fill(0, 0, width, height, 0xF5060709);
        animation.tick();
        ctx.enableScissor(panelX + 12, panelY + 12, panelX + panelW - 12, panelY + panelH - 12);
        ctx.getMatrices().push();
        ctx.getMatrices().translate(panelX + 12, panelY + 12, 0);
        wireframe.draw(ctx, panelW - 24, panelH - 24, animation.dt());
        ctx.getMatrices().pop();
        ctx.disableScissor();
        ctx.fill(panelX, panelY + slide, panelX + panelW, panelY + panelH + slide, PANEL);
        ctx.fill(panelX + 1, panelY + 1 + slide, panelX + panelW - 1, panelY + 2 + slide, 0x55FFFFFF);
        ctx.fill(panelX + 12, panelY + 12 + slide, panelX + panelW - 12, panelY + 68 + slide, 0xFF101114);

        ctx.drawText(textRenderer, "KVAS", panelX + 24, panelY + 23 + slide, WHITE, true);
        ctx.drawText(textRenderer, KvasLanguage.tr("ANDROID EDITION"), panelX + 25, panelY + 39 + slide, MUTED, false);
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
