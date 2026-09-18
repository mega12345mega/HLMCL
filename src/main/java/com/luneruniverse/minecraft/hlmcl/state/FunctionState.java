package com.luneruniverse.minecraft.hlmcl.state;

public class FunctionState implements BranchableState<FunctionState> {
	
	private final LoopType innermostLoopType;
	private final BranchPointer<LocalVarBranch> localVars;
	
	private FunctionState(LoopType innermostLoopType, BranchPointer<LocalVarBranch> localVars) {
		this.innermostLoopType = innermostLoopType;
		this.localVars = localVars;
	}
	public FunctionState() {
		this(LoopType.NONE, new BranchPointer<>(new LocalVarBranch()));
	}
	
	public LoopType getInnermostLoopType() {
		return innermostLoopType;
	}
	
	public LocalVarBranch getLocalVars() {
		return localVars.get();
	}
	
	public FunctionState withInnermostLoopType(LoopType innermostLoopType) {
		return new FunctionState(innermostLoopType, localVars);
	}
	
	@Override
	public FunctionState copy() {
		return new FunctionState(innermostLoopType, localVars.copy());
	}
	
	@Override
	public void next() {
		localVars.next();
	}
	
	@Override
	public FunctionState copyAndBranch(BranchType type) {
		return new FunctionState(innermostLoopType, localVars.copyAndBranch(type));
	}
	
}
