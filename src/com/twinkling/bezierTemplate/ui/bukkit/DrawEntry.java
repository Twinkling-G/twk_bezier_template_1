package com.twinkling.bezierTemplate.ui.bukkit;

import java.util.List;

import org.bukkit.Color;
import org.bukkit.Particle;

import com.twinkling.math.Vector3D;

public class DrawEntry {
	public static DrawEntry getParticle(Particle particle, List<Vector3D> points) {
		DrawEntry drawEntry = new DrawEntry();
		drawEntry.particle = particle;
		drawEntry.points = points;
		return drawEntry;
	}
	
	public static DrawEntry getColoredRedstone(List<Vector3D> points, int r, int g, int b) {
		DrawEntry drawEntry = new DrawEntry();
		drawEntry.particle = Particle.REDSTONE;
		drawEntry.points = points;
		drawEntry.dustOptions = new Particle.DustOptions(Color.fromRGB(r, g, b), 1);
		return drawEntry;
	}
	
	public Particle particle;
	public List<Vector3D> points;
	public Particle.DustOptions dustOptions;
	
	private DrawEntry() {
		
	}
}
