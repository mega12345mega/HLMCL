package com.luneruniverse.minecraft.hlmcl;

import net.querz.nbt.tag.NumberTag;
import net.querz.nbt.tag.Tag;

public class Util {
	
	public static boolean asBoolean(Tag<?> tag) {
		return ((NumberTag<?>) tag).asInt() != 0;
	}
	
}
