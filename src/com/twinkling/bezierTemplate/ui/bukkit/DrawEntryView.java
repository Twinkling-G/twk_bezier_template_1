package com.twinkling.bezierTemplate.ui.bukkit;

import java.util.List;

import org.bukkit.Particle;

import com.twinkling.math.Vector3D;

public class DrawEntryView {
	private DrawEntry drawEntry;
	
	public DrawEntryView(DrawEntry drawEntry) {
		this.drawEntry = drawEntry;
	}
	public Particle getParticle() {
		return drawEntry.particle;
	}
	public List<Vector3D> getPoints() {
		return drawEntry.points;
	}
	public Particle.DustOptions getDustOptions(){
		return drawEntry.dustOptions;
	}
}
