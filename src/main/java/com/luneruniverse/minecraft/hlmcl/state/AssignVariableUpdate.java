package com.luneruniverse.minecraft.hlmcl.state;

import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public record AssignVariableUpdate(String name, Tag value) implements VariableUpdate {
	
	@Override
	public Optional<VariableUpdate> merge(BranchType branchType) {
		return switch (branchType) {
			case WILL_EXECUTE -> Optional.of(this);
			case MAY_EXECUTE -> Optional.of(new AssignVariableUpdate(name, null));
			case WONT_EXECUTE -> Optional.empty();
		};
	}
	
}
