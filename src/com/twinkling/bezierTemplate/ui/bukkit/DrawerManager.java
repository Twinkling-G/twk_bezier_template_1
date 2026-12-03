package com.twinkling.bezierTemplate.ui.bukkit;

import java.util.ArrayList;
import java.util.Collection;

import org.bukkit.plugin.Plugin;

public class DrawerManager {	
	private static DrawerManager instance;
	
	private Plugin plugin; 
	private Drawer drawer;
	
	public static void init() {
		if(instance == null) {
			instance = new DrawerManager(Setting.getInstance().getPlugin());
		}
	}
	
	public static DrawerManager getInstance() {
		return instance;
	}
	
	private DrawerManager(Plugin plugin) {
		this.plugin = plugin;
	}

	public boolean updateState() {
		Collection<User> users = new ArrayList<>();
		for(User user : UserManager.getInstance().getUsers()) {
			if(user.inNeed()) {
				users.add(user);
			}
		}
		
		if(users.size() > 0) {
			start(users);	
		}else{
			stop();
		}
		return drawer != null;
	}
	
	public void start(Collection<User> users) {
		if(drawer != null) { 
			drawer.setUsers(users);
			return;
		}
		drawer = new Drawer(users);
		drawer.runTaskTimer(plugin, 0, Setting.getInstance().getDrawInterval());
		plugin.getServer().getConsoleSender().sendMessage(Message.message("drawer started.")); 
	}
	
	public void stop() {
		if(drawer == null) return;
		drawer.cancel();
		plugin.getServer().getConsoleSender().sendMessage(Message.message("drawer stoped."));
		drawer = null;
	}
}
