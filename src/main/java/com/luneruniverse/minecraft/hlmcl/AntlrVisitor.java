package com.luneruniverse.minecraft.hlmcl;

import java.util.LinkedHashMap;
import java.util.SequencedMap;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;

import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AddExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AndExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AssignmentExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.BlockContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.BlockStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.BooleanContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.CodeContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.CommandExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ComparisonExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.DeclarationStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ExprStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.FloatContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.IncrementExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.IntegerContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.IsTypeExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.LiteralContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.LiteralExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.MultiplyExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.NBTContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.OrExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ParenExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.PathContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ReferenceExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.RootContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.SpecifyTypeExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.StmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.StringContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ToTypeExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.UnaryExprContext;
import com.luneruniverse.minecraft.hlmcl.nodes.AssignmentExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.BlockStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.CodeNode;
import com.luneruniverse.minecraft.hlmcl.nodes.CommandExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.DeclarationStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.DynamicPathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.IsTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.LiteralExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.Node;
import com.luneruniverse.minecraft.hlmcl.nodes.PathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.ReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.RootNode;
import com.luneruniverse.minecraft.hlmcl.nodes.SpecifyTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.StmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.ToTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.UnaryExprNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.io.ParseException;
import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.FloatTag;
import io.github.ensgijs.nbt.tag.IntTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class AntlrVisitor implements HLMCLParserVisitor<Node> {
	
	private final ProblemList problems;
	
	public AntlrVisitor(ProblemList problems) {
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
	public DeclarationStmtNode visitDeclarationStmt(DeclarationStmtContext ctx) {
		Type type = Type.forTypeString(ctx.type.getText());
		String name = ctx.name.getText();
		ExprNode value;
		
		if (type == null) {
			problems.addProblem(ctx.type, "Unknown type");
			type = AnyType.INSTANCE;
		} else if (type.isAny() && ctx.value == null) {
			problems.addProblem(ctx, "Missing value for type without default: " + type.getTypeString());
		}
		
		if (ctx.value == null)
			value = new LiteralExprNode(ctx, type, type.isAny() ? new IntTag() : type.asPrimitive().newDefaultTag());
		else
			value = visitExpr(ctx.value);
		
		return new DeclarationStmtNode(ctx, type, name, value);
	}
	
	@Override
	public ExprStmtNode visitExprStmt(ExprStmtContext ctx) {
		return new ExprStmtNode(ctx, visitExpr(ctx.expr()));
	}
	
	public ExprNode visitExpr(ExprContext ctx) {
		return (ExprNode) ctx.accept(this);
	}
	
	@Override
	public ExprNode visitParenExpr(ParenExprContext ctx) {
		return visitExpr(ctx.expr());
	}
	
	@Override
	public AssignmentExprNode visitIncrementExpr(IncrementExprContext ctx) {
		PathExprNode path = visitPath(ctx.path());
		
		BinaryExprNode.Operator op = switch (ctx.op.getType()) {
			case HLMCLParser.INCREMENT -> BinaryExprNode.Operator.ADD;
			case HLMCLParser.DECREMENT -> BinaryExprNode.Operator.SUBTRACT;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		};
		
		ReferenceExprNode ref = new ReferenceExprNode(ctx, path);
		LiteralExprNode one = new LiteralExprNode(ctx, PrimitiveType.INT, new IntTag(1));
		return new AssignmentExprNode(ctx, path, new BinaryExprNode(ctx, op, ref, one));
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
	public AssignmentExprNode visitAssignmentExpr(AssignmentExprContext ctx) {
		PathExprNode path = visitPath(ctx.path());
		
		ExprNode right = visitExpr(ctx.expr());
		ExprNode value;
		
		if (ctx.op.getType() == HLMCLParser.COLON) {
			value = right;
		} else {
			BinaryExprNode.Operator op = switch (ctx.op.getType()) {
				case HLMCLParser.ADD -> BinaryExprNode.Operator.ADD;
				case HLMCLParser.SUBTRACT -> BinaryExprNode.Operator.SUBTRACT;
				case HLMCLParser.MULTIPLY -> BinaryExprNode.Operator.MULTIPLY;
				case HLMCLParser.DIVIDE -> BinaryExprNode.Operator.DIVIDE;
				case HLMCLParser.AND -> BinaryExprNode.Operator.AND;
				case HLMCLParser.OR -> BinaryExprNode.Operator.OR;
				default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
			};
			
			value = new BinaryExprNode(ctx, op, new ReferenceExprNode(ctx, path), right);
		}
		
		return new AssignmentExprNode(ctx, path, value);
	}
	
	@Override
	public ExprNode visitIsTypeExpr(IsTypeExprContext ctx) {
		Type type = Type.forTypeString(ctx.type.getText());
		
		if (type == null) {
			problems.addProblem(ctx.type, "Unknown type");
			return new LiteralExprNode(ctx, PrimitiveType.BOOL, new ByteTag(false));
		}
		
		if (type.isAny())
			return new LiteralExprNode(ctx, PrimitiveType.BOOL, new ByteTag(true));
		
		return new IsTypeExprNode(ctx, type.asPrimitive(), visitExpr(ctx.value));
	}
	
	@Override
	public ExprNode visitToTypeExpr(ToTypeExprContext ctx) {
		Type type = Type.forTypeString(ctx.type.getText());
		
		if (type == null) {
			problems.addProblem(ctx.type, "Unknown type");
			type = AnyType.INSTANCE;
		}
		
		if (type.isAny())
			return visitExpr(ctx.value);
		
		return new ToTypeExprNode(ctx, type.asPrimitive(), visitExpr(ctx.value));
	}
	
	@Override
	public ExprNode visitSpecifyTypeExpr(SpecifyTypeExprContext ctx) {
		Type type = Type.forTypeString(ctx.type.getText());
		
		if (type == null) {
			problems.addProblem(ctx.type, "Unknown type");
			type = AnyType.INSTANCE;
		}
		
		if (type.isAny())
			return visitExpr(ctx.value);
		
		return new SpecifyTypeExprNode(ctx, type.asPrimitive(), visitExpr(ctx.value));
	}
	
	@Override
	public ReferenceExprNode visitReferenceExpr(ReferenceExprContext ctx) {
		return new ReferenceExprNode(ctx, visitPath(ctx.path()));
	}
	
	@Override
	public CommandExprNode visitCommandExpr(CommandExprContext ctx) {
		String command = unwrapHash(ctx.COMMAND().getText());
		return new CommandExprNode(ctx, switch (command.charAt(0)) {
			case '/' -> CommandExprNode.Output.RESULT;
			case '?' -> CommandExprNode.Output.SUCCESS;
			default -> throw new AssertionError("Unknown output: " + command.charAt(0));
		}, command.substring(1));
	}
	
	@Override
	public LiteralExprNode visitLiteralExpr(LiteralExprContext ctx) {
		return visitLiteral(ctx.literal());
	}
	
	@Override
	public DynamicPathExprNode visitPath(PathContext ctx) {
		SequencedMap<ExprNode, DynamicPathExprNode.PathElementConcatMode> names = new LinkedHashMap<>();
		boolean raw = false;
		boolean period = false;
		
		for (ParseTree child : ctx.children) {
			if (child instanceof TerminalNode terminalNode) {
				switch (terminalNode.getSymbol().getType()) {
					case HLMCLParser.PERIOD -> period = true;
					case HLMCLParser.IDENTIFIER -> {
						names.put(
								new LiteralExprNode(ctx, PrimitiveType.STRING, new StringTag(terminalNode.getText())),
								DynamicPathExprNode.PathElementConcatMode.NORMAL);
						period = false;
					}
					case HLMCLParser.LESS_THAN -> raw = true;
					case HLMCLParser.GREATER_THAN -> raw = false;
				}
			} else if (child instanceof ExprContext expr) {
				names.put(visitExpr(expr), DynamicPathExprNode.PathElementConcatMode.of(raw, period));
				period = false;
			}
		}
		
		return new DynamicPathExprNode(ctx, names);
	}
	
	public LiteralExprNode visitLiteral(LiteralContext ctx) {
		return (LiteralExprNode) ctx.accept(this);
	}
	
	@Override
	public LiteralExprNode visitNBT(NBTContext ctx) {
		Tag<?> nbt;
		try {
			nbt = Util.fromSNBT(unwrapHash(ctx.NBT_LITERAL().getText()));
		} catch (ParseException e) {
			problems.addProblem(ctx, "Invalid SNBT: " + e.getMessage(), e);
			return new LiteralExprNode(ctx, AnyType.INSTANCE, new IntTag());
		}
		return new LiteralExprNode(ctx, PrimitiveType.forTag(nbt), nbt);
	}
	
	@Override
	public LiteralExprNode visitString(StringContext ctx) {
		return new LiteralExprNode(ctx, PrimitiveType.STRING, new StringTag(unwrapString(ctx, ctx.STRING_LITERAL().getText())));
	}
	
	@Override
	public LiteralExprNode visitFloat(FloatContext ctx) {
		float value;
		try {
			value = Float.parseFloat(ctx.getText());
			if (!Float.isFinite(value))
				throw new NumberFormatException();
		} catch (NumberFormatException e) {
			problems.addProblem(ctx, "Float is out of range");
			return new LiteralExprNode(ctx, PrimitiveType.FLOAT, new FloatTag());
		}
		return new LiteralExprNode(ctx, PrimitiveType.FLOAT, new FloatTag(value));
	}
	
	@Override
	public LiteralExprNode visitInteger(IntegerContext ctx) {
		int value;
		try {
			value = Integer.parseInt(ctx.NUMBER_LITERAL().getText());
		} catch (NumberFormatException e) {
			problems.addProblem(ctx, "Integer is out of range");
			return new LiteralExprNode(ctx, PrimitiveType.INT, new IntTag());
		}
		return new LiteralExprNode(ctx, PrimitiveType.INT, new IntTag(value));
	}
	
	@Override
	public LiteralExprNode visitBoolean(BooleanContext ctx) {
		return new LiteralExprNode(ctx, PrimitiveType.BOOL, new ByteTag(ctx.value.getType() == HLMCLParser.TRUE));
	}
	
	private String unwrapHash(String raw) {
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
			problems.addProblem(ctx, e.getMessage());
			return "";
		}
	}
	
}
