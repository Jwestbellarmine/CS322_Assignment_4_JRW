package Default;

import java.util.*;

public class TestScan {	
	
	public static void main(String[] args) {
		
		// Standard Input
		String test1 = "INPUT X;";
		System.out.println("Testing: " + test1);
		try {
			System.out.println(LexerPartial.lex(test1));
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
		// Complex expression with ints and arithmetic
		String test2 = "X = 5*10;";
		System.out.println("\nTesting: " + test2);
		try {
			System.out.println(LexerPartial.lex(test2));
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
		// syntax error
		String test3 = "12X = 8 + Y ;";
		System.out.println("\nTesting: " + test3);
		try {
			System.out.println(LexerPartial.lex(test3));
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
		// Testing negative doubles and comparators
		String test4 = "IF Z != -3.14 THEN PRINT Z;";
		System.out.println("\nTesting: " + test4);
		try {
			System.out.println(LexerPartial.lex(test4));
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
		
		// Test Case 1: Standard Input
		String test5 = "IF Y>=X THEN PRINT Y;";
		System.out.println("Testing: " + test1);
		try {
			System.out.println(LexerPartial.lex(test5));
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}
}