package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidTargetSelectorExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidEntitySelectorNode extends ValidSelectorNode {
	
	private final ValidExprNode<?> target;
	private final ValidPathElementNode<?> path;
	private final boolean inlineConstants;
	
	private ValidEntitySelectorNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> target, ValidPathElementNode<?> path, boolean inlineConstants) {
		super(syntax, state);
		this.target = target;
		this.path = path;
		this.inlineConstants = inlineConstants;
	}
	public ValidEntitySelectorNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> target, ValidPathElementNode<?> path) {
		this(syntax, state, target, path, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "entity_selector";
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, target.toTree(), path.toTree());
	}
	
	@Override
	public ValidEntitySelectorNode simplify() {
		return new ValidEntitySelectorNode(getSyntax(), getState(), target.simplify(), path.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().append("entity ");
		
		if (target instanceof ValidTargetSelectorExprNode targetSelectorExpr)
			targetSelectorExpr.compileToInlineMacro(function);
		else
			function.getMacro().appendArg(target, inlineConstants);
		
		function.getMacro().append(" ");
		path.compileTo(function);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return Stream.concat(target.getSideEffects().stream(), path.getSideEffects().stream()).toList();
	}
	
	@Override
	public boolean rootBugApplies() {
		return path.isRootFilter();
	}
	
	@Override
	public Type getEndType() {
		if (path.isRootFilter())
			return PrimitiveType.COMPOUND;
		return AnyType.INSTANCE;
	}
	
	@Override
	public Tag getDefaultEndValue() {
		if (path.isRootFilter())
			return new CompoundTag();
		return new IntTag();
	}
	
	@Override
	public Optional<Stream<Tag>> getValue() {
		return Optional.empty();
	}
	
	@Override
	public void setValue(Pointer<FunctionState> state, Tag value) {}
	
}
