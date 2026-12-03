package com.twinkling.worldedit;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormat;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardFormats;
import com.sk89q.worldedit.extent.clipboard.io.ClipboardWriter;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.world.block.BlockState;

public class SchemSaver implements OutputBlockContainer {
	protected static class BlockOperation{
		public BlockVector3 point;
		public BlockState block;
		public BlockOperation(BlockVector3 point, BlockState block) {
			this.point = point;
			this.block = block;
		}
		
		@Override
		public boolean equals(Object obj) {
			if (this == obj)
				return true;
			if (obj == null)
				return false;
			if (getClass() != obj.getClass())
				return false;
			BlockOperation other = (BlockOperation) obj;
			return Objects.equals(block, other.block) && Objects.equals(point, other.point);
		}
	}
	
	protected Set<BlockOperation> blockOperations = new HashSet<>();
	
	@Override
	public void setBlock(BlockVector3 point, BlockState block) {
		blockOperations.add(new BlockOperation(point, block));
	}

	public void save(File schemFile) throws IOException, WorldEditException {
		BufferedOutputStream schem = new BufferedOutputStream(new FileOutputStream(schemFile));
		if(blockOperations.size() == 0){
			schem.close();
			return;	
		}
		
		BlockVector3 point = blockOperations.iterator().next().point;
		double minX = point.getX();
		double maxX = minX;
		double minY = point.getY();
		double maxY = minY;
		double minZ = point.getZ();
		double maxZ = minZ;
		for(BlockOperation op : blockOperations) {
			point = op.point;
			double x = point.getX();
			double y = point.getY();
			double z = point.getZ();

			if(x > maxX){
				maxX = x;
			}else if(x < minX){
				minX = x;
			}
			if(y > maxY){
				maxY = y;
			}else if(y < minY){
				minY = y;
			}
			if(z > maxZ){
				maxZ = z;
			}else if(z < minZ){
				minZ = z;
			}
		}

		BlockVector3 minPoint = BlockVector3.at(minX, minY, minZ);
		BlockVector3 maxPoint = BlockVector3.at(maxX, maxY, maxZ);
		Clipboard clipboard = new BlockArrayClipboard(new CuboidRegion(minPoint,maxPoint));
		for(BlockOperation op : blockOperations) {
			clipboard.setBlock(op.point, op.block);
		}

		ClipboardFormat format = ClipboardFormats.findByFile(schemFile);
		ClipboardWriter writer = format.getWriter(schem);
		writer.write(clipboard);
		writer.close();
	}

}
