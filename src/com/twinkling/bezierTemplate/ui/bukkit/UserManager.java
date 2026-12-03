package com.twinkling.bezierTemplate.ui.bukkit;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.bukkit.entity.Player;

public class UserManager {
	private static UserManager instance;
	
	private Map<UUID, User> users = new HashMap<>();
	
	
	public static UserManager getInstance() {
		if(instance == null) {
			instance = new UserManager();
		}
		return instance;
	}
	
	public User getUser(Player player) {
		UUID uuid = player.getUniqueId();
		User user = users.get(uuid);
		if(user == null) {
			user = new User(player);
			users.put(uuid, user);
		}
		return user;
	}
	
	public void removeUser(Player player) {
		users.remove(player.getUniqueId());
	}
	
	public int getUserCount() {
		return users.size();
	}

	public Collection<User> getUsers() {
		return Collections.unmodifiableCollection(users.values());
	}
	
	private UserManager() {
		
	}
}
