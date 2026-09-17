package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class ValidAssignmentExprNode extends ValidSideEffectExprNode<Tag<?>> {
	
	private static class ConstantLiteralPath extends ValidAssignmentExprNode {
		
		public ConstantLiteralPath(SyntaxNode<?> syntax, Pointer<FunctionState> state, ValidPathExprNode path, ValidExprNode<?> value) {
			super(syntax, state, path, value);
		}
		
		@Override
		public String getName() {
			return "constant_literal_path_assignment_expr";
		}
		
		@Override
		public void compileTo(FunctionOutput function) {
			value.compileTo(function);
			
			for (ValidSideEffectExprNode<?> sideEffect : path.getSideEffects()) {
				sideEffect.compileTo(function);
				function.printPopStack();
			}
			
			function.println("data modify storage hlmcl:data localvars." + path.getConstant().getValue() + " set from storage hlmcl:data stack[-1]");
		}
		
	}
	
	protected final ValidPathExprNode path;
	protected final ValidExprNode<?> value;
	
	public ValidAssignmentExprNode(SyntaxNode<?> syntax, Pointer<FunctionState> state, ValidPathExprNode path, ValidExprNode<?> value) {
		super(syntax, state);
		this.path = path;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "assignment_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, path.toTree(), value.toTree());
	}
	
	@Override
	protected ValidAssignmentExprNode simplifyNonConstant() {
		ValidPathExprNode simplifiedPath = path.simplify();
		ValidExprNode<?> simplifiedValue = value.simplify();
		
		// A successfully parsed literal path guarantees that the path is parsable by Minecraft
		// If non-parsable paths were inlined, the result may be an invalid datapack
		PathInfo pathInfo = PathInfo.forAlreadyValidated(simplifiedPath);
		if (pathInfo.path() != null && pathInfo.path().isLiteral())
			return new ConstantLiteralPath(getSyntax(), getState(), simplifiedPath, simplifiedValue);
		
		return new ValidAssignmentExprNode(getSyntax(), getState(), simplifiedPath, simplifiedValue);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		value.compileTo(function);
		path.compileTo(function);
		function.printInternalFunction("stack/set_localvar");
	}
	
	@Override
	protected Type calcType(Pointer<FunctionState> state) {
		return value.getType();
	}
	
	@Override
	protected Tag<?> calcConstant(Pointer<FunctionState> state) {
		return value.getConstantOrNull();
	}
	
}
