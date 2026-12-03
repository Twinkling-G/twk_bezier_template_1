package com.twinkling.worldedit;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.MaxChangedBlocksException;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.world.block.BlockState;

public class EditSessionOutputBlockContainer implements OutputBlockContainer {
	private EditSession editSession;
	
	public EditSessionOutputBlockContainer(EditSession editSession) {
		this.editSession = editSession;
	}

	@Override
	public void setBlock(BlockVector3 point, BlockState block) {
		try {
			editSession.setBlock(point, block);
		} catch (MaxChangedBlocksException e) {

		}
	}

}
