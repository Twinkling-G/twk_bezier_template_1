package com.twinkling.bezierTemplate.curveStuffFactory.fitter;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.sampler.FitMethod;

public class LengthDifferenceFitter implements Fitter {
	private double difference;
	
	public LengthDifferenceFitter(double difference) {
		this.difference = difference;
	}


	@Override
	public int fit(ParameterCurve parameterCurve) throws ImplementionException {
		return FitMethod.fitByLengthDifference(parameterCurve, difference);
	}
}
