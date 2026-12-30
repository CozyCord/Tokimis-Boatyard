package net.cozystudios.tokimiboatyard.registry;

import net.cozystudios.tokimiboatyard.TokimiBoatyard;
import net.cozystudios.tokimiboatyard.data.BoatWood;
import net.cozystudios.tokimiboatyard.data.BoatWoodRegistry;
import net.cozystudios.tokimiboatyard.entity.BoatTier;
import net.cozystudios.tokimiboatyard.item.BoatDispenserBehavior;
import net.cozystudios.tokimiboatyard.item.FloatyChestBoatItem;
import net.cozystudios.tokimiboatyard.item.UpgradedBoatItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.DispenserBlock;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroups;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class ModItems {
    private static final Map<BoatTier, Map<Identifier, UpgradedBoatItem>> BOATS = new EnumMap<>(BoatTier.class);
    private static final BoatDispenserBehavior DISPENSER = new BoatDispenserBehavior();
    private static @Nullable Item floatyChestBoat;

    public static void register() {
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(entries -> {
            if (floatyChestBoat != null) entries.add(floatyChestBoat);
            for (BoatTier tier : BoatTier.values()) {
                for (BoatWood wood : BoatWoodRegistry.all()) {
                    UpgradedBoatItem item = get(tier, wood.id());
                    if (item != null) entries.add(item);
                }
            }
        });
    }

    public static void registerFloatyChestBoat() {
        if (!FabricLoader.getInstance().isModLoaded("beachparty")) return;
        floatyChestBoat = Registry.register(Registries.ITEM,
            new Identifier(TokimiBoatyard.MOD_ID, "floaty_chest_boat"),
            new FloatyChestBoatItem(new Item.Settings().maxCount(1)));
        DispenserBlock.registerBehavior(floatyChestBoat, DISPENSER);
    }

    public static @Nullable Item floatyChestBoat() { return floatyChestBoat; }

    public static void registerTiers(BoatWood wood) {
        for (BoatTier tier : BoatTier.values()) {
            Map<Identifier, UpgradedBoatItem> byWood = BOATS.computeIfAbsent(tier, t -> new HashMap<>());
            if (byWood.containsKey(wood.id())) continue;
            Item.Settings settings = new Item.Settings().maxCount(1);
            if (tier.fireproof()) settings.fireproof();
            UpgradedBoatItem item = new UpgradedBoatItem(tier, wood.id(), settings);
            Registry.register(Registries.ITEM,
                new Identifier(TokimiBoatyard.MOD_ID, itemId(tier, wood)), item);
            byWood.put(wood.id(), item);
            DispenserBlock.registerBehavior(item, DISPENSER);
        }
    }

    public static UpgradedBoatItem get(BoatTier tier, Identifier woodId) {
        Map<Identifier, UpgradedBoatItem> byWood = BOATS.get(tier);
        return byWood == null ? null : byWood.get(woodId);
    }

    public static String itemId(BoatTier tier, BoatWood wood) {
        return tier.id() + "_" + wood.tokimiPath() + "_chest_boat";
    }

    private ModItems() {}
}
