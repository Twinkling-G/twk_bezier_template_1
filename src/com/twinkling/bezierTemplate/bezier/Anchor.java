package com.twinkling.bezierTemplate.bezier;

import com.twinkling.math.Vector3D;

public class Anchor {
	private Vector3D anchor;
	private Vector3D handle0;
	private Vector3D handle1;
	
	public Anchor(Vector3D anchor){
		this.anchor = anchor;
	}
	
	public Anchor(Vector3D anchor, Vector3D handle0, Vector3D  handle1){
		this.anchor = anchor;
		this.handle0 = handle0;
		this.handle1 = handle1;
	}
	
	public Anchor(Anchor other){
		anchor = other.anchor;
		handle0 = other.handle0;
		handle1 = other.handle1;
	}
	
	public Anchor setDoubleHandles(Vector3D handle) {
		return new Anchor(anchor, handle, anchor.subtract(handle).add(anchor));
	}
	
	public Anchor move(Vector3D disp) {
		Anchor newAnchor = new Anchor(anchor.add(disp));
		if(handle0 != null) {
			newAnchor.handle0 = handle0.add(disp);
		}
		if(handle1 != null) {
			newAnchor.handle1 = handle1.add(disp);
		}
		return newAnchor;
	}
	
	public Anchor moveTo(Vector3D anchor) {
		Vector3D disp = anchor.subtract(this.anchor);
		Anchor newAnchor = new Anchor(anchor);
		if(handle0 != null) {
			newAnchor.handle0 = handle0.add(disp);
		}
		if(handle1 != null) {
			newAnchor.handle1 = handle1.add(disp);
		}
		return newAnchor;
	}
	
	public Anchor setAnchor(Vector3D anchor) {
		return new Anchor(anchor, handle0, handle1);
	}
	
	public Anchor setHandle0(Vector3D handle) {
		return new Anchor(anchor, handle, handle1);
	}
	
	public Anchor setHandle1(Vector3D handle) {
		return new Anchor(anchor, handle0, handle); 
	}
	
	public Anchor reverse() {
		return new Anchor(anchor, handle1, handle0);
	}
	
	public Vector3D getAnchor() {
		return anchor;
	}

	public Vector3D getHandle0() {
		return handle0;
	}

	public Vector3D getHandle1() {
		return handle1;
	}
	
	
}
