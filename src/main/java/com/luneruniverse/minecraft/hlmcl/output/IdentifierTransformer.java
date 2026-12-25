package com.luneruniverse.minecraft.hlmcl.output;

import com.luneruniverse.minecraft.hlmcl.Identifier;
import com.luneruniverse.minecraft.hlmcl.Util;

public class IdentifierTransformer {
	
	private final boolean hash;
	
	public IdentifierTransformer(boolean hash) {
		this.hash = hash;
	}
	
	public String transform(String path, boolean hash) {
		path = path.replaceAll("[A-Z]", "-$0").toLowerCase();
		
		if (hash && this.hash)
			path = "internal/" + Util.md5(path);
		
		return path;
	}
	
	public Identifier transform(Identifier id, boolean hash) {
		return new Identifier(id.namespace(), transform(id.path(), hash));
	}
	
}
