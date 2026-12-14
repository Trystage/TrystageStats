package cn.trystage.stats.forge189;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.LevelHeadRules;
import cn.trystage.stats.core.ui.LevelHeadText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

/**
 * Level head line above the nametag (1.8.9).
 *
 * <p>Drawn from {@link RenderWorldLastEvent} instead of
 * {@code RenderLivingEvent.Specials.Post}: the latter is not fired reliably for
 * other players in 1.8.9, so the line silently never appeared. World-last always
 * runs and gives us the camera-relative billboard math vanilla uses for nametags.
 */
final class LevelHead {

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        CoreSettings s = ClientRuntime.settings;
        Minecraft mc = Minecraft.getMinecraft();
        if (s == null || mc.thePlayer == null || mc.theWorld == null) {
            return;
        }
        if (!s.levelHead || mc.gameSettings.hideGUI) {
            return;
        }

        float partial = event.partialTicks;
        Entity view = mc.getRenderViewEntity();
        if (view == null) {
            view = mc.thePlayer;
        }
        double vx = view.lastTickPosX + (view.posX - view.lastTickPosX) * partial;
        double vy = view.lastTickPosY + (view.posY - view.lastTickPosY) * partial;
        double vz = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * partial;

        RenderManager rm = mc.getRenderManager();
        boolean belowName = hasBelowName();
        EntityPlayer local = mc.thePlayer;

        GL11.glPushMatrix();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);

        for (Object obj : mc.theWorld.playerEntities) {
            if (!(obj instanceof EntityPlayer)) {
                continue;
            }
            EntityPlayer player = (EntityPlayer) obj;
            boolean self = player == local;
            if (!LevelHeadRules.visible(s, self, player.isInvisible(), player.isSneaking(),
                    local.getDistanceSqToEntity(player))) {
                continue;
            }
            String name = player.getGameProfile().getName();
            if (!ClientRuntime.session.isListed(name)) {
                continue;
            }
            ApiResult result = ClientRuntime.cache.peek(name);
            if (result == null || !result.isOk() || result.stats == null) {
                continue;
            }

            String line = LevelHeadText.text(result.stats, s.levelHeadMode);
            double offsetY = LevelHeadText.offsetY(0.0D, belowName);
            double px = player.lastTickPosX + (player.posX - player.lastTickPosX) * partial;
            double py = player.lastTickPosY + (player.posY - player.lastTickPosY) * partial;
            double pz = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * partial;

            GL11.glPushMatrix();
            GL11.glTranslated(px - vx, py - vy + player.height + 0.5D + offsetY, pz - vz);
            GL11.glRotatef(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(rm.playerViewX, 1.0F, 0.0F, 0.0F);
            GL11.glScalef(-0.025F, -0.025F, 0.025F);
            int width = mc.fontRendererObj.getStringWidth(line);
            mc.fontRendererObj.drawStringWithShadow(line, -width / 2, 0, 0xFFFFFF);
            GL11.glPopMatrix();
        }

        GL11.glDepthMask(true);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }

    /** Server shows a belowname objective (scoreboard score under the nametag) or not. */
    private static boolean hasBelowName() {
        Minecraft mc = Minecraft.getMinecraft();
        return mc.theWorld != null
                && mc.theWorld.getScoreboard() != null
                && mc.theWorld.getScoreboard().getObjectiveInDisplaySlot(2) != null;
    }
}