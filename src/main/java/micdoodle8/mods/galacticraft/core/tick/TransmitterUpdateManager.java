package micdoodle8.mods.galacticraft.core.tick;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import micdoodle8.mods.galacticraft.api.transmission.tile.ITransmitter;
import micdoodle8.mods.galacticraft.core.energy.grid.EnergyNetwork;
import micdoodle8.mods.galacticraft.core.energy.tile.TileBaseConductor;
import micdoodle8.mods.galacticraft.core.tile.TileEntityOxygenTransmitter;
import micdoodle8.mods.galacticraft.planets.mars.tile.TileEntityHydrogenPipe;

/**
 * Queues server side network and transmitter updates until the end of the tick.
 */
public class TransmitterUpdateManager {

    private static final int MAX_PASSES_PER_TICK = 10;

    private final List<EnergyNetwork> networkTicks = new ArrayList<>();
    private final List<TileEntityOxygenTransmitter> oxygenUpdates = new ArrayList<>();
    private final List<TileEntityHydrogenPipe> hydrogenUpdates = new ArrayList<>();
    private final List<TileBaseConductor> energyUpdates = new ArrayList<>();

    public void scheduleNetworkTick(EnergyNetwork network) {
        this.networkTicks.add(network);
    }

    public void removeNetworkTick(EnergyNetwork network) {
        this.networkTicks.remove(network);
    }

    public void scheduleOxygenUpdate(TileEntityOxygenTransmitter transmitter) {
        this.oxygenUpdates.add(transmitter);
    }

    public void scheduleHydrogenUpdate(TileEntityHydrogenPipe pipe) {
        this.hydrogenUpdates.add(pipe);
    }

    public void scheduleEnergyUpdate(TileBaseConductor conductor) {
        this.energyUpdates.add(conductor);
    }

    public void onServerTickEnd() {
        for (int pass = 0; pass < MAX_PASSES_PER_TICK && !this.networkTicks.isEmpty(); pass++) {
            final List<EnergyNetwork> networks = new ArrayList<>(this.networkTicks);
            this.networkTicks.clear();
            for (final EnergyNetwork network : networks) {
                network.tickEnd();
            }
        }

        refreshTransmitters(this.oxygenUpdates);
        refreshTransmitters(this.hydrogenUpdates);
        refreshTransmitters(this.energyUpdates);
    }

    private static <T extends TileEntity & ITransmitter> void refreshTransmitters(List<T> updates) {
        for (int pass = 0; pass < MAX_PASSES_PER_TICK && !updates.isEmpty(); pass++) {
            final List<T> transmitters = new ArrayList<>(updates);
            updates.clear();
            for (final T transmitter : transmitters) {
                if (!transmitter.isInvalid()) {
                    transmitter.refresh();
                }
            }
        }
    }

    public void onWorldUnload(World world) {
        this.oxygenUpdates.removeIf(transmitter -> transmitter.getWorldObj() == world);
        this.hydrogenUpdates.removeIf(pipe -> pipe.getWorldObj() == world);
        this.energyUpdates.removeIf(conductor -> conductor.getWorldObj() == world);
    }

    public void clear() {
        this.networkTicks.clear();
        this.oxygenUpdates.clear();
        this.hydrogenUpdates.clear();
        this.energyUpdates.clear();
    }
}
