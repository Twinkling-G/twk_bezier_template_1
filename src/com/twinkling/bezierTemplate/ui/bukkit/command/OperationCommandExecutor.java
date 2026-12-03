package com.twinkling.bezierTemplate.ui.bukkit.command;

import java.util.ArrayList;
import java.util.Collection;

import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import com.twinkling.bezierTemplate.bezier.BezierBuilder.Focus;
import com.twinkling.bezierTemplate.bezier.PointType;
import com.twinkling.bezierTemplate.ui.bukkit.DrawerManager;
import com.twinkling.bezierTemplate.ui.bukkit.Message;
import com.twinkling.bezierTemplate.ui.bukkit.User;
import com.twinkling.bezierTemplate.ui.bukkit.UserBezierOperation;
import com.twinkling.bezierTemplate.ui.bukkit.UserManager;
import com.twinkling.math.Vector3D;

public class OperationCommandExecutor implements CommandExecutor {
	public static final String USAGE;
	
	static{
		String usage = "??6usage : bt add|pull|stch|rev|cut|clr\n";
		usage += " |sel|sel+|sel-|revsel|selall|clrsel\n";
		usage += " |mv|mvto|shf\n";
		usage += " |rm|rmo\n";
		usage += " |undo|redo|clrhis\n";
		usage += " |rotate|scale\n";
		usage += " |imp|exp|bzrls\n";
		usage += " |helix\n";
		usage += " |info|offset|mark|er\n";
		usage += " |snapg|dsnapg|snapp|dsnapp\n";
		usage += " {$(argvs)}\n";
		usage += "operation :\n";
		usage += "    add              : add an anchor.\n";
		usage += "    pull             : make double handles at single selacted anchor.\n";
		usage += "    stch   $(scale)  : stretch the selected handles.\n";
		usage += "    rev              : reverse the anchors order.\n";
		usage += "    cut              : cut the curve.\n";
		usage += "    clr              : clear all points.\n";
		usage += "    sel    [$(index)|[$(from)]..[$(to)]] <[0|1]\n";
		usage += "                     : select the point at player's loaction.\n";
		usage += "    sel+   [$(index)|[$(from)]..[$(to)]] <[0|1]\n";
		usage += "                     : add the point at player's loaction to selection set.\n";
		usage += "    sel-   [$(index)|[$(from)]..[$(to)]] <[0|1]\n";
		usage += "                     : remove the point at player's loaction from selection set.\n";
		usage += "    revsel           : reverse the selection.\n";
		usage += "    selall           : select all points.\n";
		usage += "    clrsel           : clear all selections.\n";
		usage += "    mv     $(distance) [u|d|e|s|w|n|b]\n";
		usage += "                     : move the selected points.\n";
		usage += "    mvto             : move the selected points to the player's loaction.\n";
		usage += "    shf    [$(x_displacement)] <[$(y_displacement)] <[$(z_displacement)]\n";
		usage += "                     : move the selected points by specified displacement.\n";
		usage += "    rm               : remove the selected points.\n";
		usage += "    rmd    [$(index)|[$(from)]..[$(to)]] <[0|1]\n";
		usage += "                     : remove the point at player's loaction.\n";
		usage += "    undo   [$(step)] : undo.\n";
		usage += "    redo   [$(step)] : redo.\n";
		usage += "    clrhis           : clear history.\n";
		usage += "    rotate $(degree) : rotate the selected points at mark point or center point of the selected points.\n";
		usage += "    scale  [$(x_scale)] <[$(y_scale)] <[$(z_scale)]\n";
		usage += "                    : scale the selected points at mark point or center point of the selected points.\n";
		usage += "    imp    $(bzr_file_path) [--a]\n";
		usage += "                    : import points from a bzr file, using flag 'a' to add curve of bzr file to the current curve\n";
		usage += "    exp    $(bzr_file_path) [--t]\n";
		usage += "                    : export all the points to a bzr file, using flag 't' to export a text variant of bzr file.\n";
		usage += "    bzrls           : show bzr files.\n";
		usage += "    helix  $(x_radius) [$(z_radius)] <[$(height)] <[$(repeat_count)] <[$(coefficient)] [--n]\n";
		usage += "                    : generate a helix curve, using flag 'n' to make helix be anticlockwise.\n";
		usage += "    info   [$(info_file_path)]\n";
		usage += "                    : show curve info.\n";
		usage += "    offset [$(x_offset)] <[$(y_offset)] <[$(z_offset)]\n";
		usage += "                    : set offset of points your input by item and aligned position.\n";
		usage += "    mark            : mark a location for some operation, such as rotate, mvto, impBzr, expBzr, etc.\n";
		usage += "    er              : eraser the mark.\n";
		usage += "    snapg           : make location of later selections snap to block grid.\n";
		usage += "    dsnapg          : don't need to make location of later selections snap to block grid.\n";
		usage += "    snapp           : make location of later selections snap to point (anchor or handle).\n";
		usage += "    dsnapp          : don't need to make location of later selections snap to point.\n";
		USAGE = usage;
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

		String operation;
		if (otherArgvsLen > 0) {
			operation = argvs[argvOffset];
			argvOffset++;
			otherArgvsLen--;
		} else {
			sender.sendMessage(Message.error("operation must be specified."));
			return true;
		}

		UserManager userManager = UserManager.getInstance();
		User user = userManager.getUser(player);
		Location location = player.getLocation();
		Vector3D point = new Vector3D(location.getX(), location.getY(), location.getZ());

		if (operation.equalsIgnoreCase("snapg")) {
			UserBezierOperation.setSnappingToGrid(user, true);
		} else if (operation.equalsIgnoreCase("dsnapg")) {
			UserBezierOperation.setSnappingToGrid(user, false);
		} else if (operation.equalsIgnoreCase("snapp")) {
			UserBezierOperation.setSnappingToPoint(user, true);
		} else if (operation.equalsIgnoreCase("dsnapp")) {
			UserBezierOperation.setSnappingToPoint(user, false);
		} else if (operation.equalsIgnoreCase("offset")) {
			Vector3D offset = new Vector3D(0.5, 0.5, 0.5);
			if (otherArgvsLen > 0) {
				try {
					offset = offset.setX(Double.parseDouble(argvs[argvOffset]));
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid x offset."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}

			if (otherArgvsLen > 0) {
				try {
					offset = offset.setY(Double.parseDouble(argvs[argvOffset]));
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid y offset."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}

			if (otherArgvsLen > 0) {
				try {
					offset = offset.setZ(Double.parseDouble(argvs[argvOffset]));
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid z offset."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}

			UserBezierOperation.setPointOffset(user, offset);
		} else if (operation.equalsIgnoreCase("mark")) {
			UserBezierOperation.markUp(user, point);
		} else if (operation.equalsIgnoreCase("er")) {
			UserBezierOperation.eraserMark(user);
		} else if (operation.equalsIgnoreCase("add")) {
			UserBezierOperation.addAnchor(user, point);
		} else if (operation.equalsIgnoreCase("cut")) {
			UserBezierOperation.cut(user, point);
		} else if (operation.equalsIgnoreCase("pull")) {
			UserBezierOperation.pull(user, point);
		} else if (operation.equalsIgnoreCase("stch")) {
			if (otherArgvsLen > 0) {
				double ratio;
				try {
					ratio = Double.parseDouble(argvs[argvOffset]);
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid stretch ratio."));
					return true;
				}
				UserBezierOperation.stretch(user, ratio);
				argvOffset++;
				otherArgvsLen--;
			} else {
				UserBezierOperation.stretch(user, point);
			}
		} else if (operation.equalsIgnoreCase("rev")) {
			UserBezierOperation.reverse(user);
		} else if (operation.equalsIgnoreCase("clr")) {
			UserBezierOperation.clear(user);
		} else if (operation.equalsIgnoreCase("sel")) {
			if (otherArgvsLen > 0) {
				Collection<Focus> focuses = parsePointIndex(sender, user,
						otherArgvsLen >= 1 ? argvs[argvOffset + 0] : null,
						otherArgvsLen >= 2 ? argvs[argvOffset + 1] : null);
				if (focuses == null) {
					return true;
				}
				int focusCount = focuses.size();
				if (focusCount == 0) {
					return true;
				}
				if (focusCount == 1) {
					UserBezierOperation.select(user, focuses.iterator().next());
				} else {
					UserBezierOperation.select(user, focuses);
				}
			} else {
				UserBezierOperation.select(user, point);
			}
		} else if (operation.equalsIgnoreCase("sel+")) {
			if (otherArgvsLen > 0) {
				Collection<Focus> focuses = parsePointIndex(sender, user,
						otherArgvsLen >= 1 ? argvs[argvOffset + 0] : null,
						otherArgvsLen >= 2 ? argvs[argvOffset + 1] : null);
				if (focuses == null) {
					return true;
				}
				int focusCount = focuses.size();
				if (focusCount == 0) {
					return true;
				}
				if (focusCount == 1) {
					UserBezierOperation.addSelection(user, focuses.iterator().next());
				} else {
					UserBezierOperation.addSelections(user, focuses);
				}
			} else {
				UserBezierOperation.addSelection(user, point);
			}
		} else if (operation.equalsIgnoreCase("sel-")) {
			if (otherArgvsLen > 0) {
				Collection<Focus> focuses = parsePointIndex(sender, user,
						otherArgvsLen >= 1 ? argvs[argvOffset + 0] : null,
						otherArgvsLen >= 2 ? argvs[argvOffset + 1] : null);
				if (focuses == null) {
					return true;
				}
				int focusCount = focuses.size();
				if (focusCount == 0) {
					return true;
				}
				if (focusCount == 1) {
					UserBezierOperation.removeSelection(user, focuses.iterator().next());
				} else {
					UserBezierOperation.removeSelections(user, focuses);
				}
			} else {
				UserBezierOperation.removeSelection(user, point);
			}
		} else if (operation.equalsIgnoreCase("revsel")) {
			UserBezierOperation.reverseSelection(user);
		} else if (operation.equalsIgnoreCase("selall")) {
			UserBezierOperation.selectAll(user);
		} else if (operation.equalsIgnoreCase("clrsel")) {
			UserBezierOperation.clearSelection(user);
		} else if (operation.equalsIgnoreCase("mv")) {
			double dist;
			Vector3D disp = null;
			boolean back = false;

			if (otherArgvsLen > 0) {
				try {
					dist = Double.parseDouble(argvs[argvOffset]);
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid distance."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			} else {
				sender.sendMessage(Message.error("moving distance must be specified."));
				return true;
			}

			if (otherArgvsLen > 0) {
				char argv = argvs[argvOffset].charAt(0);
				switch (argv) {
				case 'u':
					disp = new Vector3D(0, 1, 0);
					break;
				case 'd':
					disp = new Vector3D(0, -1, 0);
					break;
				case 'e':
					disp = new Vector3D(1, 0, 0);
					break;
				case 's':
					disp = new Vector3D(0, 0, 1);
					break;
				case 'w':
					disp = new Vector3D(-1, 0, 0);
					break;
				case 'n':
					disp = new Vector3D(0, 0, -1);
					break;
				case 'b':
					back = true;
					break;
				default:
					sender.sendMessage(Message.error("invalid direction."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}
			if (disp == null) {
				Vector dir = location.getDirection();
				double x = dir.getX();
				double y = dir.getY();
				double z = dir.getZ();
				if ((x < 0 ? -x : x) > (z < 0 ? -z : z)) {
					if ((x < 0 ? -x : x) > (y < 0 ? -y : y)) {
						disp = new Vector3D(x < 0 ? -1 : 1, 0, 0);
					} else {
						disp = new Vector3D(0, y < 0 ? -1 : 1, 0);
					}
				} else {
					if ((z < 0 ? -z : z) > (y < 0 ? -y : y)) {
						disp = new Vector3D(0, 0, z < 0 ? -1 : 1);
					} else {
						disp = new Vector3D(0, y < 0 ? -1 : 1, 0);
					}
				}
			}
			UserBezierOperation.move(user, disp.multiply(back ? -dist : dist));
		} else if (operation.equalsIgnoreCase("mvto")) {
			UserBezierOperation.moveTo(user, point);
		} else if (operation.equalsIgnoreCase("shf")) {
			Vector3D disp = Vector3D.ZERO;
			if (otherArgvsLen > 0) {
				try {
					disp = disp.setX(Double.parseDouble(argvs[argvOffset]));
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid x displacement."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}

			if (otherArgvsLen > 0) {
				try {
					disp = disp.setY(Double.parseDouble(argvs[argvOffset]));
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid y displacement."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}

			if (otherArgvsLen > 0) {
				try {
					disp = disp.setZ(Double.parseDouble(argvs[argvOffset]));
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid z displacement."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}

			UserBezierOperation.move(user, disp);
		} else if (operation.equalsIgnoreCase("rm")) {
			UserBezierOperation.remove(user);
		} else if (operation.equalsIgnoreCase("rmd")) {
			if (otherArgvsLen > 0) {
				Collection<Focus> focuses = parsePointIndex(sender, user,
						otherArgvsLen >= 1 ? argvs[argvOffset + 0] : null,
						otherArgvsLen >= 2 ? argvs[argvOffset + 1] : null);
				if (focuses == null) {
					return true;
				}
				int focusCount = focuses.size();
				if (focusCount == 0) {
					return true;
				}
				if (focusCount == 1) {
					UserBezierOperation.removeOne(user, focuses.iterator().next());
				} else {
					UserBezierOperation.removeSome(user, focuses);
				}
			} else {
				UserBezierOperation.removeOne(user, point);
			}
		} else if (operation.equalsIgnoreCase("undo")) {
			int n;
			if (otherArgvsLen > 0) {
				try {
					n = Integer.parseInt(argvs[argvOffset]);
				} catch (Exception e) {
					sender.sendMessage(Message.error("invalid times."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			} else {
				n = 1;
			}
			UserBezierOperation.undo(user, n);
		} else if (operation.equalsIgnoreCase("redo")) {
			int n;
			if (otherArgvsLen > 0) {
				try {
					n = Integer.parseInt(argvs[argvOffset]);
				} catch (Exception e) {
					sender.sendMessage(Message.error("invalid times."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			} else {
				n = 1;
			}
			UserBezierOperation.redo(user, n);
		} else if (operation.equalsIgnoreCase("clrhis")) {
			UserBezierOperation.clearHistory(user);
		} else if (operation.equalsIgnoreCase("rotate")) {
			double angle;
			if (otherArgvsLen > 0) {
				try {
					angle = Double.parseDouble(argvs[argvOffset]) * Math.PI / 180;
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("\"" + argvs[argvOffset] + "\" isn't a vaild degree."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			} else {
				sender.sendMessage(Message.error("degree of rotating must be specified."));
				return true;
			}
			UserBezierOperation.rotate(user, angle);
		} else if (operation.equalsIgnoreCase("scale")) {
			Vector3D ratio = new Vector3D(1, 1, 1);
			if (otherArgvsLen > 0) {
				try {
					ratio = ratio.setX(Double.parseDouble(argvs[argvOffset]));
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid x scale."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}

			if (otherArgvsLen > 0) {
				try {
					ratio = ratio.setY(Double.parseDouble(argvs[argvOffset]));
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid y scale."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}

			if (otherArgvsLen > 0) {
				try {
					ratio = ratio.setZ(Double.parseDouble(argvs[argvOffset]));
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid z scale."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			}

			UserBezierOperation.scale(user, ratio);
		} else if (operation.equalsIgnoreCase("imp")) {
			String path;
			boolean append;
			if (otherArgvsLen > 0) {
				path = argvs[argvOffset];
				argvOffset++;
				otherArgvsLen--;
			} else {
				sender.sendMessage(Message.error("bzr file path must be specified."));
				return true;
			}

			if (otherArgvsLen > 0) {
				if (argvs[argvOffset].equalsIgnoreCase("--a")) {
					append = true;
					argvOffset++;
					otherArgvsLen--;
				} else {
					sender.sendMessage(Message.error("invalid flag " + argvs[argvOffset] + "."));
					return true;
				}
			} else {
				append = false;
			}

			UserBezierOperation.importBzr(user, path, append);
		} else if (operation.equalsIgnoreCase("exp")) {
			String path;
			boolean textMode;
			if (otherArgvsLen > 0) {
				path = argvs[argvOffset];
				argvOffset++;
				otherArgvsLen--;
			} else {
				sender.sendMessage(Message.error("bzr file path must be specified."));
				return true;
			}

			if (otherArgvsLen > 0) {
				if (argvs[argvOffset].equalsIgnoreCase("--t")) {
					textMode = true;
					argvOffset++;
					otherArgvsLen--;
				} else {
					sender.sendMessage(Message.error("invalid flag " + argvs[argvOffset] + "."));
					return true;
				}
			} else {
				textMode = false;
			}
			UserBezierOperation.exportBzr(user, path, textMode);
		} else if (operation.equalsIgnoreCase("bzrls")) {
			UserBezierOperation.showBzrList(user);
		} else if (operation.equalsIgnoreCase("helix")) {
			double xRadius, zRadius;
			double height = 0;
			int repeatCount = 1;
			double coefficient = 0.55;
			boolean anticlockwise = false;

			if (otherArgvsLen > 0) {
				try {
					xRadius = Double.parseDouble(argvs[argvOffset]);
				} catch (NumberFormatException e) {
					sender.sendMessage(Message.error("invalid x radius."));
					return true;
				}
				if (xRadius <= 0) {
					sender.sendMessage(Message.error("x radius should be positive."));
					return true;
				}
				argvOffset++;
				otherArgvsLen--;
			} else {
				sender.sendMessage(Message.error("x radius must be specified."));
				return true;
			}

			zRadius = xRadius;
			if (otherArgvsLen > 0) {
				try {
					zRadius = Double.parseDouble(argvs[argvOffset]);
					if (zRadius <= 0) {
						sender.sendMessage(Message.error("z radius should be positive."));
						return true;
					}
					argvOffset++;
					otherArgvsLen--;
				} catch (NumberFormatException e) {

				}
			}

			if (otherArgvsLen > 0) {
				try {
					height = Double.parseDouble(argvs[argvOffset]);
					argvOffset++;
					otherArgvsLen--;
				} catch (NumberFormatException e) {

				}
			}

			if (otherArgvsLen > 0) {
				try {
					repeatCount = Integer.parseInt(argvs[argvOffset]);
					if (repeatCount <= 0) {
						sender.sendMessage(Message.error("repeat count should be positive."));
						return true;
					}
					argvOffset++;
					otherArgvsLen--;
				} catch (NumberFormatException e) {

				}
			}

			if (otherArgvsLen > 0) {
				try {
					coefficient = Double.parseDouble(argvs[argvOffset]);
					argvOffset++;
					otherArgvsLen--;
				} catch (NumberFormatException e) {

				}
			}

			if (otherArgvsLen > 0) {
				if (argvs[argvOffset].equalsIgnoreCase("--n")) {
					anticlockwise = true;
					argvOffset++;
					otherArgvsLen--;
				} else {
					sender.sendMessage(Message.error("invalid flag " + argvs[argvOffset] + "."));
					return true;
				}
			}

			UserBezierOperation.addHelix(user, point, xRadius, zRadius, height, repeatCount, coefficient,
					anticlockwise);
		} else if (operation.equalsIgnoreCase("info")) {
			String path = null;
			if (otherArgvsLen > 0) {
				path = argvs[argvOffset];
				argvOffset++;
				otherArgvsLen--;
			}
			UserBezierOperation.showBezierInfo(user, path);
		} else {
			sender.sendMessage(Message.error("invaild operation : " + operation + "."));
			return true;
		}
		DrawerManager.getInstance().updateState();
		return true;
	}
	
	private static Collection<Focus> parsePointIndex(CommandSender sender, User user, String indexSet, String pointType){	
		Collection<Focus> focuses = new ArrayList<>();
		if(indexSet == null) {
			return focuses;
		}
		int anchorCount = user.getBezierBuilder().getAnchors().size();
		int from, to;
		String[] argvs = indexSet.split("\\.\\.", 2);
		if(argvs.length == 1) {
			try {
				from = Integer.parseInt(argvs[0]);
			}catch(NumberFormatException e){
				sender.sendMessage(Message.error("invalid index."));
				return null;
			}
			if(from < 0) {
				from = from + anchorCount < 0 ? 0 : from + anchorCount;
			}
			to = from;
		}else {
			if(argvs[0].length() > 0) {
				try {
					from = Integer.parseInt(argvs[0]);
				}catch(NumberFormatException e){
					sender.sendMessage(Message.error("invalid index."));
					return null;
				}
				if(from < 0) {
					from = from + anchorCount < 0 ? 0 : from + anchorCount;
				}
			}else {
				from = 0;
			}
			
			if(argvs[1].length() > 0) {
				try {
					to = Integer.parseInt(argvs[1]);
				}catch(NumberFormatException e){
					sender.sendMessage(Message.error("invalid index."));
					return null;
				}
				if(to < 0) {
					to = to + anchorCount < 0 ? 0 : to + anchorCount;
				}
			}else {
				to = anchorCount == 0 ? 0 : anchorCount - 1;
			}
			
			if(from > to) {
				int tmp = from;
				from = to;
				to = tmp;
			}
		}
		
		if(pointType == null) {
			for(int i = from; i <= to && i < anchorCount; i++ ) {
				focuses.add(new Focus(i, PointType.ANCHOR));
			}
		}else if(pointType.equals("0")){
			for(int i = from; i <= to && i < anchorCount; i++ ) {
				focuses.add(new Focus(i, PointType.HANDLE0));
			}
		}else if(pointType.equals("1")) {
			for(int i = from; i <= to && i < anchorCount; i++ ) {
				focuses.add(new Focus(i, PointType.HANDLE1));
			}
		}else {
			sender.sendMessage(Message.error("invalid point type."));
			return null;
		}
		return focuses;
	}
}
