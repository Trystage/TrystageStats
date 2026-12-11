package cn.trystage.stats.forge189;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.LevelHeadRules;
import cn.trystage.stats.core.ui.LevelHeadText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/** 玩家名牌上方的战绩（1.8.9，走 {@link RenderLivingEvent.Specials.Post}）。 */
final class LevelHead {

    @SubscribeEvent
    public void onRenderSpecial(RenderLivingEvent.Specials.Post event) {
        CoreSettings s = ClientRuntime.settings;
        Minecraft mc = Minecraft.getMinecraft();
        if (s == null || mc.thePlayer == null) {
            return;
        }
        if (!(event.entity instanceof EntityPlayer)) {
            return;
        }
        EntityPlayer player = (EntityPlayer) event.entity;
        boolean self = player == mc.thePlayer;
        boolean invisible = player.isInvisible();
        boolean discrete = player.isSneaking();
        double distanceSq = mc.thePlayer.getDistanceSqToEntity(player);
        if (!LevelHeadRules.visible(s, self, invisible, discrete, distanceSq)) {
            return;
        }

        String name = player.getGameProfile().getName();
        if (!ClientRuntime.session.isListed(name)) {
            return;
        }
        ApiResult result = ClientRuntime.cache.peek(name);
        if (result == null || !result.isOk() || result.stats == null) {
            return;
        }
        String line = LevelHeadText.text(result.stats, s.levelHeadMode);
        double offsetY = LevelHeadText.offsetY(0.0D, hasBelowName());

        RenderManager rm = Minecraft.getMinecraft().getRenderManager();
        double dx = event.x - rm.viewerPosX;
        double dy = event.y + 0.6D + offsetY - rm.viewerPosY;
        double dz = event.z - rm.viewerPosZ;

        GL11.glPushMatrix();
        GL11.glTranslated(dx, dy, dz);
        GL11.glRotatef(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
        GL11.glRotatef(rm.playerViewX, 1.0F, 0.0F, 0.0F);
        GL11.glScalef(-0.025F, -0.025F, 0.025F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        int width = mc.fontRendererObj.getStringWidth(line);
        mc.fontRendererObj.drawStringWithShadow(line, -width / 2, 0, 0xFFFFFF);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    /** 服务端是否在用 belowname objective（1.8.9 用 Scoreboard.getObjectiveInDisplaySlot(2)）。 */
    private static boolean hasBelowName() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.theWorld != null
                && mc.theWorld.getScoreboard() != null
                && mc.theWorld.getScoreboard().getObjectiveInDisplaySlot(2) != null;
    }
}
