package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;

/**
 * 头顶战绩行（1.21.11）。
 *
 * <p>这一代渲染拆成了"状态 + 提交"：事件里拿到的是 {@link EntityRenderState}（没有实体对象），
 * 名牌文本挂在 {@code state.nameTag} 上，往新管线提交要靠 {@code SubmitNodeCollector}。
 * 这里在原版名牌位置再往上抬 0.35 格提交一行自己的文本，界面表现与 1.20.1 版本一致。
 */
final class LevelHead {

    private static final double OFFSET_Y = 0.35D;

    @SubscribeEvent
    public void onRenderNameTag(RenderNameTagEvent event) {
        StatsConfig.bindOnce();
        CoreSettings s = ClientRuntime.SETTINGS;
        if (!s.levelHead) {
            return;
        }
        EntityRenderState state = event.getState();
        if (!(state instanceof AvatarRenderState)) {
            return;   // 只给玩家画，生物/掉落物不管
        }
        if (state.isInvisible || state.isDiscrete) {
            return;
        }

        String name = playerName(state);
        if (name == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (!s.showOwnTag && mc.player != null && name.equals(mc.player.getGameProfile().name())) {
            return;
        }

        ApiResult result = ClientRuntime.CACHE.peek(name);
        String line = result != null && result.isOk()
                ? OverlayLayout.headLine(result.stats)
                : "§8战绩查询中";
        Component text = Legacy.toComponent(line);

        PoseStack pose = event.getPoseStack();
        Vec3 attach = state.nameTagAttachment == null
                ? new Vec3(0.0D, OFFSET_Y, 0.0D)
                : state.nameTagAttachment.add(0.0D, OFFSET_Y, 0.0D);
        // 参数顺序照抄原版 EntityRenderer#submitNameTag 的调用：attached 位置、0、文本、
        // 是否穿透显示、光照、观察距离平方、相机状态。
        event.getNodeCollector().submitNameTag(pose, attach, 0, text, true,
                state.lightCoords, state.distanceToCameraSq, event.getCameraState());
    }

    /** 从原版名牌组件里取玩家名：取最后一个空格后的片段，避免把队伍前缀当成名字。 */
    private static String playerName(EntityRenderState state) {
        if (state.nameTag == null) {
            return null;
        }
        String plain = state.nameTag.getString().trim();
        if (plain.isEmpty()) {
            return null;
        }
        int sp = plain.lastIndexOf(' ');
        String name = sp >= 0 ? plain.substring(sp + 1) : plain;
        return name.isEmpty() ? null : name;
    }
}
