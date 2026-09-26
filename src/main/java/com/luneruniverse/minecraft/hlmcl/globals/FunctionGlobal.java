package com.luneruniverse.minecraft.hlmcl.globals;

import java.util.List;

import com.luneruniverse.minecraft.hlmcl.Identifier;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class FunctionGlobal extends Global {
	
	public record Param(Type type, String name) {}
	
	private final String name;
	private final boolean entrypoint;
	private final Type returnType;
	private final List<Param> params;
	private final List<Identifier> tags;
	
	public FunctionGlobal(String name, boolean entrypoint, Type returnType, List<Param> params, List<Identifier> tags) {
		if (entrypoint && returnType != null)
			throw new IllegalArgumentException("Entrypoints must be void");
		if (!entrypoint && !tags.isEmpty())
			throw new IllegalArgumentException("Non-entrypoints cannot have tags");
		
		this.name = name;
		this.entrypoint = entrypoint;
		this.returnType = returnType;
		this.params = params;
		this.tags = tags;
	}
	
	@Override
	public String getName() {
		return name;
	}
	
	@Override
	public String toString() {
		return (entrypoint ? "entrypoint" : (returnType == null ? "void" : returnType.getTypeString())) + " " + name +
				"(" + params.stream().map(param -> param.type().getTypeString() + " " + param.name()).reduce(
						(a, b) -> a + ", " + b).orElse("") + ")";
	}
	
	@Override
	public boolean addToList(GlobalList list) {
		if (list.hasFunction(name))
			return false;
		list.addFunction(this);
		return true;
	}
	
	public boolean isEntrypoint() {
		return entrypoint;
	}
	
	public Type getReturnType() {
		return returnType;
	}
	
	public List<Param> getParams() {
		return params;
	}
	
	public List<Identifier> getTags() {
		return tags;
	}
	
}
