package com.luneruniverse.minecraft.hlmcl.state;

import java.util.Optional;

public record DeclareVariableUpdate(String name, Variable variable) implements VariableUpdate {
	
	@Override
	public Optional<VariableUpdate> merge(BranchType branchType) {
		return Optional.empty();
	}
	
}
