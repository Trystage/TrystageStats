package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.ui.LevelHeadRules;
import cn.trystage.stats.core.ui.LevelHeadText;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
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
        if (state == null || !ClientRuntime.SETTINGS.levelHead) {
            return;
        }
        String name = playerName(state);
        if (name == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        boolean self = isSelf(state, mc, name);
        double distSq = state.distanceToCameraSq;
        if (!LevelHeadRules.visible(ClientRuntime.SETTINGS, self, state.isInvisible, false, distSq)) {
            return;
        }
        if (!ClientRuntime.SESSION.isListed(name)) {
            return;
        }

        ApiResult result = ClientRuntime.CACHE.peek(name);
        String line = LevelHeadText.text(result != null && result.isOk() ? result.stats : null,
                ClientRuntime.SETTINGS.levelHeadMode);

        // 与 1.20.1 对齐：名牌锚点上方一个 NAME_TAG_STEP（有 belowname 再叠一层），
        // 之前多加了 0.35，实测离头太远。
        double dy = LevelHeadText.offsetY(0.0D, hasBelowName(state));
        Vec3 base = state.nameTagAttachment != null
                ? state.nameTagAttachment
                : new Vec3(0.0D, state.boundingBoxHeight, 0.0D);
        collector.submitNameTag(pose, base.add(0.0D, dy, 0.0D), 0, Legacy.toComponent(line), true,
                state.lightCoords, state.distanceToCameraSq, camera);
    }

    private static boolean isSelf(EntityRenderState state, Minecraft mc, String name) {
        if (state instanceof AvatarRenderState avatar && mc.player != null && avatar.id == mc.player.getId()) {
            return true;
        }
        return mc.player != null && name.equalsIgnoreCase(mc.player.getGameProfile().name());
    }

    private static boolean hasBelowName(EntityRenderState state) {
        return state instanceof AvatarRenderState avatar && avatar.scoreText != null;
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
