package com.luneruniverse.minecraft.hlmcl.state;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class LocalVarBranch implements Branch<LocalVarBranch> {
	
	private final LocalVarBranch parent;
	private final BranchType branchType;
	private final Map<String, LocalVar> localVars;
	private final Map<String, Tag<?>> values;
	
	private LocalVarBranch(LocalVarBranch parent, BranchType branchType) {
		this.parent = parent;
		this.branchType = branchType;
		this.localVars = new HashMap<>();
		this.values = new HashMap<>();
	}
	public LocalVarBranch() {
		this(null, null);
	}
	
	public void add(String name, ParserRuleContext declarationCtx, Type type, Tag<?> value) {
		if (has(name))
			throw new IllegalArgumentException("Variable already exists");
		
		localVars.put(name, new LocalVar(declarationCtx, type));
		values.put(name, value);
	}
	
	public LocalVar get(String name) {
		LocalVar localVar = localVars.get(name);
		if (localVar != null)
			return localVar;
		if (parent == null)
			throw new IllegalArgumentException("Variable doesn't exist");
		return parent.get(name);
	}
	
	public Stream<String> getAll() {
		Stream<String> names = localVars.keySet().stream();
		if (parent != null)
			return Stream.concat(parent.getAll(), names);
		return names;
	}
	
	public boolean has(String name) {
		return localVars.containsKey(name) || parent != null && parent.has(name);
	}
	
	public void setValue(String name, Tag<?> value) {
		if (!has(name))
			throw new IllegalArgumentException("Variable doesn't exist");
		
		values.put(name, value);
		
		if (parent != null && !localVars.containsKey(name)) {
			switch (branchType) {
				case WILL_EXECUTE -> parent.setValue(name, value);
				case MAY_EXECUTE, MAY_LOOP -> parent.setValue(name, null);
				case WONT_EXECUTE -> {}
			}
		}
	}
	
	public void setValuesToNull() {
		getAll().forEach(name -> values.put(name, null));
		
		if (parent != null) {
			switch (branchType) {
				case WILL_EXECUTE, MAY_EXECUTE, MAY_LOOP -> parent.setValuesToNull();
				case WONT_EXECUTE -> {}
			}
		}
	}
	
	public Tag<?> getValue(String name) {
		if (values.containsKey(name))
			return values.get(name);
		if (parent == null)
			throw new IllegalArgumentException("Variable doesn't exist");
		return switch (branchType) {
			case WILL_EXECUTE, MAY_EXECUTE, WONT_EXECUTE -> parent.getValue(name);
			case MAY_LOOP -> null;
		};
	}
	
	public boolean hasValue(String name) {
		return getValue(name) != null;
	}
	
	@Override
	public LocalVarBranch copy() {
		LocalVarBranch copy = new LocalVarBranch(parent, branchType);
		copy.localVars.putAll(localVars);
		copy.values.putAll(values);
		return copy;
	}
	
	@Override
	public LocalVarBranch branch(BranchType type) {
		return new LocalVarBranch(this, type);
	}
	
}
