package micdoodle8.mods.galacticraft.core.mixins.early.minecraft;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import micdoodle8.mods.galacticraft.core.client.model.ModelPlayerGear;
import micdoodle8.mods.galacticraft.core.wrappers.PlayerGearData;

@Mixin(ModelBiped.class)
public abstract class ModelBipedMixin {

    @Inject(method = "setRotationAngles", at = @At("RETURN"))
    private void galacticraft$applyPlayerPose(float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, float scale, Entity entity, CallbackInfo ci) {
        if (entity instanceof EntityPlayer player) {
            ModelPlayerGear.applyPlayerPose((ModelBiped) (Object) this, player, limbSwing, limbSwingAmount, ageInTicks);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void galacticraft$renderGear(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
            float netHeadYaw, float headPitch, float scale, CallbackInfo ci) {
        if (!(entity instanceof AbstractClientPlayer player)) {
            return;
        }
        final ModelBiped model = (ModelBiped) (Object) this;
        if (!ModelPlayerGear.isMainPlayerModel(model, player)) {
            return;
        }
        final PlayerGearData gearData = ModelPlayerGear.getOrRequestGearData(player);
        if (gearData != null) {
            ModelPlayerGear.getInstance().renderGear(model, player, gearData, scale);
        }
    }
}
