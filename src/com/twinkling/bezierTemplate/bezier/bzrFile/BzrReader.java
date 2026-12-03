package com.twinkling.bezierTemplate.bezier.bzrFile;

import java.io.BufferedInputStream;
import java.io.BufferedReader;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;
import java.util.regex.Pattern;

import com.twinkling.bezierTemplate.bezier.Anchor;
import com.twinkling.math.Vector3D;

public class BzrReader {
	public static class BzrReaderResult {
		public Vector3D origin;
		public List<Anchor> anchors;
		public BzrReaderResult(Vector3D origin, List<Anchor> anchors) {
			this.origin = origin;
			this.anchors = anchors;
		}
	}
	
	private static class PointResult{
		public int indent;
		public Vector3D point;
		
		public PointResult(int indent, Vector3D point) {
			this.indent = indent;
			this.point = point;
		}
	}

	public static BzrReaderResult readBzr(File bzr) throws IOException {
		DataInputStream dis = new DataInputStream(new BufferedInputStream(new FileInputStream(bzr)));
		Vector3D origin = new Vector3D(dis.readDouble(), dis.readDouble(), dis.readDouble());
		List<Anchor> anchors = new ArrayList<>();
		while(dis.available() > 0) {
			Vector3D anchor = new Vector3D(dis.readDouble(), dis.readDouble(), dis.readDouble());
			Vector3D handle0 = null;
			Vector3D handle1 = null;
			byte flag = dis.readByte();
			if((flag & 0x1) != 0x0) {
				handle0 = new Vector3D(dis.readDouble(), dis.readDouble(), dis.readDouble());
			}
			if((flag & 0x2) != 0x0) {
				handle1 = new Vector3D(dis.readDouble(), dis.readDouble(), dis.readDouble());
			}
			anchors.add(new Anchor(anchor, handle0, handle1));
		}
		dis.close();
		return new BzrReaderResult(origin, anchors);
	}
	
	public static BzrReaderResult readTextBzr(File bzr) throws BzrParseException, IOException {
		BufferedReader reader = new BufferedReader(new FileReader(bzr));
		
		Vector3D anchor = null;
		Vector3D handle0 = null;
		Vector3D handle1 = null;
		int lastIndentation = 0;
		Vector3D origin = null;
		List<Anchor> anchors = new ArrayList<>();
		
		
		String line = reader.readLine();
		while(line != null) {
			int index = line.indexOf("#");
			line = index < 0 ? line : line.substring(0, index); 
			if(!line.trim().isEmpty()) {
				try {
					origin = getPoint(line).point;
				}catch(BzrParseException e) {
					reader.close();
					throw new BzrParseException("not found origin.");
				}
				break;
			}
			line = reader.readLine();
		}
		
		while(line != null) {
			int index = line.indexOf("#");
			line = index < 0 ? line : line.substring(0, index); 
			if(!line.trim().isEmpty()) {
				PointResult result = null;
				result = getPoint(line);
				
				if(lastIndentation < result.indent){
					if(lastIndentation == 0) {
						anchor = result.point;
					}else {
						handle1 = result.point;
					}
				}else {
					if(anchor != null) {
						double y = anchor.getY();
						if(handle0 != null) { 
							handle0 = handle0.setY(y);
						}
						if(handle1 != null) {
							handle1 = handle1.setY(y);
						}
						anchors.add(new Anchor(anchor, handle0, handle1));
						anchor = null;
						handle0 = null;
						handle1 = null;
					}
					if(result.indent == 0) {
						handle0 = result.point;
					}else {
						anchor = result.point;
					}
				}
				lastIndentation = result.indent;
			}
			line = reader.readLine();
		}
		
		if(anchor != null) {
			double y = anchor.getY();
			if(handle0 != null) { 
				handle0 = handle0.setY(y);
			}
			if(handle1 != null) {
				handle1 = handle1.setY(y);
			}
			anchors.add(new Anchor(anchor, handle0, handle1));
		}
		reader.close();
		return new BzrReaderResult(origin, anchors);
	}
	
	private static PointResult getPoint(String line) throws BzrParseException {
		Pattern decimal = Pattern.compile("-{0,1}\\d+\\.{0,1}\\d*(e\\d+){0,1}");
		Pattern blank = Pattern.compile(" *");
		Scanner scanner = new Scanner(line);
		int indent = scanner.findInLine(blank).length();
		double x, y, z;
		try {
			x = Double.parseDouble(scanner.findInLine(decimal));
			y = Double.parseDouble(scanner.findInLine(decimal));
			z = Double.parseDouble(scanner.findInLine(decimal));
		}catch(Exception e) {
			throw new BzrParseException("failed to parse position at line : \"" + line + "\"" );
		}finally {
			scanner.close();
		}
		return new PointResult(indent, new Vector3D(x, y, z));
	}
	
}
