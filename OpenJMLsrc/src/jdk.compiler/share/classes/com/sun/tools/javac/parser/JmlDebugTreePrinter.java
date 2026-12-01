/*
 * This file is part of the OpenJML project. 
 * Author: David R. Cok
 * Reviewed 2018-03-19
 */
package com.sun.tools.javac.parser;

import java.io.PrintStream;
import java.util.Map;

import org.jmlspecs.openjml.visitors.JmlTreeScanner;

import com.sun.tools.javac.tree.JCTree;
import com.sun.tools.javac.tree.TreeInfo;

/**
 * This class walks a JML AST printing debug information about each node. Note
 * that it needs a reference to the parser in order to get position information.
 * 
 * @author David Cok
 */
public class JmlDebugTreePrinter extends JmlTreeScanner {
    
    /** The current indentation level */
    String indent = "";
    
    /** The output stream */
    PrintStream out;
    
    /** A constructor for the tree
     * @param out where to write the output information
     */
    public JmlDebugTreePrinter(PrintStream out) {
    	super(null);
        this.out = out;
    }
    
    /** Implements the superclass scan method to print out a line of information about
     * argument and then proceed to scan its children
     */
    public void scan(JCTree t) {
        if (t == null) return;
        out.println(indent + t.getClass() 
                + " " + t.getTag() 
                + " " + t.getStartPosition() 
                + " " + t.getPreferredPosition() 
                + " " + TreeInfo.getEndPos(t));
        String oldindent = indent;
        indent = indent + "  ";
        super.scan(t);
        indent = oldindent;
    }
}