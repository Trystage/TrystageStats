package cn.trystage.stats.core.ui;

import cn.trystage.stats.core.CoreSettings;
import cn.trystage.stats.core.i18n.Localizers;

import java.util.List;
import java.util.Set;

/**
 * 面板几何与吸附：尺寸、行高、拖拽吸附轴、锚点换算、缩放夹取、聊天栏缩放预览的解析。
 *
 * <p>平台模块只负责"按算好的坐标画"和"把鼠标坐标喂进来"，所有判定都在这里。
 */
public final class OverlayGeometry {

    public static final int LINE_HEIGHT = 10;
    public static final int PADDING = 3;

    /** 拖动吸附半径（GUI 单位）：标题位置离吸附轴不超过这个距离就吸过去；调小=吸附更弱。 */
    public static final double SNAP_RADIUS = 10.0;

    /** 右下角改大小手柄的命中区（GUI 单位）。 */
    public static final double CORNER_GRAB = 10.0;

    public static final int DEFAULT_X = 200;
    public static final int DEFAULT_Y = 80;

    public static final float MIN_SCALE = 0.5F;
    public static final float MAX_SCALE = 2.0F;

    /** 面板类型的命令字面量顺序（节点顺序固定，补全列表不乱跳）。 */
    public static final java.util.List<String> TYPES_IN_ORDER =
            java.util.Collections.unmodifiableList(java.util.Arrays.asList("bedwars", "duels", "practice"));

    /**
     * 吸附轴：屏幕宽 1/4、1/2、3/4 三条竖轴 + 屏幕高 1/4、1/2、3/4 三条横轴，轴交点即 9 个吸附点。
     * 锚点名：free=自由；v1~v3=只吸竖轴；h1~h3=只吸横轴；v{1-3}h{1-3}=两轴交点（9 个）。
     */
    public static final Set<String> ANCHORS;

    static {
        Set<String> a = new java.util.LinkedHashSet<String>();
        a.add("free");
        a.add("v1");
        a.add("v2");
        a.add("v3");
        a.add("h1");
        a.add("h2");
        a.add("h3");
        for (int vx = 1; vx <= 3; vx++) {
            for (int hy = 1; hy <= 3; hy++) {
                a.add("v" + vx + "h" + hy);
            }
        }
        ANCHORS = java.util.Collections.unmodifiableSet(a);
    }

    /** 缩放实时预览：匹配聊天栏里输入的 "/overlay scale <数值>"。 */
    private static final java.util.regex.Pattern SCALE_PREVIEW =
            java.util.regex.Pattern.compile("^/overlay\\s+scale\\s+(\\S+)$");

    private OverlayGeometry() {
    }

    // ===== 尺寸 =====

    /** 面板本地宽度（未缩放）：最宽一行的像素宽 + 左右内边距。 */
    public static int panelWidth(int contentWidth) {
        return contentWidth + PADDING * 2;
    }

    /** 面板本地高度（未缩放）：表头 + 每行 + 分隔线 + 内边距。 */
    public static int panelHeight(int rows) {
        return (rows + 1) * LINE_HEIGHT + 1 + PADDING * 2;
    }

    /** 某一行文字的 y（本地坐标）。 */
    public static int rowY(int rowIndex) {
        return PADDING + LINE_HEIGHT + 1 + rowIndex * LINE_HEIGHT;
    }

    /** 行数里已查到数据的个数，表头用。 */
    public static int knownCount(List<OverlayLayout.Row> rows) {
        int n = 0;
        for (OverlayLayout.Row row : rows) {
            if (row.known) {
                n++;
            }
        }
        return n;
    }

    public static float clampScale(float v) {
        return Math.max(MIN_SCALE, Math.min(MAX_SCALE, v));
    }

    // ===== 吸附轴 =====

    /** 竖吸附轴 x 坐标：idx 1/2/3 → 屏幕宽的 1/4、1/2、3/4。 */
    public static double axisX(int idx, int screenW) {
        return screenW * idx / 4.0;
    }

    /** 横吸附轴 y 坐标：idx 1/2/3 → 屏幕高的 1/4、1/2、3/4。 */
    public static double axisY(int idx, int screenH) {
        return screenH * idx / 4.0;
    }

    /**
     * 拖动吸附：只检测标题（面板左上角）位置——面板行数多了向下自动扩展，左上角才是稳定基准。
     * X/Y 各自独立吸到最近的竖/横吸附轴（{@link #SNAP_RADIUS} 内），返回 {竖轴idx, 横轴idx}，0=没吸到。
     */
    public static int[] snapAxes(double titleX, double titleY, int screenW, int screenH) {
        return new int[]{nearestAxisIndex(titleX, screenW), nearestAxisIndex(titleY, screenH)};
    }

    public static int nearestAxisIndex(double value, int span) {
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
    public static String anchorName(int vx, int hy) {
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
    public static int[] anchorAxes(String anchor) {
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
    public static int[] anchorPos(String anchor, int freeX, int freeY,
                                  int screenW, int screenH, int pw, int ph) {
        int[] axes = anchorAxes(anchor);
        int x = axes[0] > 0 ? (int) Math.round(axisX(axes[0], screenW)) : freeX;
        int y = axes[1] > 0 ? (int) Math.round(axisY(axes[1], screenH)) : freeY;
        return new int[]{
                Math.max(0, Math.min(x, screenW - pw)),
                Math.max(0, Math.min(y, screenH - ph))};
    }

    // ===== 缩放预览 =====

    /**
     * 聊天栏里正在输入 "/overlay scale <数值>" 时返回预览缩放（已夹取），否则 null。
     * 打到一半的非法值（如 "1.5x"）也返回 null，调用方回落到已保存值。
     */
    public static Float previewScale(String typedChatText) {
        if (typedChatText == null) {
            return null;
        }
        java.util.regex.Matcher m = SCALE_PREVIEW.matcher(typedChatText.trim());
        if (!m.find()) {
            return null;
        }
        try {
            return clampScale((float) Double.parseDouble(m.group(1)));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /** 当前生效缩放：聊天栏在预览就用预览值，否则用配置值（都夹在 0.5~2.0）。 */
    public static float effectiveScale(String typedChatText, float savedScale) {
        Float preview = previewScale(typedChatText);
        return preview != null ? preview : clampScale(savedScale);
    }

    /** 表头文案：没 key 时提示去设置，否则用按类型生成的表头。 */
    public static String header(CoreSettings settings, String type, List<OverlayLayout.Row> rows) {
        String key = settings.apiKey == null ? "" : settings.apiKey.trim();
        if (key.isEmpty()) {
            return Localizers.tr(Texts.KEY_MISSING_HEADER);
        }
        return OverlayLayout.header(type, knownCount(rows), rows.size());
    }
}
