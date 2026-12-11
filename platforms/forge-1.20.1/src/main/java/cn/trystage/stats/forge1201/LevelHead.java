package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.LevelHeadRules;
import cn.trystage.stats.core.ui.LevelHeadText;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

/** 玩家名牌上方的战绩：只负责画，文案/可见性判断在 core。 */
final class LevelHead {

    @SubscribeEvent
    public void onRenderNameTag(RenderNameTagEvent event) {
        CoreSettings s = ClientRuntime.SETTINGS;
        if (event.getResult() == Event.Result.DENY) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof Player player)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) {
            return;
        }
        boolean self = player == mc.player;
        boolean invisible = player.isInvisibleTo(mc.player);
        boolean discrete = player.isDiscrete();
        double distanceSq = mc.getEntityRenderDispatcher().distanceToSqr(player);
        if (!LevelHeadRules.visible(s, self, invisible, discrete, distanceSq)) {
            return;
        }

        String name = player.getGameProfile().getName();
        if (!WhoTracker.isListed(name)) {
            return;
        }
        ApiResult result = ClientRuntime.CACHE.peek(name);
        if (result == null || !result.isOk() || result.stats == null) {
            return;
        }
        String line = LevelHeadText.text(result.stats, s.levelHeadMode);

        double offsetY = LevelHeadText.offsetY(player.getNameTagOffsetY(), hasBelowName(mc));

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0.0D, offsetY, 0.0D);
        pose.mulPose(mc.getEntityRenderDispatcher().cameraOrientation());
        pose.scale(-0.025F, -0.025F, 0.025F);

        Font font = mc.font;
        float half = font.width(line) / 2.0F;
        int background = (int) (mc.options.getBackgroundOpacity(0.25F) * 255.0F) << 24;
        Matrix4f matrix = pose.last().pose();
        font.drawInBatch(line, -half, 0.0F, 0x20FFFFFF, false, matrix,
                event.getMultiBufferSource(), Font.DisplayMode.SEE_THROUGH, background, event.getPackedLight());
        font.drawInBatch(line, -half, 0.0F, 0xFFFFFFFF, false, matrix,
                event.getMultiBufferSource(), Font.DisplayMode.NORMAL, 0, event.getPackedLight());
        pose.popPose();
    }

    /** 服务器是否在用 belowname objective（名牌下方挂 ping 之类的写法）。 */
    private static boolean hasBelowName(Minecraft mc) {
        if (mc.level == null) {
            return false;
        }
        Scoreboard scoreboard = mc.level.getScoreboard();
        return scoreboard != null
                && scoreboard.getDisplayObjective(Scoreboard.DISPLAY_SLOT_BELOW_NAME) != null;
    }
}
