package com.twinkling.bezierTemplate.curveStuffFactory;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.math.Vector3D;
import com.twinkling.math.parameterCurve.d2.Line;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.SecondBezier;
import com.twinkling.math.parameterCurve.d2.ThirdBezier;

public class ParameterCurveSimpleFactory {
	public static ParameterCurve getParameterCurve(Anchor from, Anchor to) {
		Vector3D fromHandle0 = from.getHandle0();
		Vector3D toHandle1 = to.getHandle1();
		if(fromHandle0 == null && toHandle1 == null) {
			return Line.createByPoints(from.getAnchor().discardY(), to.getAnchor().discardY());
		}else if(fromHandle0 != null ^ toHandle1 != null){ 
			return SecondBezier.createByPoints(
					from.getAnchor().discardY(), 
					(fromHandle0 == null ? toHandle1 : fromHandle0).discardY(),
					to.getAnchor().discardY());
		}else {
			return ThirdBezier.createByPoints(
					from.getAnchor().discardY(),
					fromHandle0.discardY(),
					toHandle1.discardY(),
					to.getAnchor().discardY());
		}
	}
	
	public static ParameterCurve getParameterCurve(Vector3D from, Vector3D to) {
		return Line.createByPoints(from.discardY(), to.discardY());
	}
	
	public static ParameterCurve getParameterCurve(Vector3D point0, Vector3D point1, Vector3D point2) {
		return SecondBezier.createByPoints(
				point0.discardY(), 
				point1.discardY(),
				point2.discardY());
	}
	
	public static ParameterCurve getParameterCurve(Vector3D point0, Vector3D point1, Vector3D point2, Vector3D point3) {
		return ThirdBezier.createByPoints(
				point0.discardY(),
				point1.discardY(),
				point2.discardY(),
				point3.discardY());
	}
	
	
}
