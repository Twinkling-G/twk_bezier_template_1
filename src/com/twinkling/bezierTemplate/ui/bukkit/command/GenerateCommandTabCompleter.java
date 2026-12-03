package com.twinkling.bezierTemplate.ui.bukkit.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class GenerateCommandTabCompleter implements TabCompleter{
	
	@Override
	public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] argvs) {
		int argvOffset = 0;
		int otherArgvsLen = argvs.length;
		if(otherArgvsLen == 1) {
			return Arrays.asList("?", "axis_offset");
		}else {
			String argv = argvs[argvOffset];
			argvOffset++;
			otherArgvsLen--;
			if(!argv.equals("?")) {
				if(otherArgvsLen == 1) {
					return Arrays.asList("x_offset");
				}else {
					argvOffset++;
					otherArgvsLen--;
					if(otherArgvsLen == 1) {
						return Arrays.asList("y_offset");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("z_offset");
						}else {
							argvOffset++;
							otherArgvsLen--;
							if(otherArgvsLen == 1) {
								return Arrays.asList("blocks_offset");
							}else {
								argvOffset++;
								otherArgvsLen--;
								if(otherArgvsLen == 1) {
									return Arrays.asList("blocks_rate");
								}else {
									argvOffset++;
									otherArgvsLen--;
									if(otherArgvsLen == 1) {
										return Arrays.asList("--b", "--y", "--s", "--l", "--g", "--a", "--r0", "--r1", "--o");
									}else {
										String argv2 = argvs[argvOffset];
										argvOffset++;
										otherArgvsLen--;
										if(otherArgvsLen == 1) {
											if(argv2.indexOf("s") != -1) {
												return Arrays.asList("schematic_path");
											}
										}
									}
								}
							}
						}
					}
				}
			}
		}
		return Collections.emptyList();
	}

}
