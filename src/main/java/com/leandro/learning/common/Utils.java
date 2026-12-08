package com.leandro.learning.common;

public class Utils {
	
	public static String getNameMethod() {
		return new Exception().getStackTrace()[1].getMethodName();
	}

}
