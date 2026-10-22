package org.daisy.braille.css;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.common.base.MoreObjects;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;

import cz.vutbr.web.css.Declaration;
import cz.vutbr.web.css.Rule;

/**
 * See <a href="https://braillespecs.github.io/braille-css/#volumes">The '@volume' rule</a>
 */
public interface VolumeStyle {

	public Map<String,RuleVolume> getUnderlyingRules();

	/**
	 * Create a {@link VolumeStyle} from a set of <code>@volume</code> rules. Multiple
	 * <code>@volume</code> rules with the same volume selector (pseudo-class) are allowed and are
	 * combined. Volume rules without a pseudo-class contribute to the whole page style (all
	 * pseudo-classes). A special (non-standard) pseudo-class is created for volumes that match both
	 * {@code :first} and {@code :last} (i.e. for the case there is only a single volume). Returns
	 * {@code null} for an empty volume style.
	 */
	public static VolumeStyle parseVolumeRules(Iterable<RuleVolume> style) {
		return VolumeStyleImpl.parseVolumeRules(style);
	}
}

class VolumeStyleImpl implements VolumeStyle {

	private final Map<String,RuleVolume> rules;

	@Override
	public Map<String,RuleVolume> getUnderlyingRules() {
		return rules;
	}

	private VolumeStyleImpl(Map<String,RuleVolume> rules) {
		this.rules = rules;
	}

	static VolumeStyleImpl parseVolumeRules(Iterable<RuleVolume> style) {
		Map<String,RuleVolume> volumeRules = null;
		for (RuleVolume rule : style) {
			String pseudo = MoreObjects.firstNonNull(rule.getPseudo(), "");
			if (pseudo.equals("nth(1)")) pseudo = "first";
			else if (pseudo.equals("nth-last(1)")) pseudo = "last";
			if (volumeRules == null)
				volumeRules = new HashMap<>();
			if (volumeRules.containsKey(pseudo))
				// merge rules with same name
				volumeRules.put(pseudo, makeVolumeRule("".equals(pseudo) ? null : pseudo,
				                                       ImmutableList.of(rule, volumeRules.get(pseudo))));
			else
				volumeRules.put(pseudo, rule);
		}
		if (volumeRules != null) {
			Map<String,RuleVolume> inherited = new HashMap<String,RuleVolume>();
			Set<String> pseudos = new HashSet<>(volumeRules.keySet());
			// FIXME: The order in which rules are defined currently does not affect the
			// precedence. ':first' rules always override ':last' rules.
			if (pseudos.contains("first") && pseudos.contains("last"))
				pseudos.add("only");
			for (String pseudo : pseudos) {
				List<RuleVolume>  from = new ArrayList<RuleVolume>();
				RuleVolume r = volumeRules.get(pseudo);
				if (r != null) from.add(r);
				if ("only".equals(pseudo)) {
					r = volumeRules.get("first");
					if (r != null) from.add(r);
					r = volumeRules.get("last");
					if (r != null) from.add(r); }
				if (!"".equals(pseudo)) {
					r = volumeRules.get("");
					if (r != null) from.add(r); }
				inherited.put(pseudo,
				              makeVolumeRule(
				                  // "only" is not a valid pseudo name so we drop it. The value we pass to
				                  // makeVolumeRule() does not matter anyway as long as we use the
				                  // corresponding key of the map where we store the volume rule to
				                  // serialize the rule.
				                  ("".equals(pseudo) || "only".equals(pseudo)) ? null : pseudo,
				                  from));
			}
			return new VolumeStyleImpl(inherited);
		} else
			return null;
	}

	private static final Pattern FUNCTION = Pattern.compile("(nth|nth-last)\\(([1-9][0-9]*)\\)");

	private static RuleVolume makeVolumeRule(String pseudo, List<RuleVolume> from) {
		String arg = null;
		if (pseudo != null) {
			Matcher m = FUNCTION.matcher(pseudo);
			if (m.matches()) {
				pseudo = m.group(1);
				arg = m.group(2);
			}
		}
		RuleVolume volumeRule = new RuleVolume(pseudo, arg);
		for (RuleVolume f : from)
			for (Rule<?> r : f)
				if (r instanceof Declaration) {
					Declaration d = (Declaration)r;
					String property = d.getProperty();
					if (getDeclaration(volumeRule, property) == null)
						volumeRule.add(r); }
				else if (r instanceof RuleVolumeArea) {
					RuleVolumeArea a = (RuleVolumeArea)r;
					String volumeArea = a.getVolumeArea().value;
					RuleVolumeArea volumeAreaRule = getRuleVolumeArea(volumeRule, volumeArea);
					if (volumeAreaRule == null) {
						volumeAreaRule = new RuleVolumeArea(volumeArea);
						volumeRule.add(volumeAreaRule);
						volumeAreaRule.replaceAll(a); }
					else
						for (Declaration d : Iterables.filter(a, Declaration.class))
							if (getDeclaration(volumeAreaRule, d.getProperty()) == null)
								volumeAreaRule.add(d);
				}
		return volumeRule;
	}

	private static Declaration getDeclaration(Collection<? extends Rule<?>> rule, String property) {
		for (Declaration d : Iterables.filter(rule, Declaration.class))
			if (d.getProperty().equals(property))
				return d;
		return null;
	}

	private static RuleVolumeArea getRuleVolumeArea(Collection<? extends Rule<?>> rule, String volumeArea) {
		for (RuleVolumeArea m : Iterables.filter(rule, RuleVolumeArea.class))
			if (m.getVolumeArea().value.equals(volumeArea))
				return m;
		return null;
	}
}
