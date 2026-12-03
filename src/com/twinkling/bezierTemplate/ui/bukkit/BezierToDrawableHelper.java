package com.twinkling.bezierTemplate.ui.bukkit;

import java.util.ArrayList;
import java.util.List;


import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.bezierTemplate.bezier.BezierBuilder;
import com.twinkling.bezierTemplate.bezier.BezierBuilder.Focus;
import com.twinkling.bezierTemplate.bezier.PointType;
import com.twinkling.bezierTemplate.ui.bukkit.drawable.Dot;
import com.twinkling.bezierTemplate.ui.bukkit.drawable.Drawable;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector3D;
import com.twinkling.math.excption.FloatDivisionException;

public class BezierToDrawableHelper {
	private List<Anchor> anchors;
	private List<Focus> anchorFocusList;
	private List<Focus> handleFocusList;
	
	public BezierToDrawableHelper(BezierBuilder bezierBuilder) {
		Vector3D origin = bezierBuilder.getOrigin();
		List<Anchor> anchors = bezierBuilder.getAnchors();
		this.anchors = new ArrayList<>(anchors.size());
		for(Anchor anchor : anchors) {
			this.anchors.add(anchor.move(origin));
		}
		anchorFocusList = bezierBuilder.getAnchorFocusList();
		handleFocusList = bezierBuilder.getHandleFocusList();
	}

	public List<Drawable> buildFocusPoint(){
		int focusCycle = Setting.getInstance().getFocusCycle();
		List<Drawable> dots = new ArrayList<>();
		for(Focus focus : anchorFocusList) {
			Anchor anchor = anchors.get(focus.index);
			dots.add(new Dot(anchor.getAnchor(), focusCycle));
			Vector3D handle = anchor.getHandle0();
			if(handle != null) {
				dots.add(new Dot(handle, focusCycle));
			}
			handle = anchor.getHandle1();
			if(handle != null){
				dots.add(new Dot(handle, focusCycle));
			}
		}
		
		for(Focus focus : handleFocusList) {
			if(focus.pointType == PointType.HANDLE0) {
				dots.add(new Dot(anchors.get(focus.index).getHandle0(), focusCycle));
			}else {
				dots.add(new Dot(anchors.get(focus.index).getHandle1(), focusCycle));
			}
		}
		return dots;
	}
	
	public List<Drawable> buildAnchors() {
		int anchorCycle = Setting.getInstance().getAnchorCycle();
		List<Drawable> dots = new ArrayList<>();
		for(Anchor anchor : anchors) {
			dots.add(new Dot(anchor.getAnchor(), anchorCycle));
		}
		return dots;
	}	
	
	public List<Drawable> buildHandle0s() {
		int handle0Cycle = Setting.getInstance().getHandle0Cycle();
		List<Drawable> dots = new ArrayList<>();
		for(Anchor anchor : anchors) {
			Vector3D handle = anchor.getHandle0();
			if(handle != null) {
				dots.add(new Dot(handle, handle0Cycle));
			}
		}
		return dots;
	}	
	
	public List<Drawable> buildHandle1s() {
		int handle1Cycle = Setting.getInstance().getHandle1Cycle();
		List<Drawable> dots = new ArrayList<>();
		for(Anchor anchor : anchors) {
			Vector3D handle = anchor.getHandle1();
			if(handle != null) {
				dots.add(new Dot(handle, handle1Cycle));
			}
		}
		return dots;
	}	
	
	public List<Drawable> buildHandle0Lines() {
		Setting setting = Setting.getInstance();
		List<Drawable> lines = new ArrayList<>();
		for(Anchor anchor : anchors) {
			Vector3D handle = anchor.getHandle0();
			if(handle != null) {
				lines.add(setting.getHandle0Line(anchor.getAnchor(), handle));
			}
		}
		return lines;
	}
	
	public List<Drawable> buildHandle1Lines() {
		Setting setting = Setting.getInstance();
		List<Drawable> lines = new ArrayList<>();
		for(Anchor anchor : anchors) {
			Vector3D handle = anchor.getHandle1();
			if(handle != null) {
				lines.add(setting.getHandle1Line(anchor.getAnchor(), handle));
			}
		}
		return lines;
	}
	
	public List<Drawable> buildBeziers() throws FloatDivisionException, ImplementionException {
		Setting setting = Setting.getInstance();
		List<Drawable> beziers = new ArrayList<>();
		int anchorCount = anchors.size();
		if(anchorCount == 0) return beziers;
		
		Anchor lastAnchor = anchors.get(0);
		for(int i = 1; i < anchorCount ; i++) {
			Anchor curAnchor = anchors.get(i);
			beziers.add(setting.getBezier(lastAnchor, curAnchor));
			lastAnchor = curAnchor;
		}
		return beziers;
	}
}
