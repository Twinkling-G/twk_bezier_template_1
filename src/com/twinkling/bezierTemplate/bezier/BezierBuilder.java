package com.twinkling.bezierTemplate.bezier;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

import com.twinkling.bezierTemplate.curveStuffFactory.ParameterCurveSimpleFactory;
import com.twinkling.bezierTemplate.curveStuffFactory.ParameterCurveStuffSimpleFactory;
import com.twinkling.bezierTemplate.curveStuffFactory.fitter.LengthDifferenceFitter;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector3D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.sampler.FitMethod;

public class BezierBuilder {
	public static class Focus{
		public final int index;
		public final PointType pointType;
		
		public Focus(int index, PointType pointType) {
			this.index = index;
			this.pointType = pointType;
		}
		
		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			Focus other = (Focus) obj;
			return index == other.index && pointType == other.pointType;
		}
	}
	
	public static class PointLocation{
		public int index;
		public double t;
		public PointLocation(int index, double t) {
			this.index = index;
			this.t = t;
		}
	}

	private static final double CHECK_DISTANCE = 0.9;
	private static final ParameterCurveStuffSimpleFactory SIMPLE_FACTORY = 
			new ParameterCurveStuffSimpleFactory(new LengthDifferenceFitter(0.01));
	
	private Vector3D origin;
	private List<Anchor> anchors;
	private List<Focus> anchorFocusList;
	private List<Focus> handleFocusList;
	
	public BezierBuilder() {
		origin = Vector3D.ZERO;
		anchors = new ArrayList<>();
		anchorFocusList = new ArrayList<>();
		handleFocusList = new ArrayList<>();
	}
	
	public BezierBuilder(BezierBuilder builder) {
		origin = builder.origin;
		anchors = new ArrayList<>(builder.anchors);
		anchorFocusList = new ArrayList<>(builder.anchorFocusList);
		handleFocusList = new ArrayList<>(builder.handleFocusList);
	}
	
	

	public Focus click(Vector3D point) {
		point = point.subtract(origin);
		int index = findAnchor(point);
		if(index >= 0) {
			return new Focus(index, PointType.ANCHOR); 
		}
		index = findHandle0(point);
		if(index >= 0) {
			return new Focus(index, PointType.HANDLE0); 
		}
		index = findHandle1(point);
		if(index >= 0) {
			return new Focus(index, PointType.HANDLE1); 
		}
		return null;
	}
	
	public boolean addAnchor(Vector3D point){
		if(anchorFocusList.size() == 1) {
			Focus focus = anchorFocusList.get(0);
			anchors.add(focus.index + 1, new Anchor(point.subtract(origin)));
			setFocusUnchecked(new Focus(focus.index + 1, PointType.ANCHOR));
			return true;
		}else {
			int anchorCount = anchors.size();
			if(anchorCount == 0) {
				origin = point;
				anchors.add(new Anchor(Vector3D.ZERO));
			}else {
				anchors.add(new Anchor(point.subtract(origin)));
			}
			setFocusUnchecked(new Focus(anchorCount, PointType.ANCHOR));
			return true;
		}
	}
	
	public boolean addAnchors(Vector3D origin, List<Anchor> anchors) {
		int anchorCount = anchors.size();
		if(anchorCount == 0) return false;
		int index;
		if(anchorFocusList.size() == 1) {
			Vector3D disp = this.origin.subtract(origin);
			relocateAnchors(disp, anchors);
			Focus focus = anchorFocusList.get(0);
			index = focus.index + 1;
			this.anchors.addAll(index, anchors);
		}else {
			index = this.anchors.size();
			if(this.anchors.size() == 0) {
				this.origin = origin;
			}else {
				Vector3D disp = this.origin.subtract(origin);
				relocateAnchors(disp, anchors);
			}
			this.anchors.addAll(anchors);
		}
		clearFocus();
		for(int i = 0; i < anchorCount; i++) {
			anchorFocusList.add(new Focus(index + i, PointType.ANCHOR));
		}
		return true;
	}
	
	public boolean close(int index) {
		int anchorCount = anchors.size();
		if(index < anchorCount) {
			if(anchorFocusList.size() == 1) {
				int focusIndex = anchorFocusList.get(0).index;
				anchors.add(focusIndex + 1, anchors.get(index));
				setFocusUnchecked(new Focus(focusIndex, PointType.ANCHOR));
				return true;
			}else if(anchorFocusList.size() == 0) {
				anchors.add(anchors.get(index));
				setFocusUnchecked(new Focus(anchorCount, PointType.ANCHOR));
				return true;
			}	
		}
		return false;
	}
	
	//求吸附位置，PointLocation的index表示第i段贝塞尔曲线，PointLocation的t表示曲线中的位置。
	public PointLocation snapToCurve(Vector3D point) throws ImplementionException {
		point = point.subtract(origin);
		int anchorCount = anchors.size();
		if(anchorCount == 0) return null;
		
		Anchor lastAnchor = anchors.get(0);
		for(int i = 1; i < anchorCount; i ++) {
			Anchor curAnchor = anchors.get(i);
			ParameterCurve paramCurve = ParameterCurveSimpleFactory.getParameterCurve(lastAnchor, curAnchor);
			int pointCount = FitMethod.fitByLengthDifference(paramCurve, 0.01);
			List<Vector3D> points = SIMPLE_FACTORY.getParameterCurveStuffFactory(lastAnchor, curAnchor).getPoints(pointCount);
	
			double t = snap(point, points);
			if(t >= 0) {
				return new PointLocation(i - 1, t);
			}
			lastAnchor = curAnchor;
		}
		return null;
	}
	
	//求吸附位置，PointLocation的index表示第i个锚点，PointLocation的t表示锚点手柄上的位置。
	public PointLocation snapToHandle0(Vector3D point) throws ImplementionException {
		point = point.subtract(origin);
		int i = 0;
		for(Anchor anchor : anchors) {
			Vector3D handle = anchor.getHandle0();
			if(handle != null) {
				Vector3D o = anchor.getAnchor();
				ParameterCurve paramCurve = ParameterCurveSimpleFactory.getParameterCurve(o, handle);
				int pointCount = FitMethod.fitByLengthDifference(paramCurve, 0.01);
				List<Vector3D> points = SIMPLE_FACTORY.getParameterCurveStuffFactory(o, handle).getPoints(pointCount);
				
				double t = snap(point, points);
				if(t >= 0) {
					return new PointLocation(i, t);
				}
			}
			i ++;
		}
		return null;
	}
	
	//求吸附位置，PointLocation的index表示第i个锚点，PointLocation的t表示锚点手柄上的位置。
	public PointLocation snapToHandle1(Vector3D point) throws ImplementionException {
		point = point.subtract(origin);
		int i = 0;
		for(Anchor anchor : anchors) {
			Vector3D handle = anchor.getHandle1();
			if(handle != null) {
				Vector3D o = anchor.getAnchor();
				ParameterCurve paramCurve = ParameterCurveSimpleFactory.getParameterCurve(o, handle);
				int pointCount = FitMethod.fitByLengthDifference(paramCurve, 0.01);
				List<Vector3D> points = SIMPLE_FACTORY.getParameterCurveStuffFactory(o, handle).getPoints(pointCount);
				
				double t = snap(point, points);
				if(t >= 0) {
					return new PointLocation(i, t);
				}
			}
			i ++;
		}
		return null;
	}
	 
	public boolean cut(int index, double t) throws ImplementionException {
		List<Anchor> result = SIMPLE_FACTORY.getParameterCurveStuffFactory(anchors.get(index), anchors.get(index + 1)).cut(t);
		anchors.set(index, result.get(0));
		anchors.add(index + 1, result.get(1));
		anchors.set(index + 2, result.get(2));
		return true;
	}
	
	public boolean pullDoubleHandles(Vector3D point) {
		if(handleFocusList.size() == 1 && anchorFocusList.size() == 0) {
			Focus focus = handleFocusList.get(0);
			Anchor anchor = anchors.get(focus.index);
			Vector3D o = anchor.getAnchor();
			point = point.subtract(origin).setY(o.getY());
			
			if(focus.pointType == PointType.HANDLE0) {
				Vector3D handle1 = anchor.getHandle1();
				double handle0Len = point.getDistance(o);
				double ratio = handle1.getDistance(o) / handle0Len;
				if(Double.isFinite(ratio)){
					anchor = anchor.setHandle0(point);
					if(handle1 != null) {
						anchor = anchor.setHandle1(point.subtract(o).multiply(-ratio).add(o));
					}
				}else{
					anchor = anchor.setHandle0(null);
					handleFocusList.remove(focus);
				}
			}else {
				Vector3D handle0 = anchor.getHandle0();
				double handle1Len = point.getDistance(o);
				double ratio = handle0.getDistance(o) / handle1Len;
				if(Double.isFinite(ratio)) {
					anchor = anchor.setHandle1(point);
					if(handle0 != null) {
						anchor = anchor.setHandle0(point.subtract(o).multiply(-ratio).add(o));
					}
				}else {
					anchor = anchor.setHandle1(null);
					handleFocusList.remove(focus);
				}
			}
			anchors.set(focus.index, anchor);
			return true;
		}
		return false;
	}
	
	public boolean setDoubleHandles(Vector3D point) {
		if(handleFocusList.size() == 0 && anchorFocusList.size() == 1) {
			Focus focus = anchorFocusList.get(0);
			Anchor anchor = anchors.get(focus.index);
			Vector3D o = anchor.getAnchor();
			point = point.subtract(origin).setY(anchor.getAnchor().getY());
			if(point.equals(o)) {
				anchor = new Anchor(o);
			}else {
				anchor = anchor.setDoubleHandles(point);
			}
			anchors.set(focus.index, anchor);
			return true;
		}
		return false;
	}
	
	public boolean stretchHandle(double factor) {
		if(handleFocusList.size() + anchorFocusList.size() == 0) return false;
		List<Focus> removeFocusList = new ArrayList<>(); 
		for(Focus focus : handleFocusList)  {
			Anchor anchor = anchors.get(focus.index);
			Vector3D o = anchor.getAnchor();
			if(focus.pointType == PointType.HANDLE0){
				if(factor == 0) {
					anchor = anchor.setHandle0(null);
					removeFocusList.add(focus);
				}else {
					anchor = anchor.setHandle0(o.add(anchor.getHandle0().subtract(o).multiply(factor)));
				}
			}else {
				if(factor == 0) {
					anchor = anchor.setHandle1(null);
					removeFocusList.add(focus);
				}else {
					anchor = anchor.setHandle1(o.add(anchor.getHandle1().subtract(o).multiply(factor)));
				}
			}
			anchors.set(focus.index, anchor);
		}
		for(Focus focus : removeFocusList) {
			handleFocusList.remove(focus);
		}
		
		for(Focus focus : anchorFocusList) {
			Anchor anchor = anchors.get(focus.index); 
			Vector3D o = anchor.getAnchor();
			Vector3D handle = anchor.getHandle0();
			if(handle != null){
				if(factor == 0) {
					anchor = anchor.setHandle0(null);
				}else {
					anchor = anchor.setHandle0(o.add(handle.subtract(o).multiply(factor)));
				}
			}
			handle = anchor.getHandle1();
			if(handle != null) {
				if(factor == 0) {
					anchor = anchor.setHandle1(null);
				}else {
					anchor = anchor.setHandle1(o.add(handle.subtract(o).multiply(factor)));
				}
			}
			anchors.set(focus.index, anchor);
		}
		return true;
	}
	
	public boolean move(Vector3D disp) {
		if(anchorFocusList.size() == anchors.size()) {
			origin = origin.add(disp);
			return true;
		}else {
			if(handleFocusList.size() + anchorFocusList.size() == 0) return false;
			List<Focus> removeFocusList = new ArrayList<>(); 
			for(Focus focus : handleFocusList)  {
				Anchor anchor = anchors.get(focus.index);
				if(focus.pointType == PointType.HANDLE0){
					anchor = anchor.setHandle0(anchor.getHandle0().add(disp.setY(0)));
					if(anchor.getHandle0().equals(anchor.getAnchor())) {
						anchor = anchor.setHandle0(null);
						removeFocusList.add(focus);
					}
				}else {
					anchor = anchor.setHandle1(anchor.getHandle1().add(disp.setY(0)));
					if(anchor.getHandle1().equals(anchor.getAnchor())) {
						anchor = anchor.setHandle1(null);
						removeFocusList.add(focus);
					}
				}
				anchors.set(focus.index, anchor);
			}
			for(Focus focus : removeFocusList) {
				handleFocusList.remove(focus);
			}
			
			for(Focus focus : anchorFocusList) {
				Anchor anchor = anchors.get(focus.index); 
				anchor = anchor.move(disp);
				anchors.set(focus.index, anchor);
			}
			
			
			disp = anchors.get(0).getAnchor();
			origin = origin.add(disp);
			relocateAnchors(disp, anchors);
			return true;
		}
	}
	
	public boolean remove() {
		if(anchorFocusList.size() == anchors.size()) {
			clear();
			return true;
		}else {
			if(handleFocusList.size() + anchorFocusList.size() == 0) return false;
			for(Focus focus : handleFocusList) {
				Anchor anchor = anchors.get(focus.index);
				if(focus.pointType == PointType.HANDLE0) {
					anchor = anchor.setHandle0(null);
				}else {
					anchor = anchor.setHandle1(null);
				}
				anchors.set(focus.index, anchor);
			}
			
			Collections.sort(anchorFocusList, new Comparator<Focus>() {
				@Override
				public int compare(Focus a, Focus b) {
					return b.index - a.index;
				}				
			});
			for(Focus focus : anchorFocusList) {
				anchors.remove(focus.index);
			}
			
			clearFocus();
			Vector3D disp = anchors.get(0).getAnchor();
			origin = origin.add(disp);
			relocateAnchors(disp, anchors);
			return true;
		}
	}

	public boolean clear() {
		anchors = new ArrayList<>();
		clearFocus();
		return true;
	}
	
	public boolean rotate(Vector3D axis, double radian) {
		if(handleFocusList.size() + anchorFocusList.size() == 0) return false;
		axis = axis.subtract(origin).setY(0);
		double sin = Math.sin(radian);
		double cos = Math.cos(radian);
		
		for(Focus focus : handleFocusList) {
			Anchor anchor = anchors.get(focus.index);
			if(focus.pointType == PointType.HANDLE0) {
				Vector3D handle = anchor.getHandle0().subtract(axis);
				double x = handle.getX();
				double z = handle.getZ();
				anchor = anchor.setHandle0(axis.add(x * cos - z * sin, handle.getY(), x * sin + z * cos));
			}else {
				Vector3D handle = anchor.getHandle1().subtract(axis);
				double x = handle.getX();
				double z = handle.getZ();
				anchor = anchor.setHandle1(axis.add(x * cos - z * sin, handle.getY(), x * sin + z * cos));
			}
			anchors.set(focus.index, anchor);
		}
		
		for(Focus focus : anchorFocusList) {
			Anchor anchor = anchors.get(focus.index);
			Vector3D o = anchor.getAnchor().subtract(axis);
			double x = o.getX();
			double z = o.getZ();
			Vector3D newO = axis.add(x * cos - z * sin, o.getY(), x * sin + z * cos);
			
			Vector3D handle = anchor.getHandle0();
			Vector3D newHandle0 = null;
			if(handle != null) {
				handle = handle.subtract(axis);
				x = handle.getX();
				z = handle.getZ();
				newHandle0 = axis.add(x * cos - z * sin, handle.getY(), x * sin + z * cos);
			}
			
			handle = anchor.getHandle1();
			Vector3D newHandle1 = null;
			if(handle != null) {
				handle = handle.subtract(axis);
				x = handle.getX();
				z = handle.getZ();
				newHandle1 = axis.add(x * cos - z * sin, handle.getY(), x * sin + z * cos);
			}
			anchors.set(focus.index, new Anchor(newO, newHandle0, newHandle1));
		}
		return true;
	}
	
	public boolean scale(Vector3D axis, Vector3D factor) {
		if(handleFocusList.size() + anchorFocusList.size() == 0) return false;
		axis = axis.subtract(origin).setY(0);
		
		for(Focus focus : handleFocusList) {
			Anchor anchor = anchors.get(focus.index);
			if(focus.pointType == PointType.HANDLE0) {
				anchor = anchor.setHandle0(anchor.getHandle0().subtract(axis).multiply(factor).add(axis));
			}else {
				anchor = anchor.setHandle1(anchor.getHandle1().subtract(axis).multiply(factor).add(axis));
			}
			anchors.set(focus.index, anchor);
		}
		
		for(Focus focus : anchorFocusList) {
			Anchor anchor = anchors.get(focus.index);
			Vector3D newO = anchor.getAnchor().subtract(axis).multiply(factor).add(axis);
			
			Vector3D handle = anchor.getHandle0();
			Vector3D newHandle0 = null;
			if(handle != null) {
				newHandle0 = anchor.getHandle0().subtract(axis).multiply(factor).add(axis);
			}
			
			handle = anchor.getHandle1();
			Vector3D newHandle1 = null;
			if(handle != null) {
				newHandle1 = anchor.getHandle1().subtract(axis).multiply(factor).add(axis);
			}
			anchors.set(focus.index, new Anchor(newO, newHandle0, newHandle1));
		}
		return true;
	}
	
	public boolean reverse() {
		int anchorCount = anchors.size();
		if(anchorCount == 0) return false;
		
		Collections.reverse(anchors);
		for(int i = 0; i < anchorCount; i ++) {
			anchors.set(i, anchors.get(i).reverse());
		}
		
		
		int handleFocusCount = handleFocusList.size();
		for(int i = 0; i < handleFocusCount; i ++) {
			Focus focus = handleFocusList.get(i);
			handleFocusList.set(i, new Focus(anchorCount - 1 - focus.index, 
					focus.pointType == PointType.HANDLE0 ? PointType.HANDLE1 : PointType.HANDLE0));
		}
		int anchorFocusCount = anchorFocusList.size();
		for(int i = 0; i < anchorFocusCount; i ++) {
			Focus focus = anchorFocusList.get(i);
			anchorFocusList.set(i, new Focus(anchorCount - 1 - focus.index, PointType.ANCHOR));
		}
		
		Vector3D disp = anchors.get(0).getAnchor();
		origin = origin.add(disp);
		relocateAnchors(disp, anchors);
		return true;
	}
	
	public boolean addHelix(Vector3D center, double xRadius, double zRadius, double height, 
			int repeatCount, double coefficient, boolean anticlockwise) {
		double y = 0;
		double[] dy = {0, height / 4, height / 2, height * 3 / 4};
		Anchor[] helix = new Anchor[(repeatCount << 2) + 1];
		int index = 0;
		
		double xAnchorDisp = xRadius;
		double zAnchorDisp = anticlockwise ? -zRadius : zRadius;
		if(coefficient == 0) {
			while(repeatCount > 0){
				repeatCount --;
				double pointY = y + dy[0];
				helix[index ++] = new Anchor(new Vector3D(xAnchorDisp, pointY, 0));
				pointY = y + dy[1];
				helix[index ++] = new Anchor(new Vector3D(0, pointY, -zAnchorDisp));
				pointY = y + dy[2];
				helix[index ++] = new Anchor(new Vector3D(-xAnchorDisp, pointY, 0));
				pointY = y + dy[3];
				helix[index ++] = new Anchor(new Vector3D(0, pointY, zAnchorDisp));
				y += height;
			}
			helix[index ++] = new Anchor(new Vector3D(xAnchorDisp, y, 0));
		}else {
			double xHandleDisp = xRadius * coefficient;
			double zHandleDisp = (anticlockwise ? -zRadius : zRadius) * coefficient;
			while(repeatCount > 0){
				repeatCount --;
				double pointY = y + dy[0];
				helix[index ++] = new Anchor(
						new Vector3D(xAnchorDisp, pointY, 0),
						new Vector3D(xAnchorDisp, pointY, -zHandleDisp),
						new Vector3D(xAnchorDisp, pointY,  zHandleDisp));
				pointY = y + dy[1];
				helix[index ++] = new Anchor(
						new Vector3D( 0          , pointY, -zAnchorDisp),
						new Vector3D(-xHandleDisp, pointY, -zAnchorDisp),
						new Vector3D( xHandleDisp, pointY, -zAnchorDisp));
				pointY = y + dy[2];
				helix[index ++] = new Anchor(
						new Vector3D(-xAnchorDisp, pointY, 0),
						new Vector3D(-xAnchorDisp, pointY,  zHandleDisp),
						new Vector3D(-xAnchorDisp, pointY, -zHandleDisp));
				pointY = y + dy[3];
				helix[index ++] = new Anchor(
						new Vector3D( 0          , pointY, zAnchorDisp),
						new Vector3D( xHandleDisp, pointY, zAnchorDisp),
						new Vector3D(-xHandleDisp, pointY, zAnchorDisp));
				y += height;
			}
			helix[index ++] = new Anchor(
					new Vector3D(xAnchorDisp, y, 0),
					new Vector3D(xAnchorDisp, y, -zHandleDisp),
					new Vector3D(xAnchorDisp, y,  zHandleDisp));
		}
		addAnchors(center, Arrays.asList(helix));
		return true;
	}
	
	
	public List<Focus> getAnchorFocusList(){
		return Collections.unmodifiableList(anchorFocusList);
	}
	
	public List<Focus> getHandleFocusList(){
		return Collections.unmodifiableList(handleFocusList);
	}

	public boolean addFocus(Focus focus) {
		if(focus.pointType == PointType.ANCHOR) {
			if(focus.index < anchors.size() && !anchorFocusList.contains(focus)) {
				anchorFocusList.add(focus);
				handleFocusList.remove(new Focus(focus.index, PointType.HANDLE0));
				handleFocusList.remove(new Focus(focus.index, PointType.HANDLE1));
				return true;
			}
		}else {
			if(focus.index < anchors.size()
					&& !anchorFocusList.contains(new Focus(focus.index, PointType.ANCHOR))
					&& (
							focus.pointType == PointType.HANDLE0 && anchors.get(focus.index).getHandle0() != null
							|| focus.pointType == PointType.HANDLE1 && anchors.get(focus.index).getHandle1() != null)
					&& !handleFocusList.contains(focus)) {
				handleFocusList.add(focus);
				return true;
			}
		}
		return false;
	}
	
	public boolean removeFocus(Focus focus) {
		if(focus.pointType == PointType.ANCHOR) {
			return anchorFocusList.remove(focus);
		}else {
			return handleFocusList.remove(focus);
		}
	}
	
	public boolean setFocus(Focus focus) {
		if(focus.index < anchors.size()) {
			Anchor anchor = anchors.get(focus.index);
			if(focus.pointType == PointType.ANCHOR
					|| focus.pointType == PointType.HANDLE0 && anchor.getHandle0() != null
					|| focus.pointType == PointType.HANDLE1 && anchor.getHandle1() != null) {
				setFocusUnchecked(focus);
				return true;
			} 
		}
		return false;
	}
	
	public boolean addFocuses(Collection<Focus> focuses) {
		boolean change = false;
		for(Focus focus : focuses) {
			change |= addFocus(focus);
		}
		return change;
	}
	
	public boolean removeFocuses(Collection<Focus> focuses) {
		boolean change = false;
		for(Focus focus : focuses) {
			change |= removeFocus(focus);
		}
		return change;
	}

	public boolean setFocuses(Collection<Focus> focuses) {
		boolean change = false;
		Iterator<Focus> iter = focuses.iterator();
		while(iter.hasNext()) {
			if(setFocus(iter.next())) {
				change = true;
				break;
			}
		}
		while(iter.hasNext()) {
			addFocus(iter.next());
		}
		return change;
	}
	
	public boolean reverseFocus() {
		int anchorCount = anchors.size();
		List<Focus> newAnchorFocusList = new ArrayList<>(anchorCount);
		for(int i = 0; i < anchorCount; i ++) {
			newAnchorFocusList.add(new Focus(i, PointType.ANCHOR));
		}
		for(Focus focus : anchorFocusList) {
			newAnchorFocusList.remove(focus);
		}
		
		anchorFocusList = newAnchorFocusList;
		handleFocusList = new ArrayList<>();
		return true;
	}
	
	public boolean focusAll() {
		int anchorCount = anchors.size();
		anchorFocusList = new ArrayList<>(anchorCount);
		handleFocusList = new ArrayList<>();
		for(int i = 0; i < anchorCount; i ++) {
			anchorFocusList.add(new Focus(i, PointType.ANCHOR));
		}
		return true;
	}
	
	public boolean clearFocus() {
		anchorFocusList = new ArrayList<>();
		handleFocusList = new ArrayList<>();
		return true;
	}
	
	public void setAnchors(List<Anchor> anchors) {
		this.anchors = anchors;
		clearFocus();
	}
	
	public List<Anchor> getAnchors() {
		return Collections.unmodifiableList(anchors);
	}

	public void setOrigin(Vector3D origin) {
		this.origin = origin;
	}
	
	public Vector3D getOrigin() {
		return origin;
	}

	public Vector3D getAverageFocusPoint() throws FloatDivisionException {
		Vector3D ave = Vector3D.ZERO;
		for(Focus focus : anchorFocusList) {
			ave = ave.add(anchors.get(focus.index).getAnchor());
		}
		for(Focus focus : handleFocusList) {
			if(focus.pointType == PointType.HANDLE0) {
				ave = ave.add(anchors.get(focus.index).getHandle0());
			}else {
				ave = ave.add(anchors.get(focus.index).getHandle1());
			}
		}
		
		return ave.divide(handleFocusList.size() + anchorFocusList.size());
	}
	
	private void relocateAnchors(Vector3D disp, List<Anchor> anchors) {
		int anchorCount = anchors.size();
		if(!disp.equals(Vector3D.ZERO)) {
			for(int i = 0; i < anchorCount; i ++) {
				Anchor anchor = anchors.get(i);
				anchors.set(i, anchor.moveTo(anchor.getAnchor().subtract(disp)));
			}
		}
	}
	
	private int findAnchor(Vector3D point) {
		int index = 0;
		for(Anchor anchor : anchors){
			if(point.getDistance(anchor.getAnchor()) <= CHECK_DISTANCE) return index;
			index++;
		}
		return -1;
	}
	
	private int findHandle0(Vector3D point) {
		int index = 0;
		for(Anchor anchor : anchors){
			Vector3D handle = anchor.getHandle0();
			if(handle != null && point.getDistance(handle) <= CHECK_DISTANCE) return index;			
			index++;
		}
		return -1;
	}
	
	
	private int findHandle1(Vector3D point) {
		int index = 0;
		for(Anchor anchor : anchors){
			Vector3D handle = anchor.getHandle1();
			if(handle != null && point.getDistance(handle) <= CHECK_DISTANCE) return index;
			index++;
		}
		return -1;
	}
	
	//吸附到t值对应的位置，返回0到1，闭区间
	private double snap(Vector3D point, List<Vector3D> points) {
		int pointCount = points.size();
		for(int i = 0; i < pointCount; i ++) {
			double dist = point.getDistance(points.get(i));
			if(dist <= CHECK_DISTANCE) {
				double lastDist;
				do {
					i ++;
					if(i == pointCount) {
						return -1;
					}
					lastDist = dist;
					dist = point.getDistance(points.get(i));
				}while(dist <= lastDist);
				i --;
				return (double)i / pointCount;
			}
			i ++;
		}
		return -1;
	}
	
	private void setFocusUnchecked(Focus focus) {
		clearFocus();
		if(focus.pointType == PointType.ANCHOR) {
			anchorFocusList.add(focus);
		}else {
			handleFocusList.add(focus);
		}
	}
}
