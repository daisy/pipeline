package org.daisy.braille.css;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;

import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.Rule;
import cz.vutbr.web.css.RuleMargin;
import cz.vutbr.web.css.RulePage;

/**
 * A page style defined by a set of page rules with the same page type selector and different
 * pseudo-classes.
 *
 * See <a href="https://www.w3.org/TR/css-page-3/">CSS Paged Media Module Level 3</a>
 */
public interface PageStyle {

	public Map<String,RulePage> getUnderlyingRules();

	/**
	 * Create a map of named {@link PageStyle} from a set of <code>@page</code> rules. Multiple
	 * <code>@page</code> rules with the same name (page type selector) and pseudo-class are allowed
	 * and are combined. Page rules without a pseudo-class contribute to the whole page style (all
	 * pseudo-classes). Page rules without a page type selector contribute to all page styles. The
	 * main (unnamed) page style is associated with the "auto" keyword.
	 */
	public static Map<String,PageStyle> parsePageRules(Iterable<RulePage> style) {
		return (Map<String,PageStyle>)(Map)PageStyleImpl.parsePageRules(style);
	}
}

class PageStyleImpl implements PageStyle {

	private final Map<String,RulePage> rules;

	@Override
	public Map<String,RulePage> getUnderlyingRules() {
		return rules;
	}

	private PageStyleImpl(Map<String,RulePage> rules) {
		this.rules = rules;
	}

	static Map<String,PageStyleImpl> parsePageRules(Iterable<RulePage> style) {
		Map<String,PageStyleImpl> namedStyles = new HashMap<>();
		Map<String,Map<String,RulePage>> pageRules = new HashMap<>();
		for (RulePage rule : style) {
			String name = MoreObjects.firstNonNull(rule.getName(), "auto");
			String pseudo = MoreObjects.firstNonNull(rule.getPseudo(), "");
			Map<String,RulePage> pageRule = pageRules.get(name);
			if (pageRule == null) {
				pageRule = new HashMap<String,RulePage>();
				pageRules.put(name, pageRule);
			}
			if (pageRule.containsKey(pseudo))
				// merge rules with same name
				pageRule.put(pseudo, makePageRule(name, "".equals(pseudo) ? null : pseudo,
				                                  ImmutableList.of(rule, pageRule.get(pseudo))));
			else
				pageRule.put(pseudo, rule);
		}
		for (String name : pageRules.keySet()) {
			// inherit from "auto"
			Map<String,RulePage> auto = pageRules.get("auto");
			Map<String,RulePage> named = name.equals("auto")
				? null
				: pageRules.get(name);
			Map<String,RulePage> inherited = new HashMap<String,RulePage>();
			Set<String> pseudos = new HashSet<String>(); {
				if (named != null)
					pseudos.addAll(named.keySet());
				if (auto != null)
					pseudos.addAll(auto.keySet()); }
			for (String pseudo : pseudos) {
				boolean noPseudo = "".equals(pseudo);
				List<RulePage> from = new ArrayList<RulePage>();
				if (named != null) {
					RulePage r = named.get(pseudo);
					if (r != null) from.add(r);
					if (!noPseudo) {
						r = named.get("");
						if (r != null) from.add(r); }}
				if (auto != null) {
					RulePage r = auto.get(pseudo);
					if (r != null) from.add(r);
					if (!noPseudo) {
						r = auto.get("");
						if (r != null) from.add(r); }}
				inherited.put(pseudo, makePageRule(name, noPseudo ? null : pseudo, from));
			}
			namedStyles.put(name, new PageStyleImpl(inherited));
		}
		return namedStyles;
	}

	private final static BrailleCSSRuleFactory ruleFactory
		// no relevant extensions for @page rules
		= new BrailleCSSRuleFactory(Collections.emptyList(), false);

	private static RulePage makePageRule(String name, String pseudo, List<RulePage> from) {
		RulePage pageRule = ruleFactory.createPage().setName(name).setPseudo(pseudo);
		for (RulePage f : from)
			for (Rule<?> r : f)
				if (r instanceof Declaration) {
					Declaration d = (Declaration)r;
					String property = d.getProperty();
					if (getDeclaration(pageRule, property) == null)
						pageRule.add(r);
				} else if (r instanceof RuleMargin) {
					RuleMargin m = (RuleMargin)r;
					String marginArea = m.getMarginArea();
					RuleMargin marginRule = getRuleMargin(pageRule, marginArea);
					if (marginRule == null) {
						marginRule = ruleFactory.createMargin(marginArea);
						pageRule.add(marginRule);
						marginRule.replaceAll(m);
					} else
						for (Declaration d : m)
							if (getDeclaration(marginRule, d.getProperty()) == null)
								marginRule.add(d);
				}
		return pageRule;
	}

	private static Declaration getDeclaration(Collection<? extends Rule<?>> rule, String property) {
		for (Declaration d : Iterables.filter(rule, Declaration.class))
			if (d.getProperty().equals(property))
				return d;
		return null;
	}

	private static RuleMargin getRuleMargin(Collection<? extends Rule<?>> rule, String marginArea) {
		for (RuleMargin m : Iterables.filter(rule, RuleMargin.class))
			if (m.getMarginArea().equals(marginArea))
				return m;
		return null;
	}
}
