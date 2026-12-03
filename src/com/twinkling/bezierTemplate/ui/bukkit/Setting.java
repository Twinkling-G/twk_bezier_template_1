package com.twinkling.bezierTemplate.ui.bukkit;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.Plugin;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.bezierTemplate.ui.bukkit.drawable.Bezier;
import com.twinkling.bezierTemplate.ui.bukkit.drawable.Line;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector3D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.util.IOUtils;


public class Setting {
	private static class RGB {
		public int r;
		public int g;
		public int b;
		
		public RGB(int r, int g, int b) {
			this.r = r;
			this.g = g;
			this.b = b;
		}
	}
	
	
	private static Setting instance;
	
	private Plugin plugin;
	
	private int maxHistoryDepth = 32;
	private int drawInterval = 12;
//	private int validVerifiedNumber = 1;
//	private int verifiedNumber = 0;
	private File bzrDirectory;
	private File infoDirectory;
	private File schematicDirectory;

	private Material terminatorBlock = Material.BARRIER;
	private Material penTool = Material.IRON_INGOT;
	private Material movingTool = Material.GOLD_INGOT;
	private Material selectingTool = Material.BRICK;
	private Material markTool = Material.NETHER_BRICK;
	
	private Particle markParticle = Particle.DRAGON_BREATH;
	private int markCycle = 1;
	private RGB markRGB = null;
	
	private Particle focusParticle = Particle.FLAME;
	private int focusCycle = 1;
	private RGB focusRGB = null;
	
	
	private Particle anchorParticle = Particle.DRAGON_BREATH;
	private int anchorCycle = 1;
	private RGB anchorRGB = null;
	
	
	private Particle handle0Particle = Particle.DRAGON_BREATH;
	private int handle0Cycle = 1;
	private RGB handle0RGB = null;
	
	
	private Particle handle1Particle = Particle.DRAGON_BREATH;
	private int handle1Cycle = 1;
	private RGB handle1RGB = null;
	
	
	private Particle handle0LineParticle = Particle.REDSTONE;
	private int handle0LineCycle = 2;
	private double handle0LinePointOffset = 0;
	private double handle0LinePointInterval = 0.5;
	private RGB handle0LineRGB = new RGB(255, 204, 77);
	
	
	private Particle handle1LineParticle = Particle.REDSTONE;
	private int handle1LineCycle = 2;
	private double handle1LinePointOffset = 0;
	private double handle1LinePointInterval = 0.5;
	private RGB handle1LineRGB = new RGB(255, 77, 204);
	
	private Particle bezierParticle = Particle.END_ROD;
	private int bezierCycle = 5;
	private double bezierMaxPointInterval = 1;
	private RGB bezierRGB = null;
	
	
	public static void init(Plugin plugin) {
		if(instance == null) {
			instance = new Setting(plugin);
			instance.loadSetting();
		}
	}
	
	public static Setting getInstance() {
		return instance;
	}

	public void loadSetting() {
		ConsoleCommandSender sender = plugin.getServer().getConsoleSender();
		
		File configFile = new File(plugin.getDataFolder(), "config.yml");
		if(!configFile.exists()) {
			File configParent = configFile.getParentFile();
			if(!configParent.exists()) {
				configParent.mkdirs();
			}
			
			BufferedInputStream input = new BufferedInputStream(
					Setting.class.getResourceAsStream("/config.yml"));
			try {
				BufferedOutputStream output = new BufferedOutputStream(new FileOutputStream(configFile));
				IOUtils.copy(input, output);
			} catch (IOException e) {
				sender.sendMessage(Message.error("failed to create config.yml."));
				return;
			}
		}
		
		YamlConfiguration config = YamlConfiguration.loadConfiguration(configFile);
		
		if(config.isInt("max_history_depth")) {
			int input = config.getInt("max_history_depth");
			if(input >= 0) {
				maxHistoryDepth = input;
			}else {
				sender.sendMessage(Message.warning("max histroy depth must be equal or greater than 0, using "+maxHistoryDepth+" defaultly."));
			}
		}
		
		
		if(config.isInt("draw_interval")) {
			int input = config.getInt("draw_interval");
			if(input > 0) {
				drawInterval = input;
			}else {
				sender.sendMessage(Message.warning("draw interval must be greater than 0, using "+drawInterval+" defaultly."));
			}
		}
		
		if(config.isString("bzr_directory")) {
			String input = config.getString("bzr_directory");
			File dir = new File(input);
			if(dir.exists()) {
				bzrDirectory = dir;
			}else {
				sender.sendMessage(Message.warning("bzr directory isn't existed."));
			}
		}
		
		if(config.isString("info_directory")) {
			String input = config.getString("info_directory");
			File dir = new File(input);
			if(dir.exists()) {
				infoDirectory = dir;
			}else {
				sender.sendMessage(Message.warning("info directory isn't existed."));
			}
		}
		
		if(config.isString("schematic_directory")) {
			String input = config.getString("schematic_directory");
			File dir = new File(input);
			if(dir.exists()) {
				schematicDirectory = dir;
			}else {
				sender.sendMessage(Message.warning("schematic directory isn't existed."));
			}
		}
		
		if(config.isString("terminator_block")) {
			String input = config.getString("terminator_block");
			try {
				terminatorBlock = Material.valueOf(input.toUpperCase());
			}catch(IllegalArgumentException e) {
				sender.sendMessage(Message.warning(input + " isn't a block, using "+terminatorBlock+" as terminator block defaultly."));
			}
		}
		
		if(config.isString("pen_tool")) {
			String input = config.getString("pen_tool");
			try {
				penTool = Material.valueOf(input.toUpperCase());
			}catch(IllegalArgumentException e) {
				sender.sendMessage(Message.warning(input + " isn't an item, using "+penTool+" as pen tool defaultly."));
			}
		}
		
		
		if(config.isString("move_tool")) {
			String input = config.getString("move_tool");
			try {
				movingTool = Material.valueOf(input.toUpperCase());
			}catch(IllegalArgumentException e) {
				sender.sendMessage(Message.warning(input + " isn't an item, using "+movingTool+" as moving tool defaultly."));
			}
		}
		
		if(config.isString("select_tool")) {
			String input = config.getString("select_tool");
			try {
				selectingTool = Material.valueOf(input.toUpperCase());
			}catch(IllegalArgumentException e) {
				sender.sendMessage(Message.warning(input + " isn't an item, using "+selectingTool+" as selecting tool defaultly."));
			}
		}
		
		if(config.isString("mark_tool")) {
			String input = config.getString("mark_tool");
			try {
				markTool = Material.valueOf(input.toUpperCase());
			}catch(IllegalArgumentException e) {
				sender.sendMessage(Message.warning(input + " isn't an item, using "+markTool+" as mark tool defaultly."));
			}
		}
		
		if(config.contains("pattern")) {
			if(config.contains("pattern.mark")) {
				if(config.isString("pattern.mark.particle")) {
					String input = config.getString("pattern.mark.particle");
					try {
						markParticle = Particle.valueOf(input.toUpperCase());
					}catch(IllegalArgumentException e) {
						sender.sendMessage(Message.warning(input + " is an unknown particle, using "+markParticle+" as mark particle defaultly."));
					}
					
				}
				
				if(config.isInt("pattern.mark.cycle")) {
					int input = config.getInt("pattern.mark.cycle");
					if(input > 0) {
						markCycle = input;
					}else {
						sender.sendMessage(Message.warning("cycle must be greater than 0, using "+markCycle+" as cycle of mark particle defaultly."));
					}
				}
				
				RGB rgb = loadColorSetting(config, "pattern.mark");
				markRGB = rgb == null ? markRGB : rgb;
			}
			
			if(config.contains("pattern.focus")) {
				if(config.isString("pattern.focus.particle")) {
					String input = config.getString("pattern.focus.particle");
					try {
						focusParticle = Particle.valueOf(input.toUpperCase());
					}catch(IllegalArgumentException e) {
						sender.sendMessage(Message.warning(input + " is an unknown particle, using "+focusParticle+" as focus particle defaultly."));
					}
					
				}
				
				if(config.isInt("pattern.focus.cycle")) {
					int input = config.getInt("pattern.focus.cycle");
					if(input > 0) {
						focusCycle = input;
					}else {
						sender.sendMessage(Message.warning("cycle must be greater than 0, using "+focusCycle+" as cycle of focus particle defaultly."));
					}
				}
				
				RGB rgb = loadColorSetting(config, "pattern.focus");
				focusRGB = rgb == null ? focusRGB : rgb;
			}
			
			if(config.contains("pattern.anchor")) {
				if(config.isString("pattern.anchor.particle")) {
					String input = config.getString("pattern.anchor.particle");
					try {
						anchorParticle = Particle.valueOf(input.toUpperCase());
					}catch(IllegalArgumentException e) {
						sender.sendMessage(Message.warning(input + " is an unknown particle, using "+anchorParticle+" as anchor particle defaultly."));
					}
				}
				
				if(config.isInt("pattern.anchor.cycle")) {
					int input = config.getInt("pattern.anchor.cycle");
					if(input > 0) {
						anchorCycle = input;
					}else {
						sender.sendMessage(Message.warning("cycle must be greater than 0, using "+anchorCycle+" as cycle of anchor particle defaultly."));
					}
				}
				
				RGB rgb = loadColorSetting(config, "pattern.anchor");
				anchorRGB = rgb == null ? anchorRGB : rgb;
			}
			
			if(config.contains("pattern.handle0")) {
				if(config.isString("pattern.handle0.particle")) {
					String input = config.getString("pattern.handle0.particle");
					try {
						handle0Particle = Particle.valueOf(input.toUpperCase());
					}catch(IllegalArgumentException e) {
						sender.sendMessage(Message.warning(input + " is an unknown particle, using "+handle0Particle+" as handle0 particle defaultly."));
					}
				}
				
				if(config.isInt("pattern.handle0.cycle")) {
					int input = config.getInt("pattern.handle0.cycle");
					if(input > 0) {
						handle0Cycle = input;
					}else {
						sender.sendMessage(Message.warning("cycle must be greater than 0, using "+handle0Cycle+" as cycle of handle0 particle defaultly."));
					}
				}
				
				RGB rgb = loadColorSetting(config, "pattern.handle0");
				handle0RGB = rgb == null ? handle0RGB : rgb;
			}
			
			if(config.contains("pattern.handle1")) {
				if(config.isString("pattern.handle1.particle")) {
					String input = config.getString("pattern.handle1.particle");
					try {
						handle1Particle = Particle.valueOf(input.toUpperCase());
					}catch(IllegalArgumentException e) {
						sender.sendMessage(Message.warning(input + " is an unknown particle, using "+handle1Particle+" as handle1 particle defaultly."));
					}
				}
				
				if(config.isInt("pattern.handle1.cycle")) {
					int input = config.getInt("pattern.handle1.cycle");
					if(input > 0) {
						handle1Cycle = input;
					}else {
						sender.sendMessage(Message.warning("cycle must be greater than 0, using "+handle1Cycle+" as cycle of handle1 particle defaultly."));
					}
				}
				
				RGB rgb = loadColorSetting(config, "pattern.handle1");
				handle1RGB = rgb == null ? handle1RGB : rgb ;
			}
			
			if(config.contains("pattern.handle0_line")) {
				if(config.isString("pattern.handle0_line.particle")) {
					String input = config.getString("pattern.handle0_line.particle");
					try {
						handle0LineParticle = Particle.valueOf(input.toUpperCase());
					}catch(IllegalArgumentException e) {
						sender.sendMessage(Message.warning(input + " is an unknown particle, using "+handle0LineParticle+" as handle0 line particle defaultly."));
					}
				}
				
				if(config.isInt("pattern.handle0_line.cycle")) {
					int input = config.getInt("pattern.handle0_line.cycle");
					if(input > 0) {
						handle0LineCycle = input;
					}else {
						sender.sendMessage(Message.warning("cycle must be greater than 0, using "+handle0LineCycle+" as cycle of handle0 line particle defaultly."));
					}
				}
				
				if(config.isDouble("pattern.handle0_line.point_offset") 
						|| config.isInt("pattern.handle0_line.point_offset")) {
					handle0LinePointOffset = config.getDouble("pattern.handle0_line.point_offset");
				}
				
				if(config.isDouble("pattern.handle0_line.point_interval") 
						|| config.isInt("pattern.handle0_line.point_interval")) {
					double input = config.getDouble("pattern.handle0_line.point_interval");
					if(input > 0) {
						handle0LinePointInterval = input;
					}else {
						sender.sendMessage(Message.warning("point interval must be greater than 0, using "+handle0LinePointInterval+" as interval of handle0 line particle defaultly."));
					}
				}
				
				RGB rgb = loadColorSetting(config, "pattern.handle0_line");
				handle0LineRGB = rgb == null ? handle0LineRGB : rgb;
			}
			
			if(config.contains("pattern.handle1_line")) {
				if(config.isString("pattern.handle1_line.particle")) {
					String input = config.getString("pattern.handle1_line.particle");
					try {
						handle1LineParticle = Particle.valueOf(input.toUpperCase());
					}catch(IllegalArgumentException e) {
						sender.sendMessage(Message.warning(input + " is a unknown particle, using "+handle1LineParticle+" as handle1 line particle defaultly."));
					}
				}
				
				if(config.isInt("pattern.handle1_line.cycle")) {
					int input = config.getInt("pattern.handle1_line.cycle", -1);
					if(input > 0) {
						handle1LineCycle = input;
					}else {
						sender.sendMessage(Message.warning("cycle must be greater than 0, using "+handle1LineCycle+" as cycle of handle1 line particle defaultly."));
					}
				}
				
				if(config.isDouble("pattern.handle1_line.point_offset") 
						|| config.isInt("pattern.handle1_line.point_offset")) {
					handle1LinePointOffset = config.getDouble("pattern.handle1_line.point_offset");
				}
				
				if(config.isDouble("pattern.handle1_line.point_interval")
						||config.isInt("pattern.handle1_line.point_interval")) {
					double input = config.getDouble("pattern.handle1_line.point_interval");
					if(input > 0) {
						handle1LinePointInterval = input;
					}else {
						sender.sendMessage(Message.warning("point interval must be greater than 0, using "+handle1LinePointInterval+" as interval of handle1 line particle defaultly."));
					}
				}
				
				RGB rgb = loadColorSetting(config, "pattern.handle1_line");
				handle1LineRGB = rgb == null ? handle1LineRGB : rgb;
			}
			
			if(config.contains("pattern.bezier")) {
				if(config.isString("pattern.bezier.particle")) {
					String input = config.getString("pattern.bezier.particle");
					try {
						bezierParticle = Particle.valueOf(input.toUpperCase());
					}catch(IllegalArgumentException e) {
						sender.sendMessage(Message.warning(input + " is a unknown particle, using "+bezierParticle+" as bezier particle defaultly."));
					}
				}
				
				if(config.isInt("pattern.bezier.cycle")) {
					int input = config.getInt("pattern.bezier.cycle", -1);
					if(input > 0) {
						bezierCycle = input;
					}else {
						sender.sendMessage(Message.warning("cycle must be greater than 0, using "+bezierCycle+" as cycle of bezier particle defaultly."));
					}
				}
				
				if(config.isDouble("pattern.bezier.max_point_interval")
						||config.isInt("pattern.bezier.max_point_interval")) {
					double input = config.getDouble("pattern.bezier.max_point_interval");
					if(input > 0) {
						bezierMaxPointInterval = input;
					}else {
						sender.sendMessage(Message.warning("max point interval must be greater than 0, using "+bezierMaxPointInterval+" as max interval of bezier particle defaultly."));
					}
				}
				
				RGB rgb = loadColorSetting(config, "pattern.bezier");
				bezierRGB = rgb == null ? bezierRGB : rgb;
			}
		}
		
		sender.sendMessage(Message.message("loading setting is done."));
	}
	
	public Plugin getPlugin() {
		return plugin;
	}
	
	public DrawEntry getMarkDrawEntry(List<Vector3D> points) {
		return getDrawEntry(markParticle, points, markRGB);
	}
	
	public DrawEntry getFocusDrawEntry(List<Vector3D> points) {
		return getDrawEntry(focusParticle, points, focusRGB);
	}
	
	public DrawEntry getAnchorDrawEntry(List<Vector3D> points) {
		return getDrawEntry(anchorParticle, points, anchorRGB);
	}
	
	public DrawEntry getHandle0DrawEntry(List<Vector3D> points) {
		return getDrawEntry(handle0Particle, points, handle0RGB);
	}
	
	public DrawEntry getHandle1DrawEntry(List<Vector3D> points) {
		return getDrawEntry(handle1Particle, points, handle1RGB);
	}
	
	public DrawEntry getHandle0LineDrawEntry(List<Vector3D> points) {
		return getDrawEntry(handle0LineParticle, points, handle0LineRGB);
	}
	
	public DrawEntry getHandle1LineDrawEntry(List<Vector3D> points) {
		return getDrawEntry(handle1LineParticle, points, handle1LineRGB);
	}
	
	public DrawEntry getBezierDrawEntry(List<Vector3D> points) {
		return getDrawEntry(bezierParticle, points, bezierRGB);
	}
	
	public Line getHandle0Line(Vector3D from, Vector3D to) {
		return new Line(from ,to, handle0LinePointOffset, handle0LinePointInterval, handle0LineCycle);
	}
	
	public Line getHandle1Line(Vector3D from, Vector3D to) {
		return new Line(from ,to, handle1LinePointOffset, handle1LinePointInterval, handle1LineCycle);
	}
	
	public Bezier getBezier(Anchor from, Anchor to) throws FloatDivisionException, ImplementionException {
		return new Bezier(from, to, bezierMaxPointInterval, bezierCycle);
	}
	
	public int getMaxHistoryDepth() {
		return maxHistoryDepth;
	}
	
	public File getBzrDirectory() {
		return bzrDirectory;
	}
	
	public File getInfoDirectory() {
		return infoDirectory;
	}
	
	public File getSchematicDirectory() {
		return schematicDirectory;
	}

	public Material getTerminatorBlock() {
		return terminatorBlock;
	}
	
	public Material getPenTool() {
		return penTool;
	}

	public Material getMoveTool() {
		return movingTool;
	}
	
	public Material getSelectTool() {
		return selectingTool;
	}

	public Material getMarkTool() {
		return markTool;
	}

	public int getDrawInterval() {
		return drawInterval;
	}
	
	public int getMarkCycle() {
		return markCycle;
	}
	
	public int getFocusCycle() {
		return focusCycle;
	}
	
	public int getAnchorCycle() {
		return anchorCycle;
	}

	public int getHandle0Cycle() {
		return handle0Cycle;
	}

	public int getHandle1Cycle() {
		return handle1Cycle;
	}
	
	private Setting(Plugin plugin) {
		this.plugin = plugin;
		bzrDirectory = new File(plugin.getDataFolder(), "bzrs");
		infoDirectory = new File(plugin.getDataFolder(), "info");
		schematicDirectory = new File(plugin.getDataFolder(), "schematics");
	}
	
	private DrawEntry getDrawEntry(Particle particle, List<Vector3D> points, RGB rgb) {
		if(rgb != null && particle == Particle.REDSTONE) {
			return DrawEntry.getColoredRedstone(points, rgb.r, rgb.g, rgb.b);
		}else {
			return DrawEntry.getParticle(particle, points);
		}
	}
	
	
	private RGB loadColorSetting(YamlConfiguration config, String path) {
		ConsoleCommandSender sender = plugin.getServer().getConsoleSender();
		int r = 0;
		int g = 0;
		int b = 0;
		String pathOfColor = path + ".color";
		if(config.contains(pathOfColor)) {
			String pathOfR = pathOfColor + ".r";
			if(config.isInt(pathOfR)) {
				int input = config.getInt(pathOfR);
				if(input >= 0 && input < 256) {
					r = input;
				}else {
					sender.sendMessage(Message.warning("invalid r value for "+path+"."));
				}
			}
			
			String pathOfG = pathOfColor + ".g";
			if(config.isInt(pathOfG)) {
				int input = config.getInt(pathOfG);
				if(input >= 0 && input < 256) {
					g = input;
				}else {
					sender.sendMessage(Message.warning("invalid g value for "+path+"."));
				}
			}
			
			String pathOfB = pathOfColor + ".b";
			if(config.isInt(pathOfB)) {
				int input = config.getInt(pathOfB);
				if(input >= 0 && input < 256) {
					b = input;
				}else {
					sender.sendMessage(Message.warning("invalid b value for "+path+"."));
				}
			}
		}
		return new RGB(r, g, b);
	}
}
