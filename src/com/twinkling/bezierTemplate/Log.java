package com.twinkling.bezierTemplate;
/*
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Writer;
*/
public class Log {
/*	private static Writer log;
	static {
		try {
			log = new BufferedWriter(new FileWriter("TwkBezierTemplateLog.txt"));
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}	
	}
	
	public static void wr(String msg) {
		try {
			log.write(msg + "\n");
			log.flush();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	private String title;
	private boolean enable;
	
	public Log(String title, boolean enable) {
		this.title = title;
		this.enable = enable;
	}

	public void write(String msg) {
		if(!enable) return;
		try {
			log.write("[" + title +"] : "+msg + "\n");
			log.flush();
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
	}
	
	public void enable(boolean enable) {
		this.enable = enable;
	}*/
}
