package com.luneruniverse.minecraft.hlmcl.globals.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.globals.FunctionParam;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionBundleOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.DatapackState;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class ValidFunctionGlobal extends ValidGlobal {
	
	private final boolean entrypoint;
	private final Type returnType;
	private final String name;
	private final List<FunctionParam> params;
	private final ValidStmtNode body;
	
	public ValidFunctionGlobal(SyntaxGlobal<?> syntax, DatapackState state, boolean entrypoint, Type returnType, String name, List<FunctionParam> params, ValidStmtNode body) {
		if (entrypoint && returnType != null)
			throw new IllegalArgumentException("Entrypoints must be void");
		
		super(syntax, state);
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
	public ValidFunctionGlobal simplify() {
		return new ValidFunctionGlobal(getSyntax(), getState(), entrypoint, returnType, name, params, body.simplify());
	}
	
	@Override
	public void compileTo(DatapackOutput datapack) {
		FunctionBundleOutput bundle = datapack.getFunctionBundle(name);
		FunctionOutput entryFunction = bundle.getEntry();
		FunctionOutput bodyFunction;
		
		if (entrypoint) {
			bodyFunction = bundle.newHelper();
			entryFunction.printInternalFunction("entrypoint_setup");
			for (FunctionParam param : params)
				entryFunction.println("$data modify storage hlmcl:data localvars." + param.name() + " set value $(" + param.name() + ")");
			entryFunction.printHelperFunction(bodyFunction);
			entryFunction.printInternalFunction("entrypoint_cleanup");
		} else {
			bodyFunction = entryFunction;
		}
		
		body.compileTo(bodyFunction);
	}
	
}
