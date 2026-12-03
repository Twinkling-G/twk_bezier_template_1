package com.twinkling.math.parameterCurve.d2.factory;

import java.util.List;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public interface ParameterCurvePropertyFactory {
	public List<Vector2D> getPointTable(int pointCount) throws ImplementionException ;
	public List<Double> getLengthTable(int pointCount) throws ImplementionException;
	public double getLength();
	public LengthMeasurer getLengthMeasurer();
	public DisplacementMeasurer getDisplacementMeasurer();
	
	//lists are read only
}
