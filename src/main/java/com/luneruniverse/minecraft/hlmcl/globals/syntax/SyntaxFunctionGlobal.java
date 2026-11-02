package com.luneruniverse.minecraft.hlmcl.globals.syntax;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.ReturnType;
import com.luneruniverse.minecraft.hlmcl.globals.FunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.VariableGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidFunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.stmt.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;
import com.luneruniverse.minecraft.hlmcl.state.Variable;

public class SyntaxFunctionGlobal extends SyntaxGlobal<ValidFunctionGlobal, FunctionGlobal> {
	
	private final SyntaxStmtNode<?> body;
	
	public SyntaxFunctionGlobal(ParserRuleContext ctx, FunctionGlobal global, SyntaxStmtNode<?> body) {
		super(ctx, global);
		this.body = body;
	}
	
	@Override
	public String toString() {
		return getGlobal() + " " + body;
	}
	
	@Override
	public ValidFunctionGlobal validate(ProblemList problems, GlobalList state) {
		Pointer<FunctionState> functionState = new Pointer<>(new FunctionState(state, getGlobal()));
		
		for (VariableGlobal globalVar : state.getVariables())
			functionState.update(FunctionState::updateVariables, variables -> variables.add(globalVar.getVariable(), null));
		
		boolean valid = true;
		
		for (FunctionGlobal.Param param : getGlobal().getParams()) {
			if (state.hasVariable(param.name())) {
				problems.addError(getCtx(), "Parameter '" + param.name() + "' conflicts with global variable '" + state.getVariable(param.name()) + "'");
				valid = false;
				continue;
			}
			
			functionState.update(FunctionState::updateVariables, variables -> variables.add(Variable.ofLocal(getCtx(), param.type(), param.name()), null));
		}
		
		if (!valid)
			return null;
		
		ValidStmtNode body = this.body.validate(problems, functionState);
		if (body == null)
			return null;
		
		if (getGlobal().getReturnType() != null) {
			ReturnPossibilities returnPossibilities = body.getReturnPossibilities();
			if (!returnPossibilities.isGuaranteedOneOf(ReturnType.EXIT, ReturnType.RETURN)) {
				problems.addError(getCtx(), "Returning a value of type '" + getGlobal().getReturnType().getTypeString() +
						"' or exiting is not obviously guaranteed for this function");
				return null;
			}
		}
		
		return new ValidFunctionGlobal(this, state, getGlobal(), body);
	}
	
}
