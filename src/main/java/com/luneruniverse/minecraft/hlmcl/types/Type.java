package com.luneruniverse.minecraft.hlmcl.types;

public interface Type {
	public static Type forTypeString(String type) {
		if (type.equals("any"))
			return AnyType.INSTANCE;
		return PrimitiveType.forTypeString(type);
	}
	
	public String getTypeString();
	
	public boolean isAny();
	public PrimitiveType asPrimitive();
	public boolean isSuperSetOf(Type type);
	public Type getCommonParent(Type type);
	
	public default boolean isRelatedTo(Type type) {
		return isSuperSetOf(type) || type.isSuperSetOf(this);
	}
}
