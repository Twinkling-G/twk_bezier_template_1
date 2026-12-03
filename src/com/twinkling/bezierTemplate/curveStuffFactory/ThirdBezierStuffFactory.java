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
import com.twinkling.math.parameterCurve.d2.ThirdBezier;
import com.twinkling.math.parameterCurve.d2.factory.ThirdBezierPropertyFactory;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class ThirdBezierStuffFactory implements ParameterCurveStuffFactory {
	private ThirdBezierPropertyFactory propertyFactory;
	private ThirdBezier bezier;
	private Anchor from;
	private Anchor to;
	
	public ThirdBezierStuffFactory(Anchor from, Anchor to, int pointCount) throws ImplementionException {
		this.from = from;
		this.to = to;
		bezier = ThirdBezier.createByPoints(
				from.getAnchor().discardY(),
				from.getHandle0().discardY(),
				to.getHandle1().discardY(),
				to.getAnchor().discardY());
		propertyFactory = new ThirdBezierPropertyFactory(bezier, pointCount);
	}
	
	public ThirdBezierStuffFactory(Vector3D point0, Vector3D point1, Vector3D point2, Vector3D point3, int pointCount) throws ImplementionException {
		from = new Anchor(point0, point1, null);
		to = new Anchor(point3, null, point2);
		bezier = ThirdBezier.createByPoints(
				point0.discardY(),
				point1.discardY(),
				point2.discardY(),
				point3.discardY());
		propertyFactory = new ThirdBezierPropertyFactory(bezier, pointCount);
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
	public List<Vector3D> getPoints(int pointCount) throws ImplementionException {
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
	public List<Anchor> cut(double t) throws ImplementionException {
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
		
		Vector2D a = fromPoint.discardY();
		Vector2D b = from.getHandle0().discardY();
		Vector2D c = to.getHandle1().discardY();
		Vector2D d = toPoint.discardY();
		
		Vector2D e = a.add(b.subtract(a).multiply(t));
		Vector2D f = b.add(c.subtract(b).multiply(t));
		Vector2D g = c.add(d.subtract(c).multiply(t));
		
		Vector2D h = e.add(f.subtract(e).multiply(t));
		Vector2D i = f.add(g.subtract(f).multiply(t));
		
		Vector2D j = h.add(i.subtract(h).multiply(t));
		
		from = from.setHandle0(e.addY(fromY));
		Anchor tAnchor = new Anchor(j.addY(tY), i.addY(tY), h.addY(tY));
		to = to.setHandle1(g.addY(toY));
		
		Anchor[] anchors = new Anchor[]{from, tAnchor, to};
		return Collections.unmodifiableList(Arrays.asList(anchors));
	}
}
