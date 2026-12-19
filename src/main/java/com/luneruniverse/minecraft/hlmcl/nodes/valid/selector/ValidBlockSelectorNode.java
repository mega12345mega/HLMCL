package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.BlockCoordType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidBlockSelectorNode extends ValidSelectorNode {
	
	private final BlockCoordType xType;
	private final ValidExprNode<?> x;
	private final BlockCoordType yType;
	private final ValidExprNode<?> y;
	private final BlockCoordType zType;
	private final ValidExprNode<?> z;
	private final ValidPathElementNode<?> path;
	private final boolean inlineConstants;
	
	private ValidBlockSelectorNode(
			SyntaxNode<?> syntax,
			FunctionState state,
			BlockCoordType xType, ValidExprNode<?> x,
			BlockCoordType yType, ValidExprNode<?> y,
			BlockCoordType zType, ValidExprNode<?> z,
			ValidPathElementNode<?> path,
			boolean inlineConstants) {
		super(syntax, state);
		this.xType = xType;
		this.x = x;
		this.yType = yType;
		this.y = y;
		this.zType = zType;
		this.z = z;
		this.path = path;
		this.inlineConstants = inlineConstants;
	}
	public ValidBlockSelectorNode(
			SyntaxNode<?> syntax,
			FunctionState state,
			BlockCoordType xType, ValidExprNode<?> x,
			BlockCoordType yType, ValidExprNode<?> y,
			BlockCoordType zType, ValidExprNode<?> z,
			ValidPathElementNode<?> path) {
		this(syntax, state, xType, x, yType, y, zType, z, path, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "block_selector:" + xType + ":" + yType + ":" + zType;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		return new Tree<>(this, x.toTree(), y.toTree(), z.toTree(), path.toTree());
	}
	
	@Override
	public ValidBlockSelectorNode simplify() {
		return new ValidBlockSelectorNode(getSyntax(), getState(), xType, x.simplify(), yType, y.simplify(), zType, z.simplify(), path.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().append("block ");
		function.getMacro().append(xType.getCharacter());
		function.getMacro().appendArg(x, inlineConstants);
		function.getMacro().append(" ");
		function.getMacro().append(yType.getCharacter());
		function.getMacro().appendArg(y, inlineConstants);
		function.getMacro().append(" ");
		function.getMacro().append(zType.getCharacter());
		function.getMacro().appendArg(z, inlineConstants);
		function.getMacro().append(" ");
		path.compileTo(function);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		List<ValidSideEffectExprNode<?>> output = new ArrayList<>();
		output.addAll(x.getSideEffects());
		output.addAll(y.getSideEffects());
		output.addAll(z.getSideEffects());
		output.addAll(path.getSideEffects());
		return output;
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
