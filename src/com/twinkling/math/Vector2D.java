package com.twinkling.math;

import com.twinkling.math.excption.FloatDivisionException;

public class Vector2D {
	public static Vector2D ZERO = new Vector2D(0, 0);
	
	private double x,y;
	
	public Vector2D(double x, double y) {
		this.x = x;
		this.y = y;
	}
	
	public Vector3D addX(double x) {
		return new Vector3D(x, this.x, y);
	}
	
	public Vector3D addY(double y) {
		return new Vector3D(x, y, this.y);
	}
	
	public Vector3D addZ(double z) {
		return new Vector3D(x, y, z);
	}
	
	public double getX() {
		return x;
	}

	public Vector2D setX(double x) {
		return new Vector2D(x, this.y);
	}

	public double getY() {
		return y;
	}

	public Vector2D setY(double y) {
		return new Vector2D(this.x, y);
	}
	
	public Vector2D add(double x, double y) {
		return new Vector2D(this.x + x, this.y + y);
	}
	
	public Vector2D add(Vector2D other) {
		return new Vector2D(x + other.x, y + other.y); 
	}
	
	public Vector2D subtract(double x, double y) {
		return new Vector2D(this.x - x, this.y - y);
	}
	
	public Vector2D subtract(Vector2D other) {
		return new Vector2D(x - other.x, y - other.y); 
	}
	
	public Vector2D multiply(double n) {
		return new Vector2D(x * n, y * n); 
	}
	
	public Vector2D multiply(Vector2D other) {
		return new Vector2D(x * other.x, y * other.y); 
	}

	public Vector2D divide(double n) throws FloatDivisionException {
		double x = this.x / n;
		double y = this.y / n;
		if(!Double.isFinite(x) || !Double.isFinite(y)) {
    		throw new FloatDivisionException();
    	}
		return new Vector2D(x, y); 
	}
	
	public Vector2D divide(Vector2D other) throws FloatDivisionException {
		double x = this.x / other.x;
		double y = this.y / other.y;
		if(!Double.isFinite(x) || !Double.isFinite(y)) {
    		throw new FloatDivisionException();
    	}
		return new Vector2D(x, y); 
	}
	
	public double cross(Vector2D other) {
		 return x * other.y - y * other.x;
	}
	
	public double dot(Vector2D other) {
		return x * other.x + y * other.y;
	}
	
	public Vector2D min(Vector2D other) {
		return new Vector2D(x < other.x ? x : other.x , y < other.y ? y : other.y);
	}
	
	public Vector2D max(Vector2D other) {
		return new Vector2D(x > other.x ? x : other.x , y > other.y ? y : other.y);
	}
	
	public Vector2D floor() {
        return new Vector2D(Math.floor(x), Math.floor(y));
    }

    public Vector2D ceil() {
        return new Vector2D(Math.ceil(x), Math.ceil(y));
    }

    public Vector2D round() {
        return new Vector2D(Math.round(x), Math.round(y));
    }
    
    public Vector2D unit() throws FloatDivisionException {
    	double length = Math.sqrt(this.x * this.x + this.y * this.y);
    	double x = this.x / length;
    	double y = this.y / length;
    	if(!Double.isFinite(x) || !Double.isFinite(y)) {
    		throw new FloatDivisionException();
    	}
    	return new Vector2D(x, y);
    }
    
    public Vector2D rotate(double radian) {
    	double cos = Math.cos(radian);
    	double sin = Math.sin(radian);
    	return new Vector2D(x * cos - y * sin, x * sin + y * cos);
    }
	
	public double getLength() {
		return Math.sqrt(x * x + y * y);
	}
	
	public double getSquaredLength() {
		return x * x + y * y;
	}
	
	public double getDistance(Vector2D other) {
		double dx = other.x - x;
		double dy = other.y - y;
		return Math.sqrt(dx * dx + dy * dy);
	}
	
	public double getSquaredDistance(Vector2D other) {
		double dx = other.x - x;
		double dy = other.y - y;
		return dx * dx + dy * dy;
	}

	@Override
    public int hashCode() {
        return (Double.valueOf(x).hashCode() >> 13) ^(Double.valueOf(y).hashCode());
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ")";
    }
    
    @Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Vector2D other = (Vector2D) obj;
		return x == other.x	&& y == other.y;
	}
}

