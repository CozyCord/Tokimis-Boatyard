package net.cozystudios.tokimiboatyard.screen;

import net.cozystudios.tokimiboatyard.entity.UpgradedBoatEntity;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerFactory;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.jetbrains.annotations.Nullable;

public record UpgradedBoatMenu(UpgradedBoatEntity boat) implements ExtendedScreenHandlerFactory {
    public static Text titleOf(Entity boat) {
        return boat.hasCustomName() ? boat.getCustomName()
            : Text.translatable("container.tokimiboatyard.chest_boat", boat.getDisplayName());
    }

    @Override
    public Text getDisplayName() {
        return titleOf(boat);
    }

    @Override
    public @Nullable ScreenHandler createMenu(int syncId, PlayerInventory inv, PlayerEntity player) {
        return boat.createMenu(syncId, inv, player);
    }

    @Override
    public void writeScreenOpeningData(ServerPlayerEntity player, PacketByteBuf buf) {
        boat.writeScreenOpeningData(player, buf);
    }
}
