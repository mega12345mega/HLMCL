package com.luneruniverse.minecraft.hlmcl.globals.valid;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Identifier;
import com.luneruniverse.minecraft.hlmcl.ReturnType;
import com.luneruniverse.minecraft.hlmcl.globals.FunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidConstantPathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidIsTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidSpecifyTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidStmtNode;
import com.luneruniverse.minecraft.hlmcl.output.DatapackOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionBundleOutput;
import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.output.InternalFunctionOutput;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;

public class ValidFunctionGlobal extends ValidGlobal<FunctionGlobal> {
	
	private final ValidStmtNode body;
	
	public ValidFunctionGlobal(SyntaxGlobal<?, FunctionGlobal> syntax, GlobalList state, FunctionGlobal global, ValidStmtNode body) {
		super(syntax, state, global);
		this.body = body;
	}
	
	@Override
	public String toString() {
		return getGlobal() + " " + body;
	}
	
	@Override
	public ValidFunctionGlobal simplify() {
		return new ValidFunctionGlobal(getSyntax(), getState(), getGlobal(), body.simplify());
	}
	
	@Override
	public void compileTo(DatapackOutput datapack) {
		for (Identifier tag : getGlobal().getTags())
			datapack.getFunctionTag(tag).add(new Identifier(datapack.getNamespace(), getGlobal().getName()));
		
		FunctionBundleOutput bundle = datapack.getFunctionBundle(getGlobal().getName());
		FunctionOutput entryFunction = bundle.getEntry();
		FunctionOutput bodyFunction = bundle.newHelper();
		FunctionOutput setupFunction;
		
		if (getGlobal().isEntrypoint()) {
			setupFunction = bundle.newHelper();
			FunctionOutput setupArgsFunction = bundle.newHelper();
			
			entryFunction.printInternalFunction("entrypoint_setup");
			
			if (!getGlobal().getParams().isEmpty()) {
				InternalFunctionOutput argMissingFunction = datapack.getInternalFunction("error/arg_missing");
				argMissingFunction.require();
				
				InternalFunctionOutput argTypeIncorrectFunction = datapack.getInternalFunction("error/arg_type_incorrect");
				argTypeIncorrectFunction.require();
				
				entryFunction.println("$data modify storage hlmcl:data localvars merge value $(args)");
				
				for (FunctionGlobal.Param param : getGlobal().getParams()) {
					String paramInfo = " {entrypoint:\"" + entryFunction.getIdentifier() + "\",type:\"" + param.type().getTypeString() + "\",arg:\"" + param.name() + "\"}";
					setupArgsFunction.println("execute unless data storage hlmcl:data localvars." + param.name() +
							" run return run " + argMissingFunction.getCallString() + paramInfo);
					new ValidIsTypeExprNode(body.getSyntax(), body.getState(), param.type().asPrimitive(),
							new ValidSpecifyTypeExprNode(body.getSyntax(), body.getState(), AnyType.INSTANCE,
									new ValidReferenceExprNode(body.getSyntax(), body.getState(),
											new ValidConstantPathExprNode(body.getSyntax(), body.getState(), List.of(), new StringTag(param.name())))))
							.simplify().compileTo(setupArgsFunction);
					setupArgsFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"stack[-1]\"},test:0} run return run " +
							argTypeIncorrectFunction.getCallString() + paramInfo);
					setupArgsFunction.printPopStack();
				}
			}
			setupArgsFunction.printHelperFunction(bodyFunction);
			
			entryFunction.printHelperFunction(setupArgsFunction);
			entryFunction.printInternalFunction("entrypoint_cleanup");
		} else {
			setupFunction = entryFunction;
		}
		
		body.compileTo(bodyFunction);
		
		setupFunction.println("data modify storage hlmcl:data stack append from storage hlmcl:data localvars");
		setupFunction.println("data modify storage hlmcl:data localvars set value {}");
		
		int i = getGlobal().getParams().size() + 1;
		for (FunctionGlobal.Param param : getGlobal().getParams()) {
			setupFunction.println("data modify storage hlmcl:data localvars." + param.name() + " set from storage hlmcl:data stack[-" + i + "]");
			setupFunction.println("data remove storage hlmcl:data stack[-" + i + "]");
			i--;
		}
		
		setupFunction.printHelperFunction(bodyFunction);
		
		setupFunction.println("execute if predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:" + ReturnType.RETURN.ordinal() + "} run data modify storage hlmcl:data return_type set value 0");
		setupFunction.println("execute unless predicate {type:int_value_check,value:{type:storage,storage:\"hlmcl:data\",path:\"return_type\"},test:0} run return 0");
		
		setupFunction.println("data modify storage hlmcl:data localvars set from storage hlmcl:data stack[-1]");
		setupFunction.printPopStack();
		
		if (getGlobal().getReturnType() == null)
			setupFunction.println("data modify storage hlmcl:data stack append value 0");
		else
			setupFunction.println("data modify storage hlmcl:data stack append from storage hlmcl:data return_value");
	}
	
}
