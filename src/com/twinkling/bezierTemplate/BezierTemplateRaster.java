package com.twinkling.bezierTemplate;

import java.util.List;

import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockTypes;
import com.twinkling.exception.ImplementionException;
import com.twinkling.math.Vector2D;
import com.twinkling.math.Vector3D;
import com.twinkling.math.excption.FloatDivisionException;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;
import com.twinkling.raster.offsetCurveRaster.OffsetCurve2DRaster;
import com.twinkling.worldedit.OutputBlockContainer;
import com.twinkling.worldedit.SimpleRotationHelper;

public class BezierTemplateRaster extends OffsetCurve2DRaster {
	private List<OutputBlockContainer> outputBlockContainers;
	private Vector3D origin;
	private ParameterCurve paramCurve;
	private ParameterCurve derCurve;
	private DisplacementMeasurer displacementMeasurer;
	private LengthMeasurer lengthMeasurer;
	private Boolean removeAir;
	private Boolean lineMode;
	private double bandWidth;

	private List<BlockState> blocks;
	private double blocksOffset;
	private double blocksRate;
	
	private double height;
	private double heightOffset;
	private double heightRate;
	
	private double t;
	private double x;
	private double z;
	private double blockRadian;

	public BezierTemplateRaster(List<OutputBlockContainer> outputBlockContainers, Vector3D origin, 
			ParameterCurve paramCurve, 
			ParameterCurve derCurve,
			DisplacementMeasurer displacementMeasurer, 
			LengthMeasurer lengthMeasurer, 
			Boolean removeAir, Boolean lineMode, double bandWidth,
			List<BlockState> blocks, double blocksOffset, double blocksRate, 
			double height, double heightOffset, double heightRate) {
		this.outputBlockContainers = outputBlockContainers;
		this.origin = origin;
		this.paramCurve = paramCurve;
		this.derCurve = derCurve;
		this.displacementMeasurer = displacementMeasurer;
		this.lengthMeasurer = lengthMeasurer;
		this.removeAir = removeAir;
		this.lineMode = lineMode;
		this.bandWidth = bandWidth;
		this.blocks = blocks;
		this.blocksOffset = blocksOffset;
		this.blocksRate = blocksRate;
		this.height = height;
		this.heightOffset = heightOffset;
		this.heightRate = heightRate;
	}

	@Override
	public void setT(double t) throws ImplementionException {
		this.t = t;
		Vector2D der = derCurve.getVector(t);
		blockRadian = Math.atan2(der.getY(), der.getX()) - Math.PI / 2;
		if(blockRadian < 0){
			blockRadian += Math.PI * 2;
		}
	}

	@Override
	public void setPoint(Vector2D point) {
		x = point.getX();
		z = point.getY();
	}

	@Override
	public Vector2D alignPoint(Vector2D point) {
		double x = origin.getX();
		double z = origin.getZ();
		return point.add(x, z).floor().add(0.5, 0.5).subtract(x, z);
	}

	@Override
	public boolean getLineMode() {
		return lineMode;
	}

	@Override
	public double getBandWidth() {
		return bandWidth;
	}

	@Override
	public void setLineBlock() throws ImplementionException {
		double proportion = lengthMeasurer.getLength(t) / lengthMeasurer.getLength(1);
		if(!Double.isFinite(proportion)){
			throw new ImplementionException(new FloatDivisionException("curve is too short for computer to calculate."));
		}

		double blocksProportion = getProportion(proportion, blocksOffset, blocksRate);
		int blockIndex = (int)(blocksRate < 0 ? 
			Math.ceil(blocks.size() * blocksProportion) - 1 
			: Math.floor(blocks.size() * blocksProportion));
		BlockState block = blocks.get(blockIndex);
		if(removeAir && block.getBlockType().equals(BlockTypes.AIR)) return;
		block = rotateBlock(block);

		double heightProportion = getProportion(proportion, heightOffset, heightRate);
		double height = this.height * heightProportion;

		BlockVector3 point = BlockVector3.at(origin.getX() + x, origin.getY() + height, origin.getZ() + z);
		for(OutputBlockContainer outputBlockContainer: outputBlockContainers) {
			outputBlockContainer.setBlock(point, block);
		}
	}

	@Override
	public void setPatchBlock() throws ImplementionException {
		setLineBlock();
	}
	
	public double getFinalBlockProportion(){
		return getProportion(1, blocksOffset, blocksRate);
	}
	
	private double getProportion(double proportion, double offset, double rate){
		proportion = proportion * (rate < 0 ? -rate : rate) - offset;
		proportion = proportion - Math.floor(proportion);
		return rate < 0 ? 1 - proportion : proportion ;
	}

	private BlockState rotateBlock(BlockState block){
		double blockRadian = this.blockRadian;
		while(Math.PI / 4 <= blockRadian && blockRadian < Math.PI / 4 * 7){
			block = SimpleRotationHelper.rotato90OnY(block);
			blockRadian -= Math.PI / 2;
			if(blockRadian < 0){
				blockRadian += Math.PI * 2;
			}
		}
		return block;
	}
	
	public void make(double dstDisp) throws ImplementionException {
		if(outputBlockContainers.size() == 0) return;
		super.make(paramCurve, derCurve, dstDisp, displacementMeasurer);
	}
}
