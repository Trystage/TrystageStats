package cn.trystage.stats.forge189;

import cn.trystage.stats.core.commands.CommandService;
import cn.trystage.stats.core.ui.LevelHeadText;
import cn.trystage.stats.core.ui.OverlayGeometry;
import cn.trystage.stats.core.ui.OverlayLayout;
import net.minecraft.command.CommandBase;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;

import java.util.Arrays;
import java.util.List;

/**
 * 客户端命令（1.8.9）：overlay / moveui / levelhead / tvs。
 * 解析和业务都走 core 的 {@link CommandService}，这边只是壳。
 */
final class StatsCommands {

    private StatsCommands() {
    }

    static void register() {
        net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new OverlayCommand());
        net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new MoveUiCommand());
        net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new LevelHeadCommand());
        net.minecraftforge.client.ClientCommandHandler.instance.registerCommand(new TvsCommand());
    }

    private abstract static class Base extends CommandBase {
        @Override
        public boolean canCommandSenderUseCommand(ICommandSender sender) {
            return true;
        }

        @Override
        public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
            return null;
        }

        @Override
        public boolean isUsernameIndex(String[] args, int index) {
            return false;
        }

        CommandService service() {
            return new CommandService(new StatsEnv());
        }
    }

    private static final class OverlayCommand extends Base {
        @Override
        public String getCommandName() {
            return "overlay";
        }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/overlay [scale <值>|type <指标>]";
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            CommandService s = service();
            if (args.length == 0) {
                s.overlayToggle();
                return;
            }
            if ("scale".equals(args[0])) {
                if (args.length == 1) {
                    s.scaleShow();
                    return;
                }
                try {
                    s.scaleSet(Double.parseDouble(args[1]));
                } catch (NumberFormatException e) {
                    s.scaleShow();
                }
                return;
            }
            if ("type".equals(args[0])) {
                if (args.length == 1) {
                    s.typeShow();
                    return;
                }
                String type = OverlayLayout.normalize(args[1]);
                if (type == null) {
                    s.typeShow();
                } else {
                    s.typeSet(type);
                }
            }
        }
    }

    private static final class MoveUiCommand extends Base {
        @Override
        public String getCommandName() {
            return "moveui";
        }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/moveui [center|<x> <y>]";
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            CommandService s = service();
            if (args.length == 0) {
                s.positionShow();
                return;
            }
            if ("center".equals(args[0])) {
                s.moveTo(OverlayGeometry.DEFAULT_X, OverlayGeometry.DEFAULT_Y);
                return;
            }
            if (args.length >= 2) {
                try {
                    s.moveTo(Integer.parseInt(args[0]), Integer.parseInt(args[1]));
                    return;
                } catch (NumberFormatException ignored) {
                    // 落到下面显示当前位置
                }
            }
            s.positionShow();
        }
    }

    private static final class LevelHeadCommand extends Base {
        @Override
        public String getCommandName() {
            return "levelhead";
        }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/levelhead [on|off|" + LevelHeadText.joinModes("|") + "]";
        }

        @Override
        public List<String> getCommandAliases() {
            return Arrays.asList("lh");
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            CommandService s = service();
            if (args.length == 0) {
                s.levelHeadShow();
                return;
            }
            if ("on".equals(args[0])) {
                s.levelHeadSet(true);
                return;
            }
            if ("off".equals(args[0])) {
                s.levelHeadSet(false);
                return;
            }
            if (LevelHeadText.isMode(args[0])) {
                s.levelHeadMode(args[0]);
                return;
            }
            s.levelHeadShow();
        }
    }

    private static final class TvsCommand extends Base {
        @Override
        public String getCommandName() {
            return "tvs";
        }

        @Override
        public String getCommandUsage(ICommandSender sender) {
            return "/tvs [status|key <值>]";
        }

        @Override
        public void processCommand(ICommandSender sender, String[] args) {
            CommandService s = service();
            if (args.length == 0 || "status".equals(args[0])) {
                s.status();
                return;
            }
            if ("key".equals(args[0])) {
                if (args.length == 1) {
                    s.status();
                    return;
                }
                StringBuilder sb = new StringBuilder();
                for (int i = 1; i < args.length; i++) {
                    if (sb.length() > 0) {
                        sb.append(' ');
                    }
                    sb.append(args[i]);
                }
                s.key(sb.toString());
                return;
            }
            s.status();
        }
    }
}
