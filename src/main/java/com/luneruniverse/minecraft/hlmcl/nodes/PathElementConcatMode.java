package com.luneruniverse.minecraft.hlmcl.nodes;

public enum PathElementConcatMode {
	NORMAL,
	RAW_WITH_PERIOD,
	RAW_WITHOUT_PERIOD;
	
	public static PathElementConcatMode of(boolean raw, boolean period) {
		if (!raw)
			return NORMAL;
		if (period)
			return RAW_WITH_PERIOD;
		return RAW_WITHOUT_PERIOD;
	}
}
