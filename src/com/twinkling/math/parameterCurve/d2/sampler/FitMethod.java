package com.twinkling.math.parameterCurve.d2.sampler;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.sampler.ParameterCurveSampler.SampleLengthResult;

public class FitMethod {//自适应精度调整
	
	public static int fitByLengthDifference(ParameterCurve paramCurve, double difference) throws ImplementionException {
		int pointCount = 100;
		SampleLengthResult result = ParameterCurveSampler.sampleLength(paramCurve, pointCount, false, false);
		double length = result.length;
		double lastLength;
		do{	
			lastLength = length;
			pointCount = pointCount + pointCount;
			result = ParameterCurveSampler.sampleLength(paramCurve, pointCount, false, false);
			length = result.length;
		}while(length - lastLength > difference);
		return pointCount;
	}
	
	public static int fitByMaxInterval(ParameterCurve paramCurve, double maxInterval) throws FloatDivisionException, ImplementionException {
		double ratio = paramCurve.getVector(0).getDistance(paramCurve.getVector(1)) / maxInterval;
		if(!Double.isFinite(ratio)){
			throw new FloatDivisionException();
		}
		int pointCount = (int)Math.floor(ratio) + 1;
		if(pointCount < 10) {
			pointCount = 10;
		}
		int lineCount = pointCount - 1;
		boolean pass;
		do {
			pass = true;
			Vector2D lastPoint = paramCurve.getVector(0);
			double maxLength = 0;
			int i = 1;
			while(i < pointCount){
				Vector2D curPoint = paramCurve.getVector((double) i / lineCount);
				double length = lastPoint.getDistance(curPoint);
				if(length > maxLength) {
					if(length > maxInterval) {
						pass = false;
						break;
					}
					maxLength = length;
				}
				lastPoint = curPoint;
				i++;
			}
			pointCount <<= 1;
			lineCount = pointCount - 1;
		}while(!pass);
		
		return pointCount >> 1;
	}
	
}
