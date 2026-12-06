package com.herogolem.gui;

import com.herogolem.entity.HeroGolemEntity;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/** Knight's Sigil UI: three orders, iron repair, upgrade conditions, live stats. */
public class HeroGolemScreen extends AbstractContainerScreen<HeroGolemMenu> {
    public HeroGolemScreen(HeroGolemMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 200;
        this.imageHeight = 232;
        this.inventoryLabelY = 136;
    }

    @Override
    protected void init() {
        super.init();
        int x = this.leftPos;
        int y = this.topPos;
        this.addRenderableWidget(button(x + 8, y + 92, 58, "gui.herogolem.follow", 0));
        this.addRenderableWidget(button(x + 71, y + 92, 58, "gui.herogolem.stay", 1));
        this.addRenderableWidget(button(x + 134, y + 92, 58, "gui.herogolem.guard", 2));
        this.addRenderableWidget(button(x + 8, y + 114, 90, "gui.herogolem.repair", 3));
        this.addRenderableWidget(button(x + 102, y + 114, 90, "gui.herogolem.upgrade", 4));
    }

    private Button button(int x, int y, int width, String key, int id) {
        return Button.builder(Component.translatable(key), b -> press(id)).bounds(x, y, width, 18).build();
    }

    private void press(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;
        graphics.fill(x, y, x + this.imageWidth, y + this.imageHeight, 0xE6100A18);
        graphics.fill(x + 2, y + 2, x + this.imageWidth - 2, y + 48, 0xFF241130);
        graphics.fill(x + 8, y + 26, x + 100, y + 50, 0xFF33183F);
        for (int i = 0; i < 4; i++) {
            graphics.fill(x + 11 + i * 22, y + 29, x + 29 + i * 22, y + 47, 0xFF5A3B6E);
        }
        HeroGolemEntity golem = this.menu.getGolem();
        if (golem != null) {
            float ratio = Math.max(0.0F, Math.min(1.0F, golem.getHealth() / Math.max(1.0F, golem.getMaxHealth())));
            int bar = (int) (176 * ratio);
            graphics.fill(x + 12, y + 8, x + 188, y + 16, 0xFF3A1420);
            graphics.fill(x + 12, y + 8, x + 12 + bar, y + 16, golem.isAscended() ? 0xFFB13CFF : 0xFFE0344F);
            graphics.drawString(this.font, (int) golem.getHealth() + " / " + (int) golem.getMaxHealth() + " HP", x + 14, y + 18, 0xFFE9D6F5, false);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(this.font, this.title, 8, -12, 0xFFD7A4FF, false);
        HeroGolemEntity golem = this.menu.getGolem();
        if (golem == null) {
            return;
        }
        String mode = golem.isEmergency() ? "GUARD OWNER!" : golem.getOrder().name();
        graphics.drawString(this.font, "MODE " + mode + "   ARMOR +" + golem.getArmorBonus(), 8, 54, 0xFFCBB4E8, false);
        HeroGolemEntity.UpgradeRequirement req = golem.nextRequirement();
        String reqText = req == null ? "MAX" : "LV " + (golem.getUpgradeLevel() + 1) + ": kills " + req.kills
                + " / XP " + req.xpLevel + " / saves " + req.saves;
        graphics.drawString(this.font, "LV " + golem.getUpgradeLevel() + "  kills " + golem.getKills()
                + "  mendings " + golem.getRepairs() + "  frailty " + (int) (golem.getFrailty() * 100) + "%", 8, 64, 0xFF9C86B5, false);
        graphics.drawString(this.font, reqText, 8, 74, 0xFF9C86B5, false);
        if (golem.isAscended()) {
            graphics.drawString(this.font, "ASCENDED - " + (golem.getAscendTicks() / 20) + "s left", 8, 84, 0xFFD66BFF, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        this.renderTooltip(graphics, mouseX, mouseY);
    }
}
