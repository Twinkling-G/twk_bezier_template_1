package com.twinkling.worldedit;

import java.util.Map;

import com.sk89q.worldedit.registry.state.Property;
import com.sk89q.worldedit.util.Direction;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockType;

public class SimpleRotationHelper {
	public static BlockState rotato90OnY(BlockState block) {
		BlockType type = block.getBlockType();
		Map<String, ? extends Property<?>> propertyMap = type.getPropertyMap();
		if(propertyMap.containsKey("facing")) {
			Property<Direction> dirProperty = block.getBlockType().getProperty("facing");
			switch(block.getState(dirProperty)) {
			case NORTH: return block.<Direction>with(dirProperty, Direction.EAST);
			case EAST : return block.<Direction>with(dirProperty, Direction.SOUTH);
			case SOUTH: return block.<Direction>with(dirProperty, Direction.WEST);
			case WEST : return block.<Direction>with(dirProperty, Direction.NORTH);
			default : return block;
			}
			
		}else if(propertyMap.containsKey("axis")){
			Property<String> axisProperty = block.getBlockType().getProperty("axis");
			switch(block.getState(axisProperty)) {
			case "x" : return block.<String>with(axisProperty, "z");
			case "z" : return block.<String>with(axisProperty, "x");
			default : return block;
			}
		}
		return block;
	}
	
	public static BlockState rotato180OnY(BlockState block) {
		BlockType type = block.getBlockType();
		Map<String, ? extends Property<?>> propertyMap = type.getPropertyMap();
		if(propertyMap.containsKey("facing")) {
			Property<Direction> dirProperty = block.getBlockType().getProperty("facing");
			switch(block.getState(dirProperty)) {
			case NORTH: return block.<Direction>with(dirProperty, Direction.SOUTH);
			case EAST : return block.<Direction>with(dirProperty, Direction.EAST);
			case SOUTH: return block.<Direction>with(dirProperty, Direction.NORTH);
			case WEST : return block.<Direction>with(dirProperty, Direction.WEST);
			default : return block;
			}	
		}
		return block;
	}

	public static BlockState rotato270OnY(BlockState block) {
		BlockType type = block.getBlockType();
		Map<String, ? extends Property<?>> propertyMap = type.getPropertyMap();
		if(propertyMap.containsKey("facing")) {
			Property<Direction> dirProperty = block.getBlockType().getProperty("facing");
			switch(block.getState(dirProperty)) {
			case NORTH: return block.<Direction>with(dirProperty, Direction.WEST);
			case EAST : return block.<Direction>with(dirProperty, Direction.NORTH);
			case SOUTH: return block.<Direction>with(dirProperty, Direction.EAST);
			case WEST : return block.<Direction>with(dirProperty, Direction.SOUTH);
			default : return block;
			}
			
		}else if(propertyMap.containsKey("axis")){
			Property<String> axisProperty = block.getBlockType().getProperty("axis");
			switch(block.getState(axisProperty)) {
			case "x" : return block.<String>with(axisProperty, "z");
			case "z" : return block.<String>with(axisProperty, "x");
			default : return block;
			}
		}
		return block;
	}

}
