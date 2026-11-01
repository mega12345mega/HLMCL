package com.luneruniverse.minecraft.hlmcl.output;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class MacroOutput {
	
	private final boolean createString;
	private final List<Consumer<FunctionOutput>> externalSetup;
	private final List<Consumer<FunctionOutput>> internalSetup;
	private final StringBuilder builder;
	private int numArgs;
	
	public MacroOutput(boolean createString) {
		this.createString = createString;
		
		externalSetup = new ArrayList<>();
		internalSetup = new ArrayList<>();
		builder = new StringBuilder();
		numArgs = 0;
		
		if (createString)
			builder.append("data modify storage hlmcl:data stack append value \"");
	}
	
	public boolean isCreateString() {
		return createString;
	}
	
	public void addExternalSetup(Consumer<FunctionOutput> setup) {
		externalSetup.add(setup);
	}
	
	public void addInternalSetup(Consumer<FunctionOutput> setup) {
		internalSetup.add(setup);
	}
	
	public void append(String str) {
		if (createString)
			str = StringTag.escape(str);
		
		if (!str.contains("$(")) {
			builder.append(str);
			return;
		}
		
		if (numArgs == 0)
			builder.insert(0, '$');
		
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		String snbt = StringTag.quoteIfRequired(str);
		externalSetup.add(function -> function.println("data modify storage hlmcl:data stack append value " + snbt));
		numArgs++;
	}
	
	public void appendArg(ValidExprNode<?> arg) {
		if (numArgs == 0)
			builder.insert(0, '$');
		
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		externalSetup.add(function -> {
			arg.compileTo(function);
			if (createString) {
				if (arg.getType().isAny() || arg.getType().asPrimitive() == PrimitiveType.LIST || arg.getType().asPrimitive() == PrimitiveType.COMPOUND) {
					function.printInternalFunction("stack/complex_to_string");
					function.printInternalFunction("stack/escape");
				} else if (arg.getType().asPrimitive() == PrimitiveType.STRING) {
					function.printInternalFunction("stack/escape");
				}
			}
		});
		numArgs++;
	}
	
	public void appendBooleanArg(ValidExprNode<?> arg) {
		if (numArgs == 0)
			builder.insert(0, '$');
		
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		externalSetup.add(function -> {
			arg.compileTo(function);
			function.println("execute if predicate {type:\"int_value_check\",value:{type:\"storage\",storage:\"hlmcl:data\",path:\"stack[-1]\"},test:0} run data modify storage hlmcl:data stack[-1] set value \"false\"");
			function.println("execute if predicate {type:\"int_value_check\",value:{type:\"storage\",storage:\"hlmcl:data\",path:\"stack[-1]\"},test:1} run data modify storage hlmcl:data stack[-1] set value \"true\"");
		});
		numArgs++;
	}
	
	public void appendQuotedStringArg(ValidExprNode<?> arg) {
		if (numArgs == 0)
			builder.insert(0, '$');
		
		if (createString)
			builder.append('\\');
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		builder.append("$(");
		builder.append(numArgs + 1);
		builder.append(')');
		
		if (createString)
			builder.append('\\');
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		externalSetup.add(function -> {
			arg.compileTo(function);
			function.println("data modify entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text set value {storage:\"hlmcl:data\",nbt:\"stack[-1]\",plain:true}");
			function.println("data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text.extra[0]");
			function.println("data modify storage hlmcl:data stack append from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text.extra[1]");
			if (createString)
				function.printInternalFunction("stack/escape");
		});
		numArgs += 2;
	}
	
	public void appendSideEffect(ValidSideEffectExprNode<?> sideEffect) {
		externalSetup.add(function -> {
			sideEffect.compileTo(function);
			function.printPopStack();
		});
	}
	
	public void appendArg(ValidExprNode<?> arg, boolean inlineConstants) {
		if (inlineConstants && arg.isConstant()) {
			for (ValidSideEffectExprNode<?> sideEffect : arg.getSideEffects())
				appendSideEffect(sideEffect);
			append(Util.toMacroString(arg.getConstant()));
		} else {
			appendArg(arg);
		}
	}
	
	public void appendBooleanArg(ValidExprNode<?> arg, boolean inlineConstants) {
		if (inlineConstants && arg.isConstant()) {
			for (ValidSideEffectExprNode<?> sideEffect : arg.getSideEffects())
				appendSideEffect(sideEffect);
			append(arg.getConstant().asByteTag().asBoolean() ? "true" : "false");
		} else {
			appendBooleanArg(arg);
		}
	}
	
	public void appendQuotedStringArg(ValidExprNode<?> arg, boolean inlineConstants) {
		if (inlineConstants && arg.isConstant()) {
			for (ValidSideEffectExprNode<?> sideEffect : arg.getSideEffects())
				appendSideEffect(sideEffect);
			append(arg.getConstant().asStringTag().toString());
		} else {
			appendQuotedStringArg(arg);
		}
	}
	
	public boolean canInline() {
		return numArgs == 0;
	}
	
	public String getContents() {
		if (createString)
			return builder.toString() + "\"";
		return builder.toString();
	}
	
	public List<Consumer<FunctionOutput>> getExternalSetup() {
		return externalSetup;
	}
	
	public List<Consumer<FunctionOutput>> getInternalSetup() {
		return internalSetup;
	}
	
	public int getNumArgs() {
		return numArgs;
	}
	
}
