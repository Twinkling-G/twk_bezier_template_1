package com.twinkling.bezierTemplate.ui.bukkit.drawable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.bezierTemplate.curveStuffFactory.ParameterCurveSimpleFactory;
import com.twinkling.bezierTemplate.curveStuffFactory.ParameterCurveStuffSimpleFactory;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector3D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.sampler.FitMethod;

public class Bezier implements Drawable{
	private static final ParameterCurveStuffSimpleFactory SIMPLE_FACTORY = 
			new ParameterCurveStuffSimpleFactory();
	
	private List<List<Vector3D>> drawPoints;
	private int cycle;
	
	
	public Bezier(Anchor from, Anchor to, double maxInterval, int cycle) throws ImplementionException, FloatDivisionException {
		this.cycle = cycle;
		
		ParameterCurve paramCurve = ParameterCurveSimpleFactory.getParameterCurve(from, to);
		int pointCount = FitMethod.fitByMaxInterval(paramCurve, maxInterval);
		List<Vector3D> allDrawPoints = SIMPLE_FACTORY
				.getParameterCurveStuffFactory(from, to).getPoints(pointCount);
		
		int quotient = pointCount / cycle;
		int complement = pointCount % cycle;
		drawPoints = new ArrayList<>(cycle);
		for(int i = 0 ; i < cycle ; i ++) {
			Vector3D[] drawPointsArray = new Vector3D[i < complement ? quotient + 1 : quotient];
			int j = 0;
			for(int k = i ; k < pointCount; k += cycle) {
				drawPointsArray[j] = allDrawPoints.get(k);
				j ++;
			}
			drawPoints.add(Arrays.asList(drawPointsArray));
		}
	}
	
	@Override
	public List<Vector3D> getDrawPoints(int cycleCount) {
		return Collections.unmodifiableList(drawPoints.get(cycleCount % cycle));
	}

	@Override
	public List<Vector3D> getAllDrawPoints() {
		int size = 0;
		for(List<Vector3D> points : drawPoints) {
			size += points.size();
		}
		
		List<Vector3D> allDrawPoints = new ArrayList<>(size);
		for(List<Vector3D> points : drawPoints) {
			allDrawPoints.addAll(points);
		}
		
		return Collections.unmodifiableList(allDrawPoints);
	}
}
