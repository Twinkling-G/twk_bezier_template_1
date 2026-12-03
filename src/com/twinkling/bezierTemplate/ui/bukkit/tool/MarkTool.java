package com.twinkling.bezierTemplate.ui.bukkit.tool;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

import com.twinkling.bezierTemplate.ui.bukkit.Setting;
import com.twinkling.bezierTemplate.ui.bukkit.User;
import com.twinkling.bezierTemplate.ui.bukkit.UserBezierOperation;
import com.twinkling.bezierTemplate.ui.bukkit.UserManager;
import com.twinkling.math.Vector3D;

public class MarkTool implements Tool {
	@Override
	public boolean operate(PlayerInteractEvent event) {
		if(event.getHand() != EquipmentSlot.HAND) return false;
		Action action = event.getAction();
		if(action.equals(Action.LEFT_CLICK_BLOCK)){
			Player player = event.getPlayer();
			Material material = player.getInventory().getItemInMainHand().getType();
			if(material.equals(Setting.getInstance().getMarkTool())) {
				Location location = event.getClickedBlock().getLocation();
				User user = UserManager.getInstance().getUser(player);
				UserBezierOperation.removeOne(user, new Vector3D(location.getX() + 0.5, location.getY() + 0.5, location.getZ() + 0.5));
				return true;
			}
		}else if(action.equals(Action.RIGHT_CLICK_BLOCK) || action.equals(Action.RIGHT_CLICK_AIR)) {
			Player player = event.getPlayer();
			Material material = player.getInventory().getItemInMainHand().getType();
			if(material.equals(Setting.getInstance().getMarkTool())) {
				Location location = event.getClickedBlock().getLocation();
				User user = UserManager.getInstance().getUser(player);
				UserBezierOperation.markUp(user, new Vector3D(location.getX() + 0.5, location.getY() + 0.5, location.getZ() + 0.5));
				return true;
			}
		}
		return false;
	}

}
