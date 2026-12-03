package com.twinkling.math.parameterCurve.d2.factory;

import java.util.Collections;
import java.util.List;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.parameterCurve.d2.Line;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.d2.sampler.ParameterCurveSampler;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class LinePropertyFactory implements ParameterCurvePropertyFactory{
	private Line line;
	
	public LinePropertyFactory(Line line) {
		this.line = line;
	}

	@Override
	public List<Vector2D> getPointTable(int pointCount) throws ImplementionException {
		return Collections.unmodifiableList(ParameterCurveSampler.samplePoint(line, pointCount));
	}
	
	@Override
	public List<Double> getLengthTable(int pointCount) throws ImplementionException {
		return Collections.unmodifiableList(ParameterCurveSampler.sampleLength(line, pointCount, true, false).lengthTable);
	}

	@Override
	public double getLength() {
		return line.getLength(1);
	}
	
	@Override
	public LengthMeasurer getLengthMeasurer() {
		return line;
	}

	@Override
	public DisplacementMeasurer getDisplacementMeasurer() {
		return line;
	}

	

	
}
