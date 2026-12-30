package net.cozystudios.tokimiboatyard.item;

import net.cozystudios.tokimiboatyard.entity.FloatyChestBoatEntity;
import net.cozystudios.tokimiboatyard.entity.UpgradedBoatEntity;
import net.cozystudios.tokimiboatyard.registry.ModEntities;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public class BoatDispenserBehavior extends ItemDispenserBehavior {
    private final ItemDispenserBehavior fallback = new ItemDispenserBehavior();

    @Override
    public ItemStack dispenseSilently(BlockPointer pointer, ItemStack stack) {
        Direction facing = pointer.getBlockState().get(DispenserBlock.FACING);
        ServerWorld world = pointer.getWorld();
        BlockPos target = pointer.getPos().offset(facing);
        double lift;
        if (world.getFluidState(target).isIn(FluidTags.WATER)) {
            lift = 1.0;
        } else if (world.getBlockState(target).isAir()
            && world.getFluidState(target.down()).isIn(FluidTags.WATER)) {
            lift = 0.0;
        } else {
            return this.fallback.dispense(pointer, stack);
        }

        double distance = 0.5625 + ModEntities.UPGRADED_BOAT.getWidth() / 2.0;
        double x = pointer.getX() + facing.getOffsetX() * distance;
        double y = pointer.getY() + facing.getOffsetY() * 1.125 + lift;
        double z = pointer.getZ() + facing.getOffsetZ() * distance;

        Entity placed;
        if (stack.getItem() instanceof UpgradedBoatItem item) {
            UpgradedBoatEntity boat = new UpgradedBoatEntity(world, x, y, z);
            boat.setWoodId(item.getWoodId());
            boat.setTier(item.getTier());
            boat.setExtraSeats(UpgradedBoatItem.readExtraSeats(stack));
            boat.setYaw(facing.asRotation());
            if (boat.getExtraParts() > 0 && !boat.fitIntoWorld()) return this.fallback.dispense(pointer, stack);
            placed = boat;
        } else {
            placed = new FloatyChestBoatEntity(ModEntities.FLOATY_CHEST_BOAT, world);
            placed.refreshPositionAndAngles(x, y, z, facing.asRotation(), 0.0F);
        }
        if (!world.spawnEntity(placed)) return stack;
        if (placed instanceof UpgradedBoatEntity boat) boat.createBoatParts();
        stack.decrement(1);
        return stack;
    }
}
