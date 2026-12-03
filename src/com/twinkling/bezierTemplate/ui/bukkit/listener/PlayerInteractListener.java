package com.twinkling.bezierTemplate.ui.bukkit.listener;

import java.util.List;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;

import com.twinkling.bezierTemplate.ui.bukkit.DrawerManager;
import com.twinkling.bezierTemplate.ui.bukkit.tool.Tool;

public class PlayerInteractListener implements Listener{
	private List<Tool> tools;
	
	public PlayerInteractListener(List<Tool> tools) {
		this.tools = tools;
	}

	
	@EventHandler
	public void onInteract(PlayerInteractEvent event) {
		for(Tool tool : tools) {
			if(tool.operate(event)) { 
				DrawerManager.getInstance().updateState();
				event.setCancelled(true);
				break;
			}
		}
	}	
}
