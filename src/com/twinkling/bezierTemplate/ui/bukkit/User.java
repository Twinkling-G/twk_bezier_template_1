package com.twinkling.bezierTemplate.ui.bukkit;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.bukkit.entity.Player;

import com.twinkling.bezierTemplate.bezier.BezierBuilder;
import com.twinkling.bezierTemplate.ui.bukkit.drawable.Dot;
import com.twinkling.bezierTemplate.ui.bukkit.drawable.Drawable;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector3D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.util.MemoryHistory;

public class User {
	private static class RecordEntry {
		public BezierBuilder bezierBuilder;
		public Vector3D mark;
		
		public RecordEntry(BezierBuilder builder, Vector3D mark) {
			this.bezierBuilder = builder;
			this.mark = mark;
		}
	}

	
	private Player player;
	private int cycleCount = 0;
	private BezierBuilder bezierBuilder = new BezierBuilder();
	private MemoryHistory<RecordEntry> history;
	private Drawable markDrawable = null;
	private List<Drawable> focuses = Collections.emptyList();
	private List<Drawable> anchors = Collections.emptyList();
	private List<Drawable> handle0s = Collections.emptyList();
	private List<Drawable> handle1s = Collections.emptyList();
	private List<Drawable> handle0Lines = Collections.emptyList();
	private List<Drawable> handle1Lines = Collections.emptyList();
	private List<Drawable> beziers = Collections.emptyList();	
	
	private DrawEntry[] drawEntryArray;
	private DrawEntryView[] drawEntryViewArray;

	//preference
	private Vector3D mark;
	private boolean snappingToPoint = false;
	private boolean snappingToGrid = false;
	private Vector3D pointOffset = new Vector3D(0.5, 0.5, 0.5);
		
	public User(Player player) {
		this.player = player;
		history = new MemoryHistory<>(
				Setting.getInstance().getMaxHistoryDepth(), 
				new RecordEntry(new BezierBuilder(bezierBuilder), mark));
	}
	
	public void setMark(Vector3D point) {
		mark = point;
	}
	
	public Vector3D getMark() {
		return mark;
	}
	
	public boolean isSnappingToPoint() {
		return snappingToPoint;
	}

	public void setSnappingToPoint(boolean snappingToPoint) {
		this.snappingToPoint = snappingToPoint;
	}

	public void setSnappingToGrid(boolean snappingToGrid) {
		this.snappingToGrid = snappingToGrid;
	}
	
	public boolean isSnappingToGrid() {
		return snappingToGrid;
	}

	public Vector3D getPointOffset() {
		return pointOffset;
	}

	public void setPointOffset(Vector3D pointOffset) {
		this.pointOffset = pointOffset;
	}
	
	public BezierBuilder getBezierBuilder() {
		return bezierBuilder;
	}
	
	public void setBezierBuilder(BezierBuilder bezierBuilder) {
		this.bezierBuilder = bezierBuilder;
	}
	
	public void remember() {
		history.remember(new RecordEntry(new BezierBuilder(bezierBuilder), mark));
	}
	
	public int undo(int n) {
		int depth = history.getUndoableDepth();
		n = depth < n ? depth : n;
		if(n > 0) {
			RecordEntry record;
			int i = 0;
			do{
				record = history.undo();
			}while(++ i < n);
			bezierBuilder = new BezierBuilder(record.bezierBuilder);
			mark = record.mark;
		}
		return n;
	}
	
	public int redo(int n) {
		int depth = history.getRedoableDepth();
		n = depth < n ? depth : n;
		if(n > 0) {
			RecordEntry record;
			int i = 0;
			do{
				record = history.redo();
			}while(++ i < n);
			bezierBuilder = new BezierBuilder(record.bezierBuilder);
			mark = record.mark;
		}
		return n;
	}
	
	public void clearHistory() {
		history.clear(Setting.getInstance().getMaxHistoryDepth());
	}
	
	public Player getPlayer() {
		return player;
	}
	
	public boolean inNeed() {
		return bezierBuilder.getAnchors().size() > 0 || mark != null;
	}
	
	public void updateMarkPoint() {
		markDrawable = mark != null ? new Dot(mark, Setting.getInstance().getMarkCycle()) : null;
	}
	
	public void updateCurvePoints() throws FloatDivisionException, ImplementionException {
		BezierToDrawableHelper helper = new BezierToDrawableHelper(bezierBuilder);
		focuses = helper.buildFocusPoint();
		anchors = helper.buildAnchors();
		handle0s = helper.buildHandle0s();
		handle1s = helper.buildHandle1s();
		handle0Lines = helper.buildHandle0Lines();
		handle1Lines = helper.buildHandle1Lines();
		beziers = helper.buildBeziers();
	}
	
	public List<DrawEntryView> getDrawEntries(){
		int i = 0;
		
		if(markDrawable != null) {
			drawEntryArray[i ++].points = markDrawable.getDrawPoints(cycleCount);
		}
		
		for(Drawable drawable : focuses) {
			drawEntryArray[i ++].points = drawable.getDrawPoints(cycleCount);
		}
		
		for(Drawable drawable : anchors) {
			drawEntryArray[i ++].points = drawable.getDrawPoints(cycleCount);
		}
		
		for(Drawable drawable : handle0s) {
			drawEntryArray[i ++].points = drawable.getDrawPoints(cycleCount);
		}
		
		for(Drawable drawable : handle1s) {
			drawEntryArray[i ++].points = drawable.getDrawPoints(cycleCount);
		}
		
		for(Drawable drawable : handle0Lines) {
			drawEntryArray[i ++].points = drawable.getDrawPoints(cycleCount);
		}
	
		for(Drawable drawable : handle1Lines) {
			drawEntryArray[i ++].points = drawable.getDrawPoints(cycleCount);
		}
		
		for(Drawable drawable : beziers) {
			drawEntryArray[i ++].points = drawable.getDrawPoints(cycleCount);
		}
		
		cycleCount ++;
		return Collections.unmodifiableList(Arrays.asList(drawEntryViewArray));
	}
	
	public void updateDrawEntries() {
		Setting setting = Setting.getInstance();
		int drawEntryCount = (markDrawable != null ? 1 : 0) + focuses.size() + anchors.size() + handle0s.size() 
				+ handle1s.size() + handle0Lines.size() + handle1Lines.size() + beziers.size();
		drawEntryArray = new DrawEntry[drawEntryCount];
		drawEntryViewArray = new DrawEntryView[drawEntryCount];
		int i = 0;
		
		if(markDrawable != null) {
			drawEntryArray[i ++] = setting.getMarkDrawEntry(markDrawable.getDrawPoints(cycleCount));
		}
		
		for(Drawable drawable : focuses) {
			drawEntryArray[i ++] = setting.getFocusDrawEntry(drawable.getDrawPoints(cycleCount));
		}
		
		for(Drawable drawable : anchors) {
			drawEntryArray[i ++] = setting.getAnchorDrawEntry(drawable.getDrawPoints(cycleCount));
		}
		
		for(Drawable drawable : handle0s) {
			drawEntryArray[i ++] = setting.getHandle0DrawEntry(drawable.getDrawPoints(cycleCount));
		}
		
		for(Drawable drawable : handle1s) {
			drawEntryArray[i ++] = setting.getHandle1DrawEntry(drawable.getDrawPoints(cycleCount));
		}
		
		for(Drawable drawable : handle0Lines) {
			drawEntryArray[i ++] = setting.getHandle0LineDrawEntry(drawable.getDrawPoints(cycleCount));
		}
	
		for(Drawable drawable : handle1Lines) {
			drawEntryArray[i ++] = setting.getHandle1LineDrawEntry(drawable.getDrawPoints(cycleCount));
		}
		
		for(Drawable drawable : beziers) {
			drawEntryArray[i ++] = setting.getBezierDrawEntry(drawable.getDrawPoints(cycleCount));
		}
		
		for(i = 0; i < drawEntryCount; i++) {
			drawEntryViewArray[i] = new DrawEntryView(drawEntryArray[i]);
		}
	}
}
