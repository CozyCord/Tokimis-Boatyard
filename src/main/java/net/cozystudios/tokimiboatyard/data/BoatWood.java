package net.cozystudios.tokimiboatyard.data;

import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

public record BoatWood(
    Identifier id,
    Identifier entityTexture,
    Identifier itemIconLayer,
    @Nullable BoatEntity.Type vanillaType,
    String displayName,
    boolean isRaft,
    @Nullable Item baseChestBoatItem
) {
    public String tokimiPath() {
        return id.getNamespace().equals("minecraft")
            ? id.getPath()
            : id.getNamespace() + "_" + id.getPath();
    }

    public BoatWood withBaseItem(Item item) {
        return new BoatWood(id, entityTexture, itemIconLayer, vanillaType, displayName, isRaft, item);
    }

    public String overlayShape() {
        if (isRaft) return "raft";
        return isFloaty() ? "floaty" : "boat";
    }

    public boolean isFloaty() {
        return id.getNamespace().equals("beachparty") && id.getPath().equals("floaty");
    }
}
