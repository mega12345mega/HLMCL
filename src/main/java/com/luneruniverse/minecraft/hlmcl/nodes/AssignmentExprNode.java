package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.Optional;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.output.LocalVarOutput;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class AssignmentExprNode extends SideEffectExprNode {
	
	private static class ConstantLiteralPath extends AssignmentExprNode {
		
		public ConstantLiteralPath(ParserRuleContext ctx, PathExprNode path, ExprNode value) {
			super(ctx, path, value);
		}
		
		@Override
		public void compileTo(FunctionOutput function) {
			value.compileTo(function);
			function.println("data modify storage hlmcl:data localvars." + ((StringTag) path.calcConstant(function)).getValue() + " set from storage hlmcl:data stack[-1]");
		}
		
		@Override
		public String toString() {
			return "(constant_path_assignment_expr " + path + " " + value + ")";
		}
		
	}
	
	protected final PathExprNode path;
	protected final ExprNode value;
	
	public AssignmentExprNode(ParserRuleContext ctx, PathExprNode path, ExprNode value) {
		super(ctx);
		this.path = path;
		this.value = value;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		PathInfo pathInfo = PathInfo.validate(problems, function, path);
		
		if (!value.validate(problems, function))
			return false;
		
		if (!pathInfo.valid())
			return false;
		
		Type endType = pathInfo.endTypeOrAny();
		Type valueType = value.getType(function);
		if (!endType.isSuperSetOf(valueType)) {
			problems.addProblem(value.getCtx(), "Doesn't fit into type '" + endType.getTypeString() + "': " + valueType.getTypeString());
			return false;
		}
		
		updateVarState(function, path, value);
		
		return true;
	}
	
	private static void updateVarState(FunctionOutput function, PathExprNode path, ExprNode value) {
		Optional<String> varName = path.calcVarName(function);
		
		if (varName.isEmpty()) {
			function.setLocalVarValuesUnknown();
		} else {
			LocalVarOutput localVar = function.getLocalVar(varName.get());
			Tag<?> knownValue = null;
			
			PathInfo pathInfo = PathInfo.forAlreadyValidated(function, path);
			if (pathInfo.path() != null && value.isConstant(function)) {
				if (pathInfo.path().isOneElement())
					knownValue = value.calcConstant(function);
				else if (pathInfo.path().isLiteral() && localVar.hasKnownValue())
					knownValue = pathInfo.path().next().set(localVar.getKnownValue(), value.calcConstant(function));
			}
			
			if (knownValue == null)
				localVar.setValueUnknown();
			else
				localVar.setKnownValue(knownValue);
		}
	}
	
	@Override
	public AssignmentExprNode simplifyNonConstant(FunctionOutput function) {
		PathExprNode simplifiedPath = path.simplify(function);
		ExprNode simplifiedValue = value.simplify(function);
		
		updateVarState(function, simplifiedPath, simplifiedValue);
		
		// A successfully parsed literal path guarantees that the path is parsable by Minecraft
		// If non-parsable paths were inlined, the result may be an invalid datapack
		PathInfo pathInfo = PathInfo.forAlreadyValidated(function, simplifiedPath);
		if (pathInfo.path() != null && pathInfo.path().isLiteral())
			return new ConstantLiteralPath(getCtx(), simplifiedPath, simplifiedValue);
		
		return new AssignmentExprNode(getCtx(), simplifiedPath, simplifiedValue);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		value.compileTo(function);
		path.compileTo(function);
		function.printInternalFunction("stack/set_localvar");
		
		updateVarState(function, path, value);
	}
	
	@Override
	public Type getType(FunctionOutput function) {
		return value.getType(function);
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		return value.isConstant(function);
	}
	
	@Override
	public Tag<?> calcConstant(FunctionOutput function) {
		return value.calcConstant(function);
	}
	
	@Override
	public String toString() {
		return "(assignment_expr " + path + " " + value + ")";
	}
	
}
