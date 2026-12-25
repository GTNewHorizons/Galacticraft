package micdoodle8.mods.galacticraft.core.proxy;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.entities.player.IPlayerServer;
import micdoodle8.mods.galacticraft.core.entities.player.PlayerServer;
import micdoodle8.mods.galacticraft.core.oxygen.OxygenSealerManager;
import micdoodle8.mods.galacticraft.core.tick.TransmitterUpdateManager;

public class CommonProxyCore {

    public IPlayerServer player = new PlayerServer();
    private final OxygenSealerManager oxygenSealerManager = new OxygenSealerManager();
    private final TransmitterUpdateManager transmitterUpdateManager = new TransmitterUpdateManager();

    public void preInit(FMLPreInitializationEvent event) {}

    public void init(FMLInitializationEvent event) {}

    public void postInit(FMLPostInitializationEvent event) {}

    public int getBlockRender(Block blockID) {
        return -1;
    }

    public int getTitaniumArmorRenderIndex() {
        return 0;
    }

    public int getSensorArmorRenderIndex() {
        return 0;
    }

    public World getClientWorld() {
        return null;
    }

    public void spawnParticle(String particleID, Vector3 position, Vector3 motion, Object[] otherInfo) {}

    public World getWorldForID(int dimensionID) {
        final MinecraftServer theServer = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (theServer == null) {
            return null;
        }
        return theServer.worldServerForDimension(dimensionID);
    }

    public EntityPlayer getPlayerFromNetHandler(INetHandler handler) {
        if (handler instanceof NetHandlerPlayServer) {
            return ((NetHandlerPlayServer) handler).playerEntity;
        }
        return null;
    }

    public OxygenSealerManager getOxygenSealerManager() {
        return this.oxygenSealerManager;
    }

    public TransmitterUpdateManager getTransmitterUpdateManager() {
        return this.transmitterUpdateManager;
    }
}
