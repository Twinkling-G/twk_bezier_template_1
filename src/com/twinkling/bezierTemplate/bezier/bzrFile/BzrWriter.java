package com.twinkling.bezierTemplate.bezier.bzrFile;

import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
import java.util.List;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.math.Vector3D;

public class BzrWriter {
	
	public static void writeBzr(File bzr, Vector3D origin, List<Anchor> anchors) throws IOException {
		DataOutputStream dos = new DataOutputStream(new BufferedOutputStream(new FileOutputStream(bzr)));
		dos.writeDouble(origin.getX());
		dos.writeDouble(origin.getY());
		dos.writeDouble(origin.getZ());
		for(Anchor anchor : anchors) {
			Vector3D o = anchor.getAnchor();
			dos.writeDouble(o.getX());
			dos.writeDouble(o.getY());
			dos.writeDouble(o.getZ());
			Vector3D handle0 = anchor.getHandle0();
			Vector3D handle1 = anchor.getHandle1();
			dos.writeByte((handle0 != null ? 0x1 : 0x0) | (handle1 != null ? 0x2 : 0x0));
			if(handle0 != null) {
				dos.writeDouble(handle0.getX());
				dos.writeDouble(handle0.getY());
				dos.writeDouble(handle0.getZ());
			}
			if(handle1 != null) {
				dos.writeDouble(handle1.getX());
				dos.writeDouble(handle1.getY());
				dos.writeDouble(handle1.getZ());
			}
		}
		dos.close();
	}
	
	public static void writeTextBzr(File bzr ,Vector3D origin, List<Anchor> anchors) throws IOException {
		Writer wr = new BufferedWriter(new FileWriter(bzr));
		wr.write(""+origin.getX()+", "+origin.getY()+", "+origin.getZ() + "\n");
		for(Anchor anchor : anchors) {
			wr.write("\n");
			Vector3D handle = anchor.getHandle0();
			if(handle != null) {
				wr.write(""+handle.getX()+", "+handle.getY()+", "+handle.getZ() + "\n");
			}
			Vector3D o = anchor.getAnchor();
			wr.write("  "+o.getX()+", "+o.getY()+", "+o.getZ() + "\n");
			handle = anchor.getHandle1();
			if(handle != null) {
				wr.write("    "+handle.getX()+", "+handle.getY()+", "+handle.getZ() + "\n");
			}
		}
		wr.close();
	}
}
