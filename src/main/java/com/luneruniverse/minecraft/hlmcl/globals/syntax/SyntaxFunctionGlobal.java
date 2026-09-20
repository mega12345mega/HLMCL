package com.luneruniverse.minecraft.hlmcl.globals.syntax;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.ReturnPossibilities;
import com.luneruniverse.minecraft.hlmcl.ReturnType;
import com.luneruniverse.minecraft.hlmcl.globals.FunctionParam;
import com.luneruniverse.minecraft.hlmcl.globals.valid.ValidFunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.DatapackState;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class SyntaxFunctionGlobal extends SyntaxGlobal<ValidFunctionGlobal> {
	
	private final boolean entrypoint;
	private final Type returnType;
	private final String name;
	private final List<FunctionParam> params;
	private final SyntaxStmtNode<?> body;
	
	public SyntaxFunctionGlobal(ParserRuleContext ctx, boolean entrypoint, Type returnType, String name, List<FunctionParam> params, SyntaxStmtNode<?> body) {
		if (entrypoint && returnType != null)
			throw new IllegalArgumentException("Entrypoints must be void");
		
		super(ctx);
		this.entrypoint = entrypoint;
		this.returnType = returnType;
		this.name = name;
		this.params = params;
		this.body = body;
	}
	
	@Override
	public String toString() {
		return (entrypoint ? "entrypoint" : (returnType == null ? "void" : returnType.getTypeString())) + " " +
				name +
				"(" + params.stream().map(param -> param.type().getTypeString() + " " + param.name()).reduce(
						(a, b) -> a + ", " + b).orElse("") + ") " +
				body;
	}
	
	@Override
	public ValidFunctionGlobal validate(ProblemList problems, DatapackState state) {
		FunctionState functionState = new FunctionState(returnType);
		for (FunctionParam param : params)
			functionState.getLocalVars().add(param.name(), getCtx(), param.type(), null);
		
		ValidStmtNode body = this.body.validate(problems, functionState);
		if (body == null)
			return null;
		
		if (returnType != null) {
			ReturnPossibilities returnPossibilities = body.getReturnPossibilities();
			if (!returnPossibilities.isGuaranteed() || returnPossibilities.getGuaranteed() != ReturnType.EXIT &&
					returnPossibilities.getGuaranteed() != ReturnType.RETURN) {
				problems.addProblem(getCtx(), "Returning a value of type '" + returnType.getTypeString() + "' or exiting is not obviously guaranteed for this function");
				return null;
			}
		}
		
		return new ValidFunctionGlobal(this, state, entrypoint, returnType, name, params, body);
	}
	
}
