package com.luneruniverse.minecraft.hlmcl.state;

import java.util.Optional;

public record StringQuoteTypeFunctionUpdate(boolean singleQuoted) implements FunctionUpdate {
	
	@Override
	public Optional<FunctionUpdate> merge(BranchType branchType) {
		return Optional.empty();
	}
	
}
