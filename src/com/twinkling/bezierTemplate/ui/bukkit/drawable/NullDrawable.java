package com.twinkling.bezierTemplate.ui.bukkit.drawable;

import java.util.Collections;
import java.util.List;

import com.twinkling.math.Vector3D;

public class NullDrawable implements Drawable {
	
	@Override
	public List<Vector3D> getDrawPoints(int cycleCount) {
		return Collections.emptyList();
	}

	@Override
	public List<Vector3D> getAllDrawPoints() {
		return Collections.emptyList();
	}
	
}
