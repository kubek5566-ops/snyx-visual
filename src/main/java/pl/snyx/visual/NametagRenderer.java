package pl.snyx.visual;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import org.joml.Matrix4f;

public class NametagRenderer {

    public static boolean shouldRender(PlayerEntity player) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!SnyxConfig.nametagsEnabled || mc.player == null) return false;
        if (player == mc.player) return false;
        return mc.player.squaredDistanceTo(player) <= SnyxConfig.nametagRange * SnyxConfig.nametagRange;
    }

    public static void render(PlayerEntity player, MatrixStack matrices, VertexConsumerProvider vertices, int light) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TextRenderer font = mc.textRenderer;

        float hp = player.getHealth() + player.getAbsorptionAmount();
        float maxHp = player.getMaxHealth();
        int armor = player.getArmor();

        StringBuilder sb = new StringBuilder();
        sb.append(player.getName().getString());
        if (SnyxConfig.showHealth) {
            sb.append("  §c").append(String.format("%.1f", hp)).append(" HP");
        }
        if (SnyxConfig.showArmor) {
            sb.append("  §b").append(armor).append(" AR");
        }
        if (SnyxConfig.showHeldItem) {
            ItemStack held = player.getEquippedStack(EquipmentSlot.MAINHAND);
            if (!held.isEmpty()) {
                sb.append("  §d").append(held.getName().getString());
            }
        }

        Text text = Text.literal(sb.toString());
        float width = font.getWidth(text);
        float x = -width / 2f;

        matrices.push();
        matrices.translate(0.0, player.getHeight() + 0.7, 0.0);
        matrices.multiply(mc.gameRenderer.getCamera().getRotation());
        matrices.scale(-0.025f, -0.025f, 0.025f);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        int background = 0x90101018;
        font.draw(text, x, 0f, 0xFFFFFFFF, false, matrix, vertices,
                TextRenderer.TextLayerType.SEE_THROUGH, background, light);
        font.draw(text, x, 0f, 0xFFFFFFFF, false, matrix, vertices,
                TextRenderer.TextLayerType.NORMAL, 0, light);

        matrices.pop();
    }
}
