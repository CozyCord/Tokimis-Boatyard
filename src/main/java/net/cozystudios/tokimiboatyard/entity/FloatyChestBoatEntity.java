package net.cozystudios.tokimiboatyard.entity;

import net.cozystudios.tokimiboatyard.registry.ModItems;
import net.cozystudios.tokimiboatyard.screen.UpgradedBoatMenu;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.mob.PiglinBrain;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.vehicle.ChestBoatEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class FloatyChestBoatEntity extends ChestBoatEntity {
    public FloatyChestBoatEntity(EntityType<? extends FloatyChestBoatEntity> type, World world) {
        super(type, world);
    }

    @Override
    protected void fall(double heightDifference, boolean onGround, BlockState state, BlockPos landedPosition) {
        if (onGround && this.fallDistance > 3.0F) this.onLanding();
        super.fall(heightDifference, onGround, state, landedPosition);
    }

    @Override
    public ActionResult open(PlayerEntity player) {
        player.openHandledScreen(new SimpleNamedScreenHandlerFactory(this, UpgradedBoatMenu.titleOf(this)));
        return this.getWorld().isClient ? ActionResult.SUCCESS : ActionResult.CONSUME;
    }

    @Override
    public void openInventory(PlayerEntity player) {
        if (this.open(player) == ActionResult.CONSUME) {
            this.emitGameEvent(GameEvent.CONTAINER_OPEN, player);
            PiglinBrain.onGuardedBlockInteracted(player, true);
        }
    }

    @Override
    public Item asItem() {
        Item item = ModItems.floatyChestBoat();
        return item != null ? item : Items.CHEST;
    }
}
