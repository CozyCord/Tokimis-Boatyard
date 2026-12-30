package net.cozystudios.tokimiboatyard.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.cozystudios.tokimiboatyard.entity.UpgradedBoatEntity;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ServerPlayNetworkHandler.class)
public class ServerPlayNetworkHandlerMixin {
    @Shadow
    public ServerPlayerEntity player;

    @ModifyExpressionValue(method = "onVehicleMove", at = @At(value = "CONSTANT", args = "doubleValue=100.0"))
    private double tokimiboatyard_allowFastBoats(double limit) {
        if (!(this.player.getRootVehicle() instanceof UpgradedBoatEntity boat)) return limit;
        float speed = boat.getTier().speedMultiplier();
        return limit * speed * speed;
    }
}
