package com.twinkling.util;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class IOUtils {	
	public static byte[] readAllBytes(File file) throws IOException{
		return readAllBytes(new FileInputStream(file));
	}
	
	public static void writeAllBytes(File file, byte[] bytes) throws IOException {
		FileOutputStream out = new FileOutputStream(file);
		out.write(bytes);
		out.close();
	}
	
	public static byte[] readAllBytes(InputStream in) throws IOException{
		ByteArrayOutputStream out = new ByteArrayOutputStream(in.available());
		copy(in, out);
		return out.toByteArray();
	}
		
	public static void copy(InputStream from, OutputStream to) throws IOException {
		copy(from, to, 1024, true);
	}
	
	public static void copy(InputStream from, OutputStream to, int bufferSize, boolean close) throws IOException {
		BufferedInputStream in = new BufferedInputStream(from); 
		BufferedOutputStream out = new BufferedOutputStream(to); 
		byte[] buffer = new byte[bufferSize];
		int length;
		while((length = in.read(buffer)) > 0) {
			out.write(buffer, 0, length);
		}
		if(close) {
			in.close();
			out.close();
		}
	}
}
