package cn.trystage.stats.fabric1211;

import cn.trystage.stats.core.commands.CommandService;
import cn.trystage.stats.core.ui.LevelHeadText;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;

/**
 * 客户端命令分发（1.21.11 模块不依赖 fabric-api，所以不接 Brigadier）。
 *
 * <p>{@code CommandMixin} 挂在 {@code ClientPacketListener#sendCommand} 的 HEAD：命令以我们的根名开头
 * 就本地处理并取消发包，否则原样发出去。
 */
public final class CommandHandler {

    private CommandHandler() {
    }

    /** @return true 表示这条命令已在本地吃掉。 */
    public static boolean handle(String command) {
        if (command == null) {
            return false;
        }
        String[] parts = command.trim().split("\\s+");
        if (parts.length == 0) {
            return false;
        }
        CommandService service = new CommandService(new FabricEnv());
        switch (parts[0]) {
            case "overlay":
                return overlay(service, parts);
            case "moveui":
                return moveUi(service, parts);
            case "levelhead":
                return levelHead(service, parts);
            case "tvs":
                return tvs(service, parts);
            default:
                return false;
        }
    }

    private static boolean overlay(CommandService service, String[] parts) {
        if (parts.length == 1) {
            service.overlayToggle();
            return true;
        }
        if ("scale".equals(parts[1])) {
            if (parts.length == 2) {
                service.scaleShow();
                return true;
            }
            try {
                service.scaleSet(Double.parseDouble(parts[2]));
            } catch (NumberFormatException e) {
                service.scaleShow();
            }
            return true;
        }
        if ("type".equals(parts[1])) {
            if (parts.length == 2) {
                service.typeShow();
                return true;
            }
            String type = OverlayLayout.normalize(parts[2]);
            if (type == null) {
                service.typeShow();
                return true;
            }
            service.typeSet(type);
            return true;
        }
        return false;
    }

    private static boolean moveUi(CommandService service, String[] parts) {
        if (parts.length == 1) {
            service.positionShow();
            return true;
        }
        if ("center".equals(parts[1])) {
            service.moveTo(OverlayGeometry.DEFAULT_X, OverlayGeometry.DEFAULT_Y);
            return true;
        }
        if (parts.length >= 3) {
            try {
                service.moveTo(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
                return true;
            } catch (NumberFormatException e) {
                service.positionShow();
                return true;
            }
        }
        service.positionShow();
        return true;
    }

    private static boolean levelHead(CommandService service, String[] parts) {
        if (parts.length == 1) {
            service.levelHeadShow();
            return true;
        }
        if ("on".equals(parts[1])) {
            service.levelHeadSet(true);
            return true;
        }
        if ("off".equals(parts[1])) {
            service.levelHeadSet(false);
            return true;
        }
        if (LevelHeadText.isMode(parts[1])) {
            service.levelHeadMode(parts[1]);
            return true;
        }
        service.levelHeadShow();
        return true;
    }

    private static boolean tvs(CommandService service, String[] parts) {
        if (parts.length == 1 || "status".equals(parts[1])) {
            service.status();
            return true;
        }
        if ("key".equals(parts[1])) {
            if (parts.length == 2) {
                service.status();
                return true;
            }
            service.key(join(parts, 2));
            return true;
        }
        service.status();
        return true;
    }

    private static String join(String[] parts, int from) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < parts.length; i++) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(parts[i]);
        }
        return sb.toString();
    }
}
