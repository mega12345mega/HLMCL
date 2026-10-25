package com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.Tree;
import com.luneruniverse.minecraft.hlmcl.nodes.BlockCoordType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.pathelement.ValidPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.selector.ValidBlockSelectorNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.FunctionState;
import com.luneruniverse.minecraft.hlmcl.state.Pointer;

public class SyntaxBlockSelectorNode extends SyntaxSelectorNode<ValidBlockSelectorNode> {
	
	private final BlockCoordType xType;
	private final SyntaxExprNode<?> x;
	private final BlockCoordType yType;
	private final SyntaxExprNode<?> y;
	private final BlockCoordType zType;
	private final SyntaxExprNode<?> z;
	private final SyntaxPathElementNode<?> path;
	
	public SyntaxBlockSelectorNode(
			ParserRuleContext ctx,
			BlockCoordType xType, SyntaxExprNode<?> x,
			BlockCoordType yType, SyntaxExprNode<?> y,
			BlockCoordType zType, SyntaxExprNode<?> z,
			SyntaxPathElementNode<?> path) {
		super(ctx);
		this.xType = xType;
		this.x = x;
		this.yType = yType;
		this.y = y;
		this.zType = zType;
		this.z = z;
		this.path = path;
	}
	
	@Override
	public String getName() {
		return "block_selector:" + xType + ":" + yType + ":" + zType;
	}
	
	@Override
	public Tree<SyntaxNode<?>> toTree() {
		return new Tree<>(this, x.toTree(), y.toTree(), z.toTree(), path.toTree());
	}
	
	@Override
	public ValidBlockSelectorNode validate(ProblemList problems, Pointer<FunctionState> state) {
		ValidExprNode<?> x = this.x.validate(problems, state);
		ValidExprNode<?> y = this.y.validate(problems, state);
		ValidExprNode<?> z = this.z.validate(problems, state);
		ValidPathElementNode<?> path = this.path.validate(problems, state);
		
		boolean valid = true;
		
		for (ValidExprNode<?> coord : new ValidExprNode[] {x, y, z}) {
			if (coord == null) {
				valid = false;
				continue;
			}
			if (coord.getType().isAny() || !coord.getType().asPrimitive().isLikeInt()) {
				problems.addError(coord.getSyntax().getCtx(), "Not an int-like type: " + coord.getType().getTypeString());
				valid = false;
			}
		}
		
		if (path == null)
			valid = false;
		
		boolean xLocal = (xType == BlockCoordType.RELATIVE_LOCAL);
		boolean yLocal = (yType == BlockCoordType.RELATIVE_LOCAL);
		boolean zLocal = (zType == BlockCoordType.RELATIVE_LOCAL);
		if ((xLocal || yLocal || zLocal) && !(xLocal && yLocal && zLocal)) {
			problems.addError(getCtx(), "Cannot mix local and non-local coordinates");
			valid = false;
		}
		
		if (!valid)
			return null;
		
		return new ValidBlockSelectorNode(this, state.get(), xType, x, yType, y, zType, z, path);
	}
	
}
