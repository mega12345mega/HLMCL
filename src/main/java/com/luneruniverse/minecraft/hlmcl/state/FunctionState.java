package com.luneruniverse.minecraft.hlmcl.state;

public class FunctionState implements State<FunctionState> {
	
	private final LocalVarState localVars;
	
	private FunctionState(LocalVarState localVars) {
		this.localVars = localVars;
	}
	public FunctionState() {
		this(new LocalVarState());
	}
	
	public LocalVarState getLocalVars() {
		return localVars;
	}
	
	@Override
	public FunctionState copy() {
		return new FunctionState(localVars.copy());
	}
	
	@Override
	public FunctionState branch(BranchType type) {
		return new FunctionState(localVars.branch(type));
	}
	
}
