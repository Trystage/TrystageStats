package cn.trystage.stats.fabric1201;

import cn.trystage.stats.core.ui.LevelHeadText;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;


/**
 * 头顶战绩行（Fabric）。
 *
 * <p>Fabric 没有"名牌渲染"事件，这里用 Mixin 挂在 {@code EntityRenderer#render} 的 HEAD：
 * 那一瞬间矩阵已经站在实体脚底，抬到头顶上方再画一行字即可（不涉及原版名牌逻辑，风险最小）。
 */
public final class LevelHead {

    private LevelHead() {
    }

    /** 由 {@code EntityRendererMixin} 调用。 */
    public static void draw(Entity entity, net.minecraft.client.util.math.MatrixStack matrices,
                            net.minecraft.client.render.VertexConsumerProvider vertexConsumers, int light) {
        if (!(entity instanceof PlayerEntity player)) {
            return;
        }
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null) {
            return;
        }
        String name = player.getGameProfile().getName();
        double distanceSq = player.squaredDistanceTo(mc.player);
        if (!cn.trystage.stats.core.ui.LevelHeadRules.visible(
                ClientRuntime.SETTINGS, name.equals(mc.player.getGameProfile().getName()),
                player.isInvisible(), false, distanceSq)) {
            return;
        }
        if (!ClientRuntime.SESSION.isListed(name)) {
            return;
        }

        String line = LevelHeadText.text(ClientRuntime.CACHE.peek(name) != null
                        && ClientRuntime.CACHE.peek(name).isOk()
                        ? ClientRuntime.CACHE.peek(name).stats : null,
                ClientRuntime.SETTINGS.levelHeadMode);

        var font = mc.textRenderer;
        matrices.push();
        matrices.translate(0.0D, player.getHeight() + LevelHeadText.offsetY(0.25D, hasBelowName(mc)), 0.0D);
        matrices.multiply(mc.gameRenderer.getCamera().getRotation());
        matrices.scale(-0.025F, -0.025F, 0.025F);

        int background = (int) (mc.options.getTextBackgroundOpacity(0.25F) * 255.0F) << 24;
        float half = font.getWidth(line) / 2.0F;
        font.draw(line, -half, 0.0F, 0x20FFFFFF, false, matrices.peek().getPositionMatrix(),
                vertexConsumers, net.minecraft.client.font.TextRenderer.TextLayerType.SEE_THROUGH, background, light);
        matrices.pop();
    }

    private static boolean hasBelowName(net.minecraft.client.MinecraftClient mc) {
        // 1.20.1 的 DisplaySlot 是 int：0=list, 1=sidebar, 2=below_name
        return mc.world.getScoreboard().getObjectiveForSlot(2) != null;
    }
}
