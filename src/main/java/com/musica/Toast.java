package com.musica;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Aviso no canto superior direito, igual ao de conquista. */
public class Toast extends Gui {
    private static final ResourceLocation TEXTURE =
            new ResourceLocation("textures/gui/achievement/achievement_background.png");
    private static final long DURATION = 6000, SLIDE = 500;

    private volatile String title = "", song = "";
    private volatile long since;
    private boolean pinned;

    public void show(String title, String song) {
        this.title = title;
        this.song = song;
        this.since = Minecraft.getSystemTime();
    }

    public void togglePin() {
        pinned = !pinned;
        since = Minecraft.getSystemTime();
    }

    public void draw() {
        if (since == 0) return;
        long age = Minecraft.getSystemTime() - since;
        if (!pinned && age > DURATION) return;

        float visible = Math.min(1f, age / (float) SLIDE);
        if (!pinned) visible = Math.min(visible, (DURATION - age) / (float) SLIDE);

        Minecraft mc = Minecraft.getMinecraft();
        mc.entityRenderer.setupOverlayRendering();
        int x = new ScaledResolution(mc).getScaledWidth() - 160;
        int y = (int) (-32 * (1f - visible));

        GlStateManager.color(1f, 1f, 1f, 1f);
        GlStateManager.disableLighting();
        mc.getTextureManager().bindTexture(TEXTURE);
        drawTexturedModalRect(x, y, 96, 202, 160, 32);

        mc.fontRendererObj.drawString(title, x + 30, y + 7, 0xFFFF00);
        mc.fontRendererObj.drawString(mc.fontRendererObj.trimStringToWidth(song, 124), x + 30, y + 18, 0xFFFFFF);

        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(new ItemStack(Items.record_cat), x + 8, y + 8);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }
}
