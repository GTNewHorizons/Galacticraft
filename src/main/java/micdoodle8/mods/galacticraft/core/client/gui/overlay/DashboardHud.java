package micdoodle8.mods.galacticraft.core.client.gui.overlay;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.settings.GameSettings;

import org.lwjgl.opengl.GL11;

import com.gtnewhorizons.dashboard.api.HudBounds;
import com.gtnewhorizons.dashboard.api.HudElement;
import com.gtnewhorizons.dashboard.api.HudRegistry;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import micdoodle8.mods.galacticraft.core.Constants;
import micdoodle8.mods.galacticraft.core.tick.KeyHandlerClient;
import micdoodle8.mods.galacticraft.core.util.ColorUtil;
import micdoodle8.mods.galacticraft.core.util.ConfigManagerCore;
import micdoodle8.mods.galacticraft.core.util.GCCoreUtil;

/**
 * Lets players move, resize and hide the overlays in Dashboard's HUD editor. The only class using Dashboard, so only
 * call it while Dashboard is loaded. The docking overlay is left out, since its text is spread over the whole screen.
 */
@SideOnly(Side.CLIENT)
public final class DashboardHud {

    private static final int OXYGEN_WIDTH = 54;
    private static final int OXYGEN_HEIGHT = 47;
    private static final int OXYGEN_EDGE_MARGIN = 10;
    private static final int SAMPLE_COUNTDOWN = 10;
    private static final double LANDER_WARNING_MOTION_Y = -2.0;
    private static final double SAMPLE_LANDER_MOTION_Y = -2.5;
    private static final int ROCKET_ALTITUDE_WIDTH = 14;
    private static final int ROCKET_ALTITUDE_HEIGHT = 158;

    private static final HudElement OXYGEN = new HudElement("galacticraft:oxygen", DashboardHud::getOxygenBounds);

    private static final HudElement OXYGEN_WARNING = new HudElement(
            "galacticraft:oxygen_warning",
            DashboardHud::getOxygenWarningBounds);

    private static final HudElement LAUNCH_COUNTDOWN = new HudElement(
            "galacticraft:launch_countdown",
            DashboardHud::getLaunchCountdownBounds);

    private static final HudElement LANDER = new HudElement("galacticraft:lander", DashboardHud::getLanderBounds);

    private static final HudElement ROCKET_ALTITUDE = new HudElement(
            "galacticraft:rocket_altitude",
            (screenWidth, screenHeight) -> new HudBounds(
                    0,
                    screenHeight / 2 - 85,
                    ROCKET_ALTITUDE_WIDTH,
                    ROCKET_ALTITUDE_HEIGHT));

    private static boolean oxygenThermalWarning;
    private static int oxygenHeatLevel;
    private static int launchCountdown;
    private static double landerMotionY;

    private DashboardHud() {}

    /**
     * The oxygen gauge and warning previews are the real overlays with sample values, which move themselves like in
     * game. The others need a rocket or lander to draw, so they are imitated.
     */
    public static void register() {
        // Normal temperature (22), tanks partly empty. The overlay takes "right" and "top", not left and bottom
        OXYGEN.setPreview(
                (screenWidth, screenHeight) -> OverlayOxygenTanks.renderOxygenTankIndicator(
                        22,
                        30,
                        60,
                        !ConfigManagerCore.oxygenIndicatorLeft,
                        !ConfigManagerCore.oxygenIndicatorBottom,
                        false));
        OXYGEN_WARNING.setPreview((screenWidth, screenHeight) -> OverlayOxygenWarning.renderOxygenWarningOverlay());
        LAUNCH_COUNTDOWN.setPreview(
                (screenWidth, screenHeight) -> HudRegistry
                        .render(LAUNCH_COUNTDOWN, () -> drawCountdownPreview(screenWidth, screenHeight)));
        LANDER.setPreview(
                (screenWidth, screenHeight) -> HudRegistry
                        .render(LANDER, () -> drawLanderPreview(screenWidth, screenHeight)));
        ROCKET_ALTITUDE.setPreview(
                (screenWidth, screenHeight) -> HudRegistry
                        .render(ROCKET_ALTITUDE, () -> drawRocketAltitudePreview(screenWidth, screenHeight)));

        for (HudElement element : new HudElement[] { OXYGEN, OXYGEN_WARNING, LAUNCH_COUNTDOWN, LANDER,
                ROCKET_ALTITUDE }) {
            HudRegistry.register(element.setModId(Constants.MOD_ID_CORE));
        }
    }

    // Each overlay calls its begin right after resetting the matrix. False means the player hid it, so skip drawing it
    // and do not call endRender()

    public static boolean beginOxygen(int screenWidth, int screenHeight, boolean thermalWarning, int heatLevel) {
        oxygenThermalWarning = thermalWarning;
        oxygenHeatLevel = heatLevel;
        return HudRegistry.beginRender(OXYGEN, screenWidth, screenHeight);
    }

    public static boolean beginOxygenWarning(int screenWidth, int screenHeight) {
        return HudRegistry.beginRender(OXYGEN_WARNING, screenWidth, screenHeight);
    }

    public static boolean beginLaunchCountdown(int screenWidth, int screenHeight, int count) {
        launchCountdown = count;
        return HudRegistry.beginRender(LAUNCH_COUNTDOWN, screenWidth, screenHeight);
    }

    public static boolean beginLander(int screenWidth, int screenHeight, double motionY) {
        landerMotionY = motionY;
        return HudRegistry.beginRender(LANDER, screenWidth, screenHeight);
    }

    public static boolean beginRocketAltitude(int screenWidth, int screenHeight) {
        return HudRegistry.beginRender(ROCKET_ALTITUDE, screenWidth, screenHeight);
    }

    public static void endRender() {
        HudRegistry.endRender();
    }

    /** Like the real one: a red number at 4 times the normal text size. */
    private static void drawCountdownPreview(int screenWidth, int screenHeight) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String count = String.valueOf(SAMPLE_COUNTDOWN);
        GL11.glPushMatrix();
        try {
            GL11.glScalef(4, 4, 1);
            font.drawString(
                    count,
                    screenWidth / 8 - font.getStringWidth(count) / 2,
                    screenHeight / 20,
                    ColorUtil.to32BitColor(255, 255, 0, 0));
        } finally {
            GL11.glPopMatrix();
        }
    }

    /** Like the real one: the double size warning and the speed line below it. */
    private static void drawLanderPreview(int screenWidth, int screenHeight) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        String warning = GCCoreUtil.translate("gui.warning");
        String pressKey = getPressKeyLine();
        String speed = getSpeedLine(SAMPLE_LANDER_MOTION_Y);

        GL11.glPushMatrix();
        try {
            GL11.glScalef(2, 2, 1);
            font.drawString(
                    warning,
                    screenWidth / 4 - font.getStringWidth(warning) / 2,
                    screenHeight / 8 - 20,
                    ColorUtil.to32BitColor(255, 255, 0, 0));
            font.drawString(pressKey, screenWidth / 4 - font.getStringWidth(pressKey) / 2, screenHeight / 8, 0xFFFFFF);
        } finally {
            GL11.glPopMatrix();
        }
        font.drawString(speed, screenWidth / 2 - font.getStringWidth(speed) / 2, screenHeight / 3, 0xFFFF00);
    }

    /** A simple stand-in: the bar with the rocket marker halfway up. */
    private static void drawRocketAltitudePreview(int screenWidth, int screenHeight) {
        HudBounds bounds = ROCKET_ALTITUDE.getDefaultBounds(screenWidth, screenHeight);
        Gui.drawRect(bounds.x + 2, bounds.y, bounds.getRight() - 2, bounds.getBottom(), 0xA0303030);
        int markerY = bounds.y + bounds.height / 2;
        Gui.drawRect(bounds.x, markerY - 3, bounds.getRight(), markerY + 3, 0xFFE0E0E0);
    }

    /**
     * The number at 4 times the text size from 10 down, before that at twice the size and lower. The real number while
     * it shows, otherwise the preview's.
     */
    private static HudBounds getLaunchCountdownBounds(int screenWidth, int screenHeight) {
        int count = LAUNCH_COUNTDOWN.isCurrentlyShowing() ? launchCountdown : SAMPLE_COUNTDOWN;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int textWidth = font.getStringWidth(String.valueOf(count));
        int scale = count <= 10 ? 4 : 2;
        int scaledY = count <= 10 ? screenHeight / 20 : screenHeight / 8;
        int x = (screenWidth / (2 * scale) - textWidth / 2) * scale;
        return new HudBounds(x, scaledY * scale, textWidth * scale, (font.FONT_HEIGHT - 1) * scale);
    }

    /** The gauge's warning arrow sticks out 5 pixels on the left. */
    private static HudBounds getOxygenBounds(int screenWidth, int screenHeight) {
        int x = ConfigManagerCore.oxygenIndicatorLeft ? OXYGEN_EDGE_MARGIN - 5
                : screenWidth - OXYGEN_EDGE_MARGIN - OXYGEN_WIDTH;
        double gaugeTop = ConfigManagerCore.oxygenIndicatorBottom ? screenHeight - OXYGEN_HEIGHT - OXYGEN_EDGE_MARGIN
                : OXYGEN_EDGE_MARGIN + 0.5;
        int y = (int) gaugeTop;
        if (!OXYGEN.isCurrentlyShowing() || !oxygenThermalWarning) {
            return new HudBounds(x, y, OXYGEN_WIDTH, OXYGEN_HEIGHT);
        }

        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int textWidth = font.getStringWidth(GCCoreUtil.translate("gui.warning.invalidThermal"));
        int textX = x - 3 - textWidth;
        int heatLevelScaled = Math.min(Math.max(oxygenHeatLevel, 1), 45);
        int textY = (int) (gaugeTop + 46.5) - heatLevelScaled - font.FONT_HEIGHT / 2 - 1;
        int top = Math.min(y, textY);
        int bottom = Math.max(y + OXYGEN_HEIGHT, textY + font.FONT_HEIGHT);
        return new HudBounds(textX, top, x + OXYGEN_WIDTH - textX, bottom - top);
    }

    /** "Warning!" and the oxygen setup message, both double size and centered. */
    private static HudBounds getOxygenWarningBounds(int screenWidth, int screenHeight) {
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int width = 2 * Math.max(
                font.getStringWidth(GCCoreUtil.translate("gui.warning")),
                font.getStringWidth(GCCoreUtil.translate("gui.oxygen.warning")));
        int top = getWarningTop(screenHeight);
        int bottom = screenHeight / 8 * 2 + font.FONT_HEIGHT * 2;
        return new HudBounds(screenWidth / 2 - width / 2, top, width, bottom - top);
    }

    /**
     * The speed line at a third of the screen height, with the two double size warning lines above it while falling too
     * fast. The real speed while it shows, otherwise the preview's.
     */
    private static HudBounds getLanderBounds(int screenWidth, int screenHeight) {
        double motionY = LANDER.isCurrentlyShowing() ? landerMotionY : SAMPLE_LANDER_MOTION_Y;
        FontRenderer font = Minecraft.getMinecraft().fontRenderer;
        int speedWidth = font.getStringWidth(getSpeedLine(motionY));
        int speedY = screenHeight / 3;
        if (motionY >= LANDER_WARNING_MOTION_Y) {
            return new HudBounds(screenWidth / 2 - speedWidth / 2, speedY, speedWidth, font.FONT_HEIGHT);
        }

        int warningWidth = 2 * Math
                .max(font.getStringWidth(GCCoreUtil.translate("gui.warning")), font.getStringWidth(getPressKeyLine()));
        int width = Math.max(speedWidth, warningWidth);
        int top = getWarningTop(screenHeight);
        int bottom = Math.max(speedY + font.FONT_HEIGHT, screenHeight / 8 * 2 + font.FONT_HEIGHT * 2);
        return new HudBounds(screenWidth / 2 - width / 2, top, width, bottom - top);
    }

    private static String getPressKeyLine() {
        return GCCoreUtil.translate("gui.lander.warning2")
                + GameSettings.getKeyDisplayString(KeyHandlerClient.spaceKey.getKeyCode())
                + GCCoreUtil.translate("gui.lander.warning3");
    }

    private static String getSpeedLine(double motionY) {
        return GCCoreUtil.translate("gui.lander.velocity") + ": "
                + Math.round(motionY * 1000) / 100.0D
                + " "
                + GCCoreUtil.translate("gui.lander.velocityu");
    }

    /** The warnings are drawn at double size, at {@code height / 8 - 20} in their scaled coordinates. */
    private static int getWarningTop(int screenHeight) {
        return (screenHeight / 8 - 20) * 2;
    }
}
