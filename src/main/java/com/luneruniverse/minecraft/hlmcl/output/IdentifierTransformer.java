package com.luneruniverse.minecraft.hlmcl.output;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import com.luneruniverse.minecraft.hlmcl.Identifier;

public class IdentifierTransformer {
	
	private static final MessageDigest MD5;
	static {
		try {
			MD5 = MessageDigest.getInstance("MD5");
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("Failed to find MD5 hash algorithm", e);
		}
	}
	private static final HexFormat HEX = HexFormat.of();
	
	private final boolean hash;
	
	public IdentifierTransformer(boolean hash) {
		this.hash = hash;
	}
	
	public String transform(String path, boolean hash) {
		path = path.replaceAll("[A-Z]", "-$0").toLowerCase();
		
		if (hash && this.hash)
			path = "internal/" + HEX.formatHex(MD5.digest(path.getBytes(StandardCharsets.UTF_8)));
		
		return path;
	}
	
	public Identifier transform(Identifier id, boolean hash) {
		return new Identifier(id.namespace(), transform(id.path(), hash));
	}
	
}
