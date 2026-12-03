package com.twinkling.util;

import java.io.IOException;

public class SingleClassLoader extends ClassLoader{
	private Class<?> dstClazz;
	private Class<?> srcClazz;
	private byte[] classBytes;
	
	public SingleClassLoader(Class<?> clazz, ClassLoader parent) {
		super(parent);
		srcClazz = clazz;
	} 
	
	public SingleClassLoader(Class<?> clazz) {
		super(clazz.getClassLoader());
		srcClazz = clazz;
	}

	public Class<?> copyClass() throws IOException, ClassNotFoundException {
		classBytes = IOUtils.readAllBytes(srcClazz.getResourceAsStream(srcClazz.getSimpleName() + ".class"));
		return findClass(srcClazz.getName());
	} 
	
	@Override
	protected Class<?> findClass(String name) throws ClassNotFoundException {
		if(srcClazz.getName().equals(name)) {
			if(dstClazz != null) {
				return dstClazz;
			}else {
				dstClazz = defineClass(name, classBytes, 0, classBytes.length);
				return dstClazz;
			}
		}else {
			throw new ClassNotFoundException(name);
		}
	}
}
