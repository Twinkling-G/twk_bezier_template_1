package com.twinkling.raster.offsetCurveRaster;

import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;

public abstract class OffsetCurve2DRaster {
	
	private static class RoundSelector {
		private static final Vector2D[] round  = new Vector2D[8];
		static {
			round[0] = new Vector2D( 1,  0);
			round[1] = new Vector2D( 1,  1);
			round[2] = new Vector2D( 0,  1);
			round[3] = new Vector2D(-1,  1);
			round[4] = new Vector2D(-1,  0);
			round[5] = new Vector2D(-1, -1);
			round[6] = new Vector2D( 0, -1);
			round[7] = new Vector2D( 1, -1);
		}
		
		private boolean roundOnce = false;
		private int circleStart;
		private int ptr;
		
		public RoundSelector(double radian) {
			int i = 0;
			while(radian >= Math.PI / 8 && radian < Math.PI / 8 * 15){
				radian -= Math.PI / 4;
				i ++;
			}
			circleStart = i;
			ptr = i;
		}

		public Vector2D getCurrent(){
			return round[ptr];
		}
		
		public Vector2D anticlockwise() {
			ptr = ptr + 1 == 8 ? 0 : ptr + 1;
			roundOnce = ptr == circleStart;
			return round[ptr];
		}

		public Vector2D clockwise(){
			ptr = ptr - 1 < 0 ? 7 : ptr - 1;
			roundOnce = ptr == circleStart;
			return round[ptr];
		}

		public boolean hadRoundedOnce(){
			return roundOnce;
		}
	}

	//be called by makeCurve.
	public abstract void setT(double t) throws ImplementionException;
	
	//be called by makeCurve.
	public abstract void setPoint(Vector2D point) throws ImplementionException;

	//be called by makeCurve.
	public abstract Vector2D alignPoint(Vector2D point) throws ImplementionException;

	//be called by makeCurve.
	public abstract boolean getLineMode() throws ImplementionException;

	//be called by makeCurve.
	public abstract double getBandWidth() throws ImplementionException;

	//be called by makeCurve.
	public abstract void setLineBlock() throws ImplementionException;
	
	//be called by makeCurve.
	public abstract void setPatchBlock() throws ImplementionException;
	
	public void make(ParameterCurve paramCurve, ParameterCurve derCurve, double dstDisp, DisplacementMeasurer displacementMeasurer) throws ImplementionException {
		Vector2D endPoint = paramCurve.getVector(1); 	
		Vector2D endDer = derCurve.getVector(1); 
		Vector2D point;
		double t = 0;
		do{
			boolean restart = false;
			//计算理论上的游走起点
			Vector2D tPoint = paramCurve.getVector(t); 
			Vector2D tDer = derCurve.getVector(t);
			Vector2D tUnitNor;
			try {
				tUnitNor = new Vector2D(tDer.getY(), -tDer.getX()).unit();
			} catch (FloatDivisionException e) {
				t += 0.01;
				continue;
			}
			Vector2D offsetPoint = tPoint.add(tUnitNor.multiply(dstDisp));

			//计算实际上的游走起点
			point = alignPoint(offsetPoint);
				//向前游走
			double radian = Math.atan2(tDer.getY(), tDer.getX());
			if(radian < 0){
				radian += Math.PI * 2;
			}

			Vector2D nextPoint;
			RoundSelector roundSelector;
			do{
				roundSelector = new RoundSelector(radian);
				nextPoint = getNextSurroundingPoint(point, roundSelector, dstDisp, displacementMeasurer, t, false);
				if(nextPoint == null) {
					t += 0.01;
					restart = true;
					break;
				}
				point = nextPoint;
			}while(tDer.dot(point.subtract(tPoint)) < 0);
			if(restart) continue;
				//向后游走
			radian += Math.PI;
			if(radian >= Math.PI * 2){
				radian -= Math.PI * 2;
			}
			nextPoint = point;
			do{
				point = nextPoint;
				roundSelector = new RoundSelector(radian);
				nextPoint = getNextSurroundingPoint(point, roundSelector, dstDisp, displacementMeasurer, t, true);
				if(nextPoint == null){
					break;
				}
			}while(tDer.dot(nextPoint.subtract(tPoint)) >= 0);
				//检查修补点
			Vector2D patchPoint = point.add(roundSelector.clockwise());
			DisplacementMeasurer.DisplacementResult dispResult = displacementMeasurer.getNextDisplacement(patchPoint, t);
			setT(dispResult.t);
			setPoint(patchPoint);
			if(!getLineMode()
				&& tDer.dot(patchPoint.subtract(tPoint)) >= 0
				&& dispResult.t < 1
				&& dispResult.displacement > dstDisp - getBandWidth()){
					setPatchBlock();
				
			}

				//计算游走起点的t值。不可再检查修补点前更新t值，因为检查游走起点之前的修补点需要用到游走起点之前的t值
			dispResult = displacementMeasurer.getNextDisplacement(point, t);
			t = dispResult.t;

			//绘制偏移曲线
			while(t < 1){
				//放置t点对应的轮廓方块
				setT(t);
				setPoint(point);
				setLineBlock();
				//计算下一个实际点
				tDer = derCurve.getVector(t);
				if(tDer.equals(Vector2D.ZERO)) {
					t += 0.01;
					restart = true;
					break;
				}
				radian = Math.atan2(tDer.getY(), tDer.getX());
				if(radian < 0){
					radian += Math.PI * 2;
				}
				roundSelector = new RoundSelector(radian);
				nextPoint = getNextSurroundingPoint(point, roundSelector, dstDisp, displacementMeasurer, t, false);
				if(nextPoint == null){
					t += 0.01;
					restart = true;
					break;
				}
				//保存下一个实际点的t值
				dispResult = displacementMeasurer.getNextDisplacement(nextPoint, t);
				double nextT = dispResult.t == 1 && endDer.dot(nextPoint.subtract(endPoint)) < 0 ? t : dispResult.t;				

				// 放置修补方块
				patchPoint = point.add(roundSelector.anticlockwise());
				dispResult = displacementMeasurer.getNextDisplacement(patchPoint, t);
				double patchT = dispResult.t == 1 && endDer.dot(patchPoint.subtract(endPoint)) < 0 ? t : dispResult.t;
				setT(patchT);
				setPoint(patchPoint);
				if(!getLineMode()
					&& patchT < 1
					&& dispResult.displacement > dstDisp - getBandWidth()){
						setPatchBlock();
				}

				//更新实际点和t
				point = nextPoint;
				t = nextT;
			}
			if(restart) continue;
		}while(t < 1);
	}
	
	private Vector2D getNextSurroundingPoint(Vector2D point, RoundSelector roundSelector, double dstDisp, DisplacementMeasurer displacementMeasurer, double t, boolean backward) throws ImplementionException {
		//估计下一个实际点
		Vector2D nextPoint = point.add(roundSelector.getCurrent());
		//较准下一个实际点
		DisplacementMeasurer.DisplacementResult dispResult = displacementMeasurer.getNextDisplacement(nextPoint, t);
		double disp = dispResult.displacement;
	
		
		if(disp < dstDisp){//偏内
			double lastDisp;
			do{
				if(roundSelector.hadRoundedOnce()){
					return null;//较准失败，本段落结束	
				}
				nextPoint = point.add(backward ? roundSelector.anticlockwise() : roundSelector.clockwise());
				dispResult = displacementMeasurer.getNextDisplacement(nextPoint, t);
				lastDisp = disp;
				disp = dispResult.displacement;
			}while(disp <= dstDisp);
			nextPoint = point.add(backward ? roundSelector.clockwise() : roundSelector.anticlockwise());
			disp = lastDisp;
		}else if(disp > dstDisp){//偏外
			do{
				if(roundSelector.hadRoundedOnce()){
					return null;//较准失败，本段落结束
				}
				nextPoint = point.add(backward ? roundSelector.clockwise() : roundSelector.anticlockwise());
				dispResult = displacementMeasurer.getNextDisplacement(nextPoint, t);
				disp = dispResult.displacement;
			}while(disp > dstDisp);
		}
	
		return disp > dstDisp - 1 ? nextPoint : null;
	}
}