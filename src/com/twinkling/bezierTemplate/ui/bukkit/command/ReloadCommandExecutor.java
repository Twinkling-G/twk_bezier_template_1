package com.twinkling.bezierTemplate.ui.bukkit.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;

import com.twinkling.bezierTemplate.ui.bukkit.Message;
import com.twinkling.bezierTemplate.ui.bukkit.Setting;

public class ReloadCommandExecutor implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] argvs) {
		if (!(sender instanceof ConsoleCommandSender)) {
			sender.sendMessage(Message.error("this is a console command."));
			return true;
		}
		Setting.getInstance().loadSetting();
		return true;
	}

}
