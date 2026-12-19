package com.luneruniverse.minecraft.hlmcl.nodes.valid.expr;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.path.PathElement;
import com.luneruniverse.minecraft.hlmcl.path.PathUtils;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidPathExprNode extends ValidExprNode<Tag> {
	
	private final ValidExprNode<?> expr;
	private final ValidExprNode<?> filter;
	private final ValidPathElementNode<?> path;
	private final boolean collectAll;
	private final boolean inlineConstants;
	
	private ValidPathExprNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr, ValidExprNode<?> filter, ValidPathElementNode<?> path, boolean collectAll, boolean inlineConstants) {
		if (filter == null && path == null)
			throw new IllegalArgumentException("Must have a filter or path");
		
		super(syntax, state);
		this.expr = expr;
		this.filter = filter;
		this.path = path;
		this.collectAll = collectAll;
		this.inlineConstants = inlineConstants;
	}
	public ValidPathExprNode(SyntaxNode<?> syntax, FunctionState state, ValidExprNode<?> expr, ValidExprNode<?> filter, ValidPathElementNode<?> path, boolean collectAll) {
		this(syntax, state, expr, filter, path, collectAll, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "path_expr:" + (collectAll ? "all" : "last");
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		if (filter == null)
			return new Tree<>(this, expr.toTree(), path.toTree());
		if (path == null)
			return new Tree<>(this, expr.toTree(), filter.toTree());
		return new Tree<>(this, expr.toTree(), filter.toTree(), path.toTree());
	}
	
	@Override
	protected ValidPathExprNode simplifyNonConstant() {
		return new ValidPathExprNode(getSyntax(), getState(), expr.simplify(),
				filter == null ? null : filter.simplify(), path == null ? null : path.simplify(), collectAll, true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		expr.compileTo(function);
		
		if (filter != null)
			function.println("data modify storage hlmcl:data temp.-1 set from storage hlmcl:data stack[-1]");
		
		function.println("data modify storage hlmcl:data stack append value "
				+ (collectAll ? "[]" : PathUtils.getDefaultEndValue(expr.getType(), filter, path)));
		
		function.pushRawMacro();
		function.getMacro().append("data modify storage hlmcl:data ");
		function.getMacro().appendStackReference(-1);
		function.getMacro().append((collectAll ? " append" : " set") + " from storage hlmcl:data ");
		if (filter == null) {
			function.getMacro().appendStackReference(-2);
		} else {
			function.getMacro().append("temp.-1");
			function.getMacro().appendArg(filter, inlineConstants);
		}
		if (path != null) {
			if (path.requiresDot())
				function.getMacro().append(".");
			path.compileTo(function);
		}
		function.popMacro();
		
		function.println("data remove storage hlmcl:data stack[-2]");
	}
	
	@Override
	public List<ValidSideEffectExprNode<?>> getSideEffects() {
		List<ValidSideEffectExprNode<?>> output = new ArrayList<>();
		output.addAll(expr.getSideEffects());
		if (filter != null)
			output.addAll(filter.getSideEffects());
		if (path != null)
			output.addAll(path.getSideEffects());
		return output;
	}
	
	@Override
	protected Type calcType() {
		return collectAll ? PrimitiveType.LIST : PathUtils.getEndType(expr.getType(), filter, path);
	}
	
	@Override
	protected Tag calcConstant() {
		if (!(expr.isConstant() && (filter == null || filter.isConstant()) && (path == null || path.isConstant())))
			return null;
		
		Tag root = expr.getConstant();
		
		if (filter != null) {
			if (!(root instanceof CompoundTag compoundTag && PathElement.matches(filter.getConstant().asCompoundTag(), compoundTag)))
				return collectAll ? new ListTag() : PathUtils.getDefaultEndValue(expr.getType(), filter, path);
			if (path == null) {
				if (collectAll) {
					ListTag output = new ListTag();
					output.add(root);
					return output;
				}
				return root;
			}
		}
		
		Stream<Tag> all = path.getConstant().get(root);
		
		if (collectAll) {
			ListTag output = new ListTag();
			all.forEach(output::add);
			return output;
		}
		
		Optional<Tag> last = all.reduce((a, b) -> b);
		if (last.isPresent())
			return last.get();
		
		return PathUtils.getDefaultEndValue(expr.getType(), filter, path);
	}
	
}
