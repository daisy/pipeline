package cz.vutbr.web.csskit;

import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;

import cz.vutbr.web.css.TermURI;

/**
 * TermURIImpl
 * @author kapy
 * @author Jan Svercl, VUT Brno, 2008
 */
public class TermURIImpl extends TermImpl<String> implements TermURI {

    protected URL base;

    protected TermURIImpl() {
    }

    @Override
    public TermURI setValue(String uri) {
        if(uri == null) 
            throw new IllegalArgumentException("Invalid uri for TermURI(null)");
        
        /* this shlould be done by parser
        uri = uri.replaceAll("^url\\(", "")
        	  .replaceAll("\\)$", "")
        	  .replaceAll("^'", "")
        	  .replaceAll("^\"", "")
        	  .replaceAll("'$", "")
        	  .replaceAll("\"$", "");
        */
        
        this.value = uri;
        return this;
    }

    public TermURI setBase(URL base) {
        this.base = base;
        return this;
    }

    public URL getBase() {
        return base;
    }

    @Override
    public String toString() {
        StringBuilder s = new StringBuilder();
        s.append(OutputUtil.URL_OPENING);
        try {
            URI valURI = new URI(value);
            if (base != null) {
                URI baseURI = base.toURI();
                if (baseURI.toString().startsWith("jar:") && !valURI.isAbsolute())
                    valURI = new URI("jar:" + new URI(baseURI.toASCIIString().substring(4)).resolve(valURI).toASCIIString());
                else
                    valURI = baseURI.resolve(valURI);
            }
            s.append(valURI);
            s.append(OutputUtil.URL_CLOSING);
            return s.toString();
        } catch (URISyntaxException e) {
            throw new IllegalStateException(e);
        }
    }
}
