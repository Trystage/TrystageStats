package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.world.phys.Vec3;

/**
 * 头顶战绩行（Fabric 1.21.11）。
 *
 * <p>1.21.11 的渲染是"提交"制：{@code EntityRenderer#submit} 把绘制任务丢给
 * {@link SubmitNodeCollector}。这里在 {@code submit} 结尾再补一个名字牌任务，
 * 原版名牌完全不动，兼容性最好。
 */
public final class LevelHead {

    private LevelHead() {
    }

    /** 由 {@code EntityRendererMixin} 调用。 */
    public static void draw(EntityRenderState state, PoseStack pose, SubmitNodeCollector collector,
                            CameraRenderState camera) {
        CoreSettings s = ClientRuntime.SETTINGS;
        if (!s.levelHead || state == null || state.isInvisible) {
            return;
        }
        String name = playerName(state);
        if (name == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!s.showOwnTag && mc.player != null && name.equalsIgnoreCase(mc.player.getGameProfile().name())) {
            return;
        }

        ApiResult result = ClientRuntime.CACHE.peek(name);
        String line = result != null && result.isOk()
                ? OverlayLayout.headLine(result.stats)
                : "\u00a78\u6218\u7ee9\u67e5\u8be2\u4e2d";

        Vec3 attachment = state.nameTagAttachment != null
                ? state.nameTagAttachment.add(0.0D, 0.35D, 0.0D)
                : new Vec3(0.0D, state.boundingBoxHeight + 0.5D, 0.0D);
        collector.submitNameTag(pose, attachment, 0, Legacy.toComponent(line), true,
                state.lightCoords, state.distanceToCameraSq, camera);
    }

    /** 名字牌内容里取最后一个空格后的片段（原版名字牌常带队伍/前缀文字）。 */
    private static String playerName(EntityRenderState state) {
        if (state.nameTag == null) {
            return null;
        }
        String raw = state.nameTag.getString().trim();
        int split = raw.lastIndexOf(' ');
        String name = split >= 0 ? raw.substring(split + 1) : raw;
        return name.isEmpty() ? null : name;
    }
}
