package micdoodle8.mods.galacticraft.core.mixins.early.minecraft;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.RenderPlayer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import micdoodle8.mods.galacticraft.core.client.render.entities.RenderPlayerGC;

@Mixin(RenderPlayer.class)
public abstract class RenderPlayerMixin {

    @Inject(
            method = "rotateCorpse(Lnet/minecraft/client/entity/AbstractClientPlayer;FFF)V",
            at = @At("HEAD"),
            cancellable = true)
    private void galacticraft$rotatePlayer(AbstractClientPlayer player, float ageInTicks, float rotationYaw,
            float partialTicks, CallbackInfo ci) {
        if (RenderPlayerGC.rotatePlayer(player)) {
            RenderPlayerGC.applyZeroGSneakOffset(player);
            ci.cancel();
        }
    }

    @Inject(method = "rotateCorpse(Lnet/minecraft/client/entity/AbstractClientPlayer;FFF)V", at = @At("RETURN"))
    private void galacticraft$applyZeroGSneakOffset(AbstractClientPlayer player, float ageInTicks, float rotationYaw,
            float partialTicks, CallbackInfo ci) {
        RenderPlayerGC.applyZeroGSneakOffset(player);
    }
}
