package com.twinkling.math.parameterCurve.d2.measurer;

import java.util.List;

import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class LinearLengthMeasurer implements LengthMeasurer {
	private List<Double> lengthTable;
	
	// length of lengthTable must be greater than 0
	public LinearLengthMeasurer(List<Double> lengthTable) {
		this.lengthTable = lengthTable;
	}

	// 0 <= t <= n
	@Override
	public double getLength(double t){
		int lineCount = lengthTable.size() - 1;
		double i = t * lineCount;
		int floor = (int)Math.floor(i);
		double fraction = i - floor;
		double base = lengthTable.get(floor);
		if(fraction == 0){
			return base;
		}
		return base + (lengthTable.get(floor + 1) - base) * fraction;
	}
}
