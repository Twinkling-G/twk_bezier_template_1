package com.twinkling.bezierTemplate.curveStuffFactory.fitter;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.sampler.FitMethod;

public class MaxIntervalFitter implements Fitter {
	private double maxInterval;
	
	

	public MaxIntervalFitter(double maxInterval) {
		this.maxInterval = maxInterval;
	}



	@Override
	public int fit(ParameterCurve parameterCurve) throws ImplementionException {
		try {
			return FitMethod.fitByMaxInterval(parameterCurve, maxInterval);
		} catch (FloatDivisionException e) {
			throw new ImplementionException(e);
		}
	}
}
