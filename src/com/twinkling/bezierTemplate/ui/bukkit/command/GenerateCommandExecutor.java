package com.twinkling.bezierTemplate.ui.bukkit.command;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.LocalSession;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.bukkit.WorldEditPlugin;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.function.mask.AbstractExtentMask;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.block.BlockState;
import com.twinkling.bezierTemplate.BezierTemplateRaster;
import com.twinkling.bezierTemplate.BezierTemplateRasterBuilder;
import com.twinkling.bezierTemplate.BezierTemplateRasterDirectorHelper;
import com.twinkling.bezierTemplate.ExampleReader;
import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.bezierTemplate.bezier.BezierBuilder;
import com.twinkling.bezierTemplate.ui.bukkit.Message;
import com.twinkling.bezierTemplate.ui.bukkit.Setting;
import com.twinkling.bezierTemplate.ui.bukkit.User;
import com.twinkling.bezierTemplate.ui.bukkit.UserManager;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector3D;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;
import com.twinkling.worldedit.OutputBlockContainer;
import com.twinkling.worldedit.SchemSaver;
import com.twinkling.worldedit.EditSessionOutputBlockContainer;

public class GenerateCommandExecutor implements CommandExecutor {
	private static final String USAGE;

	static{
		String usage = "§6usage : btGene [$(axis_offset)]";
		usage += " <[$(x_offset)] <[$(y_offset)] <[$(z_offset)]";
		usage += " <[$(blocks_offset)] <[$(blocks_rate)]";
		usage += " [--$(flags)] {$(schematic_path)}\n";
		usage += "flags :\n";
		usage += "    b  : use big endian order.\n";
		usage += "    y  : disable asynchronous template.\n";
		usage += "    s  : save as schematic.\n";
		usage += "    l  : use outline mode.\n";
		usage += "    g  : do not generate in the world.\n";
		usage += "    a  : remove air.\n";
		usage += "    r0 : let blocks rate matches height of anchors\n";
		usage += "    r1 : let blocks rate matches length of curve.\n";
		usage += "    o  : show generating log.\n";
		USAGE = usage;
	}
	
	private WorldEditPlugin worldEditPlugin;
	
	public GenerateCommandExecutor(WorldEditPlugin worldEditPlugin) {
		this.worldEditPlugin = worldEditPlugin;
	}

	@Override
	public boolean onCommand(CommandSender sender, Command cmd, String label, String[] argvs) {
		if (!(sender instanceof Player)) {
			sender.sendMessage(Message.error("this is a player command."));
			return true;
		}

		Player player = (Player) sender;

		int argvOffset = 0;
		int otherArgvsLen = argvs.length;
		if (otherArgvsLen > 0) {
			if (argvs[argvOffset].equals("?")) {
				sender.sendMessage(Message.message(USAGE));
				return true;
			}
		}

		User user = UserManager.getInstance().getUser(player);
		BezierBuilder bezierBuidler = user.getBezierBuilder();
		List<Anchor> anchors = bezierBuidler.getAnchors();
		int anchorCount = anchors.size();
		if (anchorCount < 2) {
			sender.sendMessage(Message.error("too few anchors."));
			return true;
		}

		LocalSession localSession = worldEditPlugin.getSession(player);
		ClipboardHolder clipboardHolder;
		try {
			clipboardHolder = localSession.getClipboard();
		} catch (Exception e) {
			sender.sendMessage(Message.error("clipboard is empty, make a template first."));
			return true;
		}
		Clipboard clipboard = clipboardHolder.getClipboard();

		double axisOffset = 0;
		double blocksOffset = 0;
		double blocksRate = 1;
		double originXOffset = 0;
		double originYOffset = 0;
		double originZOffset = 0;
		boolean bigEndian = false;
		boolean asynchronous = true;
		boolean saveSchematic = false;
		boolean lineMode = false;
		boolean generateInWorld = true;
		boolean removeAir = false;
		boolean blocksRateMatchHeight = false;
		boolean blocksRateMatchLength = false;
		boolean showLog = false;
		SchemSaver blocksSaver = null;
		String schematicPath = null;
		EditSession editSession = null;

		if (otherArgvsLen > 0) {
			try {
				axisOffset = Double.parseDouble(argvs[argvOffset]);
				argvOffset++;
				otherArgvsLen--;
			} catch (NumberFormatException e) {

			}
		}

		if (otherArgvsLen > 0) {
			try {
				originXOffset = Double.parseDouble(argvs[argvOffset]);
				argvOffset++;
				otherArgvsLen--;
			} catch (NumberFormatException e) {

			}
		}

		if (otherArgvsLen > 0) {
			try {
				originYOffset = Double.parseDouble(argvs[argvOffset]);
				argvOffset++;
				otherArgvsLen--;
			} catch (NumberFormatException e) {

			}
		}

		if (otherArgvsLen > 0) {
			try {
				originZOffset = Double.parseDouble(argvs[argvOffset]);
				argvOffset++;
				otherArgvsLen--;
			} catch (NumberFormatException e) {

			}
		}

		if (otherArgvsLen > 0) {
			try {
				blocksOffset = Double.parseDouble(argvs[argvOffset]);
				argvOffset++;
				otherArgvsLen--;
			} catch (NumberFormatException e) {

			}
		}

		if (otherArgvsLen > 0) {
			try {
				blocksRate = Double.parseDouble(argvs[argvOffset]);
				argvOffset++;
				otherArgvsLen--;
			} catch (NumberFormatException e) {

			}
		}

		if (otherArgvsLen > 0) {
			String argv = argvs[argvOffset];
			if (argv.substring(0, 2).equals("--")) {
				if (argv.indexOf("b") != -1) {
					bigEndian = true;
				}
				if (argv.indexOf("y") != -1) {
					asynchronous = false;
				}
				if (argv.indexOf("s") != -1) {
					saveSchematic = true;
				}
				if (argv.indexOf("l") != -1) {
					lineMode = true;
				}
				if (argv.indexOf("g") != -1) {
					generateInWorld = false;
				}
				if (argv.indexOf("a") != -1) {
					removeAir = true;
				}
				if (argv.indexOf("r0") != -1) {
					blocksRateMatchHeight = true;
				}
				if (argv.indexOf("r1") != -1) {
					blocksRateMatchLength = true;
				}
				if (argv.indexOf("o") != -1) {
					showLog = true;
				}
				argvOffset++;
				otherArgvsLen--;
			}
		}

		if (saveSchematic) {
			if (otherArgvsLen > 0) {
				schematicPath = argvs[argvOffset] + ".schematic";
				blocksSaver = new SchemSaver();
				argvOffset++;
				otherArgvsLen--;
			} else {
				sender.sendMessage(Message.error("schematic file must be specified."));
				return true;
			}
		}
		
		ExampleReader exampleReader = new ExampleReader(clipboard, bigEndian, removeAir, asynchronous,
				BukkitAdapter.asBlockType(Setting.getInstance().getTerminatorBlock()));
		int xSize = exampleReader.getXSize();
		int ySize = exampleReader.getYSize();

		double[][] blocksOffsetMatrix = new double[ySize][];
		for (int y = 0; y < ySize; y++) {
			blocksOffsetMatrix[y] = new double[xSize];
		}

		List<OutputBlockContainer> outputBlockContainers = new ArrayList<>();
		if (generateInWorld) {
			editSession = worldEditPlugin.createEditSession(player);
			Mask mask = localSession.getMask();
			if (mask != null) {
				if (mask instanceof AbstractExtentMask) {
					((AbstractExtentMask) mask).setExtent(editSession);
				}
				editSession.setMask(mask);
			}
			outputBlockContainers.add(new EditSessionOutputBlockContainer(editSession));
		}
		if (saveSchematic) {
			outputBlockContainers.add(blocksSaver);
		}
		
		BezierTemplateRasterBuilder rasterBuidler = new BezierTemplateRasterBuilder();
		rasterBuidler.setOutputBlockContainers(outputBlockContainers);
		rasterBuidler.setRemoveAir(removeAir);
		rasterBuidler.setLineMode(lineMode);

		int bezierCount = anchorCount - 1;
		long beginTime = new Date().getTime();
		double reqBlocksOffset = blocksOffset;
		
		BezierTemplateRasterDirectorHelper directorHelper = new BezierTemplateRasterDirectorHelper(
				bezierBuidler.getOrigin(), anchors);
		for (int i = 0; i < bezierCount; i++) {
			try {
				directorHelper.direct(i);
			} catch (ImplementionException e) {
				sender.sendMessage(Message.error("an error has occurred while generating : " + e));
				return true;
			}

			LengthMeasurer lengthMeasurer = directorHelper.getLengthMeasurer();
			Vector3D bezierOrigin = directorHelper.getBezierOrigin();
			double height = directorHelper.getHeight();
			if (blocksRateMatchHeight) {//按照该情况下的要求设置blocksOffset变量和blocksRate变量，否则保留之前的值
				blocksRate = height;
				double bezierOriginY = bezierOrigin.getY();
				blocksOffset = bezierOriginY - Math.floor(bezierOriginY);
			}
			rasterBuidler.setParameterCurve(directorHelper.getParameterCurve(), directorHelper.getDerCurve());
			rasterBuidler.setDisplacementMeasurer(directorHelper.getDisplacementMeasurer());
			rasterBuidler.setLengthMeasurer(lengthMeasurer);
			rasterBuidler.setHeight(height);

			for (int y = 0; y < ySize; y++) {
				rasterBuidler.setOrigin(bezierOrigin.add(originXOffset, originYOffset + y, originZOffset));
				for (int x = 0; x < xSize; x++) {
					List<BlockState> blocks = exampleReader.getBlocks(x, y);
					int blocksLength = blocks.size();
					if (blocksLength == 0)
						continue;
					double curveLength;
					try {
						curveLength = lengthMeasurer.getLength(1);
					} catch (ImplementionException e) {
						sender.sendMessage(Message.error("an error has occurred while generating : " + e));
						return true;
					}

					if (blocksRateMatchLength) {//按照该情况下的要求设置blocksRate变量，否则保留之前的blocksRate值
						blocksRate = curveLength / blocksLength;
					}
					rasterBuidler.setBlocksRate(blocksRate);

					if (!blocksRateMatchHeight) {//按照该情况下的要求设置blocksOffset变量，否则保留之前的blocksOffste值
						if (i == 0 || !Double.isFinite(blocksOffsetMatrix[y][x])) {
							//计算偏移量为blocksOffset格对应的偏移参数
							blocksOffsetMatrix[y][x] = reqBlocksOffset * blocksRate / curveLength;
							if (!Double.isFinite(blocksOffsetMatrix[y][x])) continue;
						}
						blocksOffset = blocksOffsetMatrix[y][x];
					}
					
					rasterBuidler.setBlocksOffset(blocksOffset);
					rasterBuidler.setBlocks(blocks);
					BezierTemplateRaster raster = rasterBuidler.build();
					
					if (showLog) {
						sender.sendMessage(Message.message("generating at " + i + " : " + x + " , " + y + "\n"));
					}
					try {
						raster.make(axisOffset + x + 1);
					} catch (ImplementionException e) {
						sender.sendMessage(Message.error("an error has occurred while generating : " + e));
						return true;
					}
					
					if (!blocksRateMatchHeight) {
						blocksOffsetMatrix[y][x] = 1 - raster.getFinalBlockProportion();
					}
				}
			}
		}

		long endTime = new Date().getTime();
		sender.sendMessage(Message.message("used " + (endTime - beginTime) + " ms to generate."));

		if (generateInWorld) {
			beginTime = new Date().getTime();
			localSession.remember(editSession);
			editSession.close();
			endTime = new Date().getTime();
			sender.sendMessage(Message.message("used " + (endTime - beginTime) + " ms to write world."));
		}
		if (saveSchematic) {
			do {
				beginTime = new Date().getTime();
				try {
					File schematicDir = Setting.getInstance().getSchematicDirectory();
					if (!schematicDir.exists()) {
						schematicDir.mkdirs();
					} else if (!schematicDir.isDirectory()) {
						user.getPlayer().sendMessage(
								Message.error("schematic directory is not existed and cannot be created."));
						break;
					}
					blocksSaver.save(new File(Setting.getInstance().getSchematicDirectory(), schematicPath));
				} catch (IOException | WorldEditException e) {
					sender.sendMessage(Message.error("an error has occurred while writing the schematic file : " + e));
					break;
				}
				endTime = new Date().getTime();
				sender.sendMessage(Message.message("used " + (endTime - beginTime) + " ms to save schematic."));
			} while (false);

		} 
		return true;
	}
	
}
