package com.twinkling.bezierTemplate.ui.bukkit;

import java.util.Collection;

import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import com.twinkling.math.Vector3D;

public class Drawer extends BukkitRunnable{	

	private Collection<User> users;
	
	
	public Drawer(Collection<User> users) {
		this.users = users;
	}
	
	
	public void setUsers(Collection<User> users) {
		this.users = users;
	}

	@Override
	public void run() {
		for(User user : users) {
			Player player = user.getPlayer();
			for(DrawEntryView drawEntry : user.getDrawEntries()){
				for(Vector3D point : drawEntry.getPoints()) {
					Particle.DustOptions dustOptions = drawEntry.getDustOptions();
					if(dustOptions != null) {
						player.spawnParticle(drawEntry.getParticle(), 
								point.getX(), point.getY(), point.getZ(),
								1, dustOptions);
					}else {
						player.spawnParticle(drawEntry.getParticle(), 
								point.getX(), point.getY(), point.getZ(),
								1, 0, 0, 0, 0);
					}
				}
			}
		}
	}
}
