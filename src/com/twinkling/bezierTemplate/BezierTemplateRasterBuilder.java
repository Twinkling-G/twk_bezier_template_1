package com.twinkling.bezierTemplate;

import java.util.List;

import com.sk89q.worldedit.world.block.BlockState;
import com.twinkling.math.Vector3D;
import com.twinkling.math.parameterCurve.d2.ParameterCurve;
import com.twinkling.math.parameterCurve.d2.measurer.DisplacementMeasurer;
import com.twinkling.math.parameterCurve.measurer.LengthMeasurer;
import com.twinkling.worldedit.OutputBlockContainer;

public class BezierTemplateRasterBuilder {
	private List<OutputBlockContainer> outputBlockContainers;
	private Vector3D origin;
	private ParameterCurve paramCurve;
	private ParameterCurve derCurve;
	private DisplacementMeasurer displacementMeasurer;
	private LengthMeasurer lengthMeasurer;
	private Boolean removeAir = false;
	private Boolean lineMode = false;
	private double bandWidth = 1;

	private List<BlockState> blocks;
	private double blocksOffset = 0;
	private double blocksRate = 1;

	private double height = 0;
	private double heightOffset = 0;
	private double heightRate = 1;
	
	public void setOutputBlockContainers(List<OutputBlockContainer> outputBlockContainers) {
		this.outputBlockContainers = outputBlockContainers;
	}
	public void setOrigin(Vector3D origin) {
		this.origin = origin;
	}
	public void setParameterCurve(ParameterCurve paramCurve, ParameterCurve derCurve) {
		this.paramCurve = paramCurve;
		this.derCurve = derCurve;
	}
	public void setDisplacementMeasurer(DisplacementMeasurer displacementMeasurer) {
		this.displacementMeasurer = displacementMeasurer;
	}
	public void setLengthMeasurer(LengthMeasurer lengthMeasurer) {
		this.lengthMeasurer = lengthMeasurer;
	}
	public void setRemoveAir(Boolean removeAir) {
		this.removeAir = removeAir;
	}
	public void setLineMode(Boolean lineMode) {
		this.lineMode = lineMode;
	}
	public void setBandWidth(double bandWidth) {
		this.bandWidth = bandWidth;
	}
	public void setBlocks(List<BlockState> blocks) {
		this.blocks = blocks;
	}
	public void setBlocksOffset(double blocksOffset) {
		this.blocksOffset = blocksOffset;
	}
	public void setBlocksRate(double blocksRate) {
		this.blocksRate = blocksRate;
	}
	public void setHeight(double height) {
		this.height = height;
	}
	public void setHeightOffset(double heightOffset) {
		this.heightOffset = heightOffset;
	}
	public void setHeightRate(double heightRate) {
		this.heightRate = heightRate;
	}

	public BezierTemplateRaster build() {
		return new BezierTemplateRaster(outputBlockContainers, origin, 
				paramCurve, derCurve,
				displacementMeasurer, lengthMeasurer, 
				removeAir, lineMode, bandWidth,
				blocks, blocksOffset, blocksRate, 
				height, heightOffset, heightRate); 
	}
}
