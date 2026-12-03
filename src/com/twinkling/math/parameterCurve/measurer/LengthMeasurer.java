package com.twinkling.math.parameterCurve.measurer;

import com.twinkling.exception.ImplementionException;

public interface LengthMeasurer {
	public double getLength(double t) throws ImplementionException;
}
