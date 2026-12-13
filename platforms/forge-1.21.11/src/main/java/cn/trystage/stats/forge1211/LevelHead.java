package cn.trystage.stats.forge1211;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.LevelHeadRules;
import cn.trystage.stats.core.ui.LevelHeadText;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderNameTagEvent;

/**
 * 头顶战绩行（1.21.11）：渲染走"状态 + 提交"，文案/可见性判断在 core。
 */
final class LevelHead {

    /**
     * 贴到名牌挂点上的额外位移。1.21.11 的 {@code nameTagAttachment} 本身已经在头顶上方，
     * 再往上加就会压到原版名牌；这里往下压 0.5，belowname 场景由 {@link LevelHeadText} 再加回一个 nametag 高度。
     */
    private static final double LIFT = -0.5D;

    private static int dbgTag;

    static void install() {
        RenderNameTagEvent.BUS.addListener(LevelHead::onRenderNameTag);
    }

    private static void onRenderNameTag(RenderNameTagEvent event) {
        if (dbgTag++ < 3) {
            TrystageStatsMod.LOG.info("[dbg] nametag event #{} state={}", dbgTag, event.getState());
        }
        StatsConfig.bindOnce();
        CoreSettings s = ClientRuntime.SETTINGS;
        if (!s.levelHead) {
            return;
        }
        EntityRenderState state = event.getState();
        if (!(state instanceof AvatarRenderState)) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }

        String name = playerName(state);
        if (name == null) {
            return;
        }
        boolean self = name.equals(mc.player.getGameProfile().name());
        if (!LevelHeadRules.visible(s, self, state.isInvisible, state.isDiscrete, state.distanceToCameraSq)) {
            return;
        }
        if (!WhoTracker.isListed(name)) {
            return;
        }
        ApiResult result = ClientRuntime.CACHE.peek(name);
        if (result == null || !result.isOk() || result.stats == null) {
            return;
        }

        Component text = Legacy.toComponent(LevelHeadText.text(result.stats, s.levelHeadMode));
        double offsetY = LevelHeadText.offsetY(LIFT, hasBelowName(mc));
        Vec3 attach = state.nameTagAttachment == null
                ? new Vec3(0.0D, offsetY, 0.0D)
                : state.nameTagAttachment.add(0.0D, offsetY, 0.0D);

        PoseStack pose = event.getPoseStack();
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

    private static boolean hasBelowName(Minecraft mc) {
        if (mc.level == null) {
            return false;
        }
        Scoreboard scoreboard = mc.level.getScoreboard();
        return scoreboard != null && scoreboard.getDisplayObjective(DisplaySlot.BELOW_NAME) != null;
    }
}
