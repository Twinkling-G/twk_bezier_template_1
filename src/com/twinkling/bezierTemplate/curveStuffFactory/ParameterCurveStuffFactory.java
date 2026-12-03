package com.twinkling.bezierTemplate.curveStuffFactory;


import java.util.List;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector3D;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public interface ParameterCurveStuffFactory {
	public ParameterCurve getParameterCurve();
	public ParameterCurve getDerCurve();
	public double getLength();
	public LengthMeasurer getLengthMeasurer();
	public DisplacementMeasurer getDisplacementMeasurer();
	public List<Vector3D> getPoints(int pointCount) throws ImplementionException;
	public List<Anchor> cut(double t) throws ImplementionException;
	
	//lists are read only
}
