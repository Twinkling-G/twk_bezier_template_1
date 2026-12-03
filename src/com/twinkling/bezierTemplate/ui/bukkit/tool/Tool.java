package com.twinkling.bezierTemplate.ui.bukkit.tool;

import org.bukkit.event.player.PlayerInteractEvent;

public interface Tool {
	public boolean operate(PlayerInteractEvent event);
}
