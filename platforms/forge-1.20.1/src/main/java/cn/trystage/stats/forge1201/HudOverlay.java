package cn.trystage.stats.forge1201;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.ui.OverlayLayout;
import cn.trystage.stats.core.ui.StatPalette;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * HUD 面板：把 {@link OverlayLayout#build} 的结果按行画出来。
 * 这里不做任何排序/染色/文案判断，全部来自 core，改样式只改 core 一处。
 *
 * <p>交互都发生在聊天栏打开时：
 * <ul>
 *   <li>按住面板左键拖动挪位置；标题（面板左上角）靠近吸附轴——屏幕宽/高 1/4、1/2、3/4
 *       的横竖线，交点即 9 个吸附点——自动吸附，松手落盘锚点（见 {@link HudMover}）。</li>
 *   <li>按住右下角小方块拖拽改大小：缩放随鼠标（离标题的距离）径向变化，夹在 0.5~2.0，
 *       松手落盘（见 {@link HudMover}）。</li>
 *   <li>聊天栏输入 {@code /overlay scale <数值>} 时面板缩放实时预览（{@link #effectiveScale}）；
 *       回车执行命令才落盘，ESC 关掉聊天栏则回到已保存值。</li>
 * </ul>
 */
final class HudOverlay {

    private static final int LINE_HEIGHT = 10;
    private static final int PADDING = 3;
    /** 拖动吸附半径（GUI 单位）：标题位置离吸附轴不超过这个距离就吸过去；调小=吸附更弱。 */
    private static final double SNAP_RADIUS = 10.0;
    /** 缩放实时预览：匹配聊天栏里输入的 "/overlay scale <数值>"。 */
    private static final Pattern SCALE_PREVIEW = Pattern.compile("^/overlay\\s+scale\\s+(\\S+)$");

    /**
     * 吸附轴：屏幕宽 1/4、1/2、3/4 三条竖轴 + 屏幕高 1/4、1/2、3/4 三条横轴，轴交点即 9 个吸附点。
     * 锚点名：free=自由；v1~v3=只吸竖轴；h1~h3=只吸横轴；v{1-3}h{1-3}=两轴交点（9 个）。
     */
    static final Set<String> ANCHORS = Set.of(
            "free",
            "v1", "v2", "v3", "h1", "h2", "h3",
            "v1h1", "v1h2", "v1h3",
            "v2h1", "v2h2", "v2h3",
            "v3h1", "v3h2", "v3h3");

    /** 最近一帧面板占的矩形（GUI 坐标，已含缩放），聊天栏拖动用它做命中判定。 */
    static volatile int boundsX;
    static volatile int boundsY;
    static volatile int boundsW;
    static volatile int boundsH;

    /** ChatScreen 的输入框 EditBox：运行时字段名随映射（mojmap/SRG）变化，按类型找（唯一 EditBox 字段），不按名字。 */
    private static Field chatInputField;
    private static boolean chatInputLookupDone;

    @SubscribeEvent
    public void onRenderGui(RenderGuiEvent.Post event) {
        CoreSettings s = ClientRuntime.SETTINGS;
        Minecraft mc = Minecraft.getInstance();
        if (!s.overlay || mc.level == null || mc.options.hideGui) {
            return;
        }

        // 名单只来自 /who：服务端按世界取的真实玩家，NPC 进不来；没有数据就不画
        List<String> names = WhoTracker.current();
        if (names.isEmpty()) {
            return;
        }
        // 配置里可能是旧类型 id、大小写、空串：先收敛成合法 id，再决定画哪几栏
        String type = OverlayLayout.normalize(s.overlayType);
        List<OverlayLayout.Row> rows = OverlayLayout.build(names, ClientRuntime.CACHE, s.hudMaxRows, type);
        if (rows.isEmpty()) {
            return;
        }

        Font font = mc.font;
        boolean noKey = s.apiKey == null || s.apiKey.trim().isEmpty();
        String header = noKey
                ? "§c未设置 key §7— 输入 §f/tvs key <key>"
                : OverlayLayout.header(type, knownCount(rows), rows.size());
        int width = font.width(header);
        for (OverlayLayout.Row row : rows) {
            width = Math.max(width, font.width(row.text));
        }

        // 未缩放的本地尺寸：背景板 = 内容 + 内边距；聊天栏正在输入缩放命令时用预览值
        float scale = effectiveScale(s, mc);
        int panelW = width + PADDING * 2;
        int panelH = (rows.size() + 1) * LINE_HEIGHT + 1 + PADDING * 2;
        int pw = Math.round(panelW * scale);
        int ph = Math.round(panelH * scale);

        int screenW = event.getWindow().getGuiScaledWidth();
        int screenH = event.getWindow().getGuiScaledHeight();
        // 位置夹在屏幕里，手滑 /moveui 到屏幕外也不会整块消失
        int[] pos = anchorPos(s.hudAnchor, s.hudX, s.hudY, screenW, screenH, pw, ph);
        int x = pos[0];
        int y = pos[1];
        boundsX = x;
        boundsY = y;
        boundsW = pw;
        boundsH = ph;

        GuiGraphics g = event.getGuiGraphics();
        PoseStack pose = g.pose();
        pose.pushPose();
        pose.translate(x, y, 0);
        pose.scale(scale, scale, 1.0F);
        g.fill(0, 0, panelW, panelH, 0x66000000);
        g.drawString(font, header, PADDING, PADDING, 0xFFFFFF);

        int rowY = PADDING + LINE_HEIGHT + 1;
        for (OverlayLayout.Row row : rows) {
            // 左侧 1px 色条：一眼看出这行的档位
            g.fill(0, rowY, 1, rowY + LINE_HEIGHT - 1,
                    StatPalette.argb(row.tierColor, 0xFF));
            g.drawString(font, row.text, PADDING + 4, rowY, 0xFFFFFF);
            rowY += LINE_HEIGHT;
        }
        // 右下角改大小手柄：按住拖拽即缩放（命中区见 HudMover.CORNER_GRAB），画个小亮块提示可抓
        g.fill(panelW - 4, panelH - 4, panelW, panelH, 0x99FFFFFF);
        pose.popPose();
    }

    // ===== 吸附轴 =====

    /** 竖吸附轴 x 坐标：idx 1/2/3 → 屏幕宽的 1/4、1/2、3/4。 */
    static double axisX(int idx, int screenW) {
        return screenW * idx / 4.0;
    }

    /** 横吸附轴 y 坐标：idx 1/2/3 → 屏幕高的 1/4、1/2、3/4。 */
    static double axisY(int idx, int screenH) {
        return screenH * idx / 4.0;
    }

    /**
     * 拖动吸附：只检测标题（面板左上角）位置——面板行数多了向下自动扩展，左上角才是稳定基准。
     * X/Y 各自独立吸到最近的竖/横吸附轴（{@link #SNAP_RADIUS} 内），返回 {竖轴idx, 横轴idx}，0=没吸到。
     */
    static int[] snapAxes(double titleX, double titleY, int screenW, int screenH) {
        return new int[]{nearestAxisIndex(titleX, screenW), nearestAxisIndex(titleY, screenH)};
    }

    private static int nearestAxisIndex(double value, int span) {
        int best = 0;
        double bestDist = Double.MAX_VALUE;
        for (int i = 1; i <= 3; i++) {
            double dist = Math.abs(value - span * i / 4.0);
            if (dist <= SNAP_RADIUS && dist < bestDist) {
                bestDist = dist;
                best = i;
            }
        }
        return best;
    }

    /** 吸附轴 idx → 锚点名；两轴都没吸到返回 "free"。 */
    static String anchorName(int vx, int hy) {
        if (vx <= 0 && hy <= 0) {
            return "free";
        }
        StringBuilder sb = new StringBuilder();
        if (vx > 0) {
            sb.append('v').append(vx);
        }
        if (hy > 0) {
            sb.append('h').append(hy);
        }
        return sb.toString();
    }

    /** 锚点名 → {竖轴idx, 横轴idx}；free/非法值返回 {0, 0}。 */
    static int[] anchorAxes(String anchor) {
        if (anchor == null || "free".equals(anchor)) {
            return new int[]{0, 0};
        }
        try {
            int vx = 0;
            int hy = 0;
            String rest = anchor;
            if (rest.startsWith("v")) {
                vx = rest.charAt(1) - '0';
                rest = rest.substring(2);
            }
            if (rest.startsWith("h")) {
                hy = rest.charAt(1) - '0';
            }
            boolean valid = (vx == 0 || (vx >= 1 && vx <= 3)) && (hy == 0 || (hy >= 1 && hy <= 3));
            return valid ? new int[]{vx, hy} : new int[]{0, 0};
        } catch (RuntimeException e) {
            return new int[]{0, 0};
        }
    }

    /**
     * 锚点 → 面板左上角的屏幕坐标：吸住的轴用吸附轴坐标，没吸的轴用手动存的 hudX/hudY；
     * 最后夹回屏幕内（含面板尺寸，手滑拖到屏幕外也不会整块消失）。
     */
    static int[] anchorPos(String anchor, int freeX, int freeY,
                           int screenW, int screenH, int pw, int ph) {
        int[] axes = anchorAxes(anchor);
        int x = axes[0] > 0 ? (int) Math.round(axisX(axes[0], screenW)) : freeX;
        int y = axes[1] > 0 ? (int) Math.round(axisY(axes[1], screenH)) : freeY;
        return new int[]{
                Math.max(0, Math.min(x, screenW - pw)),
                Math.max(0, Math.min(y, screenH - ph))};
    }

    /**
     * 当前生效的缩放：聊天栏输入的内容匹配 "/overlay scale <数值>" 时实时预览该值
     * （夹到 0.5~2.0），否则用已保存的 hudScale。打到一半的非法值（如 "1.5x"）回落到已保存值。
     */
    private static float effectiveScale(CoreSettings s, Minecraft mc) {
        String typed = typedChatText(mc);
        if (typed != null) {
            Matcher m = SCALE_PREVIEW.matcher(typed.trim());
            if (m.find()) {
                try {
                    return clampScale((float) Double.parseDouble(m.group(1)));
                } catch (NumberFormatException ignored) {
                    // 回落到已保存值
                }
            }
        }
        return clampScale(s.hudScale);
    }

    static float clampScale(float v) {
        return Math.max(0.5F, Math.min(2.0F, v));
    }

    /**
     * 聊天栏当前正在输入的文字；聊天栏没开返回 null。
     * ChatScreen 的输入框是私有的，且运行时字段名随映射（mojmap/SRG）变化，
     * 所以不按名字反射，改为扫描唯一的 EditBox 类型字段。
     */
    private static String typedChatText(Minecraft mc) {
        try {
            if (!(mc.screen instanceof ChatScreen)) {
                return null;
            }
            if (!chatInputLookupDone) {
                chatInputLookupDone = true;
                for (Field f : ChatScreen.class.getDeclaredFields()) {
                    if (EditBox.class.equals(f.getType())) {
                        f.setAccessible(true);
                        chatInputField = f;
                        break;
                    }
                }
            }
            if (chatInputField == null) {
                return null;
            }
            Object box = chatInputField.get(mc.screen);
            return box instanceof EditBox ? ((EditBox) box).getValue() : null;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    private static int knownCount(List<OverlayLayout.Row> rows) {
        int n = 0;
        for (OverlayLayout.Row row : rows) {
            if (row.known) {
                n++;
            }
        }
        return n;
    }
}