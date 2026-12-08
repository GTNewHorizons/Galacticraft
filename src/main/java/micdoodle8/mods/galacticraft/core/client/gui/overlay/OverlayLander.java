package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.GameSettings;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.CompatibilityManager;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

@SideOnly(Side.CLIENT)
public class OverlayLander extends Overlay {

    private static final Minecraft minecraft = FMLClientHandler.instance().getClient();

    private static long screenTicks;

    /**
     * Render the GUI when player is in inventory
     */
    public static void renderLanderOverlay() {
        OverlayLander.screenTicks++;
        final ScaledResolution scaledresolution = new ScaledResolution(
                minecraft,
                OverlayLander.minecraft.displayWidth,
                OverlayLander.minecraft.displayHeight);
        final int width = scaledresolution.getScaledWidth();
        final int height = scaledresolution.getScaledHeight();
        OverlayLander.minecraft.entityRenderer.setupOverlayRendering();
        final double motionY = OverlayLander.minecraft.thePlayer.ridingEntity.motionY;
        if (CompatibilityManager.isDashboardLoaded()
                && (motionY == 0.0D || !DashboardHud.beginLander(width, height, motionY))) {
            return;
        }
        try {
            GL11.glPushMatrix();

            GL11.glScalef(2.0F, 2.0F, 0.0F);

            if (OverlayLander.minecraft.thePlayer.ridingEntity.motionY < -2.0) {
                OverlayLander.minecraft.fontRenderer.drawString(
                        GCCoreUtil.translate("gui.warning"),
                        width / 4 - OverlayLander.minecraft.fontRenderer
                                .getStringWidth(GCCoreUtil.translate("gui.warning")) / 2,
                        height / 8 - 20,
                        ColorUtil.to32BitColor(255, 255, 0, 0));
                final int alpha = (int) (255 * Math.sin(OverlayLander.screenTicks / 20.0F));
                final String press1 = GCCoreUtil.translate("gui.lander.warning2");
                final String press2 = GCCoreUtil.translate("gui.lander.warning3");
                OverlayLander.minecraft.fontRenderer.drawString(
                        press1 + GameSettings.getKeyDisplayString(KeyHandlerClient.spaceKey.getKeyCode()) + press2,
                        width / 4 - OverlayLander.minecraft.fontRenderer.getStringWidth(
                                press1 + GameSettings.getKeyDisplayString(KeyHandlerClient.spaceKey.getKeyCode())
                                        + press2)
                                / 2,
                        height / 8,
                        ColorUtil.to32BitColor(alpha, alpha, alpha, alpha));
            }

            GL11.glPopMatrix();

            if (OverlayLander.minecraft.thePlayer.ridingEntity.motionY != 0.0D) {
                final String string = GCCoreUtil.translate("gui.lander.velocity") + ": "
                        + Math.round(OverlayLander.minecraft.thePlayer.ridingEntity.motionY * 1000) / 100.0D
                        + " "
                        + GCCoreUtil.translate("gui.lander.velocityu");
                final int color = ColorUtil.to32BitColor(
                        255,
                        (int) Math.floor(Math.abs(OverlayLander.minecraft.thePlayer.ridingEntity.motionY) * 51.0D),
                        255 - (int) Math
                                .floor(Math.abs(OverlayLander.minecraft.thePlayer.ridingEntity.motionY) * 51.0D),
                        0);
                OverlayLander.minecraft.fontRenderer.drawString(
                        string,
                        width / 2 - OverlayLander.minecraft.fontRenderer.getStringWidth(string) / 2,
                        height / 3,
                        color);
            }
        } finally {
            if (CompatibilityManager.isDashboardLoaded()) DashboardHud.endRender();
        }
    }
}
