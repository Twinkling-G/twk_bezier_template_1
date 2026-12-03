package com.twinkling.math.parameterCurve.d2.sampler;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;

public class ParameterCurveSampler {
	public static class SampleLengthResult{
		public double length;
		public List<Double> lengthTable;
		public List<Vector2D> pointTable;
		public SampleLengthResult(double length, List<Double> lengthTable, List<Vector2D> pointTable) {
			this.length = length;
			this.lengthTable = lengthTable;
			this.pointTable = pointTable;
		}
	}

	// pointCount >= 0
	public static SampleLengthResult sampleLength(ParameterCurve paramCurve, int pointCount, boolean saveLengthTable, boolean savePointTable) throws ImplementionException {
		if(pointCount == 0) {
			return new SampleLengthResult(
					0,
					new ArrayList<>(0),
					new ArrayList<>(0));
		}
		
		int lineCount = pointCount - 1;
		List<Double> sortedLinesLengths = new ArrayList<>(lineCount);
		Vector2D lastPoint = paramCurve.getVector(0);
		
		Double[] lengthTable = null;
		if(saveLengthTable) {
			lengthTable = new Double[pointCount];
			lengthTable[0] = 0.0;
		}
		Vector2D[] pointTable = null;
		if(savePointTable) {
			pointTable = new Vector2D[pointCount];
			pointTable[0] = lastPoint;
		}
		
		int i = 1;
		while(i < pointCount){
			Vector2D point = paramCurve.getVector((double)i / lineCount);
			double length = point.getDistance(lastPoint);
			lastPoint = point;
			int j = 0;
			for(double lengthInList : sortedLinesLengths) {
				if(length > lengthInList){
					break;
				}
				j ++;
			}
			sortedLinesLengths.add(j, length);
			
			if(saveLengthTable) {
				double lengthSum = 0;
				for(double lengthInList : sortedLinesLengths) {
					lengthSum += lengthInList;
				}
				lengthTable[i] = lengthSum;
			}
			if(savePointTable) {
				pointTable[i] = point;
			}
			
			i++;
		}
		
		double lengthSum = 0;
		if(saveLengthTable) {
			lengthSum = lengthTable[lineCount];
		}else {
			for(double lengthInList : sortedLinesLengths) {
				lengthSum += lengthInList;
			}
		}
		
		return new SampleLengthResult(
				lengthSum,
				lengthTable == null ? null : Arrays.asList(lengthTable),
				pointTable == null ? null : Arrays.asList(pointTable));
	}
	
	// pointCount >= 0
	public static List<Vector2D> samplePoint(ParameterCurve paramCurve, int pointCount) throws ImplementionException {
		Vector2D[] pointTable = new Vector2D[pointCount];
		if(pointCount == 1) {
			pointTable[0] = paramCurve.getVector(0);
		}else {
			int lineCount = pointCount - 1;
			int i = 0;
			while(i < pointCount){
				pointTable[i] = paramCurve.getVector((double)i / lineCount);
				i++;
			}
		}
		return Arrays.asList(pointTable);
	}
	
	private ParameterCurve paramCurve;
	private int pointCount;
	private boolean saveLengthTable;
	private boolean savePointTable;
	
	
	private double length = -1;
	private List<Double> lengthTable;
	private List<Vector2D> pointTable;
	
	public ParameterCurveSampler(ParameterCurve paramCurve, int pointCount, boolean saveLengthTable, boolean savePointTable) { 
		this.pointCount = pointCount;
		this.paramCurve = paramCurve;
		this.saveLengthTable = saveLengthTable;
		this.savePointTable = savePointTable;
	}
	
	public double getLength() throws ImplementionException {
		if(length < 0) {
			sampleLength(saveLengthTable, savePointTable);
		}
		return length;
	}
	
	public List<Double> getLengthTable() throws ImplementionException {
		if(lengthTable == null) {
			sampleLength(true, savePointTable);
		}
		return lengthTable;
	}

	public List<Vector2D> getPointTable() throws ImplementionException {
		if(pointTable == null) {
			pointTable = samplePoint(paramCurve, pointCount);
		}
		return pointTable;
	}
	
	private void sampleLength(boolean saveLengthTable, boolean savePointTable) throws ImplementionException {
		SampleLengthResult result = ParameterCurveSampler.sampleLength(paramCurve, pointCount, 
				saveLengthTable && lengthTable == null, savePointTable && pointTable == null);
		length = result.length;
		if(saveLengthTable && lengthTable == null) {
			lengthTable = Collections.unmodifiableList(result.lengthTable);
		}
		if(savePointTable && pointTable == null) {
			pointTable = Collections.unmodifiableList(result.pointTable);
		}
	}
}
