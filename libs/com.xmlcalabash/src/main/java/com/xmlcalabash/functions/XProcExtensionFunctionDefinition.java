package com.xmlcalabash.functions;

import com.xmlcalabash.core.XProcRuntime;
import net.sf.saxon.lib.ExtensionFunctionDefinition;

/**
 * Created with IntelliJ IDEA.
 * User: ndw
 * Date: 1/27/13
 * Time: 9:36 AM
 * To change this template use File | Settings | File Templates.
 */
public abstract class XProcExtensionFunctionDefinition extends ExtensionFunctionDefinition {

	protected XProcRuntime runtime;

	public XProcExtensionFunctionDefinition(XProcRuntime runtime) {
		this.runtime = runtime;
	}

	public void setRuntime(XProcRuntime runtime) {
		this.runtime = runtime;
	}
}
