package com.luneruniverse.minecraft.hlmcl.state;

import java.util.Optional;

public record MayLoopVariableUpdate() implements VariableUpdate {
	
	@Override
	public Optional<VariableUpdate> merge(BranchType branchType) {
		return Optional.empty();
	}
	
}
