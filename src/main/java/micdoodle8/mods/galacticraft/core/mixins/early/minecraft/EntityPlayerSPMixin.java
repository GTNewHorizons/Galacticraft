package micdoodle8.mods.galacticraft.core.mixins.early.minecraft;

import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.common.MinecraftForge;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import micdoodle8.mods.galacticraft.api.event.ZeroGravityEvent;
import micdoodle8.mods.galacticraft.api.world.IGalacticraftWorldProvider;
import micdoodle8.mods.galacticraft.api.world.IZeroGDimension;
import micdoodle8.mods.galacticraft.core.entities.player.FreefallHandler;
import micdoodle8.mods.galacticraft.core.entities.player.GCPlayerStatsClient;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;

@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMixin extends AbstractClientPlayer {

    @Unique
    private int galacticraft$lastLandingTicks;

    private EntityPlayerSPMixin() {
        super(null, null);
    }

    @Override
    public void onUpdate() {
        ClientProxyCore.playerClientHandler.onUpdate(this.galacticraft$self());
        super.onUpdate();
    }

    @Override
    public void moveEntity(double x, double y, double z) {
        super.moveEntity(x, y, z);
        ClientProxyCore.playerClientHandler.moveEntity(this.galacticraft$self(), x, y, z);
    }

    @Override
    public boolean isEntityInsideOpaqueBlock() {
        return ClientProxyCore.playerClientHandler
                .isEntityInsideOpaqueBlock(this.galacticraft$self(), super.isEntityInsideOpaqueBlock());
    }

    @Override
    public void wakeUpPlayer(boolean immediately, boolean updateWorldFlag, boolean setSpawn) {
        if (!ClientProxyCore.playerClientHandler
                .wakeUpPlayer(this.galacticraft$self(), immediately, updateWorldFlag, setSpawn)) {
            super.wakeUpPlayer(immediately, updateWorldFlag, setSpawn);
        }
    }

    @Override
    public float getBedOrientationInDegrees() {
        return ClientProxyCore.playerClientHandler
                .getBedOrientationInDegrees(this.galacticraft$self(), super.getBedOrientationInDegrees());
    }

    @Override
    public void setInPortal() {
        if (!(this.worldObj.provider instanceof IGalacticraftWorldProvider)) {
            super.setInPortal();
        }
    }

    @Inject(method = "onLivingUpdate", at = @At("HEAD"))
    private void galacticraft$onLivingUpdatePre(CallbackInfo ci) {
        ClientProxyCore.playerClientHandler.onLivingUpdatePre(this.galacticraft$self());
    }

    @Inject(method = "onLivingUpdate", at = @At("RETURN"))
    private void galacticraft$onLivingUpdatePost(CallbackInfo ci) {
        ClientProxyCore.playerClientHandler.onLivingUpdatePost(this.galacticraft$self());
    }

    @Inject(method = "updateEntityActionState", at = @At("HEAD"))
    private void galacticraft$beforeUpdateEntityActionState(CallbackInfo ci) {
        ClientProxyCore.playerClientHandler.beforeUpdateEntityActionState(this.galacticraft$self());
    }

    @Inject(method = "updateEntityActionState", at = @At("RETURN"))
    private void galacticraft$afterUpdateEntityActionState(CallbackInfo ci) {
        ClientProxyCore.playerClientHandler.afterUpdateEntityActionState(this.galacticraft$self());
    }

    @Inject(method = "isSneaking", at = @At("HEAD"), cancellable = true)
    private void galacticraft$isSneaking(CallbackInfoReturnable<Boolean> cir) {
        if (!(this.worldObj.provider instanceof IZeroGDimension) || FreefallHandler.isCreativeFlying(this)) {
            return;
        }

        final ZeroGravityEvent zeroGEvent = new ZeroGravityEvent.SneakOverride(this);
        MinecraftForge.EVENT_BUS.post(zeroGEvent);
        if (zeroGEvent.isCanceled()) {
            return;
        }

        final GCPlayerStatsClient stats = GCPlayerStatsClient.get(this.galacticraft$self());
        if (stats.landingTicks > 0) {
            if (this.galacticraft$lastLandingTicks == 0) {
                this.galacticraft$lastLandingTicks = stats.landingTicks;
            }
            cir.setReturnValue(stats.landingTicks < this.galacticraft$lastLandingTicks);
            return;
        }
        this.galacticraft$lastLandingTicks = 0;
        if (stats.pjumpticks > 0) {
            cir.setReturnValue(true);
        } else if (ClientProxyCore.sneakRenderOverride
                && (FreefallHandler.testFreefall(this.galacticraft$self()) || stats.inFreefall)) {
                    cir.setReturnValue(false);
                }
    }

    @Unique
    private EntityPlayerSP galacticraft$self() {
        return (EntityPlayerSP) (Object) this;
    }
}
