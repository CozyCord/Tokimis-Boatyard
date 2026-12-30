package net.cozystudios.tokimiboatyard.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.MovementType;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.EntitySpawnS2CPacket;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class UpgradedBoatPart extends Entity implements Inventory {
    private static final TrackedData<Integer> INDEX =
        DataTracker.registerData(UpgradedBoatPart.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Float> OFFSET_Z =
        DataTracker.registerData(UpgradedBoatPart.class, TrackedDataHandlerRegistry.FLOAT);

    private int lifelessCountdown = 20;

    public UpgradedBoatPart(EntityType<? extends UpgradedBoatPart> type, World world) {
        super(type, world);
        this.intersectionChecked = true;
    }

    @Override
    protected void initDataTracker() {
        this.dataTracker.startTracking(INDEX, 0);
        this.dataTracker.startTracking(OFFSET_Z, 0f);
    }

    public int getIndex() { return dataTracker.get(INDEX); }
    public void setIndex(int i) { dataTracker.set(INDEX, i); }

    public float getOffsetZ() { return dataTracker.get(OFFSET_Z); }
    public void setOffsetZ(float z) { dataTracker.set(OFFSET_Z, z); }

    public @Nullable UpgradedBoatEntity getParentBoat() {
        return getVehicle() instanceof UpgradedBoatEntity boat ? boat : null;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        if (lifelessCountdown > 0) lifelessCountdown--;
        if (lifelessCountdown <= 0 && getParentBoat() == null) {
            this.discard();
        }
    }

    @Override
    public void move(MovementType type, Vec3d movement) {
        if (this.hasVehicle()) return;
        super.move(type, movement);
    }

    @Override
    public void onBubbleColumnCollision(boolean drag) {}

    @Override
    public void onBubbleColumnSurfaceCollision(boolean drag) {}

    @Override
    public void stopRiding() {
        if (this.getWorld() != null && this.getWorld().isClient) {
            super.stopRiding();
            return;
        }
        Entity previous = this.getVehicle();
        if (previous instanceof UpgradedBoatEntity parent
            && !this.isRemoved()
            && parent.isAlive()
            && !parent.isDestroying()
            && !parent.arePartsBeingDiscarded()) {
            return;
        }
        super.stopRiding();
    }


    @Override
    public boolean damage(DamageSource source, float amount) {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null && parent.damage(source, amount);
    }

    @Override
    public boolean isFireImmune() {
        UpgradedBoatEntity parent = getParentBoat();
        return parent == null || parent.isFireImmune();
    }

    @Override
    public boolean doesRenderOnFire() {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null && parent.doesRenderOnFire();
    }

    @Override
    public Text getName() {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null ? parent.getName() : super.getName();
    }

    @Override
    public @Nullable ItemStack getPickBlockStack() {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null ? parent.getPickBlockStack() : null;
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null
            ? parent.interactSegment(player, hand, getIndex())
            : ActionResult.PASS;
    }

    @Override
    public boolean collidesWith(Entity other) {
        return (other.isCollidable() || other.isPushable()) && !this.isConnectedThroughVehicle(other);
    }

    @Override
    public boolean isCollidable() { return getParentBoat() != null; }

    @Override
    public boolean isPushable() { return getParentBoat() != null; }

    @Override
    public boolean canHit() { return getParentBoat() != null; }

    @Override
    public Vec3d getVelocity() {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null ? parent.getVelocity() : super.getVelocity();
    }

    @Override
    public int size() {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null ? parent.size() : 0;
    }

    @Override
    public boolean isEmpty() {
        UpgradedBoatEntity parent = getParentBoat();
        return parent == null || parent.isEmpty();
    }

    @Override
    public ItemStack getStack(int slot) {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null ? parent.getStack(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null ? parent.removeStack(slot, amount) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeStack(int slot) {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null ? parent.removeStack(slot) : ItemStack.EMPTY;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        UpgradedBoatEntity parent = getParentBoat();
        if (parent != null) parent.setStack(slot, stack);
    }

    @Override
    public void markDirty() {
        UpgradedBoatEntity parent = getParentBoat();
        if (parent != null) parent.markDirty();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        UpgradedBoatEntity parent = getParentBoat();
        return parent != null && parent.canPlayerUse(player);
    }

    @Override
    public void clear() {
        UpgradedBoatEntity parent = getParentBoat();
        if (parent != null) parent.clear();
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.contains("Index")) setIndex(nbt.getInt("Index"));
        if (nbt.contains("OffsetZ")) setOffsetZ(nbt.getFloat("OffsetZ"));
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        nbt.putInt("Index", getIndex());
        nbt.putFloat("OffsetZ", getOffsetZ());
    }

    @Override
    public Packet<ClientPlayPacketListener> createSpawnPacket() {
        return new EntitySpawnS2CPacket(this);
    }
}
