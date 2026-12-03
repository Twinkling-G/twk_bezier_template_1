package com.twinkling.math.excption;

public class FloatDivisionException extends Exception{

	/**
	 * 
	 */
	private static final long serialVersionUID = 6601698993938516655L;
	
	public FloatDivisionException() {
        super();
    }

    public FloatDivisionException(String message) {
        super(message);
    }

    public FloatDivisionException(String message, Throwable cause) {
        super(message, cause);
    }

    public FloatDivisionException(Throwable cause) {
        super(cause);
    }
}
