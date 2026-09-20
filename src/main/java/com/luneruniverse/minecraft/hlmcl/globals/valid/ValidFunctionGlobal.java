package com.luneruniverse.minecraft.hlmcl.globals.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.globals.FunctionParam;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidConstantPathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidIsTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidSpecifyTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionBundleOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.output.InternalFunctionOutput;
import com.luneruniverse.minecraft.hlmcl.state.DatapackState;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.StringTag;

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
			
			if (!params.isEmpty()) {
				InternalFunctionOutput argMissingFunction = datapack.getInternalFunction("error/arg_missing");
				argMissingFunction.require();
				
				InternalFunctionOutput argTypeIncorrectFunction = datapack.getInternalFunction("error/arg_type_incorrect");
				argTypeIncorrectFunction.require();
				
				entryFunction.println("$data modify storage hlmcl:data localvars merge value $(args)");
				
				for (FunctionParam param : params) {
					String paramInfo = " {entrypoint:\"" + entryFunction.getIdentifier() + "\",type:\"" + param.type().getTypeString() + "\",arg:\"" + param.name() + "\"}";
					bodyFunction.println("execute unless data storage hlmcl:data localvars." + param.name() +
							" run return run " + argMissingFunction.getCallString() + paramInfo);
					new ValidIsTypeExprNode(body.getSyntax(), body.getState(), param.type().asPrimitive(),
							new ValidSpecifyTypeExprNode(body.getSyntax(), body.getState(), AnyType.INSTANCE,
									new ValidReferenceExprNode(body.getSyntax(), body.getState(),
											new ValidConstantPathExprNode(body.getSyntax(), body.getState(), List.of(), new StringTag(param.name())))))
							.simplify().compileTo(bodyFunction);
					bodyFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"},test:0} run return run " +
							argTypeIncorrectFunction.getCallString() + paramInfo);
					bodyFunction.printPopStack();
				}
			}
			
			entryFunction.printHelperFunction(bodyFunction);
			entryFunction.printInternalFunction("entrypoint_cleanup");
		} else {
			bodyFunction = entryFunction;
		}
		
		body.compileTo(bodyFunction);
	}
	
}
