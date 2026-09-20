package com.luneruniverse.minecraft.hlmcl.state;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class LocalVarBranch implements Branch<LocalVarBranch> {
	
	private final LocalVarBranch parent;
	private final LocalVarBranch branchMerge;
	private final BranchType branchType;
	private final Map<String, LocalVar> localVars;
	private final Map<String, Tag<?>> values;
	
	private LocalVarBranch(LocalVarBranch parent, LocalVarBranch branchMerge, BranchType branchType) {
		this.parent = parent;
		this.branchMerge = branchMerge;
		this.branchType = branchType;
		this.localVars = new HashMap<>();
		this.values = new HashMap<>();
	}
	public LocalVarBranch() {
		this(null, null, null);
	}
	
	@Override
	public LocalVarBranch getParent() {
		return parent;
	}
	
	@Override
	public LocalVarBranch getBranchMerge() {
		return branchMerge;
	}
	
	@Override
	public BranchType getBranchType() {
		return branchType;
	}
	
	public void add(String name, ParserRuleContext declarationCtx, Type type, Tag<?> value) {
		if (has(name))
			throw new IllegalArgumentException("Variable already exists: " + name);
		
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
		
		if (branchMerge != null && branchMerge.has(name)) {
			switch (branchType) {
				case WILL_EXECUTE -> branchMerge.setValue(name, value);
				case MAY_EXECUTE, MAY_LOOP -> branchMerge.setValue(name, null);
				case WONT_EXECUTE -> {}
			}
		}
	}
	
	public void setValuesToNull() {
		getAll().forEach(name -> values.put(name, null));
		
		if (branchMerge != null) {
			switch (branchType) {
				case WILL_EXECUTE, MAY_EXECUTE, MAY_LOOP -> branchMerge.setValuesToNull();
				case WONT_EXECUTE -> {}
			}
		}
	}
	
	public Tag<?> getValue(String name) {
		if (values.containsKey(name))
			return values.get(name);
		if (parent == null)
			throw new IllegalArgumentException("Variable doesn't exist");
		if (branchMerge == null || branchMerge.getParent() != parent)
			return parent.getValue(name);
		return switch (branchType) {
			case WILL_EXECUTE, MAY_EXECUTE, WONT_EXECUTE -> parent.getValue(name);
			case MAY_LOOP -> null;
		};
	}
	
	public boolean hasValue(String name) {
		return getValue(name) != null;
	}
	
	@Override
	public LocalVarBranch next() {
		return new LocalVarBranch(this, branchMerge, branchType);
	}
	
	@Override
	public Branches<LocalVarBranch> branch(BranchType type) {
		LocalVarBranch merge = next();
		LocalVarBranch branch = new LocalVarBranch(this, merge, type);
		return new Branches<>(branch, merge);
	}
	
}
