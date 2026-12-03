package com.twinkling.bezierTemplate.curveStuffFactory.fitter;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;

public interface Fitter {
	public int fit(ParameterCurve parameterCurve) throws ImplementionException;
}
