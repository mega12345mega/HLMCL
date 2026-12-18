package com.luneruniverse.minecraft.hlmcl.types;

public class AnyType implements Type {
	
	public static final AnyType INSTANCE = new AnyType();
	
	private AnyType() {}
	
	@Override
	public String getTypeString() {
		return "any";
	}
	
	@Override
	public boolean isAny() {
		return true;
	}
	
	@Override
	public PrimitiveType asPrimitive() {
		throw new AssertionError();
	}
	
	@Override
	public boolean isSuperSetOf(Type type) {
		return true;
	}
	
	@Override
	public Type getCommonParent(Type type) {
		return INSTANCE;
	}
	
}
