package com.luneruniverse.minecraft.hlmcl;

import java.io.IOException;
import java.util.List;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;

import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AddExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AndExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AtomContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AtomExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.BlockContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.BlockStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.BooleanContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.CodeContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ComparisonExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ExprStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.FloatContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.IntegerContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.LiteralAtomContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.LiteralContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.MultiplyExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.NBTContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.OrExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ParenAtomContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.RootContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.StmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.StringContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.TypeContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.UnaryExprContext;
import com.luneruniverse.minecraft.hlmcl.nodes.AtomExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.AtomNode;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.BlockStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.CodeNode;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.LiteralAtomNode;
import com.luneruniverse.minecraft.hlmcl.nodes.Node;
import com.luneruniverse.minecraft.hlmcl.nodes.ParenAtomNode;
import com.luneruniverse.minecraft.hlmcl.nodes.RootNode;
import com.luneruniverse.minecraft.hlmcl.nodes.StmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.UnaryExprNode;

import net.querz.nbt.io.ParseException;
import net.querz.nbt.io.SNBTUtil;
import net.querz.nbt.tag.ByteTag;
import net.querz.nbt.tag.FloatTag;
import net.querz.nbt.tag.IntTag;
import net.querz.nbt.tag.StringTag;
import net.querz.nbt.tag.Tag;

public class AntlrVisitor implements HLMCLParserVisitor<Node> {
	
	private final List<Problem> problems;
	
	public AntlrVisitor(List<Problem> problems) {
		this.problems = problems;
	}
	
	@Override
	public Node visit(ParseTree tree) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public Node visitChildren(RuleNode node) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public Node visitTerminal(TerminalNode node) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public Node visitErrorNode(ErrorNode node) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public RootNode visitRoot(RootContext ctx) {
		return new RootNode(ctx, visitCode(ctx.code()));
	}
	
	@Override
	public CodeNode visitBlock(BlockContext ctx) {
		return visitCode(ctx.code());
	}
	
	@Override
	public CodeNode visitCode(CodeContext ctx) {
		return new CodeNode(ctx, ctx.stmt().stream().map(this::visitStmt).toList());
	}
	
	public StmtNode visitStmt(StmtContext ctx) {
		return (StmtNode) ctx.accept(this);
	}
	
	@Override
	public BlockStmtNode visitBlockStmt(BlockStmtContext ctx) {
		return new BlockStmtNode(ctx, visitBlock(ctx.block()));
	}
	
	@Override
	public ExprStmtNode visitExprStmt(ExprStmtContext ctx) {
		return new ExprStmtNode(ctx, visitExpr(ctx.expr()));
	}
	
	public ExprNode visitExpr(ExprContext ctx) {
		return (ExprNode) ctx.accept(this);
	}
	
	@Override
	public ExprNode visitUnaryExpr(UnaryExprContext ctx) {
		if (ctx.op.getType() == HLMCLParser.ADD)
			return visitExpr(ctx.value);
		
		return new UnaryExprNode(ctx, switch (ctx.op.getType()) {
			case HLMCLParser.SUBTRACT -> UnaryExprNode.Operator.NEGATE;
			case HLMCLParser.NOT -> UnaryExprNode.Operator.NOT;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		}, visitExpr(ctx.value));
	}
	
	@Override
	public BinaryExprNode visitMultiplyExpr(MultiplyExprContext ctx) {
		return new BinaryExprNode(ctx, switch (ctx.op.getType()) {
			case HLMCLParser.MULTIPLY -> BinaryExprNode.Operator.MULTIPLY;
			case HLMCLParser.DIVIDE -> BinaryExprNode.Operator.DIVIDE;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		}, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public BinaryExprNode visitAddExpr(AddExprContext ctx) {
		return new BinaryExprNode(ctx, switch (ctx.op.getType()) {
			case HLMCLParser.ADD -> BinaryExprNode.Operator.ADD;
			case HLMCLParser.SUBTRACT -> BinaryExprNode.Operator.SUBTRACT;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		}, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public BinaryExprNode visitComparisonExpr(ComparisonExprContext ctx) {
		BinaryExprNode.Operator op;
		
		if (ctx.EQUALS() == null) {
			if (ctx.LESS_THAN() != null)
				op = BinaryExprNode.Operator.LESS_THAN;
			else if (ctx.GREATER_THAN() != null)
				op = BinaryExprNode.Operator.GREATER_THAN;
			else
				throw new AssertionError("Missing operator");
		} else {
			if (ctx.NOT() != null)
				op = BinaryExprNode.Operator.NOT_EQUALS;
			else if (ctx.LESS_THAN() != null)
				op = BinaryExprNode.Operator.LESS_THAN_OR_EQUALS;
			else if (ctx.GREATER_THAN() != null)
				op = BinaryExprNode.Operator.GREATER_THAN_OR_EQUALS;
			else
				op = BinaryExprNode.Operator.EQUALS;
		}
		
		return new BinaryExprNode(ctx, op, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public BinaryExprNode visitAndExpr(AndExprContext ctx) {
		return new BinaryExprNode(ctx, BinaryExprNode.Operator.AND, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public BinaryExprNode visitOrExpr(OrExprContext ctx) {
		return new BinaryExprNode(ctx, BinaryExprNode.Operator.OR, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public AtomExprNode visitAtomExpr(AtomExprContext ctx) {
		return new AtomExprNode(ctx, visitAtom(ctx.atom()));
	}
	
	public AtomNode visitAtom(AtomContext ctx) {
		return (AtomNode) ctx.accept(this);
	}
	
	@Override
	public ParenAtomNode visitParenAtom(ParenAtomContext ctx) {
		return new ParenAtomNode(ctx, visitExpr(ctx.expr()));
	}
	
	@Override
	public LiteralAtomNode visitLiteralAtom(LiteralAtomContext ctx) {
		return visitLiteral(ctx.literal());
	}
	
	public LiteralAtomNode visitLiteral(LiteralContext ctx) {
		return (LiteralAtomNode) ctx.accept(this);
	}
	
	@Override
	public LiteralAtomNode visitNBT(NBTContext ctx) {
		Tag<?> nbt;
		try {
			nbt = SNBTUtil.fromSNBT(unwrapSNBT(ctx.NBT_LITERAL().getText()));
		} catch (ParseException e) {
			problems.add(new Problem(ctx, "Invalid SNBT: " + e.getMessage(), e));
			return new LiteralAtomNode(ctx, PrimitiveType.BYTE, new ByteTag());
		} catch (IOException e) {
			// Impossible
			problems.add(new Problem(ctx, "SNBT parser had an internal error", e));
			return new LiteralAtomNode(ctx, PrimitiveType.BYTE, new ByteTag());
		}
		return new LiteralAtomNode(ctx, PrimitiveType.forTag(nbt), nbt);
	}
	
	@Override
	public LiteralAtomNode visitString(StringContext ctx) {
		return new LiteralAtomNode(ctx, PrimitiveType.STRING, new StringTag(unwrapString(ctx, ctx.STRING_LITERAL().getText())));
	}
	
	@Override
	public LiteralAtomNode visitFloat(FloatContext ctx) {
		float value;
		try {
			value = Float.parseFloat(ctx.getText());
			if (!Float.isFinite(value))
				throw new NumberFormatException();
		} catch (NumberFormatException e) {
			problems.add(new Problem(ctx, "Float is out of range"));
			return new LiteralAtomNode(ctx, PrimitiveType.FLOAT, new FloatTag());
		}
		return new LiteralAtomNode(ctx, PrimitiveType.FLOAT, new FloatTag(value));
	}
	
	@Override
	public LiteralAtomNode visitInteger(IntegerContext ctx) {
		int value;
		try {
			value = Integer.parseInt(ctx.NUMBER_LITERAL().getText());
		} catch (NumberFormatException e) {
			problems.add(new Problem(ctx, "Integer is out of range"));
			return new LiteralAtomNode(ctx, PrimitiveType.INT, new IntTag());
		}
		return new LiteralAtomNode(ctx, PrimitiveType.INT, new IntTag(value));
	}
	
	@Override
	public LiteralAtomNode visitBoolean(BooleanContext ctx) {
		return new LiteralAtomNode(ctx, PrimitiveType.BOOL, new ByteTag(ctx.value.getType() == HLMCLParser.TRUE));
	}
	
	@Override
	public Node visitType(TypeContext ctx) {
		// TODO Auto-generated method stub
		return null;
	}
	
	private String unwrapSNBT(String raw) {
		StringBuilder builder = new StringBuilder();
		boolean escaped = false;
		for (int i = 1; i < raw.length() - 1; i++) {
			char c = raw.charAt(i);
			if (escaped) {
				builder.append(c);
				escaped = false;
			} else if (c == '\\') {
				escaped = true;
			} else {
				builder.append(c);
			}
		}
		return builder.toString();
	}
	
	private String unwrapString(ParserRuleContext ctx, String raw) {
		try {
			return raw.substring(1, raw.length() - 1).translateEscapes();
		} catch (IllegalArgumentException e) {
			// Invalid escape sequence
			problems.add(new Problem(ctx, e.getMessage()));
			return "";
		}
	}
	
}
