package net.cozystudios.tokimiboatyard.entity.client;

import net.cozystudios.tokimiboatyard.entity.FloatyChestBoatEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;

public class FloatyChestBoatRenderer extends EntityRenderer<FloatyChestBoatEntity> {
    private static final Identifier TEXTURE =
        new Identifier("beachparty", "textures/entity/chest_boat/floaty.png");

    private final FloatyBoatModel model;

    public FloatyChestBoatRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.8F;
        this.model = new FloatyBoatModel(ctx);
    }

    @Override
    public Identifier getTexture(FloatyChestBoatEntity entity) {
        return TEXTURE;
    }

    @Override
    public void render(FloatyChestBoatEntity entity, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        matrices.push();
        matrices.translate(0.0, 0.375, 0.0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(
            180.0F - MathHelper.lerpAngleDegrees(tickDelta, entity.prevYaw, entity.getYaw())));

        float wobble = entity.getDamageWobbleTicks() - tickDelta;
        float strength = Math.max(0.0F, entity.getDamageWobbleStrength() - tickDelta);
        if (wobble > 0.0F) {
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(
                MathHelper.sin(wobble) * wobble * strength / 10.0F * (float) entity.getDamageWobbleSide()));
        }
        float bubbleWobble = entity.interpolateBubbleWobble(tickDelta);
        if (!MathHelper.approximatelyEquals(bubbleWobble, 0.0F)) {
            matrices.multiply(new Quaternionf().setAngleAxis(
                bubbleWobble * ((float) Math.PI / 180F), 1.0F, 0.0F, 1.0F));
        }

        matrices.scale(-1.0F, -1.0F, 1.0F);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(90.0F));
        this.model.setEnds(true, true);
        this.model.animatePaddles(entity, tickDelta);
        this.model.render(matrices, vertexConsumers, light, true, null, !entity.isSubmergedInWater());
        matrices.pop();
        super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
    }
}
