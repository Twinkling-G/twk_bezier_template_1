package com.twinkling.math.parameterCurve.d2;

import com.twinkling.math.Vector2D;

public class SecondBezier implements ParameterCurve, Derivable {
	public static SecondBezier createByPoints(Vector2D point0, Vector2D point1, Vector2D point2) {
		SecondBezier bezier = new SecondBezier();
		bezier.points[0] = point0;
		bezier.points[1] = point1;
		bezier.points[2] = point2;
				
		bezier.coefficients[0] = point0.multiply(1);
		bezier.coefficients[1] = point0.multiply(-2).add(point1.multiply(2));
		bezier.coefficients[2] = point0.multiply(1).add(point1.multiply(-2)).add(point2.multiply(1));
		return bezier;
	}
	
	public static SecondBezier createByCoefficients(Vector2D coefficient2, Vector2D coefficient1, Vector2D coefficient0) {
		SecondBezier bezier = new SecondBezier();
		bezier.points[0] = coefficient0;
		bezier.points[1] = coefficient0.add(coefficient1.multiply(1 / 2));
		bezier.points[2] = coefficient0.add(coefficient1).add(coefficient2);
		
		bezier.coefficients[0] = coefficient0;
		bezier.coefficients[1] = coefficient1;
		bezier.coefficients[2] = coefficient2;
		return bezier;
	}
	
	private Vector2D[] points = new Vector2D[3];
	private Vector2D[] coefficients = new Vector2D[3];
	
	private SecondBezier() {
		
	}

	@Override
	public Vector2D getVector(double t) {
		return getPolyNomialValue(coefficients, t);
	}

	@Override
	public ParameterCurve getDerivedCurve() {
		return Line.createByCoefficients(
				coefficients[2].multiply(2), 
				coefficients[1].multiply(1));
	}
	
	private Vector2D getPolyNomialValue(Vector2D[] coefficient, double x){
		Vector2D value = new Vector2D(0, 0);
		double powerX = 1;
		for(int i = 0 ; i < coefficient.length ; i ++ ){
			value = value.add(coefficient[i].multiply(powerX));
			powerX = powerX * x;
		}
		return value;
	}

}
