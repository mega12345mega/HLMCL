package com.luneruniverse.minecraft.hlmcl;

import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SequencedMap;

import org.antlr.v4.runtime.Vocabulary;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;

public class Tree implements TreeLike {
	
	public static class Builder {
		private final String name;
		private final SequencedMap<String, String> attributes;
		private final SequencedMap<String, Tree> children;
		
		public Builder(String name) {
			this.name = name;
			this.attributes = new LinkedHashMap<>();
			this.children = new LinkedHashMap<>();
		}
		public Builder(Tree tree) {
			this.name = tree.getName();
			this.attributes = new LinkedHashMap<>(tree.getAttributes());
			this.children = new LinkedHashMap<>(tree.getChildren());
		}
		
		public Builder attr(String name, String value) {
			attributes.put(name, value);
			return this;
		}
		public Builder attr(String name, Object value) {
			return attr(name, value.toString());
		}
		
		public Builder child(String name, Tree child) {
			children.put(name, child);
			return this;
		}
		public Builder child(String name, TreeLike child) {
			return child(name, child == null ? null : child.toTree());
		}
		
		public Builder children(String prefix, Iterable<? extends TreeLike> children) {
			int i = 0;
			for (TreeLike child : children) {
				child(prefix + "#" + i, child);
				i++;
			}
			return this;
		}
		
		public Tree build() {
			return new Tree(name, attributes, children);
		}
	}
	
	public static Builder builder(String name) {
		return new Builder(name);
	}
	public static Builder builder(Tree tree) {
		return new Builder(tree);
	}
	
	public static Tree fromAntlr(ParseTree antlrTree, Vocabulary tokenNames, String[] ruleNames) {
		return switch (antlrTree) {
			case RuleNode rule -> {
				Tree.Builder builder = builder(ruleNames[rule.getRuleContext().getRuleIndex()]);
				for (int i = 0; i < rule.getChildCount(); i++)
					builder.child("#" + i, fromAntlr(rule.getChild(i), tokenNames, ruleNames));
				yield builder.build();
			}
			case TerminalNode terminal -> builder(tokenNames.getSymbolicName(terminal.getSymbol().getType()))
					.attr("text", terminal.getText().replace("\n", ""))
					.attr("line", terminal.getSymbol().getLine())
					.attr("column", terminal.getSymbol().getCharPositionInLine() + 1)
					.build();
			default -> throw new IllegalArgumentException("Unknown ANTLR tree type: " + antlrTree.getClass().getName());
		};
	}
	
	private final String name;
	private final SequencedMap<String, String> attributes;
	private final SequencedMap<String, Tree> children;
	
	public Tree(String name, SequencedMap<String, String> attributes, SequencedMap<String, Tree> children) {
		this.name = name;
		this.attributes = Collections.unmodifiableSequencedMap(attributes);
		this.children = Collections.unmodifiableSequencedMap(children);
	}
	
	public String getName() {
		return name;
	}
	public SequencedMap<String, String> getAttributes() {
		return attributes;
	}
	public SequencedMap<String, Tree> getChildren() {
		return children;
	}
	
	@Override
	public Tree toTree() {
		return this;
	}
	
	@Override
	public String toString() {
		StringBuilder builder = new StringBuilder();
		appendTo(builder, "");
		return builder.toString();
	}
	
	private void appendTo(StringBuilder builder, String linePrefix) {
		builder.append(name);
		
		if (!attributes.isEmpty()) {
			builder.append(" (");
			boolean firstAttribute = true;
			for (Map.Entry<String, String> attribute : attributes.entrySet()) {
				if (firstAttribute) {
					firstAttribute = false;
				} else {
					builder.append(", ");
				}
				builder.append(attribute.getKey());
				builder.append(": ");
				builder.append(attribute.getValue());
			}
			builder.append(')');
		}
		
		if (!children.isEmpty()) {
			Iterator<Map.Entry<String, Tree>> i = children.entrySet().iterator();
			while (true) {
				Map.Entry<String, Tree> child = i.next();
				boolean lastChild = !i.hasNext();
				
				builder.append('\n');
				builder.append(linePrefix);
				builder.append(lastChild ? "\u2514\u2500\u2500\u2500" : "\u251C\u2500\u2500\u2500");
				builder.append(child.getKey());
				builder.append(": ");
				if (child.getValue() == null)
					builder.append("<null>");
				else
					child.getValue().appendTo(builder, linePrefix + (lastChild ? "    " : "\u2502   "));
				
				if (lastChild)
					break;
			}
		}
	}
	
}
