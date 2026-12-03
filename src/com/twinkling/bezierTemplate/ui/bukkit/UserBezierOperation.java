package com.twinkling.bezierTemplate.ui.bukkit;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.List;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.bezierTemplate.bezier.BezierBuilder;
import com.twinkling.bezierTemplate.bezier.BezierBuilder.Focus;
import com.twinkling.bezierTemplate.bezier.BezierBuilder.PointLocation;
import com.twinkling.bezierTemplate.bezier.PointType;
import com.twinkling.bezierTemplate.bezier.bzrFile.BzrParseException;
import com.twinkling.bezierTemplate.bezier.bzrFile.BzrReader;
import com.twinkling.bezierTemplate.bezier.bzrFile.BzrReader.BzrReaderResult;
import com.twinkling.bezierTemplate.curveStuffFactory.ParameterCurveStuffSimpleFactory;
import com.twinkling.bezierTemplate.curveStuffFactory.fitter.LengthDifferenceFitter;
import com.twinkling.exception.ImplementionException;
import com.twinkling.bezierTemplate.bezier.bzrFile.BzrWriter;
import com.twinkling.math.Vector3D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.util.IOUtils;

public class UserBezierOperation {
	private static final ParameterCurveStuffSimpleFactory SIMPLE_FACTORY = 
			new ParameterCurveStuffSimpleFactory(new LengthDifferenceFitter(0.01));
	
	public static void markUp(User user, Vector3D point) {
		point = remakePoint(user, point);
		user.setMark(point);
		updateParticle(user, false, true);
		user.remember();
		user.getPlayer().sendMessage(Message.message("marked at "+ point +"."));
	}
	
	public static void eraserMark(User user) {
		user.setMark(null);
		updateParticle(user, false, true);
		user.remember();
		user.getPlayer().sendMessage(Message.message("erasered mark."));
	}
	
	public static void setSnappingToGrid(User user, boolean snappingToGrid) {
		user.setSnappingToGrid(snappingToGrid);
		user.getPlayer().sendMessage(Message.message("snap to grid : "+snappingToGrid+"."));	
	}
	
	public static void setSnappingToPoint(User user, boolean snappingToPoint) {
		user.setSnappingToPoint(snappingToPoint);
		user.getPlayer().sendMessage(Message.message("snap to point : "+snappingToPoint+"."));	
	}
	
	public static void setPointOffset(User user, Vector3D pointOffset) {
		user.setPointOffset(pointOffset);
		user.getPlayer().sendMessage(Message.message("In the future, all the points you input with item and aligned position will be offset by "+pointOffset+"."));
	}
	
	public static void addAnchor(User user, Vector3D point) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		Focus focus = bezierBuilder.click(point);
		if(focus != null && focus.pointType == PointType.ANCHOR) {
			if(bezierBuilder.close(focus.index)) {
				updateParticle(user, true, false);
				user.remember();
				user.getPlayer().sendMessage(Message.message("closed the beizer at the anchor_#"+ focus.index +"."));
			}
		}else {
			point = remakePoint(user, point);
			if(bezierBuilder.addAnchor(point)) {
				updateParticle(user, true, false);
				user.remember();
				int focusIndex = bezierBuilder.getAnchorFocusList().get(0).index;
				if(focusIndex == bezierBuilder.getAnchors().size() - 1) {
					user.getPlayer().sendMessage(Message.message("added the anchor_#"+focusIndex+"."));
				}else {
					user.getPlayer().sendMessage(Message.message("inserted an anchor after the anchor_#"+(focusIndex - 1)+"."));
				}
			}
		}
	}
	
	public static void cut(User user, Vector3D point) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		PointLocation location;
		try {
			location = bezierBuilder.snapToCurve(point);
		} catch (ImplementionException e) {
			user.getPlayer().sendMessage(Message.error("an error has occurred while getting point to snap : " + e));
			return;
		}
		if(location == null) return;
		boolean change;
		try {
			change = bezierBuilder.cut(location.index, location.t);
		} catch (ImplementionException e) {
			user.getPlayer().sendMessage(Message.error("an error has occurred while cutting the curve : " + e));
			return;
		}
		if(change) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("cut the curve."));
		}
	}
	
	public static void pull(User user, Vector3D point) {
		point = remakePoint(user, point);
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		List<Focus> anchorFocusList = bezierBuilder.getAnchorFocusList();
		List<Focus> handleFocusList = bezierBuilder.getHandleFocusList();
		int anchorFocusCount = anchorFocusList.size();
		int handleFocusCount = handleFocusList.size();
		if(anchorFocusCount + handleFocusCount != 1) return;
		Focus focus = (anchorFocusCount == 1 ? anchorFocusList : handleFocusList).get(0);
		
		if(anchorFocusCount == 1 ? bezierBuilder.setDoubleHandles(point) : bezierBuilder.pullDoubleHandles(point)) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("pulled handles at the anchor_#" + focus.index + "."));
		}
	}
	
	public static void stretch(User user, double t) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.stretchHandle(t)) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("stretched selected handles."));
		}
	}
	
	public static void stretch(User user, Vector3D point) {
		point = remakePoint(user, point);
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.getAnchorFocusList().size() + bezierBuilder.getHandleFocusList().size() == 0) return;
		PointLocation location;
		try {
			location = bezierBuilder.snapToHandle0(point);
		} catch (ImplementionException e) {
			user.getPlayer().sendMessage(Message.error("an error has occurred while getting point to snap : " + e));
			return;
		}
		if(location == null) {
			try {
				location = bezierBuilder.snapToHandle1(point);
			} catch (ImplementionException e) {
				user.getPlayer().sendMessage(Message.error("an error has occurred while getting point to snap : " + e));
				return;
			}
		}
		if(location != null) {
			stretch(user, location.t);
		}
	}
	
	public static void select(User user, Collection<Focus> focuses) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.setFocuses(focuses)) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("selected points."));
		}
	}
	
	public static void select(User user, Focus focus) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.setFocus(focus)) {
			updateParticle(user, true, false);
			user.remember();
			if(focus.pointType == PointType.ANCHOR) {
				user.getPlayer().sendMessage(Message.message("selected the anchor_#"+focus.index+"."));
			}else if(focus.pointType == PointType.HANDLE0){
				user.getPlayer().sendMessage(Message.message("selected the handle0_#"+focus.index+"."));
			}else {
				user.getPlayer().sendMessage(Message.message("selected the handle1_#"+focus.index+"."));
			}
		}
	}

	public static void select(User user, Vector3D point) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		Focus focus = bezierBuilder.click(point);
		if(focus != null) {
			select(user, focus);
		}
	}
	
	public static void addSelections(User user, Collection<Focus> focuses) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.addFocuses(focuses)) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("added selection of points."));
		}
	}
	
	public static void addSelection(User user, Focus focus) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.addFocus(focus)) {
			updateParticle(user, true, false);
			user.remember();
			if(focus.pointType == PointType.ANCHOR) {
				user.getPlayer().sendMessage(Message.message("added selection at the anchor_#"+focus.index+"."));
			}else if(focus.pointType == PointType.HANDLE0){
				user.getPlayer().sendMessage(Message.message("added selection at the handle0_#"+focus.index+"."));
			}else {
				user.getPlayer().sendMessage(Message.message("added selection at the handle1_#"+focus.index+"."));
			}
		}
	}
	
	public static void addSelection(User user, Vector3D point) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		Focus focus = bezierBuilder.click(point);
		if(focus != null) {
			addSelection(user, focus);
		}	
	}
	
	public static void removeSelections(User user, Collection<Focus> focuses) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.removeFocuses(focuses)) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("removed selection at points."));
		}
	}
	
	public static void removeSelection(User user, Focus focus) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.removeFocus(focus)) {
			updateParticle(user, true, false);
			user.remember();
			if(focus.pointType == PointType.ANCHOR) {
				user.getPlayer().sendMessage(Message.message("removed selection at the anchor_#"+focus.index+"."));
			}else if(focus.pointType == PointType.HANDLE0){
				user.getPlayer().sendMessage(Message.message("removed selection at the handle0_#"+focus.index+"."));
			}else {
				user.getPlayer().sendMessage(Message.message("removed selection at the handle1_#"+focus.index+"."));
			}
		}
	}
	
	public static void removeSelection(User user, Vector3D point) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		Focus focus = bezierBuilder.click(point);
		if(focus != null) {
			removeSelection(user, focus);
		}
	}

	public static void reverseSelection(User user) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.reverseFocus()) {
			if(updateParticle(user, true, false)) return;
			user.remember();
			user.getPlayer().sendMessage(Message.message("reversed the selection."));
		}
	}
	
	public static void selectAll(User user) {
		if(user.getBezierBuilder().focusAll()) {
			user.updateDrawEntries();
			user.remember();
			user.getPlayer().sendMessage(Message.message("selected all the anchors."));
		}
	}

	public static  void clearSelection(User user) {
		if(user.getBezierBuilder().clearFocus()) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("cleared up all the selections."));
		}
	}
	
	public static void move(User user, Vector3D disp) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		List<Focus> anchorFocusList = bezierBuilder.getAnchorFocusList();
		List<Focus> handleFocusList = bezierBuilder.getHandleFocusList();
		int anchorFocusCount = anchorFocusList.size();
		int handleFocusCount = handleFocusList.size();
		int focusCount = anchorFocusCount + handleFocusCount;
		if(focusCount == 0) return;
		
		Focus focus = null;
		if(focusCount == 1) {
			focus = (anchorFocusCount == 1 ? anchorFocusList : handleFocusList).get(0);
		}
		
		if(bezierBuilder.move(disp)) {
			Vector3D mark = user.getMark();
			if(mark != null) {
				user.setMark(mark.add(disp));
			}
			updateParticle(user, true, mark != null);
			user.remember();
			if(focusCount == 1) {
				if(focus.pointType == PointType.ANCHOR) {
					user.getPlayer().sendMessage(Message.message("moved the anchor_#"+focus.index+"."));
				}else if(focus.pointType == PointType.HANDLE0) {
					user.getPlayer().sendMessage(Message.message("moved the handle0_#"+focus.index+"."));
				}else {
					user.getPlayer().sendMessage(Message.message("moved the handle1_#"+focus.index+"."));
				}
			}else {
				user.getPlayer().sendMessage(Message.message("moved the selected points."));
			}
		}
	}
	
	public static void moveTo(User user, Vector3D point) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		List<Focus> anchorFocusList = bezierBuilder.getAnchorFocusList();
		List<Focus> handleFocusList = bezierBuilder.getHandleFocusList();
		int anchorFocusCount = anchorFocusList.size();
		int handleFocusCount = handleFocusList.size();
		int focusCount = anchorFocusCount + handleFocusCount;
		if(focusCount == 0) return;
		
		point = remakePoint(user, point);
		Vector3D mark = user.getMark();
		if(mark == null) {
			Vector3D ave;
			try {
				ave = bezierBuilder.getAverageFocusPoint();
			} catch (FloatDivisionException e) {
				user.getPlayer().sendMessage(Message.error("an error has occurred while getting average point : " + e));
				return;
			}
			move(user, point.subtract(bezierBuilder.getOrigin().add(ave)));
		}else {
			move(user, point.subtract(mark));
		}
		
	}
	
	public static void remove(User user) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.remove()) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("removed the selected points."));
		}
	}
	
	public static void removeSome(User user, Collection<Focus> focuses) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.setFocuses(focuses)) {
			if(bezierBuilder.remove()) {
				updateParticle(user, true, false);
				user.remember();
				user.getPlayer().sendMessage(Message.message("removed the points."));
			}
		}
	}
	
	public static void removeOne(User user, Focus focus) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.setFocus(focus)) {
			if(bezierBuilder.remove()) {
				updateParticle(user, true, false);
				user.remember();
				if(focus.pointType == PointType.ANCHOR) {
					user.getPlayer().sendMessage(Message.message("removed the anchor_#"+focus.index+"."));
				}else if(focus.pointType == PointType.HANDLE0){
					user.getPlayer().sendMessage(Message.message("removed the handle0_#"+focus.index+"."));
				}else {
					user.getPlayer().sendMessage(Message.message("removed the handle1_#"+focus.index+"."));
				}
			}
		}
	}
	
	public static void removeOne(User user, Vector3D point) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		Focus focus = bezierBuilder.click(point);
		if(focus != null) {
			removeOne(user, focus);
		}
	}
	
	public static void undo(User user, int n) {
		n = user.undo(n);
		if(n > 0) {
			updateParticle(user, true, true);
			user.updateDrawEntries();
			user.getPlayer().sendMessage(Message.message("undo successfully x" + n + "."));
		}else {
			user.getPlayer().sendMessage(Message.message("nothing to undo."));
		}
	}
	
	public static void redo(User user, int n) {
		n = user.redo(n);
		if(n > 0) {
			updateParticle(user, true, true);
			user.getPlayer().sendMessage(Message.message("redo successfully x" + n + "."));
		}else {
			user.getPlayer().sendMessage(Message.message("nothing to redo."));
		}
	}
	
	public static void clearHistory(User user) {
		user.clearHistory();
		user.getPlayer().sendMessage(Message.message("cleared up history"));
	}
	
	public static void clear(User user) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		if(bezierBuilder.clear()) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("cleared up all the anchors."));
		}
	}
	
	
	public static void rotate(User user, double radian) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		Vector3D mark = user.getMark();
		Vector3D ave;
		try {
			ave = bezierBuilder.getAverageFocusPoint();
		} catch (FloatDivisionException e) {
			user.getPlayer().sendMessage(Message.error("an error has occurred while getting average point : " + e));
			return;
		}
		Vector3D axis = mark == null ? bezierBuilder.getOrigin().add(ave) : mark;
		if(bezierBuilder.rotate(axis, radian)) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("rotated all the selected points."));	
		}
	}
	
	public static void scale(User user, Vector3D factor) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		Vector3D mark = user.getMark();
		Vector3D ave;
		try {
			ave = bezierBuilder.getAverageFocusPoint();
		} catch (FloatDivisionException e) {
			user.getPlayer().sendMessage(Message.error("an error has occurred while getting average point : " + e));
			return;
		}
		Vector3D axis = mark == null ? bezierBuilder.getOrigin().add(ave) : mark;
		if(bezierBuilder.scale(axis, factor)) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("scaled all the selected points."));	
		}
	}
	

	public static void reverse(User user) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();	
		if(bezierBuilder.reverse()) {
			updateParticle(user, true, false);
			user.remember();
			user.getPlayer().sendMessage(Message.message("reversed all the points."));
		}
	}
	
	public static void importBzr(User user, String path, boolean append) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		String postfix = path.substring(path.lastIndexOf(".") + 1);
		File bzr = new File(Setting.getInstance().getBzrDirectory(), path);
		if(!bzr.exists() || bzr.isDirectory()) {
			user.getPlayer().sendMessage(Message.message("no such bzr file."));
			return;
		}
		BzrReaderResult result; 
		try {
			if(postfix.equals("txt")) {
				result = BzrReader.readTextBzr(bzr);
			}else {
				result = BzrReader.readBzr(bzr);
			}
		} catch (IOException e) {
			user.getPlayer().sendMessage(Message.error("an error has occurred while reading the bzr file : " + e));
			return;
		} catch (BzrParseException e) {
			user.getPlayer().sendMessage(Message.error("bzr file has syntax error : " + e));
			return;
		}
		Vector3D mark = user.getMark();
		if(append) {
			bezierBuilder.addAnchors(mark == null ? result.origin : mark, result.anchors);
		}else {
			bezierBuilder.setOrigin(mark == null ? result.origin : mark);
			bezierBuilder.setAnchors(result.anchors);
		}
		updateParticle(user, true, false);
		user.remember();
		user.getPlayer().sendMessage(Message.message("imported anchors successfully."));	
	}
	
	public static void exportBzr(User user, String path, boolean textMode) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		File bzr = new File(Setting.getInstance().getBzrDirectory(), path + (textMode ? ".txt" : ".bzr" ));
		File bzrParent = bzr.getParentFile();
		if(!bzrParent.exists()) {
			bzrParent.mkdirs();
		}else if(!bzrParent.isDirectory()){
			user.getPlayer().sendMessage(Message.error("bzr directory is not existed and cannot be created."));
			return;
		}

		if(bzr.exists()) {
			bzr = new File(Setting.getInstance().getBzrDirectory(), path + new SimpleDateFormat("yyyy-MM-dd-HH-mm-ss").format(new Date()) + (textMode ? ".txt" : ".bzr" ));
			if (bzr.exists()) {
				user.getPlayer().sendMessage(Message.error("bzr file is already existed and fail to rename bzr file, fail to save bzr file."));
				return;
			} else {
				user.getPlayer().sendMessage(Message.error("bzr file is already existed, so we renamed the bzr file, saved as " + bzr.getName() + "."));
			}
		}
		
		try {
			if(textMode) {
				BzrWriter.writeTextBzr(bzr, bezierBuilder.getOrigin(), bezierBuilder.getAnchors());
			}else {
				BzrWriter.writeBzr(bzr, bezierBuilder.getOrigin(), bezierBuilder.getAnchors());
			}
		} catch (IOException e) {
			user.getPlayer().sendMessage(Message.error("an error has occurred while writing the bzr file : " + e));
			return;
		}
		user.getPlayer().sendMessage(Message.message("exported anchors successfully."));	
	}

	public static void showBzrList(User user) {
		File bzrDirectory = Setting.getInstance().getBzrDirectory();
		if(!bzrDirectory.exists()) {
			bzrDirectory.mkdirs();
		}else if(!bzrDirectory.isDirectory()) {
			user.getPlayer().sendMessage(Message.error("bzr directory is not existed and cannot be created."));
			return;
		}
		user.getPlayer().sendMessage(Message.message(showDirectory("��6bezier file list:\n", 2, bzrDirectory)));	
	}
	
	private static String showDirectory(String msg, int indent, File file) {
		for(int i = 0; i < indent; i ++) {
			msg += '-';
		}
		msg += file.getName() + "\n";
		
		if(file.isDirectory()) {
			File[] files = file.listFiles();
			for(int i = 0; i < files.length; i ++) {
				msg = showDirectory(msg, indent + 2, files[i]);
			}
		}
		return msg;
	}
	
	public static void addHelix(User user, Vector3D center, double xRadius, double zRadius, double height,
			int repeatCount, double coefficient, boolean anticlockwise) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		List<Focus> anchorFocusList = bezierBuilder.getAnchorFocusList();
		int insertIndex;
		if(anchorFocusList.size() == 1) {
			insertIndex = anchorFocusList.get(0).index;
			if(insertIndex == bezierBuilder.getAnchors().size() - 1 ) {
				insertIndex = -1;
			}
		}else {
			insertIndex = -1;
		}

		Vector3D mark = user.getMark();
		center = mark == null ? remakePoint(user, center) : mark;
		if(bezierBuilder.addHelix(center, xRadius, zRadius, height, repeatCount, coefficient, !anticlockwise)) {
			updateParticle(user, true, false);
			user.remember();
			if(insertIndex < 0) {
				user.getPlayer().sendMessage(Message.message("appended a helix."));
			}else {
				user.getPlayer().sendMessage(Message.message("inserted a helix after the anchor_#" + insertIndex + "."));
			}
		}
	}

	public static void showBezierInfo(User user, String path) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		List<Anchor> anchors = bezierBuilder.getAnchors();
		
		String msg = "bezier info:\n";
		int anchorCount = anchors.size();
		if(anchorCount > 0) { 
			Vector3D origin = bezierBuilder.getOrigin();
			Anchor lastAnchor = anchors.get(0);
			
			String head0 = (path == null ? "��6" : "");
			String head1 = (path == null ? "    ��7" : "    ");
			msg += head0 + "* anchor_#0 at "+lastAnchor.getAnchor().add(origin) + ".\n";
			if(lastAnchor.getHandle0() != null) {
				msg += "----handle 0 at "+lastAnchor.getHandle0().add(origin) + ".\n";
			}
			if(lastAnchor.getHandle1() != null) {
				msg += "----handle 1 at "+lastAnchor.getHandle1().add(origin) + ".\n";
			}
			for(int i = 1; i < anchorCount; i ++) {
				Anchor curAnchor = anchors.get(i);
				double length;
				try {
					length = SIMPLE_FACTORY.getParameterCurveStuffFactory(lastAnchor, curAnchor).getLength();
				} catch (ImplementionException e) {
					user.getPlayer().sendMessage(Message.error("an error has occurred while calculate curve length : " + e));
					return;
				}
				double dispY = curAnchor.getAnchor().getY() - lastAnchor.getAnchor().getY();
				msg += head1 + "| block length at x-z plane : " + length + "\n";
				msg += head1 + "| block displacements at y axis : " + dispY + "\n";
				msg += head1 + "| block length in space : " + Math.sqrt(length * length + dispY * dispY) + "\n";
				msg += head0 + "* anchor_#"+ i + " at "+curAnchor.getAnchor().add(origin) + ".\n";
				if(curAnchor.getHandle0() != null) {
					msg += "----handle 0 at "+curAnchor.getHandle0().add(origin) + ".\n";
				}
				if(curAnchor.getHandle1() != null) {
					msg += "----handle 1 at "+curAnchor.getHandle1().add(origin) + ".\n";
				}
				lastAnchor = curAnchor;
			}
		}	
		
		if(path != null) {
			File info = new File(Setting.getInstance().getInfoDirectory(), path + ".txt");
			File infoParent = info.getParentFile();
			if(!infoParent.exists()) {
				infoParent.mkdirs();
			}else if(!infoParent.isDirectory()){
				user.getPlayer().sendMessage(Message.error("info directory is not existed and cannot be created."));
				return;
			}
			
			try {
				IOUtils.writeAllBytes(info, msg.getBytes());
			} catch (IOException e) {
				user.getPlayer().sendMessage(Message.error("an error has occurred while writing the info file : " + e));
				return;
			}
			user.getPlayer().sendMessage(Message.message("exported info successfully."));
		}else {
			user.getPlayer().sendMessage(Message.message(msg));
		}		
	}
	
	private static Vector3D snapToPoint(User user, Vector3D point) {
		BezierBuilder bezierBuilder = user.getBezierBuilder();
		Focus focus = bezierBuilder.click(point);
		if(focus != null) {
			Anchor anchor = bezierBuilder.getAnchors().get(focus.index);
			if(focus.pointType == PointType.ANCHOR) {
				return bezierBuilder.getOrigin().add(anchor.getAnchor());
			}else if(focus.pointType == PointType.HANDLE0){
				return bezierBuilder.getOrigin().add(anchor.getHandle0());
			}else{
				return bezierBuilder.getOrigin().add(anchor.getHandle1());
			}
		}
		return null;
	}
	
	private static Vector3D snapToGrid(User user, Vector3D point) {
		return user.getPointOffset().add(point.floor());
	}
	
	private static Vector3D remakePoint(User user, Vector3D point) {
		if(user.isSnappingToPoint()) {
			Vector3D result = snapToPoint(user, point);
			if(result != null) return result;
		}
		
		if(user.isSnappingToGrid()){
			return snapToGrid(user, point);
		}
		
		return point;
	}
	
	private static boolean updateParticle(User user, boolean updateCurve, boolean updateMark) {
		if(updateCurve) {
			try {
				user.updateCurvePoints();
			} catch (FloatDivisionException | ImplementionException e) {
				user.getPlayer().sendMessage(Message.error("an error has occurred while updating curve particles : " + e));
				return false;
			}
		}
		if(updateMark) {
			user.updateMarkPoint();
		}
		if(updateCurve || updateMark) {
			user.updateDrawEntries();
		}
		return true;
	}
}