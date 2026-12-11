package micdoodle8.mods.galacticraft.core.mixins.early.minecraft;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import micdoodle8.mods.galacticraft.core.GalacticraftCore;

@Mixin(EntityPlayerMP.class)
public abstract class EntityPlayerMPMixin extends EntityPlayer {

    private EntityPlayerMPMixin() {
        super(null, null);
    }

    @Override
    public void moveEntity(double x, double y, double z) {
        super.moveEntity(x, y, z);
        GalacticraftCore.proxy.player.moveEntity(galacticraft$self(), x, y, z);
    }

    @Override
    public void knockBack(Entity attacker, float strength, double impulseX, double impulseZ) {
        if (!GalacticraftCore.proxy.player.knockBack(galacticraft$self(), attacker, strength, impulseX, impulseZ)) {
            super.knockBack(attacker, strength, impulseX, impulseZ);
        }
    }

    @Inject(method = "wakeUpPlayer", at = @At("HEAD"), cancellable = true)
    private void galacticraft$wakeUpPlayer(boolean immediately, boolean updateWorldFlag, boolean setSpawn,
            CallbackInfo ci) {
        if (GalacticraftCore.proxy.player.wakeUpPlayer(galacticraft$self(), immediately, updateWorldFlag, setSpawn)) {
            ci.cancel();
        }
    }

    @WrapMethod(method = "attackEntityFrom")
    private boolean galacticraft$attackEntityFrom(DamageSource source, float amount, Operation<Boolean> original) {
        final float modifiedAmount = GalacticraftCore.proxy.player
                .attackEntityFrom(galacticraft$self(), source, amount);
        if (modifiedAmount == -1) {
            return false;
        }
        return original.call(source, modifiedAmount);
    }

    @Unique
    private EntityPlayerMP galacticraft$self() {
        return (EntityPlayerMP) (Object) this;
    }
}
