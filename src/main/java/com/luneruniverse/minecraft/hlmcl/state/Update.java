package com.luneruniverse.minecraft.hlmcl.state;

import java.util.Optional;

public interface Update<U extends Update<U>> {
	public Optional<U> merge(BranchType branchType);
}
