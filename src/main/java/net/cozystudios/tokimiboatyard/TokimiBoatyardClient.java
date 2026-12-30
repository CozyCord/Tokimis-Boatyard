package net.cozystudios.tokimiboatyard;

import net.cozystudios.tokimiboatyard.entity.client.FloatyBoatModel;
import net.cozystudios.tokimiboatyard.entity.client.FloatyChestBoatRenderer;
import net.cozystudios.tokimiboatyard.entity.client.ModModelLayers;
import net.cozystudios.tokimiboatyard.entity.client.UpgradedBoatBandModel;
import net.cozystudios.tokimiboatyard.entity.client.UpgradedBoatPartRenderer;
import net.cozystudios.tokimiboatyard.entity.client.UpgradedBoatRenderer;
import net.cozystudios.tokimiboatyard.entity.client.UpgradedRaftBandModel;
import net.cozystudios.tokimiboatyard.registry.ModEntities;
import net.cozystudios.tokimiboatyard.registry.ModScreens;
import net.cozystudios.tokimiboatyard.screen.UpgradedBoatScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.render.entity.model.ChestBoatEntityModel;
import net.minecraft.client.render.entity.model.ChestRaftEntityModel;

public class TokimiBoatyardClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(
            ModModelLayers.UPGRADED_BOAT_CHUNK, ChestBoatEntityModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(
            ModModelLayers.UPGRADED_BOAT_BAND, UpgradedBoatBandModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(
            ModModelLayers.UPGRADED_RAFT_CHUNK, ChestRaftEntityModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(
            ModModelLayers.UPGRADED_RAFT_BAND, UpgradedRaftBandModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(
            ModModelLayers.FLOATY_BOAT, FloatyBoatModel::getTexturedModelData);
        EntityModelLayerRegistry.registerModelLayer(
            ModModelLayers.FLOATY_BOAT_BAND, FloatyBoatModel::getBandModelData);
        EntityRendererRegistry.register(ModEntities.FLOATY_CHEST_BOAT, FloatyChestBoatRenderer::new);
        EntityRendererRegistry.register(ModEntities.UPGRADED_BOAT, UpgradedBoatRenderer::new);
        EntityRendererRegistry.register(ModEntities.UPGRADED_BOAT_PART, UpgradedBoatPartRenderer::new);
        HandledScreens.register(ModScreens.UPGRADED_BOAT, UpgradedBoatScreen::new);
    }
}
