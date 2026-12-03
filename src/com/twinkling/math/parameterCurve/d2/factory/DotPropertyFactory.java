package com.twinkling.math.parameterCurve.d2.factory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.twinkling.math.Vector2D;
import com.twinkling.math.parameterCurve.d2.Dot;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class DotPropertyFactory implements ParameterCurvePropertyFactory {
	private Dot dot;
	private List<Vector2D> pointTable = new ArrayList<>(1);
	private List<Double> lengthTable = new ArrayList<>(1);
	
	public DotPropertyFactory(Dot dot) {
		this.dot = dot;
		pointTable.add(dot.getVector(0));
		lengthTable.add(0.0);
	}

	@Override
	public List<Vector2D> getPointTable(int pointCount) {
		return Collections.unmodifiableList(pointTable);
	}

	@Override
	public List<Double> getLengthTable(int pointCount) {
		return lengthTable;
	}

	@Override
	public double getLength() {
		return 0;
	}

	@Override
	public LengthMeasurer getLengthMeasurer() {
		return dot;
	}

	@Override
	public DisplacementMeasurer getDisplacementMeasurer() {
		return dot;
	}
	
}
