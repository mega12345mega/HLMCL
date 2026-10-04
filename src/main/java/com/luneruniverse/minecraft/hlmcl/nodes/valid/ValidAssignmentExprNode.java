package com.luneruniverse.minecraft.hlmcl.nodes.valid;

import java.util.ArrayList;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidAssignmentExprNode extends ValidSideEffectExprNode<Tag> {
	
	private final String name;
	private final ValidExprNode<?> filter;
	private final ValidPathElementNode<?> path;
	private final ValidExprNode<?> value;
	private final boolean inlineConstants;
	
	private ValidAssignmentExprNode(SyntaxNode<?> syntax, FunctionState state, String name, ValidExprNode<?> filter, ValidPathElementNode<?> path, ValidExprNode<?> value, boolean inlineConstants) {
		super(syntax, state);
		this.name = name;
		this.filter = filter;
		this.path = path;
		this.value = value;
		this.inlineConstants = inlineConstants;
	}
	public ValidAssignmentExprNode(SyntaxNode<?> syntax, FunctionState state, String name, ValidExprNode<?> filter, ValidPathElementNode<?> path, ValidExprNode<?> value) {
		this(syntax, state, name, filter, path, value, false);
	}
	
	@Override
	public String getName() {
		return (inlineConstants ? "constant_inlining_" : "") + "assignment_expr:" + name;
	}
	
	@Override
	public Tree<ValidNode> toTree() {
		List<Tree<ValidNode>> children = new ArrayList<>();
		if (filter != null)
			children.add(filter.toTree());
		if (path != null)
			children.add(path.toTree());
		children.add(value.toTree());
		return new Tree<>(this, children);
	}
	
	@Override
	protected ValidAssignmentExprNode simplifyNonConstant() {
		return new ValidAssignmentExprNode(getSyntax(), getState(), name,
				filter == null ? null : filter.simplify(), path == null ? null : path.simplify(), value.simplify(), true);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		value.compileTo(function);
		
		function.pushMacro();
		function.getMacro().append("data modify storage hlmcl:data localvars.");
		function.getMacro().append(name);
		if (filter != null)
			function.getMacro().appendArg(filter, inlineConstants);
		if (path != null) {
			if (path.requiresDot())
				function.getMacro().append(".");
			path.compileTo(function);
		}
		function.getMacro().append(" set from storage hlmcl:data stack[-1]");
		function.popMacro();
	}
	
	@Override
	protected Type calcType() {
		return value.getType();
	}
	
	@Override
	protected Tag calcConstant() {
		return value.getConstantOrNull();
	}
	
}
