package com.luneruniverse.minecraft.hlmcl.state;

import com.luneruniverse.minecraft.hlmcl.globals.FunctionGlobal;
import com.luneruniverse.minecraft.hlmcl.globals.GlobalList;

public class FunctionState implements BranchableState<FunctionState> {
	
	private final GlobalList globals;
	private final FunctionGlobal global;
	private final LoopType innermostLoopType;
	private final BranchPointer<LocalVarBranch> localVars;
	
	private FunctionState(GlobalList globals, FunctionGlobal global, LoopType innermostLoopType, BranchPointer<LocalVarBranch> localVars) {
		this.globals = globals;
		this.global = global;
		this.innermostLoopType = innermostLoopType;
		this.localVars = localVars;
	}
	public FunctionState(GlobalList globals, FunctionGlobal global) {
		this(globals, global, LoopType.NONE, new BranchPointer<>(new LocalVarBranch()));
	}
	
	public GlobalList getGlobals() {
		return globals;
	}
	
	public FunctionGlobal getGlobal() {
		return global;
	}
	
	public LoopType getInnermostLoopType() {
		return innermostLoopType;
	}
	
	public LocalVarBranch getLocalVars() {
		return localVars.get();
	}
	
	public FunctionState withInnermostLoopType(LoopType innermostLoopType) {
		return new FunctionState(globals, global, innermostLoopType, localVars);
	}
	
	@Override
	public FunctionState copy() {
		return new FunctionState(globals, global, innermostLoopType, localVars.copy());
	}
	
	@Override
	public void next() {
		localVars.next();
	}
	
	@Override
	public FunctionState copyAndBranch(BranchType type) {
		return new FunctionState(globals, global, innermostLoopType, localVars.copyAndBranch(type));
	}
	
}
