package com.luneruniverse.minecraft.hlmcl.state;

public enum BranchType {
	WILL_EXECUTE,
	MAY_EXECUTE,
	MAY_LOOP,
	WONT_EXECUTE;
	
	public BranchType invert() {
		return switch (this) {
			case WILL_EXECUTE -> WONT_EXECUTE;
			case MAY_EXECUTE -> MAY_EXECUTE;
			case MAY_LOOP -> MAY_LOOP;
			case WONT_EXECUTE -> WILL_EXECUTE;
		};
	}
}
