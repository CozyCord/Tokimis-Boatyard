package net.cozystudios.tokimiboatyard.item;

import net.cozystudios.tokimiboatyard.entity.FloatyChestBoatEntity;
import net.cozystudios.tokimiboatyard.registry.ModEntities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.stat.Stats;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class FloatyChestBoatItem extends Item {
    public FloatyChestBoatItem(Item.Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        ItemStack stack = user.getStackInHand(hand);
        BlockHitResult hit = Item.raycast(world, user, RaycastContext.FluidHandling.ANY);
        if (hit.getType() != HitResult.Type.BLOCK) return TypedActionResult.pass(stack);
        Vec3d look = user.getRotationVec(1.0F);
        for (Entity e : world.getOtherEntities(user,
            user.getBoundingBox().stretch(look.multiply(5.0)).expand(1.0),
            EntityPredicates.EXCEPT_SPECTATOR.and(Entity::canHit))) {
            if (e.getBoundingBox().expand(e.getTargetingMargin()).contains(user.getEyePos())) {
                return TypedActionResult.pass(stack);
            }
        }
        FloatyChestBoatEntity boat = new FloatyChestBoatEntity(ModEntities.FLOATY_CHEST_BOAT, world);
        Vec3d pos = hit.getPos();
        boat.refreshPositionAndAngles(pos.x, pos.y, pos.z, user.getYaw(), 0.0F);
        if (stack.hasCustomName()) boat.setCustomName(stack.getName());
        if (!world.isSpaceEmpty(boat, boat.getBoundingBox())) return TypedActionResult.fail(stack);
        if (!world.isClient) {
            if (!world.spawnEntity(boat)) return TypedActionResult.fail(stack);
            world.emitGameEvent(user, GameEvent.ENTITY_PLACE, pos);
            if (!user.getAbilities().creativeMode) stack.decrement(1);
        }
        user.incrementStat(Stats.USED.getOrCreateStat(this));
        return TypedActionResult.success(stack, world.isClient);
    }
}
