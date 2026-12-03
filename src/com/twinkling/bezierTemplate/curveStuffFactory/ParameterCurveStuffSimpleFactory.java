package com.twinkling.bezierTemplate.curveStuffFactory;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.bezierTemplate.curveStuffFactory.fitter.Fitter;
import com.twinkling.bezierTemplate.curveStuffFactory.fitter.LengthDifferenceFitter;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector3D;
import com.twinkling.math.parameterCurve.d2.SecondBezier;
import com.twinkling.math.parameterCurve.d2.ThirdBezier;

public class ParameterCurveStuffSimpleFactory {
	private Fitter fitter;
	
	public ParameterCurveStuffSimpleFactory(Fitter fitter) {
		this.fitter = fitter;
	}
	
	public ParameterCurveStuffSimpleFactory() {
		fitter = new LengthDifferenceFitter(0.01);
	}


	public ParameterCurveStuffFactory getParameterCurveStuffFactory(Anchor from, Anchor to) throws ImplementionException  {
		Vector3D fromHandle0 = from.getHandle0();
		Vector3D toHandle1 = to.getHandle1();
		if(fromHandle0 == null && toHandle1 == null) {
			return new LineStuffFactory(from, to);
		}else if(fromHandle0 != null ^ toHandle1 != null) {
			return new SecondBezierStuffFactory(
					from, to, 
					fitter.fit(ParameterCurveSimpleFactory.getParameterCurve(from, to)));
		}else {
			return new ThirdBezierStuffFactory(
					from, to, 
					fitter.fit(ParameterCurveSimpleFactory.getParameterCurve(from, to)));
		}
	}
	
	public ParameterCurveStuffFactory getParameterCurveStuffFactory(Vector3D from, Vector3D to) {
		return new LineStuffFactory(from, to);
	}
	
	public ParameterCurveStuffFactory getParameterCurveStuffFactory(Vector3D point0, Vector3D point1, Vector3D point2) throws ImplementionException {
		return new SecondBezierStuffFactory(
				point0, point1, point2, 
				fitter.fit(SecondBezier.createByPoints(
						point0.discardY(), 
						point1.discardY(),
						point2.discardY())));
	}
	
	public ParameterCurveStuffFactory getParameterCurveStuffFactory(Vector3D point0, Vector3D point1, Vector3D point2, Vector3D point3) throws ImplementionException {
		return new ThirdBezierStuffFactory(
				point0, point1, point2, point3,
				fitter.fit(ThirdBezier.createByPoints(
						point0.discardY(),
						point1.discardY(),
						point2.discardY(),
						point3.discardY())));
	}
}
