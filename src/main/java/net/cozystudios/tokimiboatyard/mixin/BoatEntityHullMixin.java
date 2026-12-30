package net.cozystudios.tokimiboatyard.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.cozystudios.tokimiboatyard.entity.UpgradedBoatEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.math.Box;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BoatEntity.class)
public class BoatEntityHullMixin {
    @WrapOperation(method = "tick", at = @At(value = "INVOKE",
        target = "Lnet/minecraft/entity/vehicle/BoatEntity;checkLocation()Lnet/minecraft/entity/vehicle/BoatEntity$Location;"))
    private BoatEntity.Location tokimiboatyard_checkWholeHull(BoatEntity self, Operation<BoatEntity.Location> original) {
        if (!(self instanceof UpgradedBoatEntity boat) || boat.getExtraParts() == 0) return original.call(self);
        Box own = boat.getBoundingBox();
        boat.setBoundingBox(boat.hullBounds());
        BoatEntity.Location location = original.call(self);
        boat.setBoundingBox(own);
        return location;
    }
}
