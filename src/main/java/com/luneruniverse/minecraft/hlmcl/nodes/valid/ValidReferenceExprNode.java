package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.CompoundKeyPathElement;
import com.luneruniverse.minecraft.hlmcl.path.Path;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.IntTag;
import io.github.ensgijs.nbt.tag.Tag;

public class ValidReferenceExprNode extends ValidExprNode<Tag<?>> {
	
	private static class ConstantLiteralPath extends ValidReferenceExprNode {
		
		public ConstantLiteralPath(SyntaxNode<?> syntax, Pointer<FunctionState> state, ValidPathExprNode path) {
			super(syntax, state, path);
		}
		
		@Override
		public String getName() {
			return "constant_literal_path_reference_expr";
		}
		
		@Override
		public void compileTo(FunctionOutput function) {
			for (ValidSideEffectExprNode<?> sideEffect : path.getSideEffects()) {
				sideEffect.compileTo(function);
				function.printPopStack();
			}
			
			String valueStr = path.getConstant().getValue();
			Path value = Path.parse(valueStr).orElseThrow(AssertionError::new);
			
			boolean safe;
			if (value.isOneElement()) {
				safe = true;
			} else {
				String localVar = ((CompoundKeyPathElement) value.getFirstElement()).getKey();
				if (!getState().get().getLocalVars().hasValue(localVar))
					safe = false;
				else
					safe = value.next().get(getState().get().getLocalVars().getValue(localVar)).isPresent();
			}
			
			if (!safe)
				function.println("data modify storage hlmcl:data stack append value 0");
			function.println("data modify storage hlmcl:data " + (safe ? "stack append" : "stack[-1] set") + " from storage hlmcl:data localvars." + valueStr);
		}
		
	}
	
	protected final ValidPathExprNode path;
	
	public ValidReferenceExprNode(SyntaxNode<?> syntax, Pointer<FunctionState> state, ValidPathExprNode path) {
		super(syntax, state);
		this.path = path;
	}
	
	@Override
	public String getName() {
		return "reference_expr";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, path.toTree());
	}
	
	@Override
	protected ValidReferenceExprNode simplifyNonConstant() {
		ValidPathExprNode simplifiedPath = path.simplify();
		
		// A successfully parsed literal path guarantees that the path is parsable by Minecraft
		// If non-parsable paths were inlined, the result may be an invalid datapack
		PathInfo pathInfo = PathInfo.forAlreadyValidated(simplifiedPath);
		if (pathInfo.path() != null && pathInfo.path().isLiteral())
			return new ConstantLiteralPath(getSyntax(), getState(), simplifiedPath);
		
		return new ValidReferenceExprNode(getSyntax(), getState(), simplifiedPath);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		path.compileTo(function);
		function.printInternalFunction("stack/get_localvar");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return path.getSideEffects();
	}
	
	@Override
	protected Type calcType(Pointer<FunctionState> state) {
		return PathInfo.forAlreadyValidated(path).endTypeOrAny();
	}
	
	@Override
	protected Tag<?> calcConstant(Pointer<FunctionState> state) {
		PathInfo pathInfo = PathInfo.forAlreadyValidated(path);
		
		if (!(pathInfo.path() != null && pathInfo.path().isLiteral() && state.get().getLocalVars().hasValue(pathInfo.varName())))
			return null;
		
		Tag<?> varValue = state.get().getLocalVars().getValue(pathInfo.varName());
		
		if (pathInfo.path().isOneElement())
			return varValue;
		
		return pathInfo.path().next().get(varValue).orElseGet(IntTag::new);
	}
	
}
