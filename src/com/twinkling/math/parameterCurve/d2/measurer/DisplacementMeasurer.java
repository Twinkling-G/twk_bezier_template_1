package com.twinkling.math.parameterCurve.d2.measurer;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;

public interface DisplacementMeasurer {
	public static class DisplacementResult{
		public double displacement;
		public double t;
		
		public DisplacementResult(double displacement, double t) {
			this.displacement = displacement;
			this.t = t;
		}
	}
	
	//	0 <= t <= 1
	public DisplacementResult getNextDisplacement(Vector2D point ,double t) throws ImplementionException;
}
