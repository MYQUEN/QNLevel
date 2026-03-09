package org.quen.qnlevel;

import me.clip.placeholderapi.PlaceholderAPI;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import org.quen.qnlevel.manager.PlayerManager;
import org.quen.qnlevel.object.LevelObject;
import org.quen.qnlevel.object.PlayerObject;
import org.quen.qnlevel.util.MessageUtil;

import java.util.ArrayList;
import java.util.List;

public class Commands implements CommandExecutor, TabExecutor {
    @Override
    public boolean onCommand(CommandSender commandSender, Command command, String s, String[] strings) {
        if (commandSender instanceof Player) {
            Player player = (Player) commandSender;
            if (strings.length == 0) {
                player.sendMessage("/Level help  #帮助");
                player.sendMessage("/Level reload  #重载插件");
                player.sendMessage("/Level level <等级uuid> <add,take,set> <1,2,3> <player>  #等级设置");
                player.sendMessage("/Level exp <等级uuid> <add,take,set> <1,2,3> <player>  #等级设置");
                player.sendMessage("----------------------------------");
                player.sendMessage("%level_level_<等级的uuid>%  #变量组");
                player.sendMessage("%level_levelMax_<等级的uuid>%  #变量组");
                player.sendMessage("%level_exp_<等级的uuid>%  #变量组");
                player.sendMessage("%level_expMax_<等级的uuid>%  #变量组");
                player.sendMessage("%level_expPercentage_<等级的uuid>%  #变量组");
                player.sendMessage("%level_permission_<等级的uuid>%  #变量组");
                player.sendMessage("%level_title_<等级的uuid>%  #变量组");
                player.sendMessage("----------------------------------");
                player.sendMessage("ll_<等级的uuid> 1 1");
                player.sendMessage("----------------------------------");
                player.sendMessage("指令建议用tab补全");
                return true;
            }
            if (strings.length == 1) {
                if (strings[0].equalsIgnoreCase("reload")) {
                    Config.reload();
                    if (Config.message.getBoolean("shield")) {
                        MessageUtil.sendRawMessage(player, Config.message.getString("reload"));
                    }
                    return true;
                }
                if (strings[0].equalsIgnoreCase("help")) {
                    player.sendMessage("/Exchange help  #帮助");
                    player.sendMessage("/Exchange reload  #重载插件");
                    player.sendMessage("/Exchange open <货架uuid>  #打开货架gui");
                    player.sendMessage("/Exchange exchange <货架uuid>  #打开gui");
                    player.sendMessage("----------------------------------");
                    player.sendMessage("%Exchange_exchangeVariableGroups%  #变量组/这个用于给龙核更新全部变量用的");
                    player.sendMessage("%Exchange_<货架uuid>_<货品的key>%  #变量组/这个用于给龙核更新全部变量用的");
                    player.sendMessage("----------------------------------");
                    player.sendMessage("指令建议用tab补全");
                    return true;
                }
            }
        } else {
            if (strings.length == 0) {
                System.out.println("/Level help  #帮助");
                System.out.println("/Level reload  #重载插件");
                System.out.println("/Level level <等级uuid> <add,take,set> <1,2,3> <player>  #等级设置");
                System.out.println("/Level exp <等级uuid> <add,take,set> <1,2,3> <player>  #等级设置");
                System.out.println("----------------------------------");
                System.out.println("%level_level_<等级的uuid>%  #变量组");
                System.out.println("%level_levelMax_<等级的uuid>%  #变量组");
                System.out.println("%level_exp_<等级的uuid>%  #变量组");
                System.out.println("%level_expMax_<等级的uuid>%  #变量组");
                System.out.println("%level_expPercentage_<等级的uuid>%  #变量组");
                System.out.println("%level_permission_<等级的uuid>%  #变量组");
                System.out.println("%level_title_<等级的uuid>%  #变量组");
                System.out.println("----------------------------------");
                System.out.println("ll_<等级的uuid> 1 1");
                System.out.println("----------------------------------");
                System.out.println("指令建议用tab补全");
                return true;
            }
            if (strings.length == 1) {
                if (strings[0].equalsIgnoreCase("reload")) {
                    Config.reload();
                    if (Config.message.getBoolean("shield")) {
                        MessageUtil.sendRawMessage(null, Config.message.getString("reload"));
                    }
                    return true;
                }
                if (strings[0].equalsIgnoreCase("help")) {
                    System.out.println("/Level help  #帮助");
                    System.out.println("/Level reload  #重载插件");
                    System.out.println("/Level level <等级uuid> <add,take,set> <1,2,3> <player>  #等级设置");
                    System.out.println("/Level exp <等级uuid> <add,take,set> <1,2,3> <player>  #等级设置");
                    System.out.println("----------------------------------");
                    System.out.println("%level_level_<等级的uuid>%  #变量组");
                    System.out.println("%level_levelMax_<等级的uuid>%  #变量组");
                    System.out.println("%level_exp_<等级的uuid>%  #变量组");
                    System.out.println("%level_expMax_<等级的uuid>%  #变量组");
                    System.out.println("%level_expPercentage_<等级的uuid>%  #变量组");
                    System.out.println("%level_permission_<等级的uuid>%  #变量组");
                    System.out.println("%level_title_<等级的uuid>%  #变量组");
                    System.out.println("----------------------------------");
                    System.out.println("ll_<等级的uuid> 1 1");
                    System.out.println("----------------------------------");
                    System.out.println("指令建议用tab补全");
                    return true;
                }
            }
        }
        if (strings.length == 5) {
            Player player = QNLevel.main.getServer().getPlayer(strings[4]);
            if (player == null) {
                if (Config.message.getBoolean("shield")) {
                    MessageUtil.sendRawMessage(null, Config.message.getString("nullPlayer").replace("<v>", strings[4]));
                }
                return true;
            }
            String playerUuid = player.getUniqueId().toString();
            PlayerObject playerObject = PlayerManager.getPlayerObject(playerUuid);
            LevelObject levelObject = playerObject.getLevelObjectMap().get(strings[1]);
            if (levelObject == null) {
                if (Config.message.getBoolean("shield")) {
                    MessageUtil.sendRawMessage(player, Config.message.getString("thereIsNoRank").replace("<v>", strings[1]));
                }
                return true;
            }
            if (strings[0].equalsIgnoreCase("level")) {
                if (strings[2].equalsIgnoreCase("add")) {
                    try {
                        levelObject.setLevel(levelObject.getLevel() + Integer.parseInt(strings[3]));
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("level.add").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                            MessageUtil.sendRawMessage(null, Config.message.getString("level.add").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                        }
                    } catch (NumberFormatException e) {
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("numberFormatException"));
                            MessageUtil.sendRawMessage(null, Config.message.getString("numberFormatException"));
                        }
                    }
                    return true;
                }
                if (strings[2].equalsIgnoreCase("set")) {
                    try {
                        levelObject.setLevel(Integer.parseInt(strings[3]));
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("level.set").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                            MessageUtil.sendRawMessage(null, Config.message.getString("level.set").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                        }
                    } catch (NumberFormatException e) {
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("numberFormatException"));
                            MessageUtil.sendRawMessage(null, Config.message.getString("numberFormatException"));
                        }
                    }
                    return true;
                }
                if (strings[2].equalsIgnoreCase("take")) {
                    try {
                        levelObject.setLevel(levelObject.getLevel() - Integer.parseInt(strings[3]));
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("level.take").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                            MessageUtil.sendRawMessage(null, Config.message.getString("level.take").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                        }
                    } catch (NumberFormatException e) {
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("numberFormatException"));
                            MessageUtil.sendRawMessage(null, Config.message.getString("numberFormatException"));
                        }
                    }
                    return true;
                }
            }
            if (strings[0].equalsIgnoreCase("exp")) {
                if (strings[2].equalsIgnoreCase("add")) {
                    try {
                        levelObject.setExp(levelObject.getExp() + Double.parseDouble(strings[3]) + ((Double.parseDouble(PlaceholderAPI.setPlaceholders(player, Config.grade.get(strings[1]).getString("bonus"))) / 100) * Double.parseDouble(strings[3])));
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("exp.add").replace("<v>", strings[1]).replace("<v1>", String.valueOf((Double.parseDouble(strings[3]) + ((Double.parseDouble(PlaceholderAPI.setPlaceholders(player, Config.grade.get(strings[1]).getString("bonus"))) / 100) * Double.parseDouble(strings[3]))))));
                            MessageUtil.sendRawMessage(null, Config.message.getString("exp.add").replace("<v>", strings[1]).replace("<v1>", String.valueOf((Double.parseDouble(strings[3]) + ((Double.parseDouble(PlaceholderAPI.setPlaceholders(player, Config.grade.get(strings[1]).getString("bonus"))) / 100) * Double.parseDouble(strings[3]))))));
                        }
                    } catch (NumberFormatException e) {
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("numberFormatException"));
                            MessageUtil.sendRawMessage(null, Config.message.getString("numberFormatException"));
                        }
                    }
                    return true;
                }
                if (strings[2].equalsIgnoreCase("set")) {
                    try {
                        levelObject.setExp(Double.parseDouble(strings[3]));
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("exp.set").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                            MessageUtil.sendRawMessage(null, Config.message.getString("exp.set").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                        }
                    } catch (NumberFormatException e) {
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("numberFormatException"));
                            MessageUtil.sendRawMessage(null, Config.message.getString("numberFormatException"));
                        }
                    }
                    return true;
                }
                if (strings[2].equalsIgnoreCase("take")) {
                    try {
                        levelObject.setExp(levelObject.getExp() - Double.parseDouble(strings[3]));
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("exp.take").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                            MessageUtil.sendRawMessage(null, Config.message.getString("exp.take").replace("<v>", strings[1]).replace("<v1>", strings[3]));
                        }
                    } catch (NumberFormatException e) {
                        if (Config.message.getBoolean("shield")) {
                            MessageUtil.sendRawMessage(player, Config.message.getString("numberFormatException"));
                            MessageUtil.sendRawMessage(null, Config.message.getString("numberFormatException"));
                        }
                    }
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public List<String> onTabComplete(CommandSender commandSender, Command command, String s, String[] strings) {
        List<String> list = new ArrayList<>();
        if (strings.length == 1) {
            list.add("reload");
            list.add("help");
            list.add("level");
            list.add("exp");
        }
        if (strings.length == 2) {
            if (strings[0].equalsIgnoreCase("level") || strings[0].equalsIgnoreCase("exp")) {
                list.addAll(Config.grade.keySet());
            }
        }
        if (strings.length == 3) {
            if (strings[0].equalsIgnoreCase("level") || strings[0].equalsIgnoreCase("exp")) {
                list.add("add");
                list.add("set");
                list.add("take");
            }
        }
        if (strings.length == 4) {
            if (strings[0].equalsIgnoreCase("level") || strings[0].equalsIgnoreCase("exp")) {
                if (strings[2].equalsIgnoreCase("add") || strings[2].equalsIgnoreCase("set") || strings[2].equalsIgnoreCase("take")) {
                    list.add("1");
                    list.add("2");
                    list.add("3");
                }
            }
        }
        if (strings.length == 5) {
            for (Player player : QNLevel.main.getServer().getOnlinePlayers()) {
                list.add(player.getName());
            }
        }
        return pick(list, strings);
    }

    public List<String> pick(List<String> lists, String[] exists) {
        List<String> list = new ArrayList<>();
        if (!exists[exists.length - 1].isEmpty()) {
            for (String s : lists) {
                if (s.startsWith(exists[exists.length - 1])) {
                    list.add(s);
                }
            }
            return list;
        }
        return lists;
    }
}
