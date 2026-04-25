package Default;

import java.util.*;

public class LexerPartial {
	
    
	public static boolean isAltChar(char testChar) {
		String valCharString = " \n\t;+-/*=<>!";
		return valCharString.contains(testChar+""); 
	}
	
	public static int testKeyID(String testString, int initpos) {
		int state = 0;
		int curpos = initpos;		
		while (curpos < testString.length()) {
			char curChar = testString.charAt(curpos);
			if (isAltChar(curChar)) break;
			
			switch(state) {
			  case 0:
				if (Character.isLetter(curChar)) state = 1;
				else return -1;
			    break;
			  case 1:
				  
			  case 2:
				if (Character.isLetter(curChar) || Character.isDigit(curChar)) state = 2;
				else return -1;
				break;
			}
			curpos++;
		}
		if (state == 1 || state == 2) return curpos-1;
		else return -1;
	}
	
	// DFA Simulation for INT and DOUBLE literals
	// Returns an array: index 0 is the endIndex, index 1 is the type (1 = int, 2 = double)
	public static int[] testNum(String testString, int initpos) {
		int state = 0;
		int curpos = initpos;
		int type = 1; // Default to INT
		
		while (curpos < testString.length()) {
			char curChar = testString.charAt(curpos);
			
			// Stop if a delimiter is hit but allow - for the initial sign and . for decimals
			if (isAltChar(curChar) && curChar != '-' && curChar != '.') break;
			
			switch (state) {
				case 0: // Start state
					if (curChar == '-') state = 1;
					else if (Character.isDigit(curChar)) state = 2;
					else return new int[]{-1, -1};
					break;
				case 1: // detect minus sign expect a digit next
					if (Character.isDigit(curChar)) state = 2;
					else return new int[]{-1, -1};
					break;
				case 2: // Integer digit loop
					if (Character.isDigit(curChar)) state = 2;
					else if (curChar == '.') { state = 3; type = 2; } // Transition to DOUBLE
					else return new int[]{-1, -1}; 
					break;
				case 3: // Detect decimal, expect a digit next
					if (Character.isDigit(curChar)) state = 4;
					else return new int[]{-1, -1};
					break;
				case 4: // Double digit loop
					if (Character.isDigit(curChar)) state = 4;
					else return new int[]{-1, -1};
					break;
			}
			curpos++;
		}
		
		
		if (state == 2 || state == 4) return new int[]{curpos - 1, type};
		else return new int[]{-1, -1};
	}
	
	public static ArrayList<Token> lex(String progStr) throws Exception {
		ArrayList<Token> tokenList = new ArrayList<Token>();
		progStr = progStr + "  "; // padding to prevent out of bounds errors on lookaheads	
		int curind = 0;
		
		while (curind < progStr.length() - 2) {
			char curChar = progStr.charAt(curind);
			char nextChar = progStr.charAt(curind+1);
			
			// Ignore Whitespace
			if ((curChar==' ') || (curChar=='\t') || (curChar=='\n')) {
				curind++;
				continue;
			}
			
			// End of Statement
			if (curChar==';') {
				tokenList.add(new Token("eos",";"));
				curind++;
			}
			
			// Arithmetic Minus
			else if ((curChar=='-') && (nextChar==' ')) {
				tokenList.add(new Token("ar","-"));
				curind+=2;
			}
			
			// Other Arithmetic Operators
			else if ((curChar=='+') || (curChar=='*') || (curChar=='/')) {
				tokenList.add(new Token("ar",curChar+""));
				curind++;			
			}
			
			// Assignments and Comparators with =
			else if (curChar=='=') {
				if (nextChar == '=') {
					tokenList.add(new Token("comp", "=="));
					curind += 2;
				} else {
					tokenList.add(new Token("assn","="));
					curind++;
				}
			}	
			
			// Comparators (!=, <, >, <=, >=)
			else if (curChar == '!') {
				if (nextChar == '=') {
					tokenList.add(new Token("comp", "!="));
					curind += 2;
				} else throw new Exception("Syntax Error: Unknown Token Encountered.");
			}
			else if (curChar == '<' || curChar == '>') {
				if (nextChar == '=') {
					tokenList.add(new Token("comp", curChar + "="));
					curind += 2;
				} else {
					tokenList.add(new Token("comp", curChar + ""));
					curind++;
				}
			}
			
			// Identifiers and Keywords
			else if (Character.isLetter(curChar)) {
				int endIndex = testKeyID(progStr,curind);
				if (endIndex>=0) {
					tokenList.add(new Token("id_key",progStr.substring(curind,endIndex+1)));	
					curind = endIndex+1;
				}
				else throw new Exception("Syntax Error: Unknown Token Encountered.");
			}
			
			// Numeric Literals (INT and DOUBLE)
			else if (Character.isDigit(curChar) || (curChar == '-' && Character.isDigit(nextChar))) {
				int[] numResult = testNum(progStr, curind);
				int endIndex = numResult[0];
				
				if (endIndex >= 0) {
					String val = progStr.substring(curind, endIndex + 1);
					String typeString = (numResult[1] == 1) ? "int" : "double";
					tokenList.add(new Token(typeString, val));
					curind = endIndex + 1;
				}
				else throw new Exception("Syntax Error: Unknown Token Encountered.");
			}
			
			// Catch-all for invalid tokens
			else throw new Exception("Syntax Error: Unknown Token Encountered.");
		}		
		return tokenList;
	}		
}