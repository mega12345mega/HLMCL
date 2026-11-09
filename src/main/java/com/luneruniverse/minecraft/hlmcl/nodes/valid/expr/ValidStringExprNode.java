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
	
	private final ValidMacroNode macro;
	
	public ValidStringExprNode(SyntaxNode<?> syntax, FunctionState state, ValidMacroNode macro) {
		super(syntax, state);
		this.macro = macro;
	}
	
	@Override
	public String getName() {
		return "string_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, macro.toTree());
	}
	
	@Override
	protected ValidStringExprNode simplifyNonConstant() {
		return new ValidStringExprNode(getSyntax(), getState(), macro.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.pushMacro(true);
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
		if (!macro.isConstant())
			return null;
		
		return new StringTag(macro.getConstant());
	}
	
}
