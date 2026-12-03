package com.twinkling.bezierTemplate.curveStuffFactory;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.Vector3D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.SecondBezier;
import com.twinkling.math.parameterCurve.d2.factory.SecondBezierPropertyFactory;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class SecondBezierStuffFactory implements ParameterCurveStuffFactory {
	private SecondBezierPropertyFactory propertyFactory;
	private SecondBezier bezier;
	private Anchor from;
	private Anchor to;
	
	
	public SecondBezierStuffFactory(Anchor from, Anchor to, int pointCount) throws ImplementionException {
		this.from = from;
		this.to = to;
		Vector3D fromHandle0 = from.getHandle0();
		Vector3D toHandle1 = to.getHandle1();
		bezier = SecondBezier.createByPoints(
				from.getAnchor().discardY(),
				fromHandle0 == null ? toHandle1.discardY() : fromHandle0.discardY(),
				to.getAnchor().discardY());
		propertyFactory = new SecondBezierPropertyFactory(bezier, pointCount);
	}
	
	public SecondBezierStuffFactory(Vector3D point0, Vector3D point1, Vector3D point2, int pointCount) throws ImplementionException {
		from = new Anchor(point0, point1, null);
		to = new Anchor(point2);
		bezier = SecondBezier.createByPoints(
				point0.discardY(),
				point1.discardY(),
				point2.discardY());
		propertyFactory = new SecondBezierPropertyFactory(bezier, pointCount);
	}

	@Override
	public ParameterCurve getParameterCurve() {
		return bezier;
	}
	
	@Override
	public ParameterCurve getDerCurve() {
		return bezier.getDerivedCurve();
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
	public List<Vector3D> getPoints(int pointCount) throws ImplementionException  {
		if(pointCount == 0) {
			return Collections.emptyList();
		}
		
		LengthMeasurer lengthMeasurer = propertyFactory.getLengthMeasurer();
		double length = propertyFactory.getLength();
		double fromY =  from.getAnchor().getY();
		List<Vector2D> points2D = propertyFactory.getPointTable(pointCount);
		Vector3D[] points3D = new Vector3D[pointCount];
		
		if(pointCount == 1) {
			points3D[0] = points2D.get(0).addY(fromY);
		}else {
			double dispY = to.getAnchor().getY() - fromY;
			int lineCount = pointCount - 1;
			for(int i = 0 ; i < pointCount; i++ ) {
				double y = fromY + dispY * lengthMeasurer.getLength((double)i / lineCount) / length;
				if(!Double.isFinite(y)) {
					throw new ImplementionException(new FloatDivisionException("curve is too short for computer to calculate"));
				}
				points3D[i] = points2D.get(i).addY(y);				
			}	
		}
		
		return Collections.unmodifiableList(Arrays.asList(points3D));
	}
	@Override
	public List<Anchor> cut(double t) throws ImplementionException  {
		LengthMeasurer lengthMeasurer = propertyFactory.getLengthMeasurer();
		Vector3D fromPoint = from.getAnchor();
		Vector3D toPoint = to.getAnchor();
		double length = propertyFactory.getLength();
		double fromY = fromPoint.getY();
		double toY = toPoint.getY();
		double tY = fromY + (toY - fromY) * lengthMeasurer.getLength(t) / length;
		if(!Double.isFinite(tY)) {
			throw new ImplementionException(new FloatDivisionException("curve is too short for computer to calculate"));
		}
		
		Vector3D fromHandle0 = from.getHandle0();
		Vector3D toHandle1 = to.getHandle1();

		Vector2D a = fromPoint.discardY();
		Vector2D b = (fromHandle0 == null ? toHandle1 : fromHandle0).discardY();
		Vector2D c = toPoint.discardY();
		
		Vector2D d = a.add(b.subtract(a).multiply(t));
		Vector2D f = b.add(c.subtract(b).multiply(t));
		
		Vector2D g = d.add(f.subtract(d).multiply(t));
		
		from = from.setHandle0(d.addY(fromY));
		Anchor tAnchor = new Anchor(g.addY(tY));
		to = to.setHandle1(f.addY(toY));
		
		Anchor[] anchors = new Anchor[]{from, tAnchor, to};
		return Collections.unmodifiableList(Arrays.asList(anchors));
	}

}
