// 天境 I 26.1.2 迁移源码（天根木桶 NeoForge 26.1.2 FluidResource 传输处理器）
package com.aetherteam.aether.item.miscellaneous.bucket;

import com.aetherteam.aether.AetherTags;
import com.aetherteam.aether.item.AetherItems;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.transfer.ItemAccessResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;

public class SkyrootBucketWrapper extends ItemAccessResourceHandler<FluidResource> {
    public SkyrootBucketWrapper(ItemAccess itemAccess) {
        super(itemAccess, 1);
    }

    @Override
    protected FluidResource getResourceFrom(ItemResource accessResource, int index) {
        Item item = accessResource.getItem();
        if (item == AetherItems.SKYROOT_MILK_BUCKET.get() && NeoForgeMod.MILK.isBound()) {
            return FluidResource.of(NeoForgeMod.MILK.get());
        }
        if (item instanceof BucketItem bucketItem && bucketItem.content != Fluids.EMPTY) {
            return FluidResource.of(bucketItem.content);
        }
        return FluidResource.EMPTY;
    }

    @Override
    protected int getAmountFrom(ItemResource accessResource, int index) {
        return this.getResourceFrom(accessResource, index).isEmpty() ? 0 : FluidType.BUCKET_VOLUME;
    }

    @Override
    protected int getCapacity(int index, FluidResource resource) {
        return FluidType.BUCKET_VOLUME;
    }

    @Override
    public boolean isValid(int index, FluidResource resource) {
        if (resource.isEmpty()) {
            return false;
        }
        Fluid fluid = resource.getFluid();
        if (NeoForgeMod.MILK_TYPE.isBound() && resource.getFluidType() == NeoForgeMod.MILK_TYPE.get()) {
            return true;
        }
        return fluid.builtInRegistryHolder().is(AetherTags.Fluids.ALLOWED_BUCKET_PICKUP);
    }

    @Override
    protected ItemResource update(ItemResource accessResource, int index, FluidResource newResource, int newAmount) {
        if (newResource.isEmpty() || newAmount <= 0) {
            return ItemResource.of(AetherItems.SKYROOT_BUCKET.get());
        }
        if (newAmount != FluidType.BUCKET_VOLUME || !this.isValid(index, newResource)) {
            return accessResource;
        }
        if (NeoForgeMod.MILK_TYPE.isBound() && newResource.getFluidType() == NeoForgeMod.MILK_TYPE.get()) {
            return ItemResource.of(AetherItems.SKYROOT_MILK_BUCKET.get());
        }
        Item bucket = newResource.getFluid().getBucket();
        ItemStack swapped = SkyrootBucketItem.swapBucketType(new ItemStack(bucket));
        return swapped.isEmpty() ? accessResource : ItemResource.of(swapped);
    }
}
