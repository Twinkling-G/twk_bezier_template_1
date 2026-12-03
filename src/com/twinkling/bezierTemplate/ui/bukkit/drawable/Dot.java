package com.twinkling.bezierTemplate.ui.bukkit.drawable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.twinkling.math.Vector3D;

public class Dot implements Drawable{
	private List<Vector3D> drawPoints = new ArrayList<>(1);
	private int cycle;
	
	public Dot(Vector3D point, int cycle) {
		this.cycle = cycle;
		drawPoints.add(point);
	}

	@Override
	public List<Vector3D> getDrawPoints(int cycleCount) {
		return  (cycleCount % cycle) == 0 ? Collections.unmodifiableList(drawPoints) : Collections.emptyList();
	}

	public List<Vector3D> getAllDrawPoints() {
		return Collections.unmodifiableList(drawPoints);
	}
}
