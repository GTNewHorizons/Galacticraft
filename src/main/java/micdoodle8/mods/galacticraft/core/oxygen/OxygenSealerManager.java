package micdoodle8.mods.galacticraft.core.oxygen;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Set;

import net.minecraft.world.World;

import micdoodle8.mods.galacticraft.api.vector.BlockVec3;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenSealer;

/**
 * Tracks the oxygen sealers loaded on the server.
 */
public class OxygenSealerManager {

    private final Set<TileEntityOxygenSealer> loadedSealers = new LinkedHashSet<>();
    private int sealerCount;
    private int sealersUpdatedThisTick;
    private boolean sealerCheckedThisTick;

    public void addSealer(TileEntityOxygenSealer sealer) {
        this.loadedSealers.add(sealer);
    }

    public void removeSealer(TileEntityOxygenSealer sealer) {
        this.loadedSealers.remove(sealer);
    }

    public HashMap<BlockVec3, TileEntityOxygenSealer> getSealersAround(World world, int x, int y, int z, int rSquared) {
        final HashMap<BlockVec3, TileEntityOxygenSealer> ret = new HashMap<>();

        for (final TileEntityOxygenSealer sealer : this.loadedSealers) {
            if (sealer.getWorldObj() == world && sealer.getDistanceFrom(x, y, z) < rSquared) {
                ret.put(new BlockVec3(sealer.xCoord, sealer.yCoord, sealer.zCoord), sealer);
            }
        }

        return ret;
    }

    public void countSealerUpdate() {
        this.sealersUpdatedThisTick++;
    }

    public void onServerTick() {
        this.sealerCount = this.sealersUpdatedThisTick;
        this.sealersUpdatedThisTick = 0;
        this.sealerCheckedThisTick = false;
    }

    public void onWorldUnload(World world) {
        this.loadedSealers.removeIf(sealer -> sealer.getWorldObj() == world);
    }

    public void clear() {
        this.loadedSealers.clear();
        this.sealerCount = 0;
        this.sealersUpdatedThisTick = 0;
        this.sealerCheckedThisTick = false;
    }

    /**
     * @return the number of sealers updated during the last server tick
     */
    public int getSealerCount() {
        return this.sealerCount;
    }

    public boolean isSealerCheckedThisTick() {
        return this.sealerCheckedThisTick;
    }

    public void setSealerCheckedThisTick(boolean sealerCheckedThisTick) {
        this.sealerCheckedThisTick = sealerCheckedThisTick;
    }
}
