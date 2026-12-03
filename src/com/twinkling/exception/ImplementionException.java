package com.twinkling.exception;

public class ImplementionException extends Exception{

	/**
	 * 
	 */
	private static final long serialVersionUID = 4677484258837260935L;
	
	public ImplementionException() {
        super();
    }

    public ImplementionException(String message) {
        super(message);
    }

    public ImplementionException(String message, Throwable cause) {
        super(message, cause);
    }

    public ImplementionException(Throwable cause) {
        super(cause);
    }
}
