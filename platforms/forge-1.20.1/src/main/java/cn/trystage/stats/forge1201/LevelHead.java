package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.model.PlayerStats;
import cn.trystage.stats.core.ui.StatPalette;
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

import java.util.Locale;

/** 玩家名牌上方的战绩。 */
final class LevelHead {

    /** 一行名牌的间距（与世界里名牌堆叠的步进一致）。 */
    private static final double NAME_TAG_STEP = 0.25D;

    @SubscribeEvent
    public void onRenderNameTag(RenderNameTagEvent event) {
        CoreSettings s = ClientRuntime.SETTINGS;
        if (!s.levelHead || event.getResult() == Event.Result.DENY) {
            return;
        }
        Entity entity = event.getEntity();
        if (!(entity instanceof Player player)) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || player.isInvisibleTo(mc.player)
                || player.isDiscrete() || player == mc.player && !s.showOwnTag) {
            return;
        }
        if (mc.getEntityRenderDispatcher().distanceToSqr(player) > 4096.0D) {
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
        String line = text(result.stats, s.levelHeadMode);

        // 基础抬高一个名牌的间距；服务器用 belowname objective 在名牌下挂 ping 之类时，
        // 名牌区变高，再多让一个间距，避免叠字。
        double offsetY = player.getNameTagOffsetY() + 0.3D + NAME_TAG_STEP;
        if (hasBelowName(mc)) {
            offsetY += NAME_TAG_STEP;
        }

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

    private static String text(PlayerStats stats, String mode) {
        switch (mode) {
            case "bedwars_fkdr": {
                double fkdr = stats.finalKd();
                return "§fBedwars FKDR: " + StatPalette.colorForFkdr(fkdr)
                        + String.format(Locale.ROOT, "%.2f", fkdr);
            }
            case "bedwars_wins":
                return "§fBedwars Wins: " + StatPalette.colorForWins(stats.bwWins) + stats.bwWins;
            case "bedwars_games":
                return "§fBedwars Games: §e" + stats.bwGames;
            case "duels_kd":
                return "§fDuels KD: §e" + String.format(Locale.ROOT, "%.2f", stats.duelsKd());
            case "duels_wins":
                return "§fDuels Wins: " + StatPalette.colorForWins(stats.duelsWins) + stats.duelsWins;
            case "practice_kills":
                return "§fPractice Kills: §e" + stats.practiceKills;
            default:
                return "§fBedwars Level: " + StatPalette.colorForLevel(stats.bedwarsLevel)
                        + "[" + stats.bedwarsLevel + "✩] ";
        }
    }
}
