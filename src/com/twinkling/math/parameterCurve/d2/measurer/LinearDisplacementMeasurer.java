package com.twinkling.math.parameterCurve.d2.measurer;

import java.util.List;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;

public class LinearDisplacementMeasurer implements DisplacementMeasurer {
	private ParameterCurve paramCurve;
	private ParameterCurve derCurve;
	private List<Vector2D> pointTable;
	private List<Vector2D> derTable;
	
	// length of pointTable and derTable must be greater than 0
	public LinearDisplacementMeasurer(ParameterCurve paramCurve, ParameterCurve derCurve, List<Vector2D> pointTable, List<Vector2D> derTable) {
		this.paramCurve = paramCurve;
		this.derCurve = derCurve;
		this.pointTable = pointTable;
		this.derTable = derTable;
	}


	// 0 <= t <= 1
	@Override
	public DisplacementResult getNextDisplacement(Vector2D point, double t) throws ImplementionException {
		int pointCount = pointTable.size();
		int lineCount = pointCount - 1;
		Vector2D tDer = derCurve.getVector(t);
		Vector2D displacement = point.subtract(paramCurve.getVector(t));
		if(tDer.dot(displacement) < 0){
			return new DisplacementResult(
					tDer.cross(displacement) > 0 ? -displacement.getLength() : displacement.getLength(), t);
		}

		int i = (int)Math.floor(t * lineCount) + 1;
		Vector2D lastDisplacement;
		double lastT;
		do{
			if(i == pointCount){
				return new DisplacementResult(
						tDer.cross(displacement) > 0 ? -displacement.getLength() : displacement.getLength(), 1);
			}
			lastT = t;
			lastDisplacement = displacement;
			t = (double)i / lineCount;
			tDer = derTable.get(i);
			displacement = point.subtract(pointTable.get(i));
			i ++;
		}while(tDer.dot(displacement) >= 0);

		Vector2D bottom = lastDisplacement.subtract(displacement);
		double bottomLength = bottom.getLength();
		double fraction = lastDisplacement.dot(bottom) / (bottomLength * bottomLength);
		if(!Double.isFinite(fraction)){
			fraction = 0;
		}else {
			if(fraction < 0){
				fraction = 0;	
			}else if(fraction > 1){
				fraction = 1;
			}
		}
		
		displacement = lastDisplacement.subtract(bottom.multiply(fraction));
		t = lastT + (t - lastT) * fraction;
		tDer = derCurve.getVector(t);
		return new DisplacementMeasurer.DisplacementResult(
				tDer.cross(displacement) > 0 ? -displacement.getLength() : displacement.getLength(), t);
	}
	
}
