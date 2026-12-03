package com.twinkling.bezierTemplate.ui.bukkit.command;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class OperationCommandTabCompleter  implements TabCompleter{
	
	@Override
	public List<String> onTabComplete(CommandSender sender, Command cmd, String label, String[] argvs) {
		int argvOffset = 0;
		int otherArgvsLen = argvs.length;
		if(otherArgvsLen == 1) {
			return Arrays.asList("?", "snapg", "dsnapg", "snapp", "dsnapp", "offset", "mark", "er",
					"add", "cut", "pull", "stch", "rev", "clr", "sel", "sel+", "sel-", "revsel", "selall", "clrsel",
					"mv", "mvto", "shf", "rm", "rmd", "undo", "redo", "clrhis", "rotate", "scale", "imp", "exp",
					"bzrls", "helix", "info");
		}else {
			String argv = argvs[argvOffset];
			argvOffset++;
			otherArgvsLen--;
			if(!argv.equalsIgnoreCase("?")) {
				if (argv.equalsIgnoreCase("offset")) {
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
							}
						}
					}
				} else if (argv.equalsIgnoreCase("stch")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("[stretch_ratio]");
					}
				} else if (argv.equalsIgnoreCase("sel")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("index", "from..to", "from..", "..to", "..");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("handle_type");
						}
					}
				} else if (argv.equalsIgnoreCase("sel+")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("index", "from..to", "from..", "..to", "..");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("handle_type");
						}
					}
				} else if (argv.equalsIgnoreCase("sel-")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("index", "from..to", "from..", "..to", "..");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("handle_type");
						}
					}
				} else if (argv.equalsIgnoreCase("mv")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("distance");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("u", "d", "e", "s", "w", "n", "b");
						}
					}
				} else if (argv.equalsIgnoreCase("shf")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("x_displacement");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("y_displacement");
						}else {
							argvOffset++;
							otherArgvsLen--;
							if(otherArgvsLen == 1) {
								return Arrays.asList("z_displacement");
							}
						}
					}
				} else if (argv.equalsIgnoreCase("rmd")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("index", "from..to", "from..", "..to", "..");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("handle_type");
						}
					}
				} else if (argv.equalsIgnoreCase("undo")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("step");
					}
				} else if (argv.equalsIgnoreCase("redo")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("step");
					}
				} else if (argv.equalsIgnoreCase("rotate")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("degree");
					}
				} else if (argv.equalsIgnoreCase("scale")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("x_scale");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("y_scale");
						}else {
							argvOffset++;
							otherArgvsLen--;
							if(otherArgvsLen == 1) {
								return Arrays.asList("z_scale");
							}
						}
					}
				} else if (argv.equalsIgnoreCase("imp")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("bzr_file_path");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("--a");
						}
					}
				} else if (argv.equalsIgnoreCase("exp")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("bzr_file_path");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("--t");
						}
					}
				} else if (argv.equalsIgnoreCase("helix")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("x_radius");
					}else {
						argvOffset++;
						otherArgvsLen--;
						if(otherArgvsLen == 1) {
							return Arrays.asList("z_radius");
						}else {
							argvOffset++;
							otherArgvsLen--;
							if(otherArgvsLen == 1) {
								return Arrays.asList("height");
							}else {
								argvOffset++;
								otherArgvsLen--;
								if(otherArgvsLen == 1) {
									return Arrays.asList("repeat_count");
								}else {
									argvOffset++;
									otherArgvsLen--;
									if(otherArgvsLen == 1) {
										return Arrays.asList("coefficient");
									}else {
										argvOffset++;
										otherArgvsLen--;
										if(otherArgvsLen == 1) {
											return Arrays.asList("--n");
										}
									}
								}
							}
						}
					}
				} else if (argv.equalsIgnoreCase("info")) {
					if(otherArgvsLen == 1) {
						return Arrays.asList("info_file_path");
					}
				} 
			}
		}
		return Collections.emptyList();
	}

}
