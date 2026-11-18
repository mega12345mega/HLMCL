package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.macro.ValidMacroNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidStringExprNode extends ValidExprNode<StringTag> {
	
	private final boolean singleQuoted;
	private final ValidMacroNode macro;
	
	public ValidStringExprNode(SyntaxNode<?> syntax, FunctionState state, boolean singleQuoted, ValidMacroNode macro) {
		super(syntax, state);
		this.singleQuoted = singleQuoted;
		this.macro = macro;
	}
	
	@Override
	public String getName() {
		return "string_expr:" + (singleQuoted ? "single_quoted" : "double_quoted");
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, macro.toTree());
	}
	
	@Override
	protected ValidStringExprNode simplifyNonConstant() {
		return new ValidStringExprNode(getSyntax(), getState(), singleQuoted, macro.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.pushStringMacro(singleQuoted);
		macro.compileTo(function);
		function.popMacro();
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return macro.getSideEffects();
	}
	
	@Override
	protected Type calcType() {
		return PrimitiveType.STRING;
	}
	
	@Override
	protected StringTag calcConstant() {
		if (!macro.isConstant(true))
			return null;
		
		return new StringTag(macro.getConstant(true));
	}
	
}
