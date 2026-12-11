package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;

/**
 * 头顶战绩行（Fabric 1.20.1）。
 *
 * <p>Fabric API 没有"名牌渲染"事件，这里用 Mixin 挂在 {@code EntityRenderer#render} 的 HEAD：
 * 那一瞬间矩阵已经站在实体脚底，抬到头顶上方再画一行字即可（不涉及原版名牌逻辑，风险最小）。
 */
public final class LevelHead {

    private LevelHead() {
    }

    /** 由 {@code EntityRendererMixin} 调用。 */
    public static void draw(Entity entity, MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light) {
        CoreSettings s = ClientRuntime.SETTINGS;
        if (!s.levelHead || !(entity instanceof PlayerEntity player)) {
            return;
        }
        if (player.isInvisible()) {
            return;
        }
        MinecraftClient mc = MinecraftClient.getInstance();
        String name = player.getGameProfile().getName();
        if (!s.showOwnTag && mc.player != null && name.equals(mc.player.getGameProfile().getName())) {
            return;
        }

        ApiResult result = ClientRuntime.CACHE.peek(name);
        String line = result != null && result.isOk()
                ? OverlayLayout.headLine(result.stats)
                : "§8战绩查询中";

        TextRenderer font = mc.textRenderer;
        matrices.push();
        matrices.translate(0.0D, player.getHeight() + 0.5D, 0.0D);
        // 让文字面朝摄像机（与原版名牌同一个手法）
        matrices.multiply(mc.gameRenderer.getCamera().getRotation());
        matrices.scale(-0.025F, -0.025F, 0.025F);

        int background = (int) (mc.options.getTextBackgroundOpacity(0.25F) * 255.0F) << 24;
        float half = font.getWidth(line) / 2.0F;
        font.draw(line, -half, 0.0F, 0x20FFFFFF, false, matrices.peek().getPositionMatrix(),
                vertexConsumers, TextRenderer.TextLayerType.SEE_THROUGH, background, light);
        matrices.pop();
    }
}
