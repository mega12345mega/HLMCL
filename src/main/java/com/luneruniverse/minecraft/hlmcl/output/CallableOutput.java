package com.luneruniverse.minecraft.hlmcl.output;

import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;

public interface CallableOutput {
	public String getIdentifier();
	
	public default String getCallString(String... args) {
		StringBuilder builder = new StringBuilder("function ");
		builder.append(getIdentifier());
		
		if (args.length != 0) {
			builder.append(" {");
			
			for (int i = 0; i < args.length; i++) {
				if (i != 0)
					builder.append(',');
				builder.append(i);
				builder.append(':');
				builder.append(StringTag.quoteIfRequired(args[i]));
			}
			
			builder.append('}');
		}
		
		return builder.toString();
	}
}
