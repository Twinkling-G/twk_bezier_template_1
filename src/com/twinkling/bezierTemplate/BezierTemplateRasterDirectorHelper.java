package com.twinkling.bezierTemplate;

import java.util.List;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.bezierTemplate.curveStuffFactory.ParameterCurveStuffFactory;
import com.twinkling.bezierTemplate.curveStuffFactory.ParameterCurveStuffSimpleFactory;
import com.twinkling.bezierTemplate.curveStuffFactory.fitter.LengthDifferenceFitter;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector3D;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;

public class BezierTemplateRasterDirectorHelper {
	private static final ParameterCurveStuffSimpleFactory SIMPLE_FACTORY = 
			new ParameterCurveStuffSimpleFactory(new LengthDifferenceFitter(0.01));
	
	private List<Anchor> anchors;
	private Vector3D origin;
	private ParameterCurveStuffFactory factory;
	private double height;
	private Vector3D bezierOrigin;
	
	
	public BezierTemplateRasterDirectorHelper(Vector3D origin, List<Anchor> anchors) {
		this.anchors = anchors;
		this.origin = origin;
	}
	
	public int getBezierCount() {
		return anchors.size() - 1;
	}
	
	public void direct(int index) throws ImplementionException {
		Anchor from = anchors.get(index);
		Anchor to = anchors.get(index + 1);
		Vector3D fromAnchor = from.getAnchor();
		Vector3D toAnchor = to.getAnchor();
		
		height = toAnchor.getY() - fromAnchor.getY();
		bezierOrigin = origin.add(fromAnchor);
		
		Vector3D disp = fromAnchor.multiply(-1);
		from = from.move(disp);
		to = to.move(disp);
		factory = SIMPLE_FACTORY.getParameterCurveStuffFactory(from, to);
	}
	
	public ParameterCurve getParameterCurve() {
		return factory.getParameterCurve();
	}
	
	public ParameterCurve getDerCurve() {
		return factory.getDerCurve();
	}

	public DisplacementMeasurer getDisplacementMeasurer() {
		return factory.getDisplacementMeasurer();
	}

	public LengthMeasurer getLengthMeasurer() {
		return factory.getLengthMeasurer();
	}

	public double getHeight() {
		return height;
	}
	
	public Vector3D getBezierOrigin() {
		return bezierOrigin;
	}
	
	public List<Anchor> getAnchors(){
		return anchors;
	}
}
	
