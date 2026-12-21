package com.luneruniverse.minecraft.hlmcl.nodes.valid.selector;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidSideEffectExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidStorageSelectorNode extends ValidSelectorNode {
	
	private final ValidExprNode<?> identifier;
	private final ValidPathElementNode<?> path;
	private final boolean inlineConstants;
	
	private ValidStorageSelectorNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> identifier, ValidPathElementNode<?> path, boolean inlineConstants) {
		super(syntax, state);
		this.identifier = identifier;
		this.path = path;
		this.inlineConstants = inlineConstants;
	}
	public ValidStorageSelectorNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> identifier, ValidPathElementNode<?> path) {
		this(syntax, state, identifier, path, false);
	}
	
	@Override
	public Tree toTree() {
		return Tree.builder("storage_selector")
				.attr("inline_constants", inlineConstants)
				.child("identifier", identifier)
				.child("path", path)
				.build();
	}
	
	@Override
	public ValidStorageSelectorNode simplify() {
		return new ValidStorageSelectorNode(getSyntax(), getState(), identifier.simplify(), path.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		function.getMacro().append("storage ");
		function.getMacro().appendArg(identifier, inlineConstants);
		function.getMacro().append(" ");
		path.compileTo(function);
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		return Stream.concat(identifier.getSideEffects().stream(), path.getSideEffects().stream()).toList();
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
