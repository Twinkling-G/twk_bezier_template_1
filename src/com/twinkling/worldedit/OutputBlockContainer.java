package com.twinkling.worldedit;

import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.world.block.BlockState;

public interface OutputBlockContainer {
	void setBlock(BlockVector3 point, BlockState block);
}
