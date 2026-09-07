package com.luneruniverse.minecraft.hlmcl;

import java.io.IOException;

import net.querz.nbt.io.SNBTUtil;
import net.querz.nbt.tag.NumberTag;
import net.querz.nbt.tag.Tag;

public class Util {
	
	public static boolean asBoolean(Tag<?> tag) {
		return ((NumberTag<?>) tag).asInt() != 0;
	}
	
	public static String toSNBT(Tag<?> tag) {
		try {
			return SNBTUtil.toSNBT(tag);
		} catch (IOException e) {
			throw new RuntimeException("SNBT writer had an internal error", e);
		}
	}
	
}
