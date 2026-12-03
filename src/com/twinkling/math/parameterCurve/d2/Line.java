package com.twinkling.math.parameterCurve.d2;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class Line implements ParameterCurve, Derivable, DisplacementMeasurer, LengthMeasurer{
	public static Line createByPoints(Vector2D from, Vector2D to) {
		Line line = new Line();
		line.from = from;
		line.der = to.subtract(from);
		line.length = line.der.getLength();
		line.squaredLength = line.der.getSquaredLength();
		return line;
	}
	
	public static Line createByCoefficients(Vector2D coefficient1, Vector2D coefficient0) {
		return createByPoints(coefficient0, coefficient1.add(coefficient0));
	}
	
	private Vector2D from;
	private Vector2D der;
	private double length;
	private double squaredLength;
	
	private Line() {
		
	}

	@Override
	public Vector2D getVector(double t){
		return from.add(der.multiply(t));
	}

	@Override
	public ParameterCurve getDerivedCurve() {
		return new Dot(der);
	}
	
	// 0 <= t <= 1
	@Override
	public DisplacementResult getNextDisplacement(Vector2D point, double t) throws ImplementionException {
		Vector2D offset = point.subtract(from);
		double offsetX = offset.getX();
		double offsetY = offset.getY();
		double derX = der.getX();
		double derY = der.getY();
		double dispX = derY * (offsetX * derY - derX * offsetY) / squaredLength;
		double dispY = derX * (derX * offsetY - offsetX * derY) / squaredLength;
		if(!Double.isFinite(dispX) || !Double.isFinite(dispY)) {
			throw new ImplementionException(new FloatDivisionException("line is too short for computer to calculate."));
    	}
		Vector2D displacement = new Vector2D(dispX, dispY);
		double retT = offset.dot(der) / squaredLength;
		if(!Double.isFinite(retT)) {
			throw new ImplementionException(new FloatDivisionException("line is too short for computer to calculate."));
    	}
		if(retT < t) {
			retT = t;
		}else if(retT > 1) {
			retT = 1;
		}
		
		return new DisplacementResult(
			der.cross(displacement) > 0 ? -displacement.getLength() : displacement.getLength(),
			retT);
	}
	
	@Override
	public double getLength(double t){
		return length * t;
	}
}
