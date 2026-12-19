package micdoodle8.mods.galacticraft.core.items;

import java.util.List;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidContainerRegistry;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.ItemFluidContainer;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import micdoodle8.mods.galacticraft.core.GalacticraftCore;
import micdoodle8.mods.galacticraft.core.proxy.ClientProxyCore;
import micdoodle8.mods.galacticraft.core.util.FluidUtil;

public abstract class ItemCanisterGeneric extends ItemFluidContainer {

    private String allowedFluid = null;
    public static final int EMPTY = FluidContainerRegistry.BUCKET_VOLUME + 1;
    private static final boolean isTELoaded = Loader.isModLoaded("ThermalExpansion");

    public ItemCanisterGeneric(String assetName) {
        super(0, FluidContainerRegistry.BUCKET_VOLUME);
        this.setMaxDamage(ItemCanisterGeneric.EMPTY);
        this.setMaxStackSize(1);
        this.setNoRepair();
        this.setUnlocalizedName(assetName);
        this.setContainerItem(GCItems.oilCanister);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public EnumRarity getRarity(ItemStack par1ItemStack) {
        return ClientProxyCore.galacticraftItem;
    }

    @Override
    public CreativeTabs getCreativeTab() {
        return GalacticraftCore.galacticraftItemsTab;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item par1, CreativeTabs par2CreativeTabs, List<ItemStack> par3List) {
        par3List.add(new ItemStack(par1, 1, 1));
    }

    @Override
    public ItemStack getContainerItem(ItemStack itemStack) {
        // Workaround for strange behaviour in TE Transposer
        if (isTELoaded) {
            final StackTraceElement[] st = Thread.currentThread().getStackTrace();
            final int imax = Math.max(st.length, 5);
            for (int i = 1; i < imax; i++) {
                final String ste = st[i].getClassName();
                if ("thermalexpansion.block.machine.TileTransposer".equals(ste)) {
                    return null;
                }
            }
        }

        if (itemStack.getItem() == this.getContainerItem() && itemStack.getItemDamage() == ItemCanisterGeneric.EMPTY) {
            return null;
        }

        return new ItemStack(this.getContainerItem(), 1, ItemCanisterGeneric.EMPTY);
    }

    @Override
    public void onUpdate(ItemStack par1ItemStack, World par2World, Entity par3Entity, int par4, boolean par5) {
        if (ItemCanisterGeneric.EMPTY == par1ItemStack.getItemDamage()) {
            if (par1ItemStack.getItem() != GCItems.oilCanister) {
                this.replaceEmptyCanisterItem(par1ItemStack, GCItems.oilCanister);
            }
            par1ItemStack.stackTagCompound = null;
        } else if (par1ItemStack.getItemDamage() <= 0) {
            par1ItemStack.setItemDamage(1);
        }
    }

    public void setAllowedFluid(String name) {
        this.allowedFluid = name;
    }

    public String getAllowedFluid() {
        return this.allowedFluid;
    }

    public boolean isAllowedFluid(Fluid fluid) {
        return this.allowedFluid != null && FluidUtil.isRegisteredAs(fluid, this.allowedFluid);
    }

    @Override
    public int fill(ItemStack container, FluidStack resource, boolean doFill) {
        if (resource == null || resource.getFluid() == null
                || resource.amount == 0
                || container == null
                || container.getItemDamage() <= 1
                || !(container.getItem() instanceof ItemCanisterGeneric)) {
            return 0;
        }

        final Fluid fluid = resource.getFluid();
        if (container.getItemDamage() == ItemCanisterGeneric.EMPTY) {
            // Empty canister - find a new canister to match the fluid
            for (final String key : GalacticraftCore.itemList.keySet()) {
                if (key.contains("CanisterFull")) {
                    final Item i = GalacticraftCore.itemList.get(key).getItem();
                    if (i instanceof ItemCanisterGeneric && ((ItemCanisterGeneric) i).isAllowedFluid(fluid)) {
                        if (!doFill) {
                            return Math.min(resource.amount, this.capacity);
                        }

                        this.replaceEmptyCanisterItem(container, i);
                        break;
                    }
                }
            }
            // Delete any Forge fluid contents
            container.stackTagCompound = null;
        } else {
            // Refresh the Forge fluid contents
            container.stackTagCompound = null;
            super.fill(container, this.getFluid(container), true);
        }

        if (((ItemCanisterGeneric) container.getItem()).isAllowedFluid(fluid)) {
            final int added = super.fill(container, resource, doFill);
            if (doFill && added > 0) {
                container.setItemDamage(Math.max(1, container.getItemDamage() - added));
            }
            return added;
        }

        return 0;
    }

    @Override
    public FluidStack drain(ItemStack container, int maxDrain, boolean doDrain) {
        if (this.allowedFluid == null || container.getItemDamage() >= ItemCanisterGeneric.EMPTY) {
            return null;
        }

        // Refresh the Forge fluid contents
        container.stackTagCompound = null;
        super.fill(container, this.getFluid(container), true);

        final FluidStack used = super.drain(container, maxDrain, doDrain);
        if (doDrain && used != null && used.amount > 0) {
            this.setNewDamage(container, container.getItemDamage() + used.amount);
        }
        return used;
    }

    protected void setNewDamage(ItemStack container, int newDamage) {
        newDamage = Math.min(newDamage, ItemCanisterGeneric.EMPTY);
        if (newDamage == ItemCanisterGeneric.EMPTY) {
            container.stackTagCompound = null;
            if (container.getItem() != GCItems.oilCanister) {
                this.replaceEmptyCanisterItem(container, GCItems.oilCanister);
                return;
            }
        }

        container.setItemDamage(newDamage);
    }

    private void replaceEmptyCanisterItem(ItemStack container, Item newItem) {
        // This is a neat trick to change the item ID in an ItemStack
        final int stackSize = container.stackSize;
        final NBTTagCompound tag = new NBTTagCompound();
        tag.setShort("id", (short) Item.getIdFromItem(newItem));
        tag.setByte("Count", (byte) stackSize);
        tag.setShort("Damage", (short) ItemCanisterGeneric.EMPTY);
        container.readFromNBT(tag);
    }

    @Override
    public FluidStack getFluid(ItemStack container) {
        final String fluidName = ((ItemCanisterGeneric) container.getItem()).allowedFluid;
        if (fluidName == null || ItemCanisterGeneric.EMPTY == container.getItemDamage()) {
            return null;
        }

        final Fluid fluid = FluidRegistry.getFluid(fluidName);
        if (fluid == null) {
            return null;
        }

        return new FluidStack(fluid, ItemCanisterGeneric.EMPTY - container.getItemDamage());
    }
}
