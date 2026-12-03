package com.twinkling.bezierTemplate.ui.bukkit;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.twinkling.bezierTemplate.ui.bukkit.command.OperationCommandExecutor;
import com.twinkling.bezierTemplate.ui.bukkit.command.OperationCommandTabCompleter;
import com.twinkling.bezierTemplate.ui.bukkit.command.ReloadCommandExecutor;
import com.twinkling.bezierTemplate.ui.bukkit.command.ReloadCommandTabCompleter;
import com.twinkling.bezierTemplate.ui.bukkit.command.GenerateCommandExecutor;
import com.twinkling.bezierTemplate.ui.bukkit.command.GenerateCommandTabCompleter;
import com.twinkling.bezierTemplate.ui.bukkit.listener.PlayerInteractListener;
import com.twinkling.bezierTemplate.ui.bukkit.listener.PlayerQuitListener;
import com.twinkling.bezierTemplate.ui.bukkit.tool.PenTool;
import com.twinkling.bezierTemplate.ui.bukkit.tool.SelectingTool;
import com.twinkling.bezierTemplate.ui.bukkit.tool.Tool;
import com.twinkling.bezierTemplate.ui.bukkit.tool.MarkTool;
import com.twinkling.bezierTemplate.ui.bukkit.tool.movingTool;

public class Main extends JavaPlugin{
	@Override	
	public void onEnable(){
		getLogger().info("loading TwkBezierTemplate...(by Twinkling)");
		Setting.init(this);
		DrawerManager.init();
		WorldEditPlugin worldEditPlugin = (WorldEditPlugin)getServer().getPluginManager().getPlugin("WorldEdit");
		List<Tool> tools = new ArrayList<>(); 
		tools.add(new PenTool());
		tools.add(new SelectingTool());
		tools.add(new movingTool());
		tools.add(new MarkTool());
			
		PluginManager pluginManager = Bukkit.getPluginManager();
		pluginManager.registerEvents(new PlayerQuitListener(), this);
		pluginManager.registerEvents(new PlayerInteractListener(tools), this);
		
		Bukkit.getPluginCommand("bt").setExecutor(new OperationCommandExecutor());
		Bukkit.getPluginCommand("bt").setTabCompleter(new OperationCommandTabCompleter());
		Bukkit.getPluginCommand("btGene").setExecutor(new GenerateCommandExecutor(worldEditPlugin));
		Bukkit.getPluginCommand("btGene").setTabCompleter(new GenerateCommandTabCompleter());
		Bukkit.getPluginCommand("btReload").setExecutor(new ReloadCommandExecutor());
		Bukkit.getPluginCommand("btReload").setTabCompleter(new ReloadCommandTabCompleter());
	}
}
