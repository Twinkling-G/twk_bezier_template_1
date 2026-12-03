package com.twinkling.math.parameterCurve.d2.factory;

import java.util.Collections;
import java.util.List;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.SecondBezier;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.d2.measurer.LinearDisplacementMeasurer;
import com.twinkling.math.parameterCurve.d2.measurer.LinearLengthMeasurer;
import com.twinkling.math.parameterCurve.d2.sampler.FitMethod;
import com.twinkling.math.parameterCurve.d2.sampler.ParameterCurveSampler;
import com.twinkling.math.parameterCurve.d2.sampler.ParameterCurveSampler.SampleLengthResult;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class SecondBezierPropertyFactory implements ParameterCurvePropertyFactory {
	private int pointCount;
	private SecondBezier bezier;
	private ParameterCurveSampler curveSampler;
	private double length;
	private LengthMeasurer lengthMeasurer;
	private DisplacementMeasurer displacementMeasurer;

	public SecondBezierPropertyFactory(SecondBezier bezier, int pointCount) throws ImplementionException {
		this.bezier = bezier;
		this.pointCount = pointCount;
		curveSampler = new ParameterCurveSampler(bezier, pointCount, true, true);
		length = curveSampler.getLength();
		lengthMeasurer = new LinearLengthMeasurer(curveSampler.getLengthTable());
		ParameterCurve derCurve = bezier.getDerivedCurve();
		ParameterCurveSampler derCurveSampler = new ParameterCurveSampler(
				derCurve, pointCount, false, false);
		displacementMeasurer =  new LinearDisplacementMeasurer(bezier, derCurve, curveSampler.getPointTable(), derCurveSampler.getPointTable());
	}
	
	public SecondBezierPropertyFactory(SecondBezier bezier) throws ImplementionException {
		this(bezier, FitMethod.fitByLengthDifference(bezier, 0.01));
	}
	
	@Override
	public List<Vector2D> getPointTable(int pointCount) throws ImplementionException {
		if(this.pointCount == pointCount) {
			return curveSampler.getPointTable();
		}
		return Collections.unmodifiableList(ParameterCurveSampler.samplePoint(bezier, pointCount));
	}
	
	@Override
	public List<Double> getLengthTable(int pointCount) throws ImplementionException {
		if(this.pointCount == pointCount) {
			return curveSampler.getLengthTable();
		}
		SampleLengthResult result =  ParameterCurveSampler.sampleLength(bezier, pointCount, true, false);
		return Collections.unmodifiableList(result.lengthTable);
	}
	
	@Override
	public double getLength() {
		return length;
	}

	@Override
	public LengthMeasurer getLengthMeasurer() {
		return lengthMeasurer;
	}

	@Override
	public DisplacementMeasurer getDisplacementMeasurer() {
		return displacementMeasurer;
	}
}
