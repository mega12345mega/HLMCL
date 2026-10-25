package com.luneruniverse.minecraft.hlmcl.output;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;

public class MacroOutput {
	
	private final List<Consumer<FunctionOutput>> externalSetup;
	private final List<Consumer<FunctionOutput>> internalSetup;
	private final StringBuilder builder;
	private int numArgs;
	
	public MacroOutput() {
		externalSetup = new ArrayList<>();
		internalSetup = new ArrayList<>();
		builder = new StringBuilder();
		numArgs = 0;
	}
	
	public void addExternalSetup(Consumer<FunctionOutput> setup) {
		externalSetup.add(setup);
	}
	
	public void addInternalSetup(Consumer<FunctionOutput> setup) {
		internalSetup.add(setup);
	}
	
	public void append(String str) {
		builder.append(str);
	}
	
	public void appendArg(ValidExprNode<?> arg) {
		if (numArgs == 0)
			builder.insert(0, '$');
		
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		externalSetup.add(arg::compileTo);
		numArgs++;
	}
	
	public void appendEscapedStringArg(ValidExprNode<?> arg) {
		if (numArgs == 0)
			builder.insert(0, '$');
		
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		builder.append("$(");
		builder.append(numArgs + 1);
		builder.append(')');
		
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		externalSetup.add(helper -> {
			arg.compileTo(helper);
			helper.println("data modify entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text set value {storage:\"hlmcl:data\",nbt:\"stack[-1]\",plain:true}");
			helper.println("data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text.extra[0]");
			helper.println("data modify storage hlmcl:data stack append from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text.extra[1]");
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
	
	public void appendEscapedStringArg(ValidExprNode<?> arg, boolean inlineConstants) {
		if (inlineConstants && arg.isConstant()) {
			for (ValidSideEffectExprNode<?> sideEffect : arg.getSideEffects())
				appendSideEffect(sideEffect);
			append(arg.getConstant().asStringTag().toString());
		} else {
			appendEscapedStringArg(arg);
		}
	}
	
	public boolean canInline() {
		return numArgs == 0;
	}
	
	public String getContents() {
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
