package micdoodle8.mods.galacticraft.core.client.model;

import java.util.List;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.client.FMLClientHandler;
import micdoodle8.mods.galacticraft.api.item.IHoldableItem;
import micdoodle8.mods.galacticraft.api.prefab.entity.EntityTieredRocket;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.client.GalacticraftModels;
import micdoodle8.mods.galacticraft.core.network.PacketSimple;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;

/**
 * Galacticraft equipment drawn on top of the player model (oxygen mask, gear, tanks, parachute, frequency module), and
 * the player pose adjustments applied to every {@link ModelBiped} rendering a player.
 */
public class ModelPlayerGear extends ModelBase {

    public static final ResourceLocation oxygenMaskTexture = new ResourceLocation(
            GalacticraftCore.ASSET_PREFIX,
            "textures/model/oxygen.png");
    public static final ResourceLocation playerTexture = new ResourceLocation(
            GalacticraftCore.ASSET_PREFIX,
            "textures/model/player.png");
    public static final ResourceLocation frequencyModuleTexture = new ResourceLocation(
            GalacticraftCore.ASSET_PREFIX,
            "textures/model/frequencyModule.png");

    private static ModelPlayerGear instance;

    private final ModelRenderer[] parachute = new ModelRenderer[3];
    private final ModelRenderer[] parachuteStrings = new ModelRenderer[4];
    private final ModelRenderer[][] tubes = new ModelRenderer[2][7];
    private final ModelRenderer[] greenOxygenTanks = new ModelRenderer[2];
    private final ModelRenderer[] orangeOxygenTanks = new ModelRenderer[2];
    private final ModelRenderer[] redOxygenTanks = new ModelRenderer[2];
    private final ModelRenderer[] blueOxygenTanks = new ModelRenderer[2];
    private final ModelRenderer[] violetOxygenTanks = new ModelRenderer[2];
    private final ModelRenderer[] grayOxygenTanks = new ModelRenderer[2];
    private final ModelRenderer oxygenMask;
    private final IModelCustom frequencyModule;

    private ModelPlayerGear() {
        this.oxygenMask = new ModelRenderer(this, 0, 0);
        this.oxygenMask.addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, 1);
        this.oxygenMask.setRotationPoint(0.0F, 0.0F, 0.0F);

        this.parachute[0] = new ModelRenderer(this, 0, 0).setTextureSize(512, 256);
        this.parachute[0].addBox(-20.0F, -45.0F, -20.0F, 10, 2, 40, 0.0F);
        this.parachute[0].setRotationPoint(15.0F, 4.0F, 0.0F);
        this.parachute[0].rotateAngleZ = (float) (30F * (Math.PI / 180F));
        this.parachute[1] = new ModelRenderer(this, 0, 42).setTextureSize(512, 256);
        this.parachute[1].addBox(-20.0F, -45.0F, -20.0F, 40, 2, 40, 0.0F);
        this.parachute[1].setRotationPoint(0.0F, 0.0F, 0.0F);
        this.parachute[2] = new ModelRenderer(this, 0, 0).setTextureSize(512, 256);
        this.parachute[2].addBox(-20.0F, -45.0F, -20.0F, 10, 2, 40, 0.0F);
        this.parachute[2].setRotationPoint(11F, -11, 0.0F);
        this.parachute[2].rotateAngleZ = (float) -(30F * (Math.PI / 180F));

        final float[][] stringAngles = { { 155F, 23F, -9.0F }, { 155F, -23F, -9.0F }, { -155F, 23F, 9.0F },
                { -155F, -23F, 9.0F } };
        for (int i = 0; i < 4; i++) {
            this.parachuteStrings[i] = new ModelRenderer(this, 100, 0).setTextureSize(512, 256);
            this.parachuteStrings[i].addBox(-0.5F, 0.0F, -0.5F, 1, 40, 1, 0.0F);
            this.parachuteStrings[i].rotateAngleZ = (float) (stringAngles[i][0] * (Math.PI / 180F));
            this.parachuteStrings[i].rotateAngleX = (float) (stringAngles[i][1] * (Math.PI / 180F));
            this.parachuteStrings[i].setRotationPoint(stringAngles[i][2], -7.0F, 2.0F);
        }

        final float[][] tubePositions = { { 3F, 5.8F }, { 2F, 6.8F }, { 1F, 6.8F }, { 0F, 6.8F }, { -1F, 6.8F },
                { -2F, 5.8F }, { -3F, 4.8F } };
        for (int side = 0; side < 2; side++) {
            final float x = side == 0 ? 2F : -2F;
            for (int i = 0; i < 7; i++) {
                final ModelRenderer tube = new ModelRenderer(this, 0, 0);
                tube.addBox(-0.5F, -0.5F, -0.5F, 1, 1, 1, 0.0F);
                tube.setRotationPoint(x, tubePositions[i][0], tubePositions[i][1]);
                tube.setTextureSize(128, 64);
                tube.mirror = true;
                this.tubes[side][i] = tube;
            }
        }

        this.createTanks(this.greenOxygenTanks, 4, 0);
        this.createTanks(this.orangeOxygenTanks, 16, 0);
        this.createTanks(this.redOxygenTanks, 28, 0);
        this.createTanks(this.blueOxygenTanks, 40, 0);
        this.createTanks(this.violetOxygenTanks, 52, 0);
        this.createTanks(this.grayOxygenTanks, 4, 10);

        this.frequencyModule = GalacticraftModels.getFrequencyModule();
    }

    public static ModelPlayerGear getInstance() {
        if (instance == null) {
            instance = new ModelPlayerGear();
        }
        return instance;
    }

    /**
     * Only the main player model gets the equipment, not the armor or thermal padding models drawn over it.
     */
    public static boolean isMainPlayerModel(ModelBiped model, AbstractClientPlayer player) {
        final Render render = RenderManager.instance.getEntityRenderObject(player);
        return render instanceof RenderPlayer renderPlayer && renderPlayer.modelBipedMain == model;
    }

    public static PlayerGearData getOrRequestGearData(EntityPlayer player) {
        final PlayerGearData gearData = ClientProxyCore.playerItemData.get(player.getCommandSenderName());
        if (gearData == null) {
            final String id = player.getGameProfile().getName();
            if (!ClientProxyCore.gearDataRequests.contains(id)) {
                GalacticraftCore.packetPipeline.sendToServer(
                        new PacketSimple(PacketSimple.EnumSimplePacket.S_REQUEST_GEAR_DATA, new Object[] { id }));
                ClientProxyCore.gearDataRequests.add(id);
            }
        }
        return gearData;
    }

    public void renderGear(ModelBiped model, AbstractClientPlayer player, PlayerGearData gearData, float scale) {
        if (gearData.getMask() > -1 && gearData.getRenderMask()) {
            FMLClientHandler.instance().getClient().renderEngine.bindTexture(oxygenMaskTexture);
            GL11.glPushMatrix();
            GL11.glScalef(1.05F, 1.05F, 1.05F);
            this.oxygenMask.rotateAngleY = model.bipedHead.rotateAngleY;
            this.oxygenMask.rotateAngleX = model.bipedHead.rotateAngleX;
            this.oxygenMask.render(scale);
            GL11.glPopMatrix();
        }

        if (gearData.getFrequencyModule() > -1 && gearData.getRenderFrequencyModule()) {
            FMLClientHandler.instance().getClient().renderEngine.bindTexture(frequencyModuleTexture);
            GL11.glPushMatrix();
            GL11.glRotatef(180, 1, 0, 0);
            GL11.glRotatef((float) (model.bipedHeadwear.rotateAngleY * (-180.0F / Math.PI)), 0, 1, 0);
            GL11.glRotatef((float) (model.bipedHeadwear.rotateAngleX * (180.0F / Math.PI)), 1, 0, 0);
            GL11.glScalef(0.3F, 0.3F, 0.3F);
            GL11.glTranslatef(-1.1F, 1.2F, 0);
            this.frequencyModule.renderPart("Main");
            GL11.glTranslatef(0, 1.2F, 0);
            GL11.glRotatef((float) (Math.sin(player.ticksExisted * 0.05) * 50.0F), 1, 0, 0);
            GL11.glRotatef((float) (Math.cos(player.ticksExisted * 0.1) * 50.0F), 0, 1, 0);
            GL11.glTranslatef(0, -1.2F, 0);
            this.frequencyModule.renderPart("Radar");
            GL11.glPopMatrix();
        }

        FMLClientHandler.instance().getClient().renderEngine.bindTexture(playerTexture);

        if (gearData.getGear() > -1 && gearData.getRenderGear()) {
            for (int i = 0; i < 7; i++) {
                for (int k = 0; k < 2; k++) {
                    this.tubes[k][i].render(scale);
                }
            }
        }

        if (gearData.getRenderLeftTank()) {
            this.renderTank(gearData.getLeftTank(), 0, model, scale);
        }
        if (gearData.getRenderRightTank()) {
            this.renderTank(gearData.getRightTank(), 1, model, scale);
        }

        if (gearData.getParachute() != null) {
            FMLClientHandler.instance().getClient().renderEngine.bindTexture(gearData.getParachute());
            for (final ModelRenderer part : this.parachute) {
                part.render(scale);
            }
            for (final ModelRenderer string : this.parachuteStrings) {
                string.render(scale);
            }
        }

        FMLClientHandler.instance().getClient().renderEngine.bindTexture(player.getLocationSkin());
    }

    public static void applyPlayerPose(ModelBiped model, EntityPlayer player, float limbSwing, float limbSwingAmount,
            float ageInTicks) {
        final ItemStack currentItemStack = player.inventory.getCurrentItem();
        final IHoldableItem holdableItem = currentItemStack != null
                && currentItemStack.getItem() instanceof IHoldableItem holdable ? holdable : null;

        if (!player.onGround && player.worldObj.provider instanceof IGalacticraftWorldProvider
                && player.ridingEntity == null
                && holdableItem == null) {
            final float speedModifier = 0.1162F * 2;

            final float angularSwingArm = MathHelper.cos(limbSwing * (speedModifier / 2));
            final float rightMod = model.heldItemRight != 0 ? 1 : 2;
            model.bipedRightArm.rotateAngleX -= MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * rightMod
                    * limbSwingAmount
                    * 0.5F;
            model.bipedLeftArm.rotateAngleX -= MathHelper.cos(limbSwing * 0.6662F) * 2.0F * limbSwingAmount * 0.5F;
            model.bipedRightArm.rotateAngleX += -angularSwingArm * 4.0F * limbSwingAmount * 0.5F;
            model.bipedLeftArm.rotateAngleX += angularSwingArm * 4.0F * limbSwingAmount * 0.5F;
            model.bipedLeftLeg.rotateAngleX -= MathHelper.cos(limbSwing * 0.6662F + (float) Math.PI) * 1.4F
                    * limbSwingAmount;
            model.bipedLeftLeg.rotateAngleX += MathHelper.cos(limbSwing * 0.1162F * 2 + (float) Math.PI) * 1.4F
                    * limbSwingAmount;
            model.bipedRightLeg.rotateAngleX -= MathHelper.cos(limbSwing * 0.6662F) * 1.4F * limbSwingAmount;
            model.bipedRightLeg.rotateAngleX += MathHelper.cos(limbSwing * 0.1162F * 2) * 1.4F * limbSwingAmount;
        }

        final PlayerGearData gearData = ClientProxyCore.playerItemData.get(player.getCommandSenderName());
        if (gearData != null && gearData.getParachute() != null) {
            model.bipedLeftArm.rotateAngleX += (float) Math.PI;
            model.bipedLeftArm.rotateAngleZ += (float) Math.PI / 10;
            model.bipedRightArm.rotateAngleX += (float) Math.PI;
            model.bipedRightArm.rotateAngleZ -= (float) Math.PI / 10;
        }

        if (holdableItem != null) {
            if (holdableItem.shouldHoldLeftHandUp(player)) {
                model.bipedLeftArm.rotateAngleX = (float) Math.PI + 0.3F;
                model.bipedLeftArm.rotateAngleZ = (float) Math.PI / 10;
            }

            if (holdableItem.shouldHoldRightHandUp(player)) {
                model.bipedRightArm.rotateAngleX = (float) Math.PI + 0.3F;
                model.bipedRightArm.rotateAngleZ = -(float) Math.PI / 10;
            }

            if (player.onGround && holdableItem.shouldCrouch(player)) {
                model.bipedBody.rotateAngleX = 0.5F;
                model.bipedRightLeg.rotationPointZ = 4.0F;
                model.bipedLeftLeg.rotationPointZ = 4.0F;
                model.bipedRightLeg.rotationPointY = 9.0F;
                model.bipedLeftLeg.rotationPointY = 9.0F;
                model.bipedHead.rotationPointY = 1.0F;
                model.bipedHeadwear.rotationPointY = 1.0F;
            }
        }

        final List<EntityTieredRocket> rocketsNearby = player.worldObj.getEntitiesWithinAABB(
                EntityTieredRocket.class,
                AxisAlignedBB.getBoundingBox(
                        player.posX - 20,
                        0,
                        player.posZ - 20,
                        player.posX + 20,
                        200,
                        player.posZ + 20));

        for (final EntityTieredRocket ship : rocketsNearby) {
            if (ship.riddenByEntity != null && !ship.riddenByEntity.equals(player)
                    && (ship.getLaunched() || ship.timeUntilLaunch < 390)) {
                model.bipedRightArm.rotateAngleZ -= (float) (Math.PI / 8) + MathHelper.sin(ageInTicks * 0.9F) * 0.2F;
                model.bipedRightArm.rotateAngleX = (float) Math.PI;
                break;
            }
        }
    }

    private void createTanks(ModelRenderer[] tanks, int textureOffsetX, int textureOffsetY) {
        for (int side = 0; side < 2; side++) {
            tanks[side] = new ModelRenderer(this, textureOffsetX, textureOffsetY);
            tanks[side].addBox(-1.5F, 0F, -1.5F, 3, 7, 3, 0.0F);
            tanks[side].setRotationPoint(side == 0 ? 2F : -2F, 2F, 3.8F);
            tanks[side].mirror = true;
        }
    }

    private void renderTank(int tankType, int side, ModelBiped model, float scale) {
        final ModelRenderer[] tanks = switch (tankType) {
            case 0 -> this.greenOxygenTanks;
            case 1 -> this.orangeOxygenTanks;
            case 2 -> this.redOxygenTanks;
            case 3 -> this.blueOxygenTanks;
            case 4 -> this.violetOxygenTanks;
            case Integer.MAX_VALUE -> this.grayOxygenTanks;
            default -> null;
        };
        if (tanks == null) {
            return;
        }
        final ModelRenderer tank = tanks[side];
        tank.rotateAngleX = model.bipedBody.rotateAngleX;
        tank.rotateAngleY = model.bipedBody.rotateAngleY;
        tank.rotateAngleZ = model.bipedBody.rotateAngleZ;
        tank.render(scale);
    }
}
