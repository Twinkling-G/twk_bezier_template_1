package com.twinkling.bezierTemplate.curveStuffFactory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.Vector3D;
import com.twinkling.math.parameterCurve.d2.Line;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.factory.LinePropertyFactory;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class LineStuffFactory implements ParameterCurveStuffFactory {
	private LinePropertyFactory propertyFactory;
	private Line line;
	private Anchor from;
	private Anchor to;
	
	public LineStuffFactory(Anchor from, Anchor to) {
		this.from = from;
		this.to = to;
		line = Line.createByPoints(from.getAnchor().discardY(), to.getAnchor().discardY());
		propertyFactory = new LinePropertyFactory(line);
	}
	
	public LineStuffFactory(Vector3D from, Vector3D to) {
		this.from = new Anchor(from);
		this.to = new Anchor(to);
		line = Line.createByPoints(from.discardY(), to.discardY());
		propertyFactory = new LinePropertyFactory(line);
	}
	
	@Override
	public ParameterCurve getParameterCurve() {
		return line;
	}
	
	@Override
	public ParameterCurve getDerCurve() {
		return line.getDerivedCurve();
	}

	@Override
	public double getLength() {
		return propertyFactory.getLength();
	}

	@Override
	public LengthMeasurer getLengthMeasurer() {
		return propertyFactory.getLengthMeasurer();
	}

	@Override
	public DisplacementMeasurer getDisplacementMeasurer() {
		return propertyFactory.getDisplacementMeasurer();
	}

	@Override
	public List<Vector3D> getPoints(int pointCount) throws ImplementionException {
		if(pointCount == 0) {
			return Collections.emptyList();
		}
		
		double fromY =  from.getAnchor().getY();
		List<Vector2D> points2D = propertyFactory.getPointTable(pointCount);
		Vector3D[] points3D = new Vector3D[pointCount];
		
		if(pointCount == 1) {
			points3D[0] = points2D.get(0).addY(fromY);
		}else {
			double dispY = to.getAnchor().getY() - fromY;
			int lineCount = pointCount - 1;
			for(int i = 0 ; i < pointCount; i++ ) {
				points3D[i] = points2D.get(i).addY(fromY + dispY * i / lineCount);				
			}	
		}
		
		return Collections.unmodifiableList(Arrays.asList(points3D));
	}

	@Override
	public List<Anchor> cut(double t) {
		Vector3D fromPoint = from.getAnchor();
		Vector3D toPoint = to.getAnchor();
		Anchor tAnchor = new Anchor(fromPoint.add(toPoint.subtract(fromPoint).multiply(t)));
		
		Anchor[] anchors = new Anchor[]{from, tAnchor, to};
		return Collections.unmodifiableList(Arrays.asList(anchors));
	}

	
}
