package com.luneruniverse.minecraft.hlmcl.nbt;

public abstract sealed class Tag permits NumberTag, StringTag, CollectionTag {
	
	public NumberTag asNumberTag() {
		return (NumberTag) this;
	}
	
	public ByteTag asByteTag() {
		return (ByteTag) this;
	}
	
	public ShortTag asShortTag() {
		return (ShortTag) this;
	}
	
	public IntTag asIntTag() {
		return (IntTag) this;
	}
	
	public LongTag asLongTag() {
		return (LongTag) this;
	}
	
	public FloatTag asFloatTag() {
		return (FloatTag) this;
	}
	
	public DoubleTag asDoubleTag() {
		return (DoubleTag) this;
	}
	
	public StringTag asStringTag() {
		return (StringTag) this;
	}
	
	public CollectionTag asCollectionTag() {
		return (CollectionTag) this;
	}
	
	public AbstractListTag asAbstractListTag() {
		return (AbstractListTag) this;
	}
	
	public ListTag asListTag() {
		return (ListTag) this;
	}
	
	public ByteArrayTag asByteArrayTag() {
		return (ByteArrayTag) this;
	}
	
	public IntArrayTag asIntArrayTag() {
		return (IntArrayTag) this;
	}
	
	public LongArrayTag asLongArrayTag() {
		return (LongArrayTag) this;
	}
	
	public CompoundTag asCompoundTag() {
		return (CompoundTag) this;
	}
	
	public abstract Tag copy();
	
	@Override
	public abstract int hashCode();
	
	@Override
	public abstract boolean equals(Object obj);
	
	@Override
	public String toString() {
		return toString(SNBTForm.NORMAL);
	}
	public abstract String toString(SNBTForm form);
	
}
