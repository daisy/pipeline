package cz.vutbr.web.css;

import cz.vutbr.web.csskit.OutputUtil;

/**
 * Basic CSS declaration consisting of list of terms.
 * Implements comparable to allow set declaration with bigger priority,
 * either by its important! flag or by its selector's specificity
 * 
 * @author burgetr
 * @author kapy
 * @author Jan Svercl, VUT Brno, 2008
 */
public interface Declaration extends Rule<Term<?>>, FeatureCondition, PrettyOutput, Comparable<Declaration>, Cloneable {

    public boolean isImportant();
    
    public void setImportant(boolean important);
    
    public String getProperty();

    public void setProperty(String property);
    
    public SourceLocator getSource();
    
    public void setSource(SourceLocator src);
    
    public Object clone();
    
    /* FeatureCondition */

    default boolean isSatisfied(FeatureSpec userAgent) {
        return userAgent.supportsDeclaration(this);
    }

    public static String serializeDeclarationList(Iterable<? extends Declaration> declarations) {
        return serializeDeclarationList(declarations, OutputUtil.PROPERTY_CLOSING);
    }

    public static String serializeDeclarationList(Iterable<? extends Declaration> declarations, String delimiter) {
        return serializeDeclarationList(declarations, 0, delimiter);
    }

    public static String serializeDeclarationList(Iterable<? extends Declaration> declarations, int depth, String delimiter) {
        return OutputUtil.appendListSorted(new StringBuilder(), declarations, delimiter, depth).toString();
    }
}
