package micdoodle8.mods.galacticraft.core.client.render.entities;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;

import org.lwjgl.opengl.GL11;

import micdoodle8.mods.galacticraft.api.entity.ICameraZoomEntity;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.blocks.GCBlocks;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.tile.TileEntityMulti;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;
import micdoodle8.mods.galacticraft.planets.asteroids.AsteroidsModule;
import micdoodle8.mods.galacticraft.planets.mars.blocks.BlockMachineMars;
import micdoodle8.mods.galacticraft.planets.mars.blocks.MarsBlocks;

/**
 * Player rendering hooks called from the RendererLivingEntity and RenderPlayer mixins: the thermal armor render (done
 * after the player model is drawn) and the player rotation, which fires a RotatePlayerEvent used by the Cryogenic
 * Chamber.
 */
public class RenderPlayerGC {

    public static ModelBiped modelThermalPadding;
    public static ModelBiped modelThermalPaddingHelmet;
    private static final ResourceLocation thermalPaddingTexture0;
    private static final ResourceLocation thermalPaddingTexture1;
    public static boolean flagThermalOverride = false;

    static {
        modelThermalPadding = new ModelBiped(0.25F);
        modelThermalPaddingHelmet = new ModelBiped(0.9F);

        thermalPaddingTexture0 = new ResourceLocation(
                AsteroidsModule.ASSET_PREFIX,
                "textures/misc/thermalPadding_0.png");
        thermalPaddingTexture1 = new ResourceLocation(
                AsteroidsModule.ASSET_PREFIX,
                "textures/misc/thermalPadding_1.png");
    }

    private RenderPlayerGC() {}

    public static void renderModelS(RendererLivingEntity inst, EntityLivingBase par1EntityLivingBase, float par2,
            float par3, float par4, float par5, float par6, float par7) {
        if (inst instanceof RenderPlayer thisInst) {
            if (RenderPlayerGC.thermalPaddingTexture0 != null) {
                final PlayerGearData gearData = ClientProxyCore.playerItemData
                        .get(par1EntityLivingBase.getCommandSenderName());

                if (gearData != null && !RenderPlayerGC.flagThermalOverride) {
                    ModelBiped modelBiped;

                    for (int i = 0; i < 4; ++i) {
                        if (i == 0) {
                            modelBiped = modelThermalPaddingHelmet;
                        } else {
                            modelBiped = modelThermalPadding;
                        }

                        final int padding = gearData.getThermalPadding(i);

                        // Padding sub-type 0 is standard Thermal Armor. See PacketSimple handling of
                        // C_UPDATE_GEAR_SLOT for how the sub-type gets set
                        if (padding == 0 && !par1EntityLivingBase.isInvisible()) {
                            GL11.glColor4f(1, 1, 1, 1);
                            Minecraft.getMinecraft().renderEngine.bindTexture(RenderPlayerGC.thermalPaddingTexture1);
                            modelBiped.bipedHead.showModel = i == 0 && gearData.getRenderThermalPadding(i);
                            modelBiped.bipedHeadwear.showModel = i == 0 && gearData.getRenderThermalPadding(i);
                            modelBiped.bipedBody.showModel = (i == 1 || i == 2) && gearData.getRenderThermalPadding(i);
                            modelBiped.bipedRightArm.showModel = i == 1 && gearData.getRenderThermalPadding(i);
                            modelBiped.bipedLeftArm.showModel = i == 1 && gearData.getRenderThermalPadding(i);
                            modelBiped.bipedRightLeg.showModel = (i == 2 || i == 3)
                                    && gearData.getRenderThermalPadding(i);
                            modelBiped.bipedLeftLeg.showModel = (i == 2 || i == 3)
                                    && gearData.getRenderThermalPadding(i);

                            modelBiped.onGround = thisInst.mainModel.onGround;
                            modelBiped.isRiding = thisInst.mainModel.isRiding;
                            modelBiped.isChild = thisInst.mainModel.isChild;
                            if (thisInst.mainModel instanceof ModelBiped) {
                                modelBiped.heldItemLeft = ((ModelBiped) thisInst.mainModel).heldItemLeft;
                                modelBiped.heldItemRight = ((ModelBiped) thisInst.mainModel).heldItemRight;
                                modelBiped.isSneak = ((ModelBiped) thisInst.mainModel).isSneak;
                                modelBiped.aimedBow = ((ModelBiped) thisInst.mainModel).aimedBow;
                            }
                            modelBiped.setLivingAnimations(par1EntityLivingBase, par2, par3, 0.0F);
                            modelBiped.render(par1EntityLivingBase, par2, par3, par4, par5, par6, par7);

                            // Start alpha render
                            GL11.glDisable(GL11.GL_LIGHTING);
                            Minecraft.getMinecraft().renderEngine.bindTexture(RenderPlayerGC.thermalPaddingTexture0);
                            GL11.glEnable(GL11.GL_ALPHA_TEST);
                            GL11.glEnable(GL11.GL_BLEND);
                            GL11.glAlphaFunc(GL11.GL_GREATER, 0.0F);
                            GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
                            final float time = par1EntityLivingBase.ticksExisted / 10.0F;
                            final float sTime = (float) Math.sin(time) * 0.5F + 0.5F;

                            float r = 0.2F * sTime;
                            float g = 1.0F * sTime;
                            float b = 0.2F * sTime;

                            if (par1EntityLivingBase.worldObj.provider instanceof IGalacticraftWorldProvider) {
                                final float modifier = ((IGalacticraftWorldProvider) par1EntityLivingBase.worldObj.provider)
                                        .getThermalLevelModifier();

                                if (modifier > 0) {
                                    b = g;
                                    g = r;
                                } else if (modifier < 0) {
                                    r = g;
                                    g = b;
                                }
                            }

                            GL11.glColor4f(r, g, b, 0.4F * sTime);
                            modelBiped.render(par1EntityLivingBase, par2, par3, par4, par5, par6, par7);
                            GL11.glColor4f(1, 1, 1, 1);
                            GL11.glDisable(GL11.GL_BLEND);
                            GL11.glEnable(GL11.GL_ALPHA_TEST);
                            GL11.glEnable(GL11.GL_LIGHTING);
                        }
                    }
                }
            }
        }
    }

    /**
     * Applies the Galacticraft rotation of the player before the vanilla one.
     *
     * @return true if the vanilla rotation must be skipped
     */
    public static boolean rotatePlayer(AbstractClientPlayer player) {
        if (player.isEntityAlive() && player.isPlayerSleeping()) {
            final RotatePlayerEvent event = new RotatePlayerEvent(player);
            MinecraftForge.EVENT_BUS.post(event);

            if (!event.vanillaOverride) {
                return false;
            }
            if (event.shouldRotate == null) {
                GL11.glRotatef(player.getBedOrientationInDegrees(), 0.0F, 1.0F, 0.0F);
            } else if (event.shouldRotate) {
                GL11.glRotatef(getCryogenicChamberRotation(player), 0.0F, 1.0F, 0.0F);
            }
            return true;
        }

        if (Minecraft.getMinecraft().gameSettings.thirdPersonView != 0
                && player.ridingEntity instanceof ICameraZoomEntity zoomEntity) {
            final Entity rocket = player.ridingEntity;
            final float rotateOffset = zoomEntity.getRotateOffset();
            if (rotateOffset > -10F) {
                GL11.glTranslatef(0, -rotateOffset, 0);
                GL11.glRotatef(-rocket.prevRotationYaw, 0.0F, 1.0F, 0.0F);
                GL11.glRotatef(rocket.prevRotationPitch, 0.0F, 0.0F, 1.0F);
                GL11.glTranslatef(0, rotateOffset, 0);
            }
        }
        return false;
    }

    public static void applyZeroGSneakOffset(AbstractClientPlayer player) {
        if (player.isSneaking() && player.worldObj.provider instanceof IZeroGDimension) {
            GL11.glTranslatef(0F, -0.1F, 0F);
        }
    }

    private static float getCryogenicChamberRotation(AbstractClientPlayer player) {
        final ChunkCoordinates pos = player.playerLocation;
        if (pos == null) {
            return 0.0F;
        }

        Block bed = player.worldObj.getBlock(pos.posX, pos.posY, pos.posZ);
        int meta = player.worldObj.getBlockMetadata(pos.posX, pos.posY, pos.posZ);

        if (!bed.isBed(player.worldObj, pos.posX, pos.posY, pos.posZ, player)) {
            return 0.0F;
        }

        if (bed == GCBlocks.fakeBlock && meta == 5) {
            final TileEntity tile = player.worldObj.getTileEntity(pos.posX, pos.posY, pos.posZ);
            if (tile instanceof TileEntityMulti multi) {
                bed = multi.mainBlockPosition.getBlock(player.worldObj);
                meta = multi.mainBlockPosition.getBlockMetadata(player.worldObj);
            }
        }

        if (bed == MarsBlocks.machine && (meta & 12) == BlockMachineMars.CRYOGENIC_CHAMBER_METADATA) {
            return switch (meta & 3) {
                case 1 -> 270.0F;
                case 2 -> 180.0F;
                case 0 -> 90.0F;
                default -> 0.0F;
            };
        }
        return 0.0F;
    }

    public static class RotatePlayerEvent extends PlayerEvent {

        public Boolean shouldRotate = null;
        public boolean vanillaOverride = false;

        public RotatePlayerEvent(AbstractClientPlayer player) {
            super(player);
        }
    }
}
