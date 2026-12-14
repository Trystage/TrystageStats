package cn.trystage.stats.forge189;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * OneConfig 可选接入的桥：本类不 import 任何 OneConfig 类，只用反射判断与实例化。
 *
 * <p>关键点：{@code OneConfigPageImpl} 继承 {@code cc.polyfrost.oneconfig.config.Config}，
 * 一旦被常量池引用、类加载器就会去解析父类；查不到就 {@code NoClassDefFoundError}，
 * 整个 mod 在 init 阶段崩溃。所以主类只能碰这个桥，实现类留到最后一步反射加载。
 *
 * <p>只尝试构造一次：构造里如果抛异常（OneConfig 版本太老、缺注解类之类），
 * 再重试只会往 OneConfig 的模组列表里塞重复条目，所以失败就记日志、永久放弃。
 */
public final class OneConfigBridge {

    private static OneConfigPageBridge page;
    private static boolean attempted;
    private static String status = "探测中";
    private static String stage = "未开始";
    private static boolean loggedMiss;
    private static boolean hudActive;
    private static final long probeStart = System.currentTimeMillis();

    private OneConfigBridge() {
    }

    /** 客户端 init 阶段调用一次；没装 OneConfig 就静静跳过。 */
    public static void init() {
        probe();
    }

    /** 每个客户端 tick 调一次：没接上就再探一次类，接上了就同步值。 */
    public static void sync() {
        if (page != null) {
            page.sync();
            return;
        }
        probe();
    }

    private static void probe() {
        if (page != null || attempted) {
            return;
        }
        if (!hasClass("cc.polyfrost.oneconfig.config.Config")) {
            if (!loggedMiss && System.currentTimeMillis() - probeStart > 3000L) {
                loggedMiss = true;
                String which = hasClass("org.polyfrost.oneconfig.api.config.v1.Config")
                        ? "检测到 V1 API（org.polyfrost.oneconfig.api.config.v1.Config）"
                        : "V0/V1 都没找到";
                status = which;
                TrystageStatsMod.LOG("OneConfig 未接入: " + which);
            }
            return;
        }

        attempted = true;
        stage = "super(Mod)";
        try {
            Class<?> impl = Class.forName("cn.trystage.stats.forge189.OneConfigPageImpl");
            page = (OneConfigPageBridge) impl.getDeclaredConstructor().newInstance();
            dropDuplicates();
            status = "V0 已注册";
            TrystageStatsMod.LOG("OneConfig 配置页已注册（V0 API）");
        } catch (Throwable t) {
            Throwable root = t;
            while (root instanceof java.lang.reflect.InvocationTargetException && root.getCause() != null) {
                root = root.getCause();
            }
            while (root.getCause() != null && root.getCause() != root) {
                root = root.getCause();
            }
            String message = describe(root);
            status = "注册失败@" + stage + ": " + message;
            TrystageStatsMod.LOG("OneConfig 配置页注册失败(stage=" + stage + "): " + message);
            TrystageStatsMod.LOG("  " + t);
            StackTraceElement[] frames = root.getStackTrace();
            for (int i = 0; i < Math.min(8, frames.length); i++) {
                TrystageStatsMod.LOG("  at " + frames[i]);
            }
            dropDuplicates();
        }
    }

    /** 注册成功后只保留一个同名 mod（V0 的 initialize 有可能再登一次）。 */
    private static void dedupeMods() {
        try {
            Class<?> core = Class.forName("cc.polyfrost.oneconfig.internal.config.core.ConfigCore");
            Object value = field(core, "mods").get(null);
            if (!(value instanceof List)) {
                return;
            }
            List<?> mods = (List<?>) value;
            java.util.Set<String> seen = new java.util.HashSet<>();
            java.util.Iterator<?> it = mods.iterator();
            int removed = 0;
            while (it.hasNext()) {
                Object mod = it.next();
                Object name = mod.getClass().getField("name").get(mod);
                String key = String.valueOf(name);
                if ("TrystageStats".equals(key) && !seen.add(key)) {
                    it.remove();
                    removed++;
                }
            }
            if (removed > 0) {
                TrystageStatsMod.LOG("OneConfig 去重：移除 " + removed + " 个重复的 TrystageStats 条目");
            }
        } catch (Throwable ignored) {
            // 去重失败不影响主流程
        }
    }

    /** 构造失败时可能已经把 mod 登记进 ConfigCore.mods，清掉，别在界面上留垃圾条目。 */
    private static java.lang.reflect.Field field(Class<?> owner, String name) throws Exception {
        java.lang.reflect.Field f = owner.getDeclaredField(name);
        f.setAccessible(true);
        return f;
    }

    private static void dropDuplicates() {
        try {
            Class<?> core = Class.forName("cc.polyfrost.oneconfig.internal.config.core.ConfigCore");
            Field modsField = core.getField("mods");
            Object value = modsField.get(null);
            if (!(value instanceof List)) {
                return;
            }
            List<?> mods = (List<?>) value;
            Method getName = null;
            for (Object mod : mods) {
                if (getName == null) {
                    getName = mod.getClass().getField("name").getType() == String.class
                            ? mod.getClass().getMethod("getName")
                            : null;
                }
                Object name = mod.getClass().getField("name").get(mod);
                if ("TrystageStats".equals(name)) {
                    mods.remove(mod);
                    TrystageStatsMod.LOG("OneConfig 已清理重复登记: TrystageStats");
                    return;
                }
            }
        } catch (Throwable ignored) {
            // 清理是尽力而为，失败不影响主流程
        }
    }

    /** OneConfig 接了 HUD 之后，我们自己那套渲染要停掉，否则会画两遍。 */
    static void setHudActive(boolean active) {
        hudActive = active;
    }

    static boolean hudActive() {
        return hudActive;
    }

    /** 实现类在构造的每一步前打点，失败时聊天栏能直接看出卡在哪一步。 */
    static void markStage(String name) {
        stage = name;
    }

    /** 把异常压成一行：类名 + 消息 + 第一个栈帧，聊天栏放得下。 */
    private static String describe(Throwable t) {
        String text = t.getClass().getName();
        String message = t.getMessage();
        if (message != null && !message.isEmpty()) {
            text = text + ": " + message;
        }
        StackTraceElement[] frames = t.getStackTrace();
        if (frames.length > 0) {
            StackTraceElement first = frames[0];
            text = text + " @ " + first.getClassName() + "." + first.getMethodName() + ":" + first.getLineNumber();
        }
        if (text.length() > 140) {
            text = text.substring(0, 140) + "…";
        }
        return text;
    }

    /** 一行状态，给进游戏时的聊天提示用。 */
    static String status() {
        return status;
    }

    private static boolean hasClass(String name) {
        try {
            Class.forName(name, false, OneConfigBridge.class.getClassLoader());
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}