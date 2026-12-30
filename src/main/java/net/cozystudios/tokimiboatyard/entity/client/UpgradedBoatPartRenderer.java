package net.cozystudios.tokimiboatyard.entity.client;

import net.cozystudios.tokimiboatyard.entity.UpgradedBoatPart;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

public class UpgradedBoatPartRenderer extends EntityRenderer<UpgradedBoatPart> {
    private static final Identifier TEXTURE =
        new Identifier("minecraft", "textures/entity/chest_boat/oak.png");

    public UpgradedBoatPartRenderer(EntityRendererFactory.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.8F;
    }

    @Override
    public Identifier getTexture(UpgradedBoatPart part) {
        return TEXTURE;
    }

    @Override
    public void render(UpgradedBoatPart part, float yaw, float tickDelta,
                       MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
    }
}
