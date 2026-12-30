package net.cozystudios.tokimiboatyard.entity.client;

import com.google.common.collect.ImmutableMap;
import net.cozystudios.tokimiboatyard.data.BoatWood;
import net.cozystudios.tokimiboatyard.data.BoatWoodRegistry;
import net.cozystudios.tokimiboatyard.entity.BoatTier;
import net.cozystudios.tokimiboatyard.entity.UpgradedBoatEntity;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

import java.util.Map;

public class UpgradedBoatRenderer extends EntityRenderer<UpgradedBoatEntity> {
    private static final Identifier FALLBACK_TEXTURE =
        new Identifier("minecraft", "textures/entity/chest_boat/oak.png");

    private final Map<BoatTier, Identifier> tierBlockTextures;
    private final UpgradedBoatModel boatModel;
    private final UpgradedBoatBandModel boatBandModel;
    private final UpgradedRaftModel raftModel;
    private final UpgradedRaftBandModel raftBandModel;
    private final FloatyBoatModel floatyModel;

    public UpgradedBoatRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.8F;
        this.boatModel = new UpgradedBoatModel(ctx.getPart(ModModelLayers.UPGRADED_BOAT_CHUNK));
        this.boatBandModel = new UpgradedBoatBandModel(ctx.getPart(ModModelLayers.UPGRADED_BOAT_BAND));
        this.raftModel = new UpgradedRaftModel(ctx.getPart(ModModelLayers.UPGRADED_RAFT_CHUNK));
        this.raftBandModel = new UpgradedRaftBandModel(ctx.getPart(ModModelLayers.UPGRADED_RAFT_BAND));
        this.floatyModel = new FloatyBoatModel(ctx);
        ImmutableMap.Builder<BoatTier, Identifier> tierBuilder = ImmutableMap.builder();
        for (BoatTier tier : BoatTier.values()) {
            tierBuilder.put(tier, new Identifier(tier.blockTexturePath()));
        }
        this.tierBlockTextures = tierBuilder.build();
    }

    @Override
    public Identifier getTexture(UpgradedBoatEntity entity) {
        BoatWood wood = BoatWoodRegistry.get(entity.getWoodId());
        return wood != null ? wood.entityTexture() : FALLBACK_TEXTURE;
    }

    @Override
    public void render(UpgradedBoatEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        float boatYaw = MathHelper.lerpAngleDegrees(tickDelta, entity.prevYaw, entity.getYaw());
        matrices.push();
        matrices.translate(0.0, 0.375, 0.0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(180.0F - boatYaw));

        float damageWobble = entity.getDamageWobbleTicks() - tickDelta;
        float damageWobbleStrength = entity.getDamageWobbleStrength() - tickDelta;
        if (damageWobbleStrength < 0.0F) damageWobbleStrength = 0.0F;
        if (damageWobble > 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(
                MathHelper.sin(damageWobble) * damageWobble * damageWobbleStrength / 10.0F
                    * (float) entity.getDamageWobbleSide()));
        }

        float bubbleWobble = entity.interpolateBubbleWobble(tickDelta);
        if (!MathHelper.approximatelyEquals(bubbleWobble, 0.0F)) {
            matrices.multiply(new Quaternionf().setAngleAxis(
                bubbleWobble * ((float) Math.PI / 180F), 1.0F, 0.0F, 1.0F));
        }

        for (int segment = 0; segment <= entity.getExtraParts(); segment++) {
            matrices.push();
            matrices.translate(0.0, 0.0, segment * UpgradedBoatEntity.SEGMENT_SPACING);
            matrices.scale(-1.0F, -1.0F, 1.0F);
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
            renderSegment(entity, segment, tickDelta, matrices, vertexConsumers,
                segment == 0 ? light : segmentLight(entity, segment));
            matrices.pop();
        }

        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }

    private static int segmentLight(UpgradedBoatEntity entity, int segment) {
        Vec3d pos = entity.segmentPos(segment);
        BlockPos block = BlockPos.ofFloored(pos.x, pos.y + entity.getStandingEyeHeight(), pos.z);
        int light = WorldRenderer.getLightmapCoordinates(entity.getWorld(), block);
        if (!entity.isOnFire()) return light;
        return LightmapTextureManager.pack(15, LightmapTextureManager.getSkyLightCoordinates(light));
    }

    private void renderSegment(UpgradedBoatEntity entity, int segment, float tickDelta,
                               MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        boolean isFirst = segment == 0;
        boolean isLast = segment == entity.getExtraParts();
        boolean occupied = entity.hasPassengerInSegment(segment);
        BoatWood wood = BoatWoodRegistry.get(entity.getWoodId());
        VertexConsumer buffer = vertexConsumers.getBuffer(
            RenderLayer.getEntityCutoutNoCull(getTexture(entity)));
        RenderLayer bandLayer = RenderLayer.getEntityCutoutNoCull(this.tierBlockTextures.get(entity.getTier()));

        if (wood != null && wood.isRaft()) {
            this.raftModel.setPaddlesVisible(true, true);
            this.raftModel.setChestVisible(isLast);
            if (occupied) this.raftModel.animatePaddles(entity, tickDelta);
            else this.raftModel.setPaddlesAtRest();
            this.raftModel.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            this.raftBandModel.render(matrices, vertexConsumers.getBuffer(bandLayer),
                light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
            return;
        }

        if (wood != null && wood.isFloaty()) {
            this.floatyModel.setEnds(isFirst, isLast);
            if (occupied) this.floatyModel.animatePaddles(entity, tickDelta);
            else this.floatyModel.setPaddlesAtRest();
            this.floatyModel.render(matrices, vertexConsumers, light, isLast, bandLayer, !entity.isSubmergedInWater());
            return;
        }

        this.boatModel.setVisible(isFirst, isLast, true, true);
        this.boatModel.setPaddlesVisible(true, true);
        this.boatModel.setChestVisible(isLast);
        if (occupied) this.boatModel.animatePaddles(entity, tickDelta);
        else this.boatModel.setPaddlesAtRest();
        this.boatModel.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        this.boatBandModel.render(matrices, vertexConsumers.getBuffer(bandLayer),
            light, OverlayTexture.DEFAULT_UV, 1.0F, 1.0F, 1.0F, 1.0F);
        if (!entity.isSubmergedInWater()) {
            this.boatModel.getWaterPatch().render(matrices,
                vertexConsumers.getBuffer(RenderLayer.getWaterMask()), light, OverlayTexture.DEFAULT_UV);
        }
    }
}
