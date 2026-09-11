package com.luneruniverse.minecraft.hlmcl.nodes;

import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.output.FunctionOutput;
import com.luneruniverse.minecraft.hlmcl.output.LocalVarOutput;
import com.luneruniverse.minecraft.hlmcl.path.CompoundKeyPathElement;
import com.luneruniverse.minecraft.hlmcl.path.Path;
import com.luneruniverse.minecraft.hlmcl.path.PathInfo;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.IntTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class ReferenceExprNode extends ExprNode {
	
	private static class ConstantLiteralPath extends ReferenceExprNode {
		
		public ConstantLiteralPath(ParserRuleContext ctx, PathExprNode path) {
			super(ctx, path);
		}
		
		@Override
		public void compileTo(FunctionOutput function) {
			String valueStr = ((StringTag) path.calcConstant(function)).getValue();
			boolean safe = Path.parse(valueStr).filter(value -> {
				if (!value.isLiteral())
					return false;
				if (value.isOneElement())
					return true;
				LocalVarOutput var = function.getLocalVar(((CompoundKeyPathElement) value.getFirstElement()).getKey());
				if (!var.hasKnownValue())
					return false;
				return value.next().get(var.getKnownValue()).isPresent();
			}).isPresent();
			
			if (!safe)
				function.println("data modify storage hlmcl:data stack append value 0");
			function.println("data modify storage hlmcl:data " + (safe ? "stack append" : "stack[-1] set") + " from storage hlmcl:data localvars." + valueStr);
		}
		
		@Override
		public String toString() {
			return "(constant_path_reference_expr " + path + ")";
		}
		
	}
	
	protected final PathExprNode path;
	
	public ReferenceExprNode(ParserRuleContext ctx, PathExprNode path) {
		super(ctx);
		this.path = path;
	}
	
	@Override
	public boolean validate(ProblemList problems, FunctionOutput function) {
		return PathInfo.validate(problems, function, path).valid();
	}
	
	@Override
	public ReferenceExprNode simplifyNonConstant(FunctionOutput function) {
		PathExprNode simplifiedPath = path.simplify(function);
		
		// A successfully parsed literal path guarantees that the path is parsable by Minecraft
		// If non-parsable paths were inlined, the result may be an invalid datapack
		PathInfo pathInfo = PathInfo.forAlreadyValidated(function, simplifiedPath);
		if (pathInfo.path() != null && pathInfo.path().isLiteral())
			return new ConstantLiteralPath(getCtx(), simplifiedPath);
		
		return new ReferenceExprNode(getCtx(), simplifiedPath);
	}
	
	@Override
	public void compileTo(FunctionOutput function) {
		path.compileTo(function);
		function.printInternalFunction("stack/get_localvar");
	}
	
	@Override
	public boolean hasSideEffects() {
		return path.hasSideEffects();
	}
	
	@Override
	public List<? extends SideEffectExprNode> getSideEffects() {
		return path.getSideEffects();
	}
	
	@Override
	public Type getType(FunctionOutput function) {
		return PathInfo.forAlreadyValidated(function, path).endTypeOrAny();
	}
	
	@Override
	public boolean isConstant(FunctionOutput function) {
		PathInfo pathInfo = PathInfo.forAlreadyValidated(function, path);
		return pathInfo.path() != null && pathInfo.path().isLiteral() && function.getLocalVar(pathInfo.varName()).hasKnownValue();
	}
	
	@Override
	public Tag<?> calcConstant(FunctionOutput function) {
		PathInfo pathInfo = PathInfo.forAlreadyValidated(function, path);
		Tag<?> varValue = function.getLocalVar(pathInfo.varName()).getKnownValue();
		
		if (pathInfo.path().isOneElement())
			return varValue;
		
		return pathInfo.path().next().get(varValue).orElseGet(IntTag::new);
	}
	
	@Override
	public String toString() {
		return "(reference_expr " + path + ")";
	}
	
}
