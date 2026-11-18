package com.luneruniverse.minecraft.hlmcl.output;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

import com.luneruniverse.minecraft.hlmcl.Util;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;

public class MacroOutput {
	
	public static MacroOutput newRawOutput() {
		return new MacroOutput(false, false, false);
	}
	public static MacroOutput newStringOutput(boolean singleQuoted) {
		return new MacroOutput(true, true, singleQuoted);
	}
	public static MacroOutput newConstantOutput(boolean withinString) {
		return new MacroOutput(withinString, false, false);
	}
	
	private final boolean withinString;
	private final boolean createString;
	private final boolean singleQuotedString;
	private final List<Consumer<FunctionOutput>> externalSetup;
	private final List<BiConsumer<FunctionOutput, MacroOutput>> internalSetup;
	private final List<Consumer<FunctionOutput>> cleanup;
	private final StringOutput inlineBuilder;
	private final StringOutput builder;
	private int numInlinableArgs; // Tracks '$(', which can be inlined only if the entire macro is inlined
	private int numArgs;
	private boolean hasExternalStackReferences;
	private int numInternalStackReferences;
	private int stackSizeIncrease;
	
	private MacroOutput(boolean withinString, boolean createString, boolean singleQuotedString) {
		this.withinString = withinString;
		this.createString = createString;
		this.singleQuotedString = singleQuotedString;
		
		externalSetup = new ArrayList<>();
		internalSetup = new ArrayList<>();
		cleanup = new ArrayList<>();
		inlineBuilder = new StringOutput();
		builder = new StringOutput("$");
		numInlinableArgs = 0;
		numArgs = 0;
		hasExternalStackReferences = false;
		numInternalStackReferences = 0;
		stackSizeIncrease = 0;
		
		if (createString) {
			String quote = (singleQuotedString ? "'" : "\"");
			
			String opening = "data modify storage hlmcl:data stack append value " + quote;
			inlineBuilder.append(opening);
			builder.append(opening);
			
			inlineBuilder.appendSuffix(quote);
			builder.appendSuffix(quote);
			
			stackSizeIncrease++;
		}
	}
	
	private void escapeForString(FunctionOutput function) {
		if (createString)
			function.printInternalFunction("stack/escape" + (singleQuotedString ? "_single_quoted" : "_double_quoted"));
	}
	
	public void addExternalSetup(Consumer<FunctionOutput> setup) {
		externalSetup.add(setup);
	}
	
	public void addInternalSetup(BiConsumer<FunctionOutput, MacroOutput> setup) {
		internalSetup.add(setup);
	}
	
	public void addCleanup(Consumer<FunctionOutput> cleanup) {
		this.cleanup.add(cleanup);
	}
	
	public void addStackSizeIncrease(int amount) {
		stackSizeIncrease += amount;
	}
	public void addStackSizeIncrease() {
		stackSizeIncrease++;
	}
	
	public void append(String str) {
		if (createString)
			str = StringTag.escape(str, singleQuotedString ? QuoteType.SINGLE : QuoteType.DOUBLE);
		
		inlineBuilder.append(str);
		
		if (!str.contains("$(")) {
			builder.append(str);
			return;
		}
		
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		String snbt = StringTag.quoteIfRequired(str);
		externalSetup.add(function -> function.println("data modify storage hlmcl:data stack append value " + snbt));
		numInlinableArgs++;
		numArgs++;
	}
	
	public void appendArg(ValidExprNode<?> arg) {
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		externalSetup.add(function -> {
			arg.compileTo(function);
			if (createString) {
				if (arg.getType().isAny() || arg.getType().asPrimitive() == PrimitiveType.LIST || arg.getType().asPrimitive() == PrimitiveType.COMPOUND) {
					function.printInternalFunction("stack/complex_to_string");
					escapeForString(function);
				} else if (arg.getType().asPrimitive() == PrimitiveType.STRING) {
					escapeForString(function);
				}
			}
		});
		numArgs++;
	}
	
	public void appendUnsafeArg(ValidExprNode<?> arg) {
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		externalSetup.add(arg::compileTo);
		numArgs++;
	}
	
	public void appendBooleanArg(ValidExprNode<?> arg) {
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
		boolean complex = (arg.getType().isAny() || arg.getType().asPrimitive() == PrimitiveType.LIST || arg.getType().asPrimitive() == PrimitiveType.COMPOUND);
		if (!complex && arg.getType().asPrimitive() != PrimitiveType.STRING) {
			append("\"");
			appendArg(arg);
			append("\"");
			return;
		}
		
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
			if (complex)
				function.printInternalFunction("stack/complex_to_string");
			function.println("data modify entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text set value {storage:\"hlmcl:data\",nbt:\"stack[-1]\",plain:true}");
			function.println("data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text.extra[0]");
			function.println("data modify storage hlmcl:data stack append from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text.extra[1]");
			escapeForString(function);
		});
		numArgs += 2;
	}
	
	public void appendExprMacroArg(ValidExprNode<?> arg, ExprMacroType type) {
		if (type == ExprMacroType.RAW) {
			appendArg(arg);
			return;
		}
		if (type == ExprMacroType.UNSAFE_RAW) {
			appendUnsafeArg(arg);
			return;
		}
		if (type == ExprMacroType.QUOTE_ANY) {
			appendQuotedStringArg(arg);
			return;
		}
		
		String quote = String.valueOf(type.getQuoteType().getDefaultQuote());
		
		boolean complex = (arg.getType().isAny() || arg.getType().asPrimitive() == PrimitiveType.LIST || arg.getType().asPrimitive() == PrimitiveType.COMPOUND);
		if (!complex && arg.getType().asPrimitive() != PrimitiveType.STRING) {
			if (type.hasQuotes())
				append(quote);
			appendArg(arg);
			if (type.hasQuotes())
				append(quote);
			return;
		}
		
		if (type.hasQuotes())
			append(quote);
		
		builder.append("$(");
		builder.append(numArgs);
		builder.append(')');
		
		if (type.hasQuotes())
			append(quote);
		
		externalSetup.add(function -> {
			arg.compileTo(function);
			if (complex)
				function.printInternalFunction("stack/complex_to_string");
			if (type.getQuoteType() == QuoteType.ANY) {
				function.println("data modify entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text set value {storage:\"hlmcl:data\",nbt:\"stack[-1]\",plain:true}");
				function.println("data modify storage hlmcl:data stack[-1] set from entity @e[type=minecraft:text_display,nbt={Tags:[\"hlmcl:temp\"]},sort=nearest,limit=1] text.extra[1]");
			} else if (type.getQuoteType() == QuoteType.DOUBLE) {
				function.printInternalFunction("stack/escape_double_quoted");
			} else {
				function.printInternalFunction("stack/escape_single_quoted");
			}
			escapeForString(function);
		});
		numArgs++;
	}
	
	public void appendStackReference(int index) {
		Supplier<String> insertion = () -> "stack[" + (index - numInternalStackReferences) + "]";
		inlineBuilder.append(insertion);
		builder.append(insertion);
		hasExternalStackReferences = true;
	}
	
	public void appendStackReference(ValidExprNode<?> arg) {
		int currentNumStackReferences = numInternalStackReferences;
		Supplier<String> insertion = () -> "stack[" + (currentNumStackReferences - numInternalStackReferences) + "]";
		inlineBuilder.append(insertion);
		builder.append(insertion);
		numInternalStackReferences++;
		
		externalSetup.add(arg::compileTo);
		cleanup.add(function -> function.println("data remove storage hlmcl:data stack[" + (-1 - stackSizeIncrease) + "]"));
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
			append(withinString ? Util.castConstantToString(arg) : Util.toMacroString(arg.getConstant()));
		} else {
			appendArg(arg);
		}
	}
	
	public void appendUnsafeArg(ValidExprNode<?> arg, boolean inlineConstants) {
		if (inlineConstants && arg.isConstant()) {
			for (ValidSideEffectExprNode<?> sideEffect : arg.getSideEffects())
				appendSideEffect(sideEffect);
			append(Util.toUnsafeMacroString(arg.getConstant()));
		} else {
			appendUnsafeArg(arg);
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
			append(StringTag.quote(Util.castConstantToString(arg)));
		} else {
			appendQuotedStringArg(arg);
		}
	}
	
	public void appendExprMacroArg(ValidExprNode<?> arg, ExprMacroType type, boolean inlineConstants) {
		if (inlineConstants && arg.isConstant()) {
			for (ValidSideEffectExprNode<?> sideEffect : arg.getSideEffects())
				appendSideEffect(sideEffect);
			switch (type) {
				case RAW -> append(withinString ? Util.castConstantToString(arg) : Util.toMacroString(arg.getConstant()));
				case UNSAFE_RAW -> append(Util.toUnsafeMacroString(arg.getConstant()));
				case ESCAPE_ANY, ESCAPE_DQ, ESCAPE_SQ -> append(StringTag.escape(Util.castConstantToString(arg), type.getQuoteType()));
				case QUOTE_ANY, QUOTE_DQ, QUOTE_SQ -> append(StringTag.quote(Util.castConstantToString(arg), type.getQuoteType()));
			}
		} else {
			appendExprMacroArg(arg, type);
		}
	}
	
	public boolean isWithinString() {
		return withinString;
	}
	
	public boolean canInline() {
		return numInlinableArgs == numArgs;
	}
	
	public boolean isConstant() {
		return numInlinableArgs == numArgs && !hasExternalStackReferences && numInternalStackReferences == 0;
	}
	
	public String getContents() {
		return (numInlinableArgs < numArgs ? builder : inlineBuilder).toString();
	}
	
	public List<Consumer<FunctionOutput>> getExternalSetup() {
		return externalSetup;
	}
	
	public List<BiConsumer<FunctionOutput, MacroOutput>> getInternalSetup() {
		return internalSetup;
	}
	
	public List<Consumer<FunctionOutput>> getCleanup() {
		return cleanup;
	}
	
	public int getNumArgs() {
		return numArgs;
	}
	
	public boolean hasExternalStackReferences() {
		return hasExternalStackReferences;
	}
	
	public int getNumInternalStackReferences() {
		return numInternalStackReferences;
	}
	
	public int getStackSizeIncrease() {
		return stackSizeIncrease;
	}
	
}
