package com.twinkling.math.parameterCurve.d2;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;

public interface ParameterCurve {
	public Vector2D getVector(double t) throws ImplementionException ;
}
