package net.cozystudios.tokimiboatyard.entity.client;

import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import org.jetbrains.annotations.Nullable;

public class FloatyBoatModel {
    private static final Identifier HULL_TEXTURE =
        new Identifier("beachparty", "textures/entity/boat/floaty.png");
    private static final Identifier CHEST_TEXTURE =
        new Identifier("beachparty", "textures/entity/chest_boat/floaty.png");
    private static final float HALF_PI = (float) Math.PI / 2F;

    private final ModelPart hull;
    private final ModelPart front;
    private final ModelPart back;
    private final ModelPart leftPaddle;
    private final ModelPart rightPaddle;
    private final ModelPart waterPatch;
    private final ModelPart bands;
    private final ModelPart chestBottom;
    private final ModelPart chestLid;
    private final ModelPart chestLock;

    public FloatyBoatModel(EntityRendererFactory.Context ctx) {
        ModelPart root = ctx.getPart(ModModelLayers.FLOATY_BOAT);
        this.hull = root.getChild("hull");
        this.front = this.hull.getChild("front");
        this.back = this.hull.getChild("back");
        this.leftPaddle = this.hull.getChild("left_paddle");
        this.rightPaddle = this.hull.getChild("right_paddle");
        this.waterPatch = root.getChild("water_patch");
        this.bands = ctx.getPart(ModModelLayers.FLOATY_BOAT_BAND);
        ModelPart chest = ctx.getPart(ModModelLayers.UPGRADED_BOAT_CHUNK);
        this.chestBottom = chest.getChild("chest_bottom");
        this.chestLid = chest.getChild("chest_lid");
        this.chestLock = chest.getChild("chest_lock");
    }

    public static TexturedModelData getTexturedModelData() {
        ModelData data = new ModelData();
        ModelPartData root = data.getRoot();
        ModelPartData hull = root.addChild("hull", ModelPartBuilder.create(), ModelTransform.NONE);
        hull.addChild("bottom",
            ModelPartBuilder.create().uv(0, 0).cuboid(-14.0F, -8.0F, 0.0F, 28.0F, 16.0F, 3.0F),
            ModelTransform.of(0.0F, 6.0F, 0.0F, HALF_PI, 0.0F, 0.0F));
        hull.addChild("front",
            ModelPartBuilder.create().uv(0, 29).cuboid(-7.0F, -3.0F, -3.0F, 14.0F, 6.0F, 4.0F),
            ModelTransform.of(15.0F, 0.0F, 0.0F, 0.0F, HALF_PI, 0.0F));
        hull.addChild("back",
            ModelPartBuilder.create().uv(0, 19).cuboid(-7.0F, -3.0F, -3.0F, 14.0F, 6.0F, 4.0F),
            ModelTransform.of(-15.0F, 0.0F, 0.0F, 0.0F, -HALF_PI, 0.0F));
        hull.addChild("right",
            ModelPartBuilder.create().uv(0, 39).cuboid(-14.0F, -3.0F, -2.0F, 28.0F, 6.0F, 4.0F),
            ModelTransform.of(0.0F, 0.0F, -9.0F, 0.0F, (float) Math.PI, 0.0F));
        hull.addChild("left",
            ModelPartBuilder.create().uv(0, 49).cuboid(-14.0F, -3.0F, -2.0F, 28.0F, 6.0F, 4.0F),
            ModelTransform.pivot(0.0F, 0.0F, 9.0F));
        hull.addChild("left_paddle",
            ModelPartBuilder.create().uv(62, 0)
                .cuboid(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F)
                .cuboid(-1.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
            ModelTransform.of(3.0F, -5.0F, 9.0F, 0.0F, 0.0F, 0.19634955F));
        hull.addChild("right_paddle",
            ModelPartBuilder.create().uv(62, 0)
                .cuboid(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F)
                .cuboid(0.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F),
            ModelTransform.of(3.0F, -5.0F, -9.0F, 0.0F, (float) Math.PI, 0.19634955F));
        root.addChild("water_patch",
            ModelPartBuilder.create().uv(0, 0).cuboid(-14.0F, -8.0F, -3.0F, 28.0F, 16.0F, 3.0F),
            ModelTransform.of(0.0F, -3.0F, 0.0F, HALF_PI, 0.0F, 0.0F));
        return TexturedModelData.of(data, 128, 64);
    }

    public static TexturedModelData getBandModelData() {
        ModelData data = new ModelData();
        data.getRoot().addChild("left",
            ModelPartBuilder.create().uv(0, 0).cuboid(-14.0F, -4.0F, 7.5F, 28.0F, 1.0F, 3.0F),
            ModelTransform.NONE);
        data.getRoot().addChild("right",
            ModelPartBuilder.create().uv(0, 0).cuboid(-14.0F, -4.0F, -10.5F, 28.0F, 1.0F, 3.0F),
            ModelTransform.NONE);
        return TexturedModelData.of(data, 16, 16);
    }

    public void setEnds(boolean front, boolean back) {
        this.front.visible = front;
        this.back.visible = back;
    }

    public void animatePaddles(BoatEntity boat, float tickDelta) {
        setPaddleAngle(this.leftPaddle, 0, boat.interpolatePaddlePhase(0, tickDelta));
        setPaddleAngle(this.rightPaddle, 1, boat.interpolatePaddlePhase(1, tickDelta));
    }

    public void setPaddlesAtRest() {
        setPaddleAngle(this.leftPaddle, 0, 0.0F);
        setPaddleAngle(this.rightPaddle, 1, 0.0F);
    }

    private static void setPaddleAngle(ModelPart paddle, int side, float phase) {
        paddle.pitch = MathHelper.clampedLerp(-(float) Math.PI / 3F, -(float) Math.PI / 12F,
            (MathHelper.sin(-phase) + 1.0F) / 2.0F);
        paddle.yaw = MathHelper.clampedLerp(-(float) Math.PI / 4F, (float) Math.PI / 4F,
            (MathHelper.sin(-phase + 1.0F) + 1.0F) / 2.0F);
        if (side == 1) paddle.yaw = (float) Math.PI - paddle.yaw;
    }

    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
                       boolean chest, @Nullable RenderLayer bandLayer, boolean hideWater) {
        this.hull.render(matrices, vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(HULL_TEXTURE)),
            light, OverlayTexture.DEFAULT_UV);
        if (chest) {
            VertexConsumer buffer = vertexConsumers.getBuffer(RenderLayer.getEntityCutoutNoCull(CHEST_TEXTURE));
            this.chestBottom.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV);
            this.chestLid.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV);
            this.chestLock.render(matrices, buffer, light, OverlayTexture.DEFAULT_UV);
        }
        if (bandLayer != null) {
            this.bands.render(matrices, vertexConsumers.getBuffer(bandLayer), light, OverlayTexture.DEFAULT_UV);
        }
        if (hideWater) {
            this.waterPatch.render(matrices, vertexConsumers.getBuffer(RenderLayer.getWaterMask()),
                light, OverlayTexture.DEFAULT_UV);
        }
    }
}
