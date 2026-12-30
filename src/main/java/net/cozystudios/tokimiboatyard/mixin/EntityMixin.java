package net.cozystudios.tokimiboatyard.mixin;

import net.cozystudios.tokimiboatyard.entity.UpgradedBoatEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public class EntityMixin {
    @Inject(method = "adjustMovementForCollisions(Lnet/minecraft/util/math/Vec3d;)Lnet/minecraft/util/math/Vec3d;",
        at = @At("HEAD"), cancellable = true)
    private void tokimiboatyard_collideWholeHull(Vec3d movement, CallbackInfoReturnable<Vec3d> cir) {
        if ((Object) this instanceof UpgradedBoatEntity boat && boat.movesAsLongHull()) {
            cir.setReturnValue(boat.limitHullMovement(movement));
        }
    }

    @Inject(method = "setOnFireFromLava", at = @At("HEAD"), cancellable = true)
    private void tokimiboatyard_protectRiders(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (self.hasVehicle() && self.getRootVehicle() instanceof UpgradedBoatEntity boat
            && boat.getTier().fireproof()) {
            ci.cancel();
        }
    }
}
