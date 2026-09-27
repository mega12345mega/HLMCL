package com.luneruniverse.minecraft.hlmcl.nodes.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidAssignmentExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidPathExprNode;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.state.VariableState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxAssignmentExprNode extends SyntaxExprNode<ValidAssignmentExprNode> {
	
	private final SyntaxPathExprNode path;
	private final SyntaxExprNode<?> value;
	
	public SyntaxAssignmentExprNode(ParserRuleContext ctx, SyntaxPathExprNode path, SyntaxExprNode<?> value) {
		super(ctx);
		this.path = path;
		this.value = value;
	}
	
	@Override
	public String getName() {
		return "assignment_expr";
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, path.toTree(), value.toTree());
	}
	
	@Override
	public ValidAssignmentExprNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> value = this.value.validate(problems, state);
		ValidPathExprNode path = this.path.validate(problems, state);
		
		if (path == null)
			return null;
		
		PathInfo pathInfo = PathInfo.validate(problems, path);
		
		if (!pathInfo.valid())
			return null;
		
		if (value == null)
			return null;
		
		Type endType = pathInfo.endTypeOrAny();
		Type valueType = value.getType();
		if (!endType.isSuperSetOf(valueType)) {
			problems.addProblem(this.value.getCtx(), "Doesn't fit into type '" + endType.getTypeString() + "': " + valueType.getTypeString());
			return null;
		}
		
		if (path.isVarNameConstant()) {
			String localVar = path.getConstantVarName();
			Tag knownValue;
			
			if (pathInfo.path() != null && value.isConstant()) {
				if (pathInfo.path().isOneElement())
					knownValue = value.getConstant();
				else if (pathInfo.path().isLiteral() && state.get().getVariables().hasValue(localVar))
					knownValue = pathInfo.path().next().set(state.get().getVariables().getValue(localVar), value.getConstant());
				else
					knownValue = null;
			} else {
				knownValue = null;
			}
			
			state.update(FunctionState::updateVariables, variables -> variables.setValue(localVar, knownValue));
		} else {
			state.update(FunctionState::updateVariables, VariableState::setValuesToNull);
		}
		
		return new ValidAssignmentExprNode(this, state.get(), path, value);
	}
	
}
