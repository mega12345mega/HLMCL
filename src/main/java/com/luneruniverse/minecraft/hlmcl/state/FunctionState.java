package com.luneruniverse.minecraft.hlmcl.state;

import java.util.function.UnaryOperator;

import com.luneruniverse.minecraft.hlmcl.globals.FunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;

public class FunctionState implements UpdatableState<FunctionState, FunctionUpdate> {
	
	private final GlobalList globals;
	private final FunctionGlobal global;
	private final UpdateList<FunctionUpdate> updates;
	private final VariableState variables;
	
	private FunctionState(GlobalList globals, FunctionGlobal global, UpdateList<FunctionUpdate> updates, VariableState variables) {
		this.globals = globals;
		this.global = global;
		this.updates = updates;
		this.variables = variables;
	}
	public FunctionState(GlobalList globals, FunctionGlobal global) {
		this(globals, global, new UpdateList<>(), new VariableState());
	}
	
	public GlobalList getGlobals() {
		return globals;
	}
	
	public FunctionGlobal getGlobal() {
		return global;
	}
	
	public FunctionState setLoopType(LoopType loopType) {
		return update(new LoopTypeFunctionUpdate(loopType));
	}
	
	public LoopType getLoopType() {
		for (FunctionUpdate update : updates.getUpdates().reversed()) {
			if (update instanceof LoopTypeFunctionUpdate loopType)
				return loopType.loopType();
		}
		return LoopType.NONE;
	}
	
	public FunctionState setStringQuoteType(boolean singleQuoted) {
		return update(new StringQuoteTypeFunctionUpdate(singleQuoted));
	}
	
	public boolean isStringSingleQuoted() {
		for (FunctionUpdate update : updates.getUpdates().reversed()) {
			if (update instanceof StringQuoteTypeFunctionUpdate stringQuoteType)
				return stringQuoteType.singleQuoted();
		}
		return false;
	}
	
	public FunctionState updateVariables(UnaryOperator<VariableState> updater) {
		return new FunctionState(globals, global, updates, updater.apply(variables));
	}
	
	public VariableState getVariables() {
		return variables;
	}
	
	@Override
	public FunctionState getMergeBase(FunctionState branch) {
		return new FunctionState(globals, global, updates.getMergeBase(branch.updates), variables.getMergeBase(branch.variables));
	}
	
	@Override
	public FunctionState update(FunctionUpdate update) {
		return new FunctionState(globals, global, updates.update(update), variables);
	}
	
	@Override
	public FunctionState merge(FunctionState branch, BranchType branchType) {
		return new FunctionState(globals, global, updates.merge(branch.updates, branchType), variables.merge(branch.variables, branchType));
	}
	
}
