package com.twinkling.bezierTemplate.ui.bukkit.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

import com.twinkling.bezierTemplate.ui.bukkit.DrawerManager;
import com.twinkling.bezierTemplate.ui.bukkit.UserManager;

public class PlayerQuitListener implements Listener {
	@EventHandler
	public void onQuit(PlayerQuitEvent event) {
		UserManager.getInstance().removeUser(event.getPlayer());
		DrawerManager.getInstance().updateState();
	}	
}
