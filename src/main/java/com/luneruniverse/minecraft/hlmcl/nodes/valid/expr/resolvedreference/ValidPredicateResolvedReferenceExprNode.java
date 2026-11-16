package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.resolvedreference;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidPredicateResolvedReferenceExprNode extends ValidExprNode<StringTag> {
	
	private final ValidExprNode<?> expr;
	
	public ValidPredicateResolvedReferenceExprNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr) {
		super(syntax, state);
		this.expr = expr;
	}
	
	@Override
	public String getName() {
		return "predicate_resolved_reference_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, expr.toTree());
	}
	
	@Override
	protected ValidPredicateResolvedReferenceExprNode simplifyNonConstant() {
		return new ValidPredicateResolvedReferenceExprNode(getSyntax(), getState(), expr.simplify());
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		function.println("execute if predicate {type:\"int_value_check\",value:{type:\"storage\",storage:\"hlmcl:data\",path:\"stack[-1]\"},test:0} run data modify storage hlmcl:data stack[-1] set value \"{type:any_of,terms:[]}\"");
		function.println("execute if predicate {type:\"int_value_check\",value:{type:\"storage\",storage:\"hlmcl:data\",path:\"stack[-1]\"},test:1} run data modify storage hlmcl:data stack[-1] set value \"{type:all_of,terms:[]}\"");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return expr.getSideEffects();
	}
	
	@Override
	protected Type calcType() {
		return PrimitiveType.STRING;
	}
	
	@Override
	protected StringTag calcConstant() {
		if (!expr.isConstant())
			return null;
		
		if (expr.getConstant().asByteTag().asBoolean())
			return new StringTag("{type:all_of,terms:[]}");
		return new StringTag("{type:any_of,terms:[]}");
	}
	
}
