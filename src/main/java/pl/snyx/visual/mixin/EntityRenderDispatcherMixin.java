package pl.snyx.visual.mixin;

import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.snyx.visual.NametagRenderer;

@Mixin(EntityRenderer.class)
public abstract class EntityRenderDispatcherMixin<T extends Entity> {

    @Inject(method = "renderLabelIfPresent", at = @At("HEAD"), cancellable = true)
    private void snyx$renderNametag(T entity, Text text, MatrixStack matrices,
                                    VertexConsumerProvider vertices, int light, float tickDelta,
                                    CallbackInfo ci) {
        if (entity instanceof PlayerEntity player && NametagRenderer.shouldRender(player)) {
            NametagRenderer.render(player, matrices, vertices, light);
            ci.cancel();
        }
    }
}
