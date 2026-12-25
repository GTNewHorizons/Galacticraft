package micdoodle8.mods.galacticraft.core.tile;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;

import micdoodle8.mods.galacticraft.api.vector.Vector3;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedCreeper;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSkeleton;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedSpider;
import micdoodle8.mods.galacticraft.core.entities.EntityEvolvedZombie;
import micdoodle8.mods.galacticraft.core.entities.EntitySkeletonBoss;
import micdoodle8.mods.galacticraft.core.entities.IBoss;
import micdoodle8.mods.galacticraft.core.util.GCLog;

public class TileEntityDungeonSpawner extends TileEntityAdvanced {

    public Class<? extends IBoss> bossClass;
    public IBoss boss;
    public boolean spawned;
    public boolean isBossDefeated;
    public boolean playerInRange;
    public boolean lastPlayerInRange;
    public boolean playerCheated;
    private Vector3 roomCoords;
    private Vector3 roomSize;

    public TileEntityDungeonSpawner() {
        this(EntitySkeletonBoss.class);
    }

    public TileEntityDungeonSpawner(Class<? extends IBoss> bossClass) {
        this.bossClass = bossClass;
    }

    @Override
    public void updateEntity() {
        super.updateEntity();

        if (this.roomCoords == null) {
            return;
        }

        if (!this.worldObj.isRemote) {
            final Vector3 thisVec = new Vector3(this);
            final List<? extends IBoss> l = this.worldObj.getEntitiesWithinAABB(
                    this.bossClass,
                    AxisAlignedBB.getBoundingBox(
                            thisVec.x - 15,
                            thisVec.y - 15,
                            thisVec.z - 15,
                            thisVec.x + 15,
                            thisVec.y + 15,
                            thisVec.z + 15));

            for (final IBoss e : l) {
                if (!((Entity) e).isDead) {
                    this.boss = e;
                    this.boss.setRoom(this.roomCoords, this.roomSize);
                    this.spawned = true;
                    this.isBossDefeated = false;
                }
            }

            List<EntityMob> entitiesWithin = this.worldObj.getEntitiesWithinAABB(
                    EntityMob.class,
                    AxisAlignedBB.getBoundingBox(
                            this.roomCoords.intX() - 4,
                            this.roomCoords.intY() - 4,
                            this.roomCoords.intZ() - 4,
                            this.roomCoords.intX() + this.roomSize.intX() + 3,
                            this.roomCoords.intY() + this.roomSize.intY() + 3,
                            this.roomCoords.intZ() + this.roomSize.intZ() + 3));

            for (final Entity mob : entitiesWithin) {
                if (this.getDisabledCreatures().contains(mob.getClass())) {
                    mob.setDead();
                }
            }

            if (this.boss == null && !this.isBossDefeated) {
                try {
                    final Constructor<?> c = this.bossClass.getConstructor(World.class);
                    this.boss = (IBoss) c.newInstance(this.worldObj);
                    ((Entity) this.boss).setPosition(this.xCoord + 0.5, this.yCoord + 1.0, this.zCoord + 0.5);
                    this.boss.setRoom(this.roomCoords, this.roomSize);
                } catch (final Exception e) {
                    e.printStackTrace();
                }
            }

            List<EntityPlayer> playersWithin = this.worldObj.getEntitiesWithinAABB(
                    EntityPlayer.class,
                    AxisAlignedBB.getBoundingBox(
                            this.roomCoords.intX() - 1,
                            this.roomCoords.intY() - 1,
                            this.roomCoords.intZ() - 1,
                            this.roomCoords.intX() + this.roomSize.intX(),
                            this.roomCoords.intY() + this.roomSize.intY(),
                            this.roomCoords.intZ() + this.roomSize.intZ()));

            if (this.playerCheated && !playersWithin.isEmpty()) {
                this.isBossDefeated = false;
                this.spawned = false;
                this.lastPlayerInRange = false;
                this.playerCheated = false;
            }

            this.playerInRange = !playersWithin.isEmpty();

            if (this.playerInRange && !this.lastPlayerInRange && this.boss != null && !this.spawned) {
                if (this.boss instanceof Entity) {
                    this.worldObj.spawnEntityInWorld((EntityLiving) this.boss);
                    this.playSpawnSound((Entity) this.boss);
                    this.spawned = true;
                    this.boss.onBossSpawned(this);
                    this.boss.setRoom(this.roomCoords, this.roomSize);
                }
            }

            this.lastPlayerInRange = this.playerInRange;
        }
    }

    public void playSpawnSound(Entity entity) {}

    public List<Class<? extends EntityLiving>> getDisabledCreatures() {
        final List<Class<? extends EntityLiving>> list = new ArrayList<>();
        list.add(EntityEvolvedSkeleton.class);
        list.add(EntityEvolvedCreeper.class);
        list.add(EntityEvolvedZombie.class);
        list.add(EntityEvolvedSpider.class);
        return list;
    }

    public void setRoom(Vector3 coords, Vector3 size) {
        this.roomCoords = coords;
        this.roomSize = size;
    }

    @Override
    public void readFromNBT(NBTTagCompound nbt) {
        super.readFromNBT(nbt);

        this.spawned = nbt.getBoolean("spawned");
        this.playerInRange = this.lastPlayerInRange = nbt.getBoolean("playerInRange");
        this.isBossDefeated = nbt.getBoolean("defeated");
        this.playerCheated = nbt.getBoolean("playerCheated");

        try {
            // A boss has to be both an EntityLiving and an IBoss, otherwise keep the default one
            this.bossClass = Class
                    .forName(nbt.getString("bossClass"), false, TileEntityDungeonSpawner.class.getClassLoader())
                    .asSubclass(EntityLiving.class).asSubclass(IBoss.class);
        } catch (final Exception | LinkageError e) {
            GCLog.info("Dungeon spawner uses its default boss " + this.bossClass.getName());
        }

        this.roomCoords = new Vector3();
        this.roomCoords.x = nbt.getDouble("roomCoordsX");
        this.roomCoords.y = nbt.getDouble("roomCoordsY");
        this.roomCoords.z = nbt.getDouble("roomCoordsZ");
        this.roomSize = new Vector3();
        this.roomSize.x = nbt.getDouble("roomSizeX");
        this.roomSize.y = nbt.getDouble("roomSizeY");
        this.roomSize.z = nbt.getDouble("roomSizeZ");
    }

    @Override
    public void writeToNBT(NBTTagCompound nbt) {
        super.writeToNBT(nbt);

        nbt.setBoolean("spawned", this.spawned);
        nbt.setBoolean("playerInRange", this.playerInRange);
        nbt.setBoolean("defeated", this.isBossDefeated);
        nbt.setBoolean("playerCheated", this.playerCheated);
        nbt.setString("bossClass", this.bossClass.getCanonicalName());

        if (this.roomCoords != null) {
            nbt.setDouble("roomCoordsX", this.roomCoords.x);
            nbt.setDouble("roomCoordsY", this.roomCoords.y);
            nbt.setDouble("roomCoordsZ", this.roomCoords.z);
            nbt.setDouble("roomSizeX", this.roomSize.x);
            nbt.setDouble("roomSizeY", this.roomSize.y);
            nbt.setDouble("roomSizeZ", this.roomSize.z);
        }
    }

    @Override
    public double getPacketRange() {
        return 0;
    }

    @Override
    public int getPacketCooldown() {
        return 0;
    }

    @Override
    public boolean isNetworkedTile() {
        return false;
    }
}
