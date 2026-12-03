package com.twinkling.bezierTemplate.ui.bukkit.command;

import java.util.Collections;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class ReloadCommandTabCompleter  implements TabCompleter{

	@Override
	public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] argvs) {
		// TODO Auto-generated method stub
		return Collections.emptyList();
	}

}
