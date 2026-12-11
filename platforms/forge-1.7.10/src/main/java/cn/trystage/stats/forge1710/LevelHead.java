package cn.trystage.stats.forge1710;

import cn.trystage.stats.core.ApiResult;
import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderLivingEvent;

/**
 * 头顶战绩行（1.7.10）。
 *
 * <p>1.7.10 没有名牌事件，挂在 {@code RenderLivingEvent.Specials.Post}：那一帧实体已经画完，
 * 自己压栈摆一个朝向摄像机的矩阵画一行字，不影响原版名牌。
 */
final class LevelHead {

    @net.minecraftforge.fml.common.eventhandler.SubscribeEvent
    public void onRenderSpecial(RenderLivingEvent.Specials.Post<EntityPlayer> event) {
        CoreSettings s = TrystageStatsMod.settings;
        if (!s.levelHead) {
            return;
        }
        EntityLivingBase entity = event.entity;
        if (!(entity instanceof EntityPlayer) || entity.isInvisible()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        String name = entity.getCommandSenderName();
        if (!s.showOwnTag && mc.thePlayer != null && name.equals(mc.thePlayer.getCommandSenderName())) {
            return;
        }

        ApiResult result = TrystageStatsMod.cache.peek(name);
        String line = result != null && result.isOk()
                ? OverlayLayout.headLine(result.stats)
                : "\u00a78\u6218\u7ee9\u67e5\u8be2\u4e2d";

        double px = entity.lastTickPosX + (entity.posX - entity.lastTickPosX) * event.partialRenderTick;
        double py = entity.lastTickPosY + (entity.posY - entity.lastTickPosY) * event.partialRenderTick;
        double pz = entity.lastTickPosZ + (entity.posZ - entity.lastTickPosZ) * event.partialRenderTick;

        GlStateManager.pushMatrix();
        net.minecraft.client.renderer.entity.RenderManager rm = net.minecraft.client.renderer.entity.RenderManager.instance;
        GlStateManager.translate(px - rm.viewerPosX, py + entity.height + 0.55 - rm.viewerPosY, pz - rm.viewerPosZ);
        GlStateManager.rotate(-rm.playerViewY, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(rm.playerViewX, 1.0F, 0.0F, 0.0F);
        GlStateManager.scale(-0.026F, -0.026F, 0.026F);
        GlStateManager.disableDepth();
        GlStateManager.disableLighting();
        RenderHelper.disableStandardItemLighting();

        int width = mc.fontRendererObj.getStringWidth(line);
        mc.fontRendererObj.drawStringWithShadow(line, -width / 2, (int) (entity.height * 2.0F), 0xFFFFFF);

        GlStateManager.enableDepth();
        GlStateManager.enableLighting();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.popMatrix();
    }
}
