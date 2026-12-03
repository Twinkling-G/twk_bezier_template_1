package com.twinkling.bezierTemplate;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockType;
import com.sk89q.worldedit.world.block.BlockTypes;
import com.twinkling.worldedit.SimpleRotationHelper;

public class ExampleReader {
	private int ySize;
	private int xSize;
	private int zSize;
	private List<List<List<BlockState>>> blocksMatrix;

	public ExampleReader(Extent extent, boolean bigEndian, boolean passByAir, boolean asynchronous, BlockType terminatorBlockType){
		BlockVector3 minPoint = extent.getMinimumPoint();
		BlockVector3 maxPoint = extent.getMaximumPoint();
		BlockVector3 origin = minPoint;
		Region region = new CuboidRegion(minPoint, maxPoint);
		xSize = region.getWidth();
		ySize = region.getHeight();
		zSize = region.getLength();
		
		blocksMatrix = new ArrayList<>(ySize);
		for(int y = 0; y < ySize; y ++) {
			List<List<BlockState>> blocksArray = new ArrayList<>(xSize);
			for(int x = 0; x < xSize; x ++) {
				int remappedX = bigEndian ? xSize - 1 - x : x;
				List<BlockState> blocks = new ArrayList<>(zSize);
				boolean fullAir = true;
				for(int z = 0 ; z < zSize ; z ++){
					BlockState block = extent.getBlock(origin.add(remappedX, y, z));
					BlockType type = block.getBlockType();
					if(asynchronous && type.equals(terminatorBlockType)) break;
					if(!type.equals(BlockTypes.AIR)) {
						fullAir = false;
					}
					if(bigEndian){
						block = SimpleRotationHelper.rotato180OnY(block);
					}
					blocks.add(block);
				}
				blocksArray.add(passByAir && fullAir ? Collections.emptyList() : blocks);
			}
			blocksMatrix.add(blocksArray);
		}
	}

	public int getXSize(){
		return xSize;
	}

	public int getYSize(){
		return ySize;
	}

	public int getZSize(){
		return zSize;
	}

	public List<BlockState> getBlocks(int x, int y){
		return Collections.unmodifiableList(blocksMatrix.get(y).get(x));
	}
}
