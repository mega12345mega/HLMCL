package com.luneruniverse.minecraft.hlmcl.state;

import com.luneruniverse.minecraft.hlmcl.types.Type;

public class FunctionState implements BranchableState<FunctionState> {
	
	private final Type returnType;
	private final LoopType innermostLoopType;
	private final BranchPointer<LocalVarBranch> localVars;
	
	private FunctionState(Type returnType, LoopType innermostLoopType, BranchPointer<LocalVarBranch> localVars) {
		this.returnType = returnType;
		this.innermostLoopType = innermostLoopType;
		this.localVars = localVars;
	}
	public FunctionState(Type returnType) {
		this(returnType, LoopType.NONE, new BranchPointer<>(new LocalVarBranch()));
	}
	
	public Type getReturnType() {
		return returnType;
	}
	
	public LoopType getInnermostLoopType() {
		return innermostLoopType;
	}
	
	public LocalVarBranch getLocalVars() {
		return localVars.get();
	}
	
	public FunctionState withInnermostLoopType(LoopType innermostLoopType) {
		return new FunctionState(returnType, innermostLoopType, localVars);
	}
	
	@Override
	public FunctionState copy() {
		return new FunctionState(returnType, innermostLoopType, localVars.copy());
	}
	
	@Override
	public void next() {
		localVars.next();
	}
	
	@Override
	public FunctionState copyAndBranch(BranchType type) {
		return new FunctionState(returnType, innermostLoopType, localVars.copyAndBranch(type));
	}
	
}
