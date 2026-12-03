package com.twinkling.math.parameterCurve.d2;

import com.twinkling.math.Vector2D;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class Dot implements ParameterCurve, Derivable, DisplacementMeasurer, LengthMeasurer {
	private static final Dot DER = new Dot(Vector2D.ZERO);
	
	private Vector2D dot;
	
	
	public Dot(Vector2D dot) {
		this.dot = dot;
	}

	@Override
	public Vector2D getVector(double t) {
		return dot;
	}
	
	@Override
	public ParameterCurve getDerivedCurve() {
		return DER;
	}

	@Override
	public double getLength(double t) {
		return 0;
	}

	@Override
	public DisplacementResult getNextDisplacement(Vector2D point, double t) {
		return new DisplacementResult(dot.getDistance(point), 0);
	}
}
