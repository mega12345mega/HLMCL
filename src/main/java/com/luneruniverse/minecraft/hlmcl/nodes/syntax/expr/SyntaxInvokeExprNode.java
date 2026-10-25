package com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr;

import java.util.ArrayList;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.globals.FunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidInvokeExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxInvokeExprNode extends SyntaxExprNode<ValidInvokeExprNode> {
	
	private final String target;
	private final List<SyntaxExprNode<?>> args;
	
	public SyntaxInvokeExprNode(ParserRuleContext ctx, String target, List<SyntaxExprNode<?>> args) {
		super(ctx);
		this.target = target;
		this.args = args;
	}
	
	@Override
	public String getName() {
		return "invoke_expr:" + target;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, args.stream().map(SyntaxNode::toTree).toList());
	}
	
	@Override
	public ValidInvokeExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		boolean valid = true;
		
		FunctionGlobal target;
		if (state.get().getGlobals().hasFunction(this.target)) {
			target = state.get().getGlobals().getFunction(this.target);
		} else {
			problems.addError(getCtx(), "Function is not defined");
			target = null;
			valid = false;
		}
		
		List<ValidExprNode<?>> args = new ArrayList<>();
		for (int i = 0; i < this.args.size(); i++) {
			ValidExprNode<?> arg = this.args.get(i).validate(problems, state);
			args.add(arg);
			
			if (arg == null) {
				valid = false;
			} else if (target != null) {
				Type paramType = target.getParams().get(i).type();
				if (!paramType.isSuperSetOf(arg.getType())) {
					problems.addError(arg.getSyntax().getCtx(), "Doesn't fit into type '" + paramType.getTypeString() + "': " + arg.getType().getTypeString());
					valid = false;
				}
			}
		}
		
		if (!valid)
			return null;
		
		return new ValidInvokeExprNode(this, state.get(), target, args);
	}
	
}
