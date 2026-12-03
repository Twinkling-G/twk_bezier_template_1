package com.twinkling.util;

public class MemoryHistory<T> {
	private T[] history;
	private int size;
	private int rollbackDepth = 0;
	private int length = 1;
	private int cur = 0;
	
	
	@SuppressWarnings("unchecked")
	public MemoryHistory(int depth, T record) {
		size = depth + 1;
		history = (T[])new Object[size];
		history[0] = record;
	}
	
	public T undo() {
		if(rollbackDepth == length - 1) return null;
		rollbackDepth ++;
		cur = cur - 1 < 0 ? size - 1 : cur - 1;
		return history[cur];
	}
		
	public T redo() {
		if(rollbackDepth == 0) return null; 
		rollbackDepth --;
		cur = cur + 1 == size ? 0 : cur + 1;
		return history[cur];
	}
	
	public void remember(T record) {
		cur = cur + 1 == size ? 0 : cur + 1;
		history[cur] = record;
		length -= rollbackDepth;
		rollbackDepth = 0;
		if(length < size) length ++;
	}
	
	public void clear() {
		history[0] = history[cur];
		rollbackDepth = 0;
		length = 1;
		cur = 0;
	}
	
	public void clear(int depth) {
		size = depth + 1;
		@SuppressWarnings("unchecked")
		T[] newHistory = (T[])new Object[size];
		newHistory[0] = history[cur];
		history = newHistory;
		rollbackDepth = 0;
		length = 1;
		cur = 0;
	}
	
	public int getUndoableDepth() {
		return length - 1 - rollbackDepth;
	}
	
	public int getRedoableDepth() {
		return rollbackDepth;
	}

	public int getDepth() {
		return length - 1;
	}
}
