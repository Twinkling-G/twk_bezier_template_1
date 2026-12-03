package com.twinkling.bezierTemplate.ui.bukkit.drawable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.twinkling.math.Vector3D;
import com.twinkling.math.excption.FloatDivisionException;

public class Line implements Drawable{
	private List<Vector3D> drawPoints;
	private int cycle;
	
	public Line(Vector3D from, Vector3D to, double offset, double interval, int cycle) {
		this.cycle = cycle;
		drawPoints = new ArrayList<>();
		Vector3D disp = to.subtract(from);
		double dstLength = disp.getLength();
		Vector3D unit;
		try {
			unit = disp.divide(dstLength);
		} catch (FloatDivisionException e) {
			unit = null;
		}
		
		if(unit == null) {
			drawPoints.add(from);
		}else {
			Vector3D point = from.add(unit.multiply(offset));
			Vector3D step = unit.multiply(interval);
			double length = 0;
			while(length < dstLength) {
				drawPoints.add(point);
				point = point.add(step);
				length += interval;
			}
		}
	}

	@Override
	public List<Vector3D> getDrawPoints(int cycleCount) {
		return  (cycleCount % cycle) == 0 ? Collections.unmodifiableList(drawPoints): Collections.emptyList();
	}
	
	public List<Vector3D> getAllDrawPoints() {
		return Collections.unmodifiableList(drawPoints);
	}
}
