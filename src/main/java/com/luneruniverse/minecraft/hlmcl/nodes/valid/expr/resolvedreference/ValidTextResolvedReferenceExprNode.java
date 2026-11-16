package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.resolvedreference;

import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.AbstractListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteTag;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.DoubleTag;
import com.luneruniverse.minecraft.hlmcl.nbt.FloatTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongTag;
import com.luneruniverse.minecraft.hlmcl.nbt.NumberTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ShortTag;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidTextResolvedReferenceExprNode extends ValidExprNode<Tag> {
	
	private static final Pattern UNQUOTED_KEY = Pattern.compile("[A-Za-z0-9._+-]+");
	
	public enum TextType {
		NORMAL(""),
		PLAIN(",plain:1b"),
		INTERPRET(",interpret:1b");
		
		private final String modifier;
		
		private TextType(String modifier) {
			this.modifier = modifier;
		}
		
		public String getModifier() {
			return modifier;
		}
	}
	
	private final TextType type;
	private final ValidExprNode<?> expr;
	
	public ValidTextResolvedReferenceExprNode(SyntaxNode<?> syntax, FunctionState state, TextType type, ValidExprNode<?> expr) {
		super(syntax, state);
		this.type = type;
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "text_resolved_reference_expr:" + type;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidTextResolvedReferenceExprNode simplifyNonConstant() {
		return new ValidTextResolvedReferenceExprNode(getSyntax(), getState(), type, expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		function.println("data modify entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text set value {storage:\"hlmcl:data\",nbt:\"stack[-1]\"" + type.getModifier() + "}");
		function.println("data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	protected Type calcType() {
		return AnyType.INSTANCE;
	}
	
	@Override
	protected Tag calcConstant() {
		if (!expr.isConstant())
			return null;
		
		if (type == TextType.INTERPRET)
			return null;
		
		ListTag extra = new ListTag();
		toText(extra, expr.getConstant(), type == TextType.PLAIN);
		
		CompoundTag output = new CompoundTag();
		output.set("text", new StringTag());
		output.set("extra", extra);
		return output;
	}
	private static void toText(ListTag output, Tag tag, boolean plain) {
		switch (tag) {
			case NumberTag numberTag -> {
				output.add(coloredText(numberTag.getNumber().toString(), "gold", plain));
				
				String suffix = switch (numberTag) {
					case ByteTag _ -> "b";
					case ShortTag _ -> "s";
					case IntTag _ -> null;
					case LongTag _ -> "l";
					case FloatTag _ -> "f";
					case DoubleTag _ -> "d";
				};
				if (suffix != null)
					output.add(coloredText(suffix, "red", plain));
			}
			case StringTag stringTag -> {
				String quoted = stringTag.toString();
				output.add(new StringTag(quoted.substring(0, 1)));
				output.add(coloredText(quoted.substring(1, quoted.length() - 1), "green", plain));
				output.add(new StringTag(quoted.substring(quoted.length() - 1)));
			}
			case AbstractListTag listTag -> {
				boolean indent = listTag instanceof ListTag
						&& listTag.size() < 8 && listTag.asStream().anyMatch(entry -> !(entry instanceof NumberTag));
				
				output.add(new StringTag("["));
				
				String prefix = switch (listTag) {
					case ListTag _ -> null;
					case ByteArrayTag _ -> "B";
					case IntArrayTag _ -> "I";
					case LongArrayTag _ -> "L";
				};
				if (prefix != null) {
					output.add(coloredText(prefix, "red", plain));
					output.add(new StringTag(";"));
					if (!listTag.isEmpty())
						output.add(new StringTag(" "));
				}
				
				boolean first = true;
				for (Tag entry : listTag.asList()) {
					if (first) {
						first = false;
					} else {
						output.add(new StringTag(","));
						output.add(new StringTag(" "));
					}
					
					if (indent)
						output.add(new StringTag()); // Empty indentation
					
					toText(output, entry, plain);
				}
				
				output.add(new StringTag("]"));
			}
			case CompoundTag compoundTag -> {
				output.add(new StringTag("{"));
				
				boolean first = true;
				for (Map.Entry<String, Tag> entry : compoundTag.asMap().entrySet()) {
					if (first) {
						first = false;
					} else {
						output.add(new StringTag(","));
						output.add(new StringTag(" "));
					}
					
					output.add(new StringTag()); // Empty indentation
					
					if (UNQUOTED_KEY.matcher(entry.getKey()).matches()) {
						output.add(coloredText(entry.getKey(), "aqua", plain));
					} else {
						String quoted = StringTag.quote(entry.getKey());
						
						CompoundTag key = new CompoundTag();
						key.set("text", new StringTag(quoted.substring(0, 1)));
						
						ListTag extra = new ListTag();
						extra.add(coloredText(quoted.substring(1, quoted.length() - 1), "aqua", plain));
						extra.add(new StringTag(quoted.substring(quoted.length() - 1)));
						key.set("extra", extra);
						
						output.add(key);
					}
					
					output.add(new StringTag(":"));
					output.add(new StringTag(" "));
					
					toText(output, entry.getValue(), plain);
				}
				
				output.add(new StringTag("}"));
			}
		}
	}
	private static Tag coloredText(String str, String color, boolean plain) {
		if (plain)
			return new StringTag(str);
		
		CompoundTag compound = new CompoundTag();
		compound.set("text", new StringTag(str));
		compound.set("color", new StringTag(color));
		return compound;
	}
	
}
