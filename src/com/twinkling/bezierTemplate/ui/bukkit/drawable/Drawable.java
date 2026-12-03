package com.twinkling.bezierTemplate.ui.bukkit.drawable;

import java.util.List;

import com.twinkling.math.Vector3D;

public interface Drawable {
	//return is read only.
	public List<Vector3D> getDrawPoints(int cycleCount);
	public List<Vector3D> getAllDrawPoints();
}
