package com.luneruniverse.minecraft.hlmcl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;

import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AddExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AndExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.AssignmentExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.BlockStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.BoolSNBTContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.BooleanContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.CommandExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.CommandStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ComparisonExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.CompoundSNBTContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.DeclarationStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.DoneStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ExitStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ExprStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.FloatContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.FloatSNBTContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ForStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.FunctionContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.FunctionGlobalContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.GlobalContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.IfStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.IncrementExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.IntSNBTContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.IntegerContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.InvokeExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.IsTypeExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ListSNBTContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.LiteralContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.LiteralExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.MultiplyExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.NBTContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.NextStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.NoOpStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.OrExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ParenExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.PathContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.RedoStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ReferenceExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ReturnStmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.RootContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.SnbtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.SpecifyTypeExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.StmtContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.StringContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.StringSNBTContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.ToTypeExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.UnaryExprContext;
import com.luneruniverse.minecraft.hlmcl.HLMCLParser.WhileStmtContext;
import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxRootElement;
import com.luneruniverse.minecraft.hlmcl.globals.FunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxFunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.CommandOutput;
import com.luneruniverse.minecraft.hlmcl.nodes.PathElementConcatMode;
import com.luneruniverse.minecraft.hlmcl.nodes.UnaryOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxAssignmentExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxBinaryExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxBlockStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxCommandExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxDeclarationStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxExprStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxForStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxIfStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxInvokeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxIsTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxLiteralExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNoOpStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxPathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxReturnStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxSpecifyTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxToTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxUnaryExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxWhileStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.ByteArrayTag;
import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.CompoundTag;
import io.github.ensgijs.nbt.tag.DoubleTag;
import io.github.ensgijs.nbt.tag.FloatTag;
import io.github.ensgijs.nbt.tag.IntArrayTag;
import io.github.ensgijs.nbt.tag.IntTag;
import io.github.ensgijs.nbt.tag.ListTag;
import io.github.ensgijs.nbt.tag.LongArrayTag;
import io.github.ensgijs.nbt.tag.LongTag;
import io.github.ensgijs.nbt.tag.NumberTag;
import io.github.ensgijs.nbt.tag.ShortTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class AntlrVisitor implements HLMCLParserVisitor<Object> {
	
	private final ProblemList problems;
	
	public AntlrVisitor(ProblemList problems) {
		this.problems = problems;
	}
	
	@Override
	public Object visit(ParseTree tree) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public Object visitChildren(RuleNode node) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public Object visitTerminal(TerminalNode node) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public Object visitErrorNode(ErrorNode node) {
		throw new UnsupportedOperationException();
	}
	
	@Override
	public SyntaxRootElement visitRoot(RootContext ctx) {
		return new SyntaxRootElement(ctx, ctx.global().stream().<SyntaxGlobal<?, ?>>map(this::visitGlobal).toList());
	}
	
	public SyntaxGlobal<?, ?> visitGlobal(GlobalContext ctx) {
		return (SyntaxGlobal<?, ?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxFunctionGlobal visitFunctionGlobal(FunctionGlobalContext ctx) {
		return visitFunction(ctx.function());
	}
	
	@Override
	public SyntaxFunctionGlobal visitFunction(FunctionContext ctx) {
		boolean entrypoint = (ctx.ENTRYPOINT() != null);
		
		Type returnType;
		if (entrypoint) {
			returnType = null;
		} else {
			String returnTypeStr = ctx.return_type.getText();
			if (returnTypeStr.equals("void")) {
				returnType = null;
			} else {
				returnType = Type.forTypeString(returnTypeStr);
				if (returnType == null) {
					problems.addProblem(ctx.return_type, "Unknown type");
					returnType = AnyType.INSTANCE;
				}
			}
		}
		
		String name = ctx.name.getText();
		
		List<FunctionGlobal.Param> params = new ArrayList<>();
		for (int i = (entrypoint ? 1 : 2); i < ctx.IDENTIFIER().size(); i += 2) {
			Type paramType = Type.forTypeString(ctx.IDENTIFIER().get(i).getText());
			if (paramType == null) {
				problems.addProblem(ctx.IDENTIFIER().get(i).getSymbol(), "Unknown type");
				paramType = AnyType.INSTANCE;
			}
			
			String paramName = ctx.IDENTIFIER().get(i + 1).getText();
			
			params.add(new FunctionGlobal.Param(paramType, paramName));
		}
		
		SyntaxStmtNode<?> body = visitStmt(ctx.body);
		
		return new SyntaxFunctionGlobal(ctx, new FunctionGlobal(name, entrypoint, returnType, params), body);
	}
	
	public SyntaxStmtNode<?> visitStmt(StmtContext ctx) {
		return (SyntaxStmtNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxBlockStmtNode visitBlockStmt(BlockStmtContext ctx) {
		return new SyntaxBlockStmtNode(ctx, ctx.stmt().stream().<SyntaxStmtNode<?>>map(this::visitStmt).toList());
	}
	
	@Override
	public SyntaxIfStmtNode visitIfStmt(IfStmtContext ctx) {
		return new SyntaxIfStmtNode(ctx, visitExpr(ctx.condition),
				visitStmt(ctx.if_true), ctx.if_false == null ? null : visitStmt(ctx.if_false));
	}
	
	@Override
	public SyntaxWhileStmtNode visitWhileStmt(WhileStmtContext ctx) {
		return new SyntaxWhileStmtNode(ctx, visitExpr(ctx.condition), visitStmt(ctx.while_true));
	}
	
	@Override
	public SyntaxForStmtNode visitForStmt(ForStmtContext ctx) {
		SyntaxStmtNode<?> init = visitStmt(ctx.init);
		SyntaxExprNode<?> condition = (ctx.condition == null ?
				new SyntaxLiteralExprNode<>(ctx, PrimitiveType.BOOL, new ByteTag(true)) : visitExpr(ctx.condition));
		SyntaxStmtNode<?> update = (ctx.update_expr == null ?
				(ctx.update_stmt == null ? new SyntaxNoOpStmtNode(ctx) : visitStmt(ctx.update_stmt)) :
				new SyntaxExprStmtNode(ctx.update_expr, visitExpr(ctx.update_expr)));
		SyntaxStmtNode<?> forTrue = visitStmt(ctx.for_true);
		return new SyntaxForStmtNode(ctx, init, condition, update, forTrue);
	}
	
	@Override
	public SyntaxReturnStmtNode visitExitStmt(ExitStmtContext ctx) {
		return new SyntaxReturnStmtNode(ctx, ReturnType.EXIT,
				ctx.expr() == null ? new SyntaxLiteralExprNode<>(ctx, PrimitiveType.INT, new IntTag()) : visitExpr(ctx.expr()));
	}
	
	@Override
	public SyntaxReturnStmtNode visitReturnStmt(ReturnStmtContext ctx) {
		return new SyntaxReturnStmtNode(ctx, ReturnType.RETURN, ctx.expr() == null ? null : visitExpr(ctx.expr()));
	}
	
	@Override
	public SyntaxReturnStmtNode visitDoneStmt(DoneStmtContext ctx) {
		return new SyntaxReturnStmtNode(ctx, ReturnType.DONE, null);
	}
	
	@Override
	public SyntaxReturnStmtNode visitNextStmt(NextStmtContext ctx) {
		return new SyntaxReturnStmtNode(ctx, ReturnType.NEXT, null);
	}
	
	@Override
	public SyntaxNode<?> visitRedoStmt(RedoStmtContext ctx) {
		return new SyntaxReturnStmtNode(ctx, ReturnType.REDO, null);
	}
	
	@Override
	public SyntaxDeclarationStmtNode visitDeclarationStmt(DeclarationStmtContext ctx) {
		Type type = Type.forTypeString(ctx.type.getText());
		String name = ctx.name.getText();
		SyntaxExprNode<?> value;
		
		if (type == null) {
			problems.addProblem(ctx.type, "Unknown type");
			type = AnyType.INSTANCE;
		} else if (type.isAny() && ctx.value == null) {
			problems.addProblem(ctx, "Missing value for type without default: " + type.getTypeString());
		}
		
		if (ctx.value == null)
			value = new SyntaxLiteralExprNode<>(ctx, type, type.isAny() ? new IntTag() : type.asPrimitive().newDefaultTag());
		else
			value = visitExpr(ctx.value);
		
		return new SyntaxDeclarationStmtNode(ctx, type, name, value);
	}
	
	@Override
	public SyntaxStmtNode<?> visitCommandStmt(CommandStmtContext ctx) {
		return new SyntaxExprStmtNode(ctx,
				new SyntaxCommandExprNode(ctx, CommandOutput.RESULT, ctx.COMMAND_STMT().getText().substring(1)));
	}
	
	@Override
	public SyntaxExprStmtNode visitExprStmt(ExprStmtContext ctx) {
		return new SyntaxExprStmtNode(ctx, visitExpr(ctx.expr()));
	}
	
	@Override
	public SyntaxNoOpStmtNode visitNoOpStmt(NoOpStmtContext ctx) {
		return new SyntaxNoOpStmtNode(ctx);
	}
	
	public SyntaxExprNode<?> visitExpr(ExprContext ctx) {
		return (SyntaxExprNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxExprNode<?> visitParenExpr(ParenExprContext ctx) {
		return visitExpr(ctx.expr());
	}
	
	@Override
	public SyntaxAssignmentExprNode visitIncrementExpr(IncrementExprContext ctx) {
		SyntaxPathExprNode path = visitPath(ctx.path());
		
		BinaryOperator op = switch (ctx.op.getType()) {
			case HLMCLParser.INCREMENT -> BinaryOperator.ADD;
			case HLMCLParser.DECREMENT -> BinaryOperator.SUBTRACT;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		};
		
		SyntaxReferenceExprNode ref = new SyntaxReferenceExprNode(ctx, path);
		SyntaxLiteralExprNode<?> one = new SyntaxLiteralExprNode<>(ctx, PrimitiveType.INT, new IntTag(1));
		return new SyntaxAssignmentExprNode(ctx, path, new SyntaxBinaryExprNode(ctx, op, ref, one));
	}
	
	@Override
	public SyntaxExprNode<?> visitUnaryExpr(UnaryExprContext ctx) {
		if (ctx.op.getType() == HLMCLParser.ADD)
			return visitExpr(ctx.value);
		
		return new SyntaxUnaryExprNode(ctx, switch (ctx.op.getType()) {
			case HLMCLParser.SUBTRACT -> UnaryOperator.NEGATE;
			case HLMCLParser.NOT -> UnaryOperator.NOT;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		}, visitExpr(ctx.value));
	}
	
	@Override
	public SyntaxBinaryExprNode visitMultiplyExpr(MultiplyExprContext ctx) {
		return new SyntaxBinaryExprNode(ctx, switch (ctx.op.getType()) {
			case HLMCLParser.MULTIPLY -> BinaryOperator.MULTIPLY;
			case HLMCLParser.DIVIDE -> BinaryOperator.DIVIDE;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		}, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxBinaryExprNode visitAddExpr(AddExprContext ctx) {
		return new SyntaxBinaryExprNode(ctx, switch (ctx.op.getType()) {
			case HLMCLParser.ADD -> BinaryOperator.ADD;
			case HLMCLParser.SUBTRACT -> BinaryOperator.SUBTRACT;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		}, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxBinaryExprNode visitComparisonExpr(ComparisonExprContext ctx) {
		BinaryOperator op;
		
		if (ctx.EQUALS() == null) {
			if (ctx.LESS_THAN() != null)
				op = BinaryOperator.LESS_THAN;
			else if (ctx.GREATER_THAN() != null)
				op = BinaryOperator.GREATER_THAN;
			else
				throw new AssertionError("Missing operator");
		} else {
			if (ctx.NOT() != null)
				op = BinaryOperator.NOT_EQUALS;
			else if (ctx.LESS_THAN() != null)
				op = BinaryOperator.LESS_THAN_OR_EQUALS;
			else if (ctx.GREATER_THAN() != null)
				op = BinaryOperator.GREATER_THAN_OR_EQUALS;
			else
				op = BinaryOperator.EQUALS;
		}
		
		return new SyntaxBinaryExprNode(ctx, op, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxBinaryExprNode visitAndExpr(AndExprContext ctx) {
		return new SyntaxBinaryExprNode(ctx, BinaryOperator.AND, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxBinaryExprNode visitOrExpr(OrExprContext ctx) {
		return new SyntaxBinaryExprNode(ctx, BinaryOperator.OR, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxAssignmentExprNode visitAssignmentExpr(AssignmentExprContext ctx) {
		SyntaxPathExprNode path = visitPath(ctx.path());
		
		SyntaxExprNode<?> right = visitExpr(ctx.expr());
		SyntaxExprNode<?> value;
		
		if (ctx.op.getType() == HLMCLParser.COLON) {
			value = right;
		} else {
			BinaryOperator op = switch (ctx.op.getType()) {
				case HLMCLParser.ADD -> BinaryOperator.ADD;
				case HLMCLParser.SUBTRACT -> BinaryOperator.SUBTRACT;
				case HLMCLParser.MULTIPLY -> BinaryOperator.MULTIPLY;
				case HLMCLParser.DIVIDE -> BinaryOperator.DIVIDE;
				case HLMCLParser.AND -> BinaryOperator.AND;
				case HLMCLParser.OR -> BinaryOperator.OR;
				default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
			};
			
			value = new SyntaxBinaryExprNode(ctx, op, new SyntaxReferenceExprNode(ctx, path), right);
		}
		
		return new SyntaxAssignmentExprNode(ctx, path, value);
	}
	
	@Override
	public SyntaxExprNode<?> visitIsTypeExpr(IsTypeExprContext ctx) {
		Type type = Type.forTypeString(ctx.type.getText());
		
		if (type == null) {
			problems.addProblem(ctx.type, "Unknown type");
			return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.BOOL, new ByteTag(false));
		}
		
		if (type.isAny())
			return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.BOOL, new ByteTag(true));
		
		return new SyntaxIsTypeExprNode(ctx, type.asPrimitive(), visitExpr(ctx.value));
	}
	
	@Override
	public SyntaxExprNode<?> visitToTypeExpr(ToTypeExprContext ctx) {
		Type type = Type.forTypeString(ctx.type.getText());
		
		if (type == null) {
			problems.addProblem(ctx.type, "Unknown type");
			type = AnyType.INSTANCE;
		}
		
		if (type.isAny())
			return new SyntaxSpecifyTypeExprNode(ctx, type, visitExpr(ctx.value));
		
		return new SyntaxToTypeExprNode(ctx, type.asPrimitive(), visitExpr(ctx.value));
	}
	
	@Override
	public SyntaxExprNode<?> visitSpecifyTypeExpr(SpecifyTypeExprContext ctx) {
		Type type = Type.forTypeString(ctx.type.getText());
		if (type == null) {
			problems.addProblem(ctx.type, "Unknown type");
			type = AnyType.INSTANCE;
		}
		
		return new SyntaxSpecifyTypeExprNode(ctx, type, visitExpr(ctx.value));
	}
	
	@Override
	public SyntaxInvokeExprNode visitInvokeExpr(InvokeExprContext ctx) {
		return new SyntaxInvokeExprNode(ctx, ctx.IDENTIFIER().getText(), ctx.expr().stream().<SyntaxExprNode<?>>map(this::visitExpr).toList());
	}
	
	@Override
	public SyntaxReferenceExprNode visitReferenceExpr(ReferenceExprContext ctx) {
		return new SyntaxReferenceExprNode(ctx, visitPath(ctx.path()));
	}
	
	@Override
	public SyntaxCommandExprNode visitCommandExpr(CommandExprContext ctx) {
		String command = ctx.COMMAND_EXPR().getText();
		CommandOutput output = CommandOutput.RESULT;
		
		if (command.startsWith("|||")) {
			command = command.substring(3, command.length() - 3);
			if (command.startsWith("?")) {
				command = command.substring(1);
				output = CommandOutput.SUCCESS;
			}
			command = unwrapEscapedLiteral(command, 0);
		} else {
			command = command.substring(2, command.length() - 2);
			if (command.startsWith("?")) {
				command = command.substring(1);
				output = CommandOutput.SUCCESS;
			}
		}
		
		return new SyntaxCommandExprNode(ctx, output, command);
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitLiteralExpr(LiteralExprContext ctx) {
		return visitLiteral(ctx.literal());
	}
	
	@Override
	public SyntaxPathExprNode visitPath(PathContext ctx) {
		SequencedMap<SyntaxExprNode<?>, PathElementConcatMode> names = new LinkedHashMap<>();
		boolean raw = false;
		boolean period = false;
		
		for (ParseTree child : ctx.children) {
			if (child instanceof TerminalNode terminalNode) {
				switch (terminalNode.getSymbol().getType()) {
					case HLMCLParser.PERIOD -> period = true;
					case HLMCLParser.IDENTIFIER -> {
						names.put(
								new SyntaxLiteralExprNode<>(ctx, PrimitiveType.STRING, new StringTag(terminalNode.getText())),
								PathElementConcatMode.NORMAL);
						period = false;
					}
					case HLMCLParser.LESS_THAN -> raw = true;
					case HLMCLParser.GREATER_THAN -> raw = false;
				}
			} else if (child instanceof ExprContext expr) {
				names.put(visitExpr(expr), PathElementConcatMode.of(raw, period));
				period = false;
			}
		}
		
		return new SyntaxPathExprNode(ctx, names);
	}
	
	public SyntaxLiteralExprNode<?> visitLiteral(LiteralContext ctx) {
		return (SyntaxLiteralExprNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitNBT(NBTContext ctx) {
		Tag<?> nbt = visitSNBT(ctx.value);
		return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.forTag(nbt), nbt);
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitString(StringContext ctx) {
		return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.STRING, new StringTag(unwrapString(ctx, ctx.STRING_LITERAL().getText())));
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitFloat(FloatContext ctx) {
		float value;
		try {
			value = Float.parseFloat(ctx.getText());
			if (!Float.isFinite(value))
				throw new NumberFormatException();
		} catch (NumberFormatException e) {
			problems.addProblem(ctx, "Float is out of range");
			return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.FLOAT, new FloatTag());
		}
		return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.FLOAT, new FloatTag(value));
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitInteger(IntegerContext ctx) {
		int value;
		try {
			value = Integer.parseInt(ctx.NUMBER_LITERAL().getText());
		} catch (NumberFormatException e) {
			problems.addProblem(ctx, "Integer is out of range");
			return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.INT, new IntTag());
		}
		return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.INT, new IntTag(value));
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitBoolean(BooleanContext ctx) {
		return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.BOOL, new ByteTag(ctx.value.getType() == HLMCLParser.TRUE));
	}
	
	public Tag<?> visitSNBT(SnbtContext ctx) {
		return (Tag<?>) ctx.accept(this);
	}
	
	@Override
	public NumberTag<?> visitIntSNBT(IntSNBTContext ctx) {
		String str = ctx.SNBT_INT().getText();
		char suffix = Character.toLowerCase(str.charAt(str.length() - 1));
		
		if (suffix == 'b') {
			str = str.substring(0, str.length() - 1);
			
			byte value;
			try {
				value = Byte.parseByte(str);
			} catch (NumberFormatException e) {
				problems.addProblem(ctx, "Byte is out of range");
				return new ByteTag();
			}
			return new ByteTag(value);
		} else if (suffix == 's') {
			str = str.substring(0, str.length() - 1);
			
			short value;
			try {
				value = Short.parseShort(str);
			} catch (NumberFormatException e) {
				problems.addProblem(ctx, "Short is out of range");
				return new ShortTag();
			}
			return new ShortTag(value);
		} else if (suffix == 'l') {
			str = str.substring(0, str.length() - 1);
			
			long value;
			try {
				value = Long.parseLong(str);
			} catch (NumberFormatException e) {
				problems.addProblem(ctx, "Long is out of range");
				return new LongTag();
			}
			return new LongTag(value);
		} else {
			int value;
			try {
				value = Integer.parseInt(str);
			} catch (NumberFormatException e) {
				problems.addProblem(ctx, "Integer is out of range");
				return new IntTag();
			}
			return new IntTag(value);
		}
	}
	
	@Override
	public NumberTag<?> visitFloatSNBT(FloatSNBTContext ctx) {
		String str = ctx.SNBT_FLOAT().getText();
		char suffix = Character.toLowerCase(str.charAt(str.length() - 1));
		
		if (suffix == 'f') {
			str = str.substring(0, str.length() - 1);
			
			float value;
			try {
				value = Float.parseFloat(str);
				if (!Float.isFinite(value))
					throw new NumberFormatException();
			} catch (NumberFormatException e) {
				problems.addProblem(ctx, "Float is out of range");
				return new FloatTag();
			}
			return new FloatTag(value);
		} else {
			if (suffix == 'd')
				str = str.substring(0, str.length() - 1);
			
			double value;
			try {
				value = Double.parseDouble(str);
				if (!Double.isFinite(value))
					throw new NumberFormatException();
			} catch (NumberFormatException e) {
				problems.addProblem(ctx, "Double is out of range");
				return new DoubleTag();
			}
			return new DoubleTag(value);
		}
	}
	
	@Override
	public ByteTag visitBoolSNBT(BoolSNBTContext ctx) {
		return new ByteTag(ctx.SNBT_BOOL().getText().equalsIgnoreCase("true"));
	}
	
	@Override
	public StringTag visitStringSNBT(StringSNBTContext ctx) {
		return new StringTag(visit_SNBT_STRING(ctx.SNBT_STRING()));
	}
	
	@Override
	public Tag<?> visitListSNBT(ListSNBTContext ctx) {
		if (ctx.SNBT_OPEN_LIST().getText().length() == 3) {
			switch (ctx.SNBT_OPEN_LIST().getText().charAt(1)) {
				case 'B' -> {
					byte[] output = new byte[ctx.snbt().size()];
					
					for (int i = 0; i < output.length; i++) {
						Tag<?> entry = visitSNBT(ctx.snbt(i));
						switch (entry) {
							case ByteTag byteEntry -> output[i] = byteEntry.asByte();
							case ShortTag shortEntry -> output[i] = shortEntry.asByte();
							case IntTag intEntry -> output[i] = intEntry.asByte();
							case LongTag longEntry -> output[i] = longEntry.asByte();
							default -> problems.addProblem(ctx.snbt(i), "Not an int-like number");
						}
						if (((NumberTag<?>) entry).asLong() != output[i])
							problems.addProblem(ctx.snbt(i), "Out of range of bytes");
					}
					
					return new ByteArrayTag(output);
				}
				case 'I' -> {
					int[] output = new int[ctx.snbt().size()];
					
					for (int i = 0; i < output.length; i++) {
						switch (visitSNBT(ctx.snbt(i))) {
							case ByteTag byteEntry -> output[i] = byteEntry.asInt();
							case ShortTag shortEntry -> output[i] = shortEntry.asInt();
							case IntTag intEntry -> output[i] = intEntry.asInt();
							case LongTag longEntry -> {
								output[i] = longEntry.asInt();
								if (longEntry.asLong() != output[i])
									problems.addProblem(ctx.snbt(i), "Out of range of ints");
							}
							default -> problems.addProblem(ctx.snbt(i), "Not an int-like number");
						}
					}
					
					return new IntArrayTag(output);
				}
				case 'L' -> {
					long[] output = new long[ctx.snbt().size()];
					
					for (int i = 0; i < output.length; i++) {
						switch (visitSNBT(ctx.snbt(i))) {
							case ByteTag byteEntry -> output[i] = byteEntry.asLong();
							case ShortTag shortEntry -> output[i] = shortEntry.asLong();
							case IntTag intEntry -> output[i] = intEntry.asLong();
							case LongTag longEntry -> output[i] = longEntry.asLong();
							default -> problems.addProblem(ctx.snbt(i), "Not an int-like number");
						}
					}
					
					return new LongArrayTag(output);
				}
				default -> throw new AssertionError();
			}
		}
		
		ListTag<?> output = ListTag.createUnchecked(null);
		for (SnbtContext snbt : ctx.snbt())
			output.addUnchecked(visitSNBT(snbt));
		return output;
	}
	
	@Override
	public CompoundTag visitCompoundSNBT(CompoundSNBTContext ctx) {
		CompoundTag output = new CompoundTag();
		for (int i = 0; i < ctx.SNBT_STRING().size(); i++)
			output.put(visit_SNBT_STRING(ctx.SNBT_STRING(i)), visitSNBT(ctx.snbt(i)));
		return output;
	}
	
	private String visit_SNBT_STRING(TerminalNode token) {
		return switch (token.getText().charAt(0)) {
			case '"', '\'' -> unwrapEscapedLiteral(token.getText(), 1);
			default -> token.getText();
		};
	}
	
	private String unwrapEscapedLiteral(String raw, int quoteLength) {
		StringBuilder builder = new StringBuilder();
		boolean escaped = false;
		for (int i = quoteLength; i < raw.length() - quoteLength; i++) {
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
