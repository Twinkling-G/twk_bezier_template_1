package com.twinkling.math;

import com.twinkling.math.excption.FloatDivisionException;

public class Vector3D {
	public static Vector3D ZERO = new Vector3D(0, 0, 0);
	
	private double x,y,z;
	
	public Vector3D(double x, double y, double z) {
		this.x = x;
		this.y = y;
		this.z = z;
	}
	
	public Vector2D discardX() {
		return new Vector2D(y, z);
	}
	
	public Vector2D discardY() {
		return new Vector2D(x, z);
	}
	
	public Vector2D discardZ() {
		return new Vector2D(x, y);
	}

	public double getX() {
		return x;
	}

	public Vector3D setX(double x) {
		return new Vector3D(x, y, z);
	}

	public double getY() {
		return y;
	}

	public Vector3D setY(double y) {
		return new Vector3D(x, y, z);
	}

	public double getZ() {
		return z;
	}

	public Vector3D setZ(double z) {
		return new Vector3D(x, y, z);
	}
	
	public Vector3D add(double x, double y, double z) {
		return new Vector3D(this.x + x, this.y + y, this.z + z);
	}
	
	public Vector3D add(Vector3D other) {
		return new Vector3D(x + other.x, y + other.y, z + other.z); 
	}
	
	public Vector3D subtract(double x, double y, double z) {
		return new Vector3D(this.x - x, this.y - y, this.z - z);
	}
	
	public Vector3D subtract(Vector3D other) {
		return new Vector3D(x - other.x, y - other.y, z - other.z); 
	}
	
	public Vector3D multiply(double n) {
		return new Vector3D(x * n, y * n, z * n); 
	}
	
	public Vector3D multiply(Vector3D other) {
		return new Vector3D(x * other.x, y * other.y, z * other.z); 
	}

	public Vector3D divide(double n) throws FloatDivisionException {
		double x = this.x / n;
		double y = this.y / n;
		double z = this.z / n;
		if(!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
			throw new FloatDivisionException();
		}
		return new Vector3D(x, y, z); 
	}
	
	public Vector3D divide(Vector3D other) throws FloatDivisionException {
		double x = this.x / other.x;
		double y = this.y / other.y;
		double z = this.z / other.z;
		if(!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
			throw new FloatDivisionException();
		}
		return new Vector3D(x, y, z); 
	}
	
	public Vector3D cross(Vector3D other) {
		 return new Vector3D(
		            y * other.z - z * other.y,
		            z * other.x - x * other.z,
		            x * other.y - y * other.x
				 );
	}
	
	public double dot(Vector3D other) {
		return x * other.x + y * other.y + z * other.z;
	}
	
	public Vector3D min(Vector3D other) {
		return new Vector3D(x < other.x ? x : other.x , y < other.y ? y : other.y, z < other.z ? z : other.z);
	}
	
	public Vector3D max(Vector3D other) {
		return new Vector3D(x > other.x ? x : other.x , y > other.y ? y : other.y, z < other.z ? z : other.z);
	}
	
	public Vector3D floor() {
        return new Vector3D(Math.floor(x), Math.floor(y), Math.floor(z));
    }

    public Vector3D ceil() {
        return new Vector3D(Math.ceil(x), Math.ceil(y), Math.ceil(z));
    }

    public Vector3D round() {
        return new Vector3D(Math.round(x), Math.round(y), Math.round(z));
    }

    public Vector3D unit() throws FloatDivisionException {
    	double length = Math.sqrt(this.x * this.x + this.y * this.y + this.z * this.z);
    	double x = this.x / length;
		double y = this.y / length;
		double z = this.z / length;
		if(!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
			throw new FloatDivisionException();
		}
    	return new Vector3D(x, y, z);
    }
	
	public double getLength() {
		return Math.sqrt(x * x + y * y + z * z);
	}
	
	public double getSquaredLength() {
		return x * x + y * y + z * z;
	}
	
	public double getDistance(Vector3D other) {
		double dx = other.x - x;
		double dy = other.y - y;
		double dz = other.z - z;
		return Math.sqrt(dx * dx + dy * dy + dz * dz);
	}
	
	public double getSquaredDistance(Vector3D other) {
		double dx = other.x - x;
		double dy = other.y - y;
		double dz = other.z - z;
		return dx * dx + dy * dy + dz * dz;
	}

	@Override
    public int hashCode() {
        int hash = 7;

        hash = 79 * hash + (int) (Double.doubleToLongBits(this.x) ^ (Double.doubleToLongBits(this.x) >>> 32));
        hash = 79 * hash + (int) (Double.doubleToLongBits(this.y) ^ (Double.doubleToLongBits(this.y) >>> 32));
        hash = 79 * hash + (int) (Double.doubleToLongBits(this.z) ^ (Double.doubleToLongBits(this.z) >>> 32));
        return hash;
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }
    
    @Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Vector3D other = (Vector3D) obj;
		return x == other.x && y == other.y && z == other.z;
	}
   
}
