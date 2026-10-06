package dev.shadowsoffire.apotheosis.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;

import dev.shadowsoffire.apotheosis.Apoth.Attachments;
import dev.shadowsoffire.apotheosis.Apotheosis;
import dev.shadowsoffire.placebo.patreon.PatreonUtils.WingType;
import dev.shadowsoffire.placebo.patreon.wings.IWingModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.LivingEntity;

/**
 * Renders one of Placebo's patreon wings on any living entity that holds the {@link Attachments#WINGS} attachment.
 * <p>
 * The wings themselves are drawn by Placebo's {@link IWingModel}. This layer only picks the wing type and positions the pose stack.
 */
public class BossWingLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends RenderLayer<S, M> {

    /**
     * Holds the wings picked for an entity. Set by {@link #extract} while the render state is extracted, and absent for entities without wings.
     */
    public static final ContextKey<WingData> WING_DATA = new ContextKey<>(Apotheosis.loc("wings"));

    private static final WingType[] TYPES = WingType.values();

    public BossWingLayer(RenderLayerParent<S, M> parent) {
        super(parent);
    }

    /**
     * Picks the wing type and texture for an entity that holds the {@link Attachments#WINGS} attachment.
     * <p>
     * This must happen during extraction, since the entity is no longer available when the layer is submitted.
     */
    public static void extract(LivingEntity entity, LivingEntityRenderState state) {
        Integer selector = entity.getExistingDataOrNull(Attachments.WINGS);
        if (selector == null) {
            return;
        }

        WingType type = TYPES[Math.floorMod(selector, TYPES.length)];
        state.setRenderData(WING_DATA, new WingData(type, type.textureGetter.apply(entity)));
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int lightCoords, S state, float yRot, float xRot) {
        WingData data = state.getRenderData(WING_DATA);
        if (data == null) {
            return;
        }

        stack.pushPose();
        this.moveToShoulders(stack, state);
        data.type().model.get().submit(stack, collector, lightCoords, LivingEntityRenderer.getOverlayCoords(state, 0), state, data.type(), data.texture());
        stack.popPose();
    }

    /**
     * Moves the pose stack to the point the wings hang from, which {@link IWingModel#submit} expects to be the top-center of the torso.
     * <p>
     * Humanoid models expose that point directly. For anything else it is estimated from the hitbox, which puts the wings in the
     * right region for upright mobs but has not been tuned for any particular model.
     */
    private void moveToShoulders(PoseStack stack, S state) {
        if (this.getParentModel() instanceof HumanoidModel<?> humanoid) {
            humanoid.body.translateAndRotate(stack);

            // Baby humanoids have their own small models, whose torso is not anchored at its top the way the adult one is.
            // The torso box gives the top of the torso and its width, which are 0 and 8 on an adult model.
            float[] box = { Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE };
            humanoid.body.visit(stack, (pose, path, index, cube) -> {
                if (path.isEmpty()) {
                    box[0] = Math.min(box[0], cube.minX);
                    box[1] = Math.max(box[1], cube.maxX);
                    box[2] = Math.min(box[2], cube.minY);
                }
            });

            if (box[1] > box[0]) {
                float size = (box[1] - box[0]) / 8F;
                stack.translate(0, box[2] / 16F, 0);
                stack.scale(size, size, size);
            }
        }
        else {
            // The hitbox is in world units, but the pose has already been scaled by the renderer (scale attribute, slime size, etc).
            Matrix4f pose = stack.last().pose();
            float poseScale = Mth.sqrt(pose.m10() * pose.m10() + pose.m11() * pose.m11() + pose.m12() * pose.m12());
            float height = state.boundingBoxHeight / poseScale;

            // The model origin sits 1.501 blocks above the feet, and a player's shoulders are at 5/6ths of their 1.8 block height.
            float size = height / 1.8F;
            stack.translate(0, 1.501F - height * 5 / 6F, 0);
            stack.scale(size, size, size);
        }
    }

    /**
     * The wings picked for an entity.
     *
     * @param type    The wing type, which supplies the model, y-offset and flap speed.
     * @param texture The wing texture that was resolved for the entity.
     */
    public record WingData(WingType type, Identifier texture) {}

}
