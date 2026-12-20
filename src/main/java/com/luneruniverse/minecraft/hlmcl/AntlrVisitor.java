package com.luneruniverse.minecraft.hlmcl;

import java.util.ArrayList;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.SequencedMap;
import java.util.function.Function;

import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ErrorNode;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.RuleNode;
import org.antlr.v4.runtime.tree.TerminalNode;

import com.luneruniverse.minecraft.hlmcl.HLMCLParser.*;
import com.luneruniverse.minecraft.hlmcl.elements.syntax.SyntaxRootElement;
import com.luneruniverse.minecraft.hlmcl.globals.FunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.VariableGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.VariablePersistence;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxFunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.syntax.SyntaxVariableGlobal;
import com.luneruniverse.minecraft.hlmcl.nbt.AbstractListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ByteTag;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.DoubleTag;
import com.luneruniverse.minecraft.hlmcl.nbt.FloatTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongArrayTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongTag;
import com.luneruniverse.minecraft.hlmcl.nbt.NumberTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ShortTag;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryCollectionOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryMathOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.BinaryOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.BlockCoordType;
import com.luneruniverse.minecraft.hlmcl.nodes.CommandOutput;
import com.luneruniverse.minecraft.hlmcl.nodes.ExprMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.UnaryOperator;
import com.luneruniverse.minecraft.hlmcl.nodes.referencemacrotype.ReferenceMacroType;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.SyntaxNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxAssignmentExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxBinaryExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxCommandExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxCompoundExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxInlineIfExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxInvokeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxIsTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxListExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxLiteralExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxPathExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxReferenceExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxSelectorExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxSpecifyTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxStringExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxTargetSelectorExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxToTypeExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.expr.SyntaxUnaryExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro.SyntaxConcatMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro.SyntaxExprMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro.SyntaxExprReferenceMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro.SyntaxLiteralMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.macro.SyntaxMacroNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxConcatPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxExprPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxListEntriesPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.pathelement.SyntaxRootFilterPathElementNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.SyntaxBlockSelectorNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.SyntaxEntitySelectorNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.SyntaxSelectorNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.SyntaxStorageSelectorNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.SyntaxVariableSelectorNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxAdvancementCriterionSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxAdvancementSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxMapValueSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxRangeValueSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxRawSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxScoreSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.selector.arg.SyntaxSingleValueSelectorArgNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxBlockStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxDeclarationStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxExprStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxForStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxIfStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxNoOpStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxReturnStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxStmtNode;
import com.luneruniverse.minecraft.hlmcl.nodes.syntax.stmt.SyntaxWhileStmtNode;
import com.luneruniverse.minecraft.hlmcl.problems.ProblemList;
import com.luneruniverse.minecraft.hlmcl.state.Variable;
import com.luneruniverse.minecraft.hlmcl.types.AnyType;
import com.luneruniverse.minecraft.hlmcl.types.PrimitiveType;
import com.luneruniverse.minecraft.hlmcl.types.Type;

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
	public SyntaxVariableGlobal visitVariableGlobal(VariableGlobalContext ctx) {
		return visitVariable(ctx.variable());
	}
	
	@Override
	public SyntaxFunctionGlobal visitFunctionGlobal(FunctionGlobalContext ctx) {
		return visitFunction(ctx.function());
	}
	
	@Override
	public SyntaxVariableGlobal visitVariable(VariableContext ctx) {
		VariablePersistence persistence = switch (ctx.persistence.getType()) {
			case HLMCLParser.IMMORTAL -> VariablePersistence.IMMORTAL;
			case HLMCLParser.PROGRAM -> VariablePersistence.PROGRAM;
			case HLMCLParser.RUNTIME -> VariablePersistence.RUNTIME;
			default -> throw new AssertionError("Unknown persistence: " + ctx.persistence.getType());
		};
		
		Type type = Type.forTypeString(ctx.type.getText());
		if (type == null) {
			problems.addError(ctx.type, "Unknown type");
			type = AnyType.INSTANCE;
		}
		
		String name = ctx.name.getText();
		
		return new SyntaxVariableGlobal(ctx, new VariableGlobal(Variable.ofGlobal(ctx, persistence, type, name)));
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
					problems.addError(ctx.return_type, "Unknown type");
					returnType = AnyType.INSTANCE;
				}
			}
		}
		
		String name = ctx.name.getText();
		
		List<FunctionGlobal.Param> params = new ArrayList<>();
		for (int i = (entrypoint ? 1 : 2); i < ctx.IDENTIFIER().size(); i += 2) {
			Type paramType = Type.forTypeString(ctx.IDENTIFIER().get(i).getText());
			if (paramType == null) {
				problems.addError(ctx.IDENTIFIER().get(i).getSymbol(), "Unknown type");
				paramType = AnyType.INSTANCE;
			}
			
			String paramName = ctx.IDENTIFIER().get(i + 1).getText();
			
			params.add(new FunctionGlobal.Param(paramType, paramName));
		}
		
		List<Identifier> tags = new ArrayList<>();
		for (McIdentifierContext tag : ctx.mcIdentifier()) {
			if (entrypoint)
				tags.add(visitMcIdentifier(tag));
			else
				problems.addError(tag, "Only entrypoints can have function tags");
		}
		
		SyntaxStmtNode<?> body = visitStmt(ctx.body);
		
		return new SyntaxFunctionGlobal(ctx, new FunctionGlobal(name, entrypoint, returnType, params, tags), body);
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
			problems.addError(ctx.type, "Unknown type");
			type = AnyType.INSTANCE;
		}
		
		if (ctx.value == null)
			value = new SyntaxLiteralExprNode<>(ctx, type, type.isAny() ? new IntTag() : type.asPrimitive().newDefaultTag());
		else
			value = visitExpr(ctx.value);
		
		return new SyntaxDeclarationStmtNode(ctx, type, name, value);
	}
	
	@Override
	public SyntaxStmtNode<?> visitCommandStmt(CommandStmtContext ctx) {
		List<SyntaxMacroNode<?>> pieces = ctx.commandPiece().stream().<SyntaxMacroNode<?>>map(this::visitCommandPiece).toList();
		SyntaxMacroNode<?> command = (pieces.size() == 1 ? pieces.get(0) : new SyntaxConcatMacroNode(ctx, pieces));
		return new SyntaxExprStmtNode(ctx, new SyntaxCommandExprNode(ctx, CommandOutput.RESULT, command));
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
	public SyntaxAssignmentExprNode visitIncrementExpr(IncrementExprContext ctx) {
		SyntaxSelectorNode<?> selector = visitSelector(ctx.selector());
		
		BinaryOperator op = switch (ctx.op.getType()) {
			case HLMCLParser.INCREMENT -> BinaryMathOperator.ADD;
			case HLMCLParser.DECREMENT -> BinaryMathOperator.SUBTRACT;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		};
		
		SyntaxLiteralExprNode<?> one = new SyntaxLiteralExprNode<>(ctx, PrimitiveType.INT, new IntTag(1));
		
		return new SyntaxAssignmentExprNode(ctx, selector,
				new SyntaxBinaryExprNode(ctx, op, new SyntaxSelectorExprNode(ctx, selector, false), one));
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
			case HLMCLParser.MULTIPLY -> BinaryMathOperator.MULTIPLY;
			case HLMCLParser.DIVIDE -> BinaryMathOperator.DIVIDE;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		}, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxBinaryExprNode visitAddExpr(AddExprContext ctx) {
		return new SyntaxBinaryExprNode(ctx, switch (ctx.op.getType()) {
			case HLMCLParser.ADD -> BinaryMathOperator.ADD;
			case HLMCLParser.SUBTRACT -> BinaryMathOperator.SUBTRACT;
			case HLMCLParser.OPEN_SQUARE -> ctx.ADD() != null ? BinaryCollectionOperator.LIST_APPEND : BinaryCollectionOperator.LIST_REMOVE_VALUE;
			case HLMCLParser.OPEN_CURLY -> BinaryCollectionOperator.REMOVE_KEY;
			default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
		}, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxBinaryExprNode visitComparisonExpr(ComparisonExprContext ctx) {
		BinaryOperator op;
		
		if (ctx.EQUALS().isEmpty()) {
			if (ctx.LESS_THAN() != null)
				op = BinaryMathOperator.LESS_THAN;
			else if (ctx.GREATER_THAN() != null)
				op = BinaryMathOperator.GREATER_THAN;
			else
				throw new AssertionError("Missing operator");
		} else {
			if (ctx.NOT() != null)
				op = BinaryMathOperator.NOT_EQUALS;
			else if (ctx.LESS_THAN() != null)
				op = BinaryMathOperator.LESS_THAN_OR_EQUALS;
			else if (ctx.GREATER_THAN() != null)
				op = BinaryMathOperator.GREATER_THAN_OR_EQUALS;
			else
				op = BinaryMathOperator.EQUALS;
		}
		
		return new SyntaxBinaryExprNode(ctx, op, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxBinaryExprNode visitAndExpr(AndExprContext ctx) {
		return new SyntaxBinaryExprNode(ctx, BinaryMathOperator.AND, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxBinaryExprNode visitOrExpr(OrExprContext ctx) {
		return new SyntaxBinaryExprNode(ctx, BinaryMathOperator.OR, visitExpr(ctx.left), visitExpr(ctx.right));
	}
	
	@Override
	public SyntaxInlineIfExprNode visitInlineIfExpr(InlineIfExprContext ctx) {
		return new SyntaxInlineIfExprNode(ctx, visitExpr(ctx.condition), visitExpr(ctx.if_true), visitExpr(ctx.if_false));
	}
	
	@Override
	public SyntaxAssignmentExprNode visitAssignmentExpr(AssignmentExprContext ctx) {
		SyntaxSelectorNode<?> selector = visitSelector(ctx.selector());
		
		SyntaxExprNode<?> right = visitExpr(ctx.expr());
		SyntaxExprNode<?> value;
		
		if (ctx.op.getType() == HLMCLParser.COLON) {
			value = right;
		} else {
			BinaryOperator op = switch (ctx.op.getType()) {
				case HLMCLParser.ADD -> BinaryMathOperator.ADD;
				case HLMCLParser.SUBTRACT -> BinaryMathOperator.SUBTRACT;
				case HLMCLParser.MULTIPLY -> BinaryMathOperator.MULTIPLY;
				case HLMCLParser.DIVIDE -> BinaryMathOperator.DIVIDE;
				case HLMCLParser.AND -> BinaryMathOperator.AND;
				case HLMCLParser.OR -> BinaryMathOperator.OR;
				case HLMCLParser.OPEN_SQUARE -> ctx.ADD() != null ? BinaryCollectionOperator.LIST_APPEND : BinaryCollectionOperator.LIST_REMOVE_VALUE;
				case HLMCLParser.OPEN_CURLY -> BinaryCollectionOperator.REMOVE_KEY;
				default -> throw new AssertionError("Unknown operator: " + ctx.op.getType());
			};
			
			value = new SyntaxBinaryExprNode(ctx, op, new SyntaxSelectorExprNode(ctx, selector, false), right);
		}
		
		return new SyntaxAssignmentExprNode(ctx, selector, value);
	}
	
	@Override
	public SyntaxTargetSelectorExprNode visitTargetSelectorExpr(TargetSelectorExprContext ctx) {
		return new SyntaxTargetSelectorExprNode(ctx, ctx.TARGET_SELECTOR_VARIABLE().getText(),
				ctx.targetSelectorArg().stream().<SyntaxSelectorArgNode<?>>map(this::visitTargetSelectorArg).toList());
	}
	
	@Override
	public SyntaxExprNode<?> visitChainableExprAlt(ChainableExprAltContext ctx) {
		return visitChainableExpr(ctx.chainableExpr());
	}
	
	public SyntaxExprNode<?> visitChainableExpr(ChainableExprContext ctx) {
		return (SyntaxExprNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxPathExprNode visitFilterPathExpr(FilterPathExprContext ctx) {
		return new SyntaxPathExprNode(ctx, visitChainableExpr(ctx.chainableExpr()), visitPathFilter(ctx.pathFilter()),
				visitPathElements(ctx, null, ctx.chainedPathElement()), ctx.PERIOD() != null);
	}
	
	@Override
	public SyntaxPathExprNode visitPathExpr(PathExprContext ctx) {
		return new SyntaxPathExprNode(ctx, visitChainableExpr(ctx.chainableExpr()), null,
				visitPathElements(ctx, null, ctx.chainedPathElement()), ctx.PERIOD() != null);
	}
	
	@Override
	public SyntaxSelectorExprNode visitMcSelectorExpr(McSelectorExprContext ctx) {
		return new SyntaxSelectorExprNode(ctx, visitMcSelector(ctx.mcSelector()), ctx.PERIOD() != null);
	}
	
	@Override
	public SyntaxExprNode<?> visitAtomExpr(AtomExprContext ctx) {
		SyntaxExprNode<?> expr = visitAtom(ctx.atom());
		SyntaxPathElementNode<?> path = visitPathElements(ctx, null, ctx.chainedPathElement());
		if (path == null)
			return expr;
		return new SyntaxPathExprNode(ctx, expr, null, path, ctx.PERIOD() != null);
	}
	
	public SyntaxExprNode<?> visitAtom(AtomContext ctx) {
		return (SyntaxExprNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxExprNode<?> visitParenExpr(ParenExprContext ctx) {
		return visitExpr(ctx.expr());
	}
	
	@Override
	public SyntaxExprNode<?> visitIsTypeExpr(IsTypeExprContext ctx) {
		Type type = Type.forTypeString(ctx.type.getText());
		
		if (type == null) {
			problems.addError(ctx.type, "Unknown type");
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
			problems.addError(ctx.type, "Unknown type");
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
			problems.addError(ctx.type, "Unknown type");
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
		return new SyntaxReferenceExprNode(ctx, ctx.IDENTIFIER().getText());
	}
	
	@Override
	public SyntaxCommandExprNode visitCommandExpr(CommandExprContext ctx) {
		CommandOutput output = (ctx.START_COMMAND_EXPR().getFirst().getText().endsWith("?")
				? CommandOutput.SUCCESS : CommandOutput.RESULT);
		
		List<SyntaxMacroNode<?>> pieces = new ArrayList<>();
		
		for (ParseTree child : ctx.children) {
			switch (child) {
				case CommandPieceContext piece -> pieces.add(visitCommandPiece(piece));
				case TerminalNode terminalNode -> {
					if (terminalNode.getSymbol().getType() == HLMCLParser.START_COMMAND_EXPR) {
						if (terminalNode != ctx.START_COMMAND_EXPR().getFirst() && terminalNode.getText().endsWith("?"))
							pieces.add(new SyntaxLiteralMacroNode(ctx, "?"));
					} else if (terminalNode.getSymbol().getType() == HLMCLParser.END_PARTIAL_COMMAND_EXPR) {
						if (!terminalNode.getText().startsWith("\\"))
							pieces.add(new SyntaxLiteralMacroNode(ctx, " "));
					}
				}
				default -> {}
			}
		}
		
		if (pieces.size() == 1)
			return new SyntaxCommandExprNode(ctx, output, pieces.get(0));
		return new SyntaxCommandExprNode(ctx, output, new SyntaxConcatMacroNode(ctx, pieces));
	}
	
	@Override
	public SyntaxCompoundExprNode visitCompoundExpr(CompoundExprContext ctx) {
		return visitExprCompound(ctx.exprCompound());
	}
	
	@Override
	public SyntaxListExprNode visitListExpr(ListExprContext ctx) {
		PrimitiveType type = PrimitiveType.LIST;
		if (ctx.type != null) {
			switch (ctx.type.getText()) {
				case "B", "b" -> type = PrimitiveType.BLIST;
				case "I", "i" -> type = PrimitiveType.ILIST;
				case "L", "l" -> type = PrimitiveType.LLIST;
				default -> problems.addError(ctx.type, "Unknown array type");
			}
		}
		
		List<SyntaxExprNode<?>> entries = new ArrayList<>();
		for (ExprContext expr : ctx.expr())
			entries.add(visitExpr(expr));
		
		return new SyntaxListExprNode(ctx, type, entries);
	}
	
	@Override
	public SyntaxExprNode<?> visitLiteralExpr(LiteralExprContext ctx) {
		return visitLiteral(ctx.literal());
	}
	
	public SyntaxSelectorNode<?> visitSelector(SelectorContext ctx) {
		return (SyntaxSelectorNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxVariableSelectorNode visitVariableSelector(VariableSelectorContext ctx) {
		String name = ctx.IDENTIFIER().getText();
		SyntaxExprNode<?> filter = (ctx.pathFilter() == null ? null : visitPathFilter(ctx.pathFilter()));
		SyntaxPathElementNode<?> path = visitPathElements(ctx, null, ctx.chainedPathElement());
		
		return new SyntaxVariableSelectorNode(ctx, name, filter, path);
	}
	
	@Override
	public SyntaxSelectorNode<?> visitMcSelectorAlt(McSelectorAltContext ctx) {
		return visitMcSelector(ctx.mcSelector());
	}
	
	public SyntaxSelectorNode<?> visitMcSelector(McSelectorContext ctx) {
		return (SyntaxSelectorNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxBlockSelectorNode visitBlockSelector(BlockSelectorContext ctx) {
		BlockCoordType xType = visitBlockCoordType(ctx.x_type);
		SyntaxExprNode<?> x = visitExpr(ctx.x);
		
		BlockCoordType yType = visitBlockCoordType(ctx.y_type);
		SyntaxExprNode<?> y = visitExpr(ctx.y);
		
		BlockCoordType zType = visitBlockCoordType(ctx.z_type);
		SyntaxExprNode<?> z = visitExpr(ctx.z);
		
		SyntaxPathElementNode<?> path = visitPathElements(ctx, ctx.rootPathElement(), ctx.chainedPathElement());
		
		return new SyntaxBlockSelectorNode(ctx, xType, x, yType, y, zType, z, path);
	}
	
	private BlockCoordType visitBlockCoordType(Token token) {
		if (token == null)
			return BlockCoordType.ABSOLUTE;
		return switch (token.getText()) {
			case "~" -> BlockCoordType.RELATIVE_WORLD;
			case "^" -> BlockCoordType.RELATIVE_LOCAL;
			default -> throw new AssertionError("Unknown BlockCoordType: " + token.getText());
		};
	}
	
	@Override
	public SyntaxEntitySelectorNode visitEntitySelector(EntitySelectorContext ctx) {
		return new SyntaxEntitySelectorNode(ctx, visitExpr(ctx.expr()), visitPathElements(ctx, ctx.rootPathElement(), ctx.chainedPathElement()));
	}
	
	@Override
	public SyntaxStorageSelectorNode visitStorageSelector(StorageSelectorContext ctx) {
		SyntaxExprNode<?> identifier;
		if (ctx.mcIdentifier() != null)
			identifier = new SyntaxLiteralExprNode<>(ctx.mcIdentifier(), PrimitiveType.STRING, new StringTag(visitMcIdentifier(ctx.mcIdentifier()).toString()));
		else
			identifier = visitExpr(ctx.expr());
		
		SyntaxPathElementNode<?> path = visitPathElements(ctx, ctx.rootPathElement(), ctx.chainedPathElement());
		
		return new SyntaxStorageSelectorNode(ctx, identifier, path);
	}
	
	public SyntaxSelectorArgNode<?> visitTargetSelectorArg(TargetSelectorArgContext ctx) {
		return (SyntaxSelectorArgNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxRawSelectorArgNode visitRawTargetSelectorArg(RawTargetSelectorArgContext ctx) {
		return new SyntaxRawSelectorArgNode(ctx, ctx.expr().size() == 1 ? null : visitExpr(ctx.expr().getFirst()), ctx.NOT() != null, visitExpr(ctx.expr().getLast()));
	}
	
	@Override
	public SyntaxSingleValueSelectorArgNode visitSingleValueTargetSelectorArg(SingleValueTargetSelectorArgContext ctx) {
		return new SyntaxSingleValueSelectorArgNode(ctx, ctx.IDENTIFIER().getText(), false, visitExpr(ctx.expr()));
	}
	
	@Override
	public SyntaxSingleValueSelectorArgNode visitSingleValueTargetSelectorArg2(SingleValueTargetSelectorArg2Context ctx) {
		return new SyntaxSingleValueSelectorArgNode(ctx, ctx.IDENTIFIER().getText(), ctx.NOT() != null, ctx.expr() == null ? null : visitExpr(ctx.expr()));
	}
	
	@Override
	public SyntaxSingleValueSelectorArgNode visitSingleValueTargetSelectorArg3(SingleValueTargetSelectorArg3Context ctx) {
		return new SyntaxSingleValueSelectorArgNode(ctx, ctx.IDENTIFIER().getText(), ctx.NOT() != null, visitExpr(ctx.expr()));
	}
	
	@Override
	public SyntaxSelectorArgNode<?> visitRangeValueTargetSelectorArg(RangeValueTargetSelectorArgContext ctx) {
		String name = ctx.IDENTIFIER().getText();
		
		if (ctx.PERIOD().isEmpty())
			return new SyntaxSingleValueSelectorArgNode(ctx, name, false, visitExpr(ctx.expr(0)));
		
		SyntaxExprNode<?> min = (ctx.min == null ? null : visitExpr(ctx.min));
		SyntaxExprNode<?> max = (ctx.max == null ? null : visitExpr(ctx.max));
		
		return new SyntaxRangeValueSelectorArgNode(ctx, name, min, max);
	}
	
	@Override
	public SyntaxMapValueSelectorArgNode visitScoresTargetSelectorArg(ScoresTargetSelectorArgContext ctx) {
		return new SyntaxMapValueSelectorArgNode(ctx, "scores",
				ctx.scoreSelectorArg().stream().<SyntaxSelectorArgNode<?>>map(this::visitScoreSelectorArg).toList());
	}
	
	@Override
	public SyntaxMapValueSelectorArgNode visitAdvancementsTargetSelectorArg(AdvancementsTargetSelectorArgContext ctx) {
		return new SyntaxMapValueSelectorArgNode(ctx, "advancements",
				ctx.advancementSelectorArg().stream().<SyntaxSelectorArgNode<?>>map(this::visitAdvancementSelectorArg).toList());
	}
	
	@Override
	public SyntaxScoreSelectorArgNode visitScoreSelectorArg(ScoreSelectorArgContext ctx) {
		SyntaxExprNode<?> name;
		if (ctx.IDENTIFIER() != null)
			name = new SyntaxLiteralExprNode<>(ctx, PrimitiveType.STRING, new StringTag(ctx.IDENTIFIER().getText()));
		else
			name = visitExpr(ctx.expr(0));
		
		SyntaxExprNode<?> min = (ctx.min == null ? null : visitExpr(ctx.min));
		boolean range = !ctx.PERIOD().isEmpty();
		SyntaxExprNode<?> max = (ctx.max == null ? null : visitExpr(ctx.max));
		
		return new SyntaxScoreSelectorArgNode(ctx, name, min, range, max);
	}
	
	@Override
	public SyntaxAdvancementSelectorArgNode visitAdvancementSelectorArg(AdvancementSelectorArgContext ctx) {
		SyntaxExprNode<?> name;
		if (ctx.mcIdentifier() != null)
			name = new SyntaxLiteralExprNode<>(ctx, PrimitiveType.STRING, new StringTag(visitMcIdentifier(ctx.mcIdentifier()).toString()));
		else
			name = visitExpr(ctx.expr(0));
		
		if (ctx.OPEN_CURLY() == null) {
			SyntaxExprNode<?> boolValue = visitExpr(ctx.expr().getLast());
			return new SyntaxAdvancementSelectorArgNode(ctx, name, boolValue);
		} else {
			List<SyntaxSelectorArgNode<?>> criterionValue = ctx.advancementCriterionSelectorArg().stream()
					.<SyntaxSelectorArgNode<?>>map(this::visitAdvancementCriterionSelectorArg).toList();
			return new SyntaxAdvancementSelectorArgNode(ctx, name, criterionValue);
		}
	}
	
	@Override
	public SyntaxAdvancementCriterionSelectorArgNode visitAdvancementCriterionSelectorArg(AdvancementCriterionSelectorArgContext ctx) {
		SyntaxExprNode<?> criterion;
		if (ctx.IDENTIFIER() != null)
			criterion = new SyntaxLiteralExprNode<>(ctx, PrimitiveType.STRING, new StringTag(ctx.IDENTIFIER().getText()));
		else
			criterion = visitExpr(ctx.expr(0));
		
		SyntaxExprNode<?> value = visitExpr(ctx.value);
		
		return new SyntaxAdvancementCriterionSelectorArgNode(ctx, criterion, value);
	}
	
	public SyntaxPathElementNode<?> visitPathElements(ParserRuleContext ctx, RootPathElementContext rootElement, List<ChainedPathElementContext> chainedElements) {
		int numElements = (rootElement == null ? 0 : 1) + chainedElements.size();
		if (numElements == 0) {
			return null;
		} else if (numElements == 1) {
			if (rootElement != null)
				return visitRootPathElement(rootElement);
			return visitChainedPathElement(chainedElements.get(0));
		} else {
			List<SyntaxPathElementNode<?>> elements = new ArrayList<>(numElements);
			if (rootElement != null)
				elements.add(visitRootPathElement(rootElement));
			for (ChainedPathElementContext element : chainedElements)
				elements.add(visitChainedPathElement(element));
			return new SyntaxConcatPathElementNode(ctx, elements);
		}
	}
	
	public SyntaxPathElementNode<?> visitRootPathElement(RootPathElementContext ctx) {
		return (SyntaxPathElementNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxRootFilterPathElementNode visitRootFilterPathElement(RootFilterPathElementContext ctx) {
		return new SyntaxRootFilterPathElementNode(ctx, visitPathFilter(ctx.pathFilter()));
	}
	
	@Override
	public SyntaxExprPathElementNode visitRootCompoundKeyPathElement(RootCompoundKeyPathElementContext ctx) {
		return visitCompoundKeyPathElement(ctx.compoundKeyPathElement());
	}
	
	@Override
	public SyntaxExprPathElementNode visitRootExprPathElement(RootExprPathElementContext ctx) {
		return visitExprPathElement(ctx.exprPathElement());
	}
	
	@Override
	public SyntaxListEntriesPathElementNode visitRootListEntriesPathElement(RootListEntriesPathElementContext ctx) {
		return visitListEntriesPathElement(ctx.listEntriesPathElement());
	}
	
	public SyntaxPathElementNode<?> visitChainedPathElement(ChainedPathElementContext ctx) {
		return (SyntaxPathElementNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxExprPathElementNode visitChainedCompoundKeyPathElement(ChainedCompoundKeyPathElementContext ctx) {
		return visitCompoundKeyPathElement(ctx.compoundKeyPathElement());
	}
	
	@Override
	public SyntaxExprPathElementNode visitChainedExprPathElement(ChainedExprPathElementContext ctx) {
		return visitExprPathElement(ctx.exprPathElement());
	}
	
	@Override
	public SyntaxListEntriesPathElementNode visitChainedListEntriesPathElement(ChainedListEntriesPathElementContext ctx) {
		return visitListEntriesPathElement(ctx.listEntriesPathElement());
	}
	
	@Override
	public SyntaxExprPathElementNode visitCompoundKeyPathElement(CompoundKeyPathElementContext ctx) {
		SyntaxExprNode<?> key = new SyntaxLiteralExprNode<>(ctx, PrimitiveType.STRING, new StringTag(ctx.IDENTIFIER().getText()));
		SyntaxExprNode<?> filter = (ctx.pathFilter() == null ? null : visitPathFilter(ctx.pathFilter()));
		return new SyntaxExprPathElementNode(ctx, key, filter);
	}
	
	@Override
	public SyntaxExprPathElementNode visitExprPathElement(ExprPathElementContext ctx) {
		SyntaxExprNode<?> key = visitExpr(ctx.expr());
		SyntaxExprNode<?> filter = (ctx.pathFilter() == null ? null : visitPathFilter(ctx.pathFilter()));
		return new SyntaxExprPathElementNode(ctx, key, filter);
	}
	
	@Override
	public SyntaxListEntriesPathElementNode visitListEntriesPathElement(ListEntriesPathElementContext ctx) {
		return new SyntaxListEntriesPathElementNode(ctx);
	}
	
	@Override
	public SyntaxExprNode<?> visitPathFilter(PathFilterContext ctx) {
		if (ctx.exprCompound() != null)
			return visitExprCompound(ctx.exprCompound());
		else if (ctx.snbtCompound() != null)
			return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.COMPOUND, visitSnbtCompound(ctx.snbtCompound()));
		else
			return visitExpr(ctx.expr());
	}
	
	@Override
	public SyntaxCompoundExprNode visitExprCompound(ExprCompoundContext ctx) {
		SequencedMap<SyntaxExprNode<?>, SyntaxExprNode<?>> entries = new LinkedHashMap<>();
		SyntaxExprNode<?> key = null;
		
		for (ParseTree child : ctx.children) {
			switch (child) {
				case TerminalNode terminalNode -> {
					if (terminalNode.getSymbol().getType() == HLMCLParser.IDENTIFIER)
						key = new SyntaxLiteralExprNode<>(ctx, PrimitiveType.STRING, new StringTag(terminalNode.getText()));
				}
				case LiteralContext literal -> key = visitLiteral(literal);
				case ExprContext expr -> {
					if (key == null) {
						key = visitExpr(expr);
					} else {
						entries.put(key, visitExpr(expr));
						key = null;
					}
				}
				default -> {}
			}
		}
		
		return new SyntaxCompoundExprNode(ctx, entries);
	}
	
	public SyntaxExprNode<?> visitLiteral(LiteralContext ctx) {
		return (SyntaxExprNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitNBT(NBTContext ctx) {
		Tag nbt = visitSNBT(ctx.snbt());
		return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.forTag(nbt), nbt);
	}
	
	@Override
	public SyntaxStringExprNode visitString(StringContext ctx) {
		boolean singleQuoted = ctx.START_STRING(0).getText().equals("'");
		
		List<SyntaxMacroNode<?>> pieces = new ArrayList<>();
		
		for (ParseTree child : ctx.children) {
			switch (child) {
				case StringPieceContext piece -> pieces.add(visitStringPiece(piece));
				case TerminalNode terminalNode -> {
					if (terminalNode.getSymbol().getType() == HLMCLParser.END_PARTIAL_STRING) {
						if (!terminalNode.getText().startsWith("\\"))
							pieces.add(new SyntaxLiteralMacroNode(ctx, "\n"));
					}
				}
				default -> {}
			}
		}
		
		if (pieces.size() == 1)
			return new SyntaxStringExprNode(ctx, singleQuoted, pieces.get(0));
		return new SyntaxStringExprNode(ctx, singleQuoted, new SyntaxConcatMacroNode(ctx, pieces));
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitFloat(FloatContext ctx) {
		NumberTag value = parseFloatLike(ctx, ctx.FLOAT_LITERAL().getText().replace("_", ""), true);
		return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.forTag(value), value);
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitInteger(IntegerContext ctx) {
		NumberTag value = parseIntLike(ctx, ctx.INTEGER_LITERAL().getText().replace("_", ""));
		return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.forTag(value), value);
	}
	
	@Override
	public SyntaxLiteralExprNode<?> visitBoolean(BooleanContext ctx) {
		return new SyntaxLiteralExprNode<>(ctx, PrimitiveType.BOOL, new ByteTag(ctx.value.getType() == HLMCLParser.TRUE));
	}
	
	public SyntaxMacroNode<?> visitStringPiece(StringPieceContext ctx) {
		return (SyntaxMacroNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxMacroNode<?> visitCharsStringPiece(CharsStringPieceContext ctx) {
		return new SyntaxLiteralMacroNode(ctx, unescapeString(ctx.STRING_CHARS().getSymbol(), 0, ctx.STRING_CHARS().getText(), true, false));
	}
	
	@Override
	public SyntaxMacroNode<?> visitDirectMacroStringPiece(DirectMacroStringPieceContext ctx) {
		String start = ctx.STRING_PAREN_MACRO().getText();
		ExprMacroType type = ExprMacroType.parsePrefix(start.substring(0, start.length() - 1), true, problems, ctx);
		return new SyntaxExprMacroNode(ctx, type, visitExpr(ctx.expr()));
	}
	
	@Override
	public SyntaxMacroNode<?> visitReferenceMacroStringPiece(ReferenceMacroStringPieceContext ctx) {
		String start = ctx.STRING_SQUARE_MACRO().getText();
		ExprMacroType escapeType = ExprMacroType.parsePrefix(start.substring(0, start.length() - 1), true, problems, ctx);
		ReferenceMacroType refType = ReferenceMacroType.parseReferenceType(ctx.IDENTIFIER().getSymbol(), problems);
		return new SyntaxExprReferenceMacroNode(ctx, false, escapeType, refType, visitExpr(ctx.expr()));
	}
	
	public SyntaxMacroNode<?> visitCommandPiece(CommandPieceContext ctx) {
		return (SyntaxMacroNode<?>) ctx.accept(this);
	}
	
	@Override
	public SyntaxMacroNode<?> visitChars12CommandPiece(Chars12CommandPieceContext ctx) {
		return new SyntaxLiteralMacroNode(ctx, ctx.COMMAND_1_2_CHARS().getText());
	}
	
	@Override
	public SyntaxMacroNode<?> visitChars3CommandPiece(Chars3CommandPieceContext ctx) {
		return new SyntaxLiteralMacroNode(ctx, unescapeString(ctx.COMMAND_EXPR_3_CHARS().getSymbol(), 0, ctx.COMMAND_EXPR_3_CHARS().getText(), true, true));
	}
	
	@Override
	public SyntaxMacroNode<?> visitDirectMacroCommandPiece(DirectMacroCommandPieceContext ctx) {
		String start = ctx.COMMAND_PAREN_MACRO().getText();
		ExprMacroType type = ExprMacroType.parsePrefix(start.substring(0, start.length() - 1), false, problems, ctx);
		return new SyntaxExprMacroNode(ctx, type, visitExpr(ctx.expr()));
	}
	
	@Override
	public SyntaxMacroNode<?> visitReferenceMacroCommandPiece(ReferenceMacroCommandPieceContext ctx) {
		String start = ctx.COMMAND_SQUARE_MACRO().getText();
		ExprMacroType escapeType = ExprMacroType.parsePrefix(start.substring(0, start.length() - 1), false, problems, ctx);
		ReferenceMacroType refType = ReferenceMacroType.parseReferenceType(ctx.IDENTIFIER().getSymbol(), problems);
		return new SyntaxExprReferenceMacroNode(ctx, true, escapeType, refType, visitExpr(ctx.expr()));
	}
	
	public Tag visitSNBT(SnbtContext ctx) {
		return (Tag) ctx.accept(this);
	}
	
	@Override
	public NumberTag visitIntSNBT(IntSNBTContext ctx) {
		return parseIntLike(ctx, ctx.SNBT_INT().getText());
	}
	
	@Override
	public NumberTag visitFloatSNBT(FloatSNBTContext ctx) {
		return parseFloatLike(ctx, ctx.SNBT_FLOAT().getText(), false);
	}
	
	@Override
	public ByteTag visitBoolSNBT(BoolSNBTContext ctx) {
		return new ByteTag(ctx.SNBT_BOOL().getText().equalsIgnoreCase("true"));
	}
	
	@Override
	public StringTag visitStringSNBT(StringSNBTContext ctx) {
		return new StringTag(visitSnbtString(ctx.snbtString()));
	}
	
	@Override
	public AbstractListTag visitListSNBT(ListSNBTContext ctx) {
		if (ctx.SNBT_OPEN_LIST().getText().length() == 3) {
			return switch (ctx.SNBT_OPEN_LIST().getText().charAt(1)) {
				case 'B' -> visitArraySNBT(ctx, new ByteArrayTag(), NumberTag::asByte, ByteTag::new, "bytes");
				case 'I' -> visitArraySNBT(ctx, new IntArrayTag(), NumberTag::asInt, IntTag::new, "ints");
				case 'L' -> visitArraySNBT(ctx, new LongArrayTag(), NumberTag::asLong, LongTag::new, "longs");
				default -> throw new AssertionError();
			};
		}
		
		ListTag output = new ListTag();
		for (SnbtContext snbt : ctx.snbt())
			output.add(visitSNBT(snbt));
		return output;
	}
	
	private <T> AbstractListTag visitArraySNBT(ListSNBTContext ctx, AbstractListTag array, Function<NumberTag, T> asNumber, Function<T, NumberTag> newNumberTag, String typeName) {
		for (SnbtContext snbt : ctx.snbt()) {
			Tag tag = visitSNBT(snbt);
			NumberTag castedTag = switch (tag) {
				case ByteTag byteTag -> newNumberTag.apply(asNumber.apply(byteTag));
				case ShortTag shortTag -> newNumberTag.apply(asNumber.apply(shortTag));
				case IntTag intTag -> newNumberTag.apply(asNumber.apply(intTag));
				case LongTag longTag -> newNumberTag.apply(asNumber.apply(longTag));
				default -> {
					problems.addError(snbt, "Not an int-like number");
					yield null;
				}
			};
			
			if (castedTag != null && tag.asNumberTag().asLong() != castedTag.asLong())
				problems.addError(snbt, "Out of range of " + typeName);
			
			if (castedTag == null)
				array.add(newNumberTag.apply(asNumber.apply(new ByteTag())));
			else
				array.add(castedTag);
		}
		
		return array;
	}
	
	@Override
	public CompoundTag visitCompoundSNBT(CompoundSNBTContext ctx) {
		return visitSnbtCompound(ctx.snbtCompound());
	}
	
	public String visitSnbtString(SnbtStringContext ctx) {
		return (String) ctx.accept(this);
	}
	
	@Override
	public String visitUnquotedStringSNBT(UnquotedStringSNBTContext ctx) {
		return ctx.SNBT_UNQUOTED_STRING_LITERAL().getText();
	}
	
	@Override
	public String visitQuotedStringSNBT(QuotedStringSNBTContext ctx) {
		return concatString(ctx.SNBT_QUOTED_STRING_PARTIAL(), ctx.SNBT_QUOTED_STRING_LITERAL(), false, false);
	}
	
	@Override
	public CompoundTag visitSnbtCompound(SnbtCompoundContext ctx) {
		CompoundTag output = new CompoundTag();
		for (int i = 0; i < ctx.snbtString().size(); i++)
			output.set(visitSnbtString(ctx.snbtString(i)), visitSNBT(ctx.snbt(i)));
		return output;
	}
	
	@Override
	public Identifier visitMcIdentifier(McIdentifierContext ctx) {
		String namespace = (ctx.namespace == null ? "minecraft" : ctx.namespace.getText());
		String path = ctx.IDENTIFIER().stream().skip(ctx.namespace == null ? 0 : 1)
				.map(TerminalNode::getText).reduce((a, b) -> a + "/" + b).get();
		return new Identifier(namespace, path);
	}
	
	private NumberTag parseIntLike(ParserRuleContext ctx, String str) {
		char suffix = Character.toLowerCase(str.charAt(str.length() - 1));
		
		if (suffix == 'b') {
			str = str.substring(0, str.length() - 1);
			
			byte value;
			try {
				value = Byte.parseByte(str);
			} catch (NumberFormatException e) {
				problems.addError(ctx, "Byte is out of range");
				return new ByteTag();
			}
			return new ByteTag(value);
		} else if (suffix == 's') {
			str = str.substring(0, str.length() - 1);
			
			short value;
			try {
				value = Short.parseShort(str);
			} catch (NumberFormatException e) {
				problems.addError(ctx, "Short is out of range");
				return new ShortTag();
			}
			return new ShortTag(value);
		} else if (suffix == 'l') {
			str = str.substring(0, str.length() - 1);
			
			long value;
			try {
				value = Long.parseLong(str);
			} catch (NumberFormatException e) {
				problems.addError(ctx, "Long is out of range");
				return new LongTag();
			}
			return new LongTag(value);
		} else {
			if (suffix == 'i')
				str = str.substring(0, str.length() - 1);
			
			int value;
			try {
				value = Integer.parseInt(str);
			} catch (NumberFormatException e) {
				problems.addError(ctx, "Integer is out of range");
				return new IntTag();
			}
			return new IntTag(value);
		}
	}
	
	private NumberTag parseFloatLike(ParserRuleContext ctx, String str, boolean defaultFloat) {
		char suffix = Character.toLowerCase(str.charAt(str.length() - 1));
		
		if (suffix == 'f' || suffix != 'd' && defaultFloat) {
			if (suffix == 'f')
				str = str.substring(0, str.length() - 1);
			
			float value;
			try {
				value = Float.parseFloat(str);
				if (!Float.isFinite(value))
					throw new NumberFormatException();
			} catch (NumberFormatException e) {
				problems.addError(ctx, "Float is out of range");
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
				problems.addError(ctx, "Double is out of range");
				return new DoubleTag();
			}
			return new DoubleTag(value);
		}
	}
	
	private String concatString(List<TerminalNode> partials, TerminalNode literal, boolean allowMacroEscape, boolean allowCommandEscape) {
		StringBuilder builder = new StringBuilder();
		
		for (TerminalNode stringPartial : partials) {
			String raw = stringPartial.getText();
			
			int trailingBackslashes = 0;
			while (trailingBackslashes < raw.length() && raw.charAt(raw.length() - trailingBackslashes - 1) == '\\')
				trailingBackslashes++;
			
			if (trailingBackslashes % 2 == 1) {
				builder.append(unescapeString(stringPartial.getSymbol(), 1, raw.substring(1, raw.length() - 1), allowMacroEscape, allowCommandEscape));
			} else {
				builder.append(unescapeString(stringPartial.getSymbol(), 1, raw.substring(1), allowMacroEscape, allowCommandEscape));
				builder.append('\n');
			}
		}
		
		builder.append(unescapeString(literal.getSymbol(), 1, removeSurroundingQuotes(literal.getText()), allowMacroEscape, allowCommandEscape));
		
		return builder.toString();
	}
	
	private String removeSurroundingQuotes(String str) {
		return str.substring(1, str.length() - 1);
	}
	
	private String unescapeString(Token token, int startOffset, String raw, boolean allowMacroEscape, boolean allowCommandEscape) {
		char[] chars = raw.toCharArray();
		StringBuilder builder = new StringBuilder();
		
		for (int i = 0; i < chars.length; i++) {
			char c = chars[i];
			
			if (c != '\\') {
				builder.append(chars[i]);
				continue;
			}
			
			if (i == chars.length - 1) {
				problems.addError(
						token.getLine(),
						token.getCharPositionInLine() + startOffset + i,
						1,
						"Incomplete escape sequence");
				continue;
			}
			
			int sequenceStartIndex = i;
			i++;
			c = chars[i];
			
			if (allowMacroEscape) {
				if (c == '$' || c == '%') {
					builder.append(c);
					continue;
				}
			}
			
			if (allowCommandEscape) {
				if (c == '/' || c == '?') {
					builder.append(c);
					continue;
				}
			}
			
			switch (c) {
				case '\\' -> builder.append('\\');
				case 'b' -> builder.append('\b');
				case 's' -> builder.append('\s');
				case 't' -> builder.append('\t');
				case 'n' -> builder.append('\n');
				case 'f' -> builder.append('\f');
				case 'r' -> builder.append('\r');
				case '"' -> builder.append('"');
				case '\'' -> builder.append('\'');
				case 'x', 'u', 'U' -> {
					int numDigits = switch (c) {
						case 'x' -> 2;
						case 'u' -> 4;
						case 'U' -> 8;
						default -> throw new AssertionError();
					};
					
					if (i + numDigits >= chars.length) {
						problems.addError(
								token.getLine(),
								token.getCharPositionInLine() + startOffset + sequenceStartIndex,
								raw.length() - sequenceStartIndex - 1,
								"Incomplete escape sequence; expected \\" + c + "?".repeat(numDigits));
						break;
					}
					
					int codePoint;
					try {
						codePoint = HexFormat.fromHexDigits(raw.substring(sequenceStartIndex + 2, sequenceStartIndex + 2 + numDigits));
					} catch (IllegalArgumentException e) {
						problems.addError(
								token.getLine(),
								token.getCharPositionInLine() + startOffset + sequenceStartIndex + 2,
								numDigits,
								"Invalid escape sequence; expected \\" + c + "?".repeat(numDigits));
						break;
					}
					
					i = sequenceStartIndex + 1 + numDigits;
					
					if (!Character.isValidCodePoint(codePoint)) {
						problems.addError(
								token.getLine(),
								token.getCharPositionInLine() + startOffset + sequenceStartIndex + 2,
								numDigits,
								"Unknown character");
						break;
					}
					
					builder.append(Character.toString(codePoint));
				}
				case 'N' -> {
					if (i == chars.length - 1) {
						problems.addError(
								token.getLine(),
								token.getCharPositionInLine() + startOffset + sequenceStartIndex,
								2,
								"Incomplete escape sequence; expected \\N{<name>}");
						break;
					}
					
					if (chars[i + 1] != '{') {
						problems.addError(
								token.getLine(),
								token.getCharPositionInLine() + startOffset + sequenceStartIndex,
								2,
								"Invalid escape sequence; expected \\N{<name>}");
						break;
					}
					
					int closeCurlyIndex = raw.indexOf('}', i);
					
					if (closeCurlyIndex == -1) {
						problems.addError(
								token.getLine(),
								token.getCharPositionInLine() + startOffset + sequenceStartIndex,
								raw.length() - sequenceStartIndex - 1,
								"Incomplete escape sequence; expected \\N{<name>}");
						break;
					}
					
					if (closeCurlyIndex == sequenceStartIndex + 3) {
						problems.addError(
								token.getLine(),
								token.getCharPositionInLine() + startOffset + sequenceStartIndex,
								4,
								"Incomplete escape sequence; expected \\N{<name>}");
						break;
					}
					
					i = closeCurlyIndex;
					
					try {
						builder.append(Character.toString(Character.codePointOf(raw.substring(sequenceStartIndex + 3, closeCurlyIndex))));
					} catch (IllegalArgumentException e) {
						problems.addError(
								token.getLine(),
								token.getCharPositionInLine() + startOffset + sequenceStartIndex + 3,
								closeCurlyIndex - sequenceStartIndex - 3,
								"Unknown character");
					}
				}
				default -> {
					problems.addError(
							token.getLine(),
							token.getCharPositionInLine() + startOffset + sequenceStartIndex,
							2,
							"Invalid escape sequence");
				}
			}
		}
		
		return builder.toString();
	}
	
}
