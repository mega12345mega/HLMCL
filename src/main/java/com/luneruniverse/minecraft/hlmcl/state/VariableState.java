package com.luneruniverse.minecraft.hlmcl.state;

import com.luneruniverse.minecraft.hlmcl.nbt.Tag;

public class VariableState implements UpdatableState<VariableState, VariableUpdate> {
	
	private final UpdateList<VariableUpdate> updates;
	
	private VariableState(UpdateList<VariableUpdate> updates) {
		this.updates = updates;
	}
	public VariableState() {
		this(new UpdateList<>());
	}
	
	public VariableState add(Variable variable, Tag value) {
		String name = variable.getName();
		
		if (has(name))
			throw new IllegalArgumentException("Variable already exists: " + name);
		
		return update(new DeclareVariableUpdate(name, variable)).update(new AssignVariableUpdate(name, value));
	}
	
	public Variable get(String name) {
		for (VariableUpdate update : updates.getUpdates().reversed()) {
			if (update instanceof DeclareVariableUpdate declaration) {
				if (declaration.name().equals(name))
					return declaration.variable();
			}
		}
		throw new IllegalArgumentException("Variable doesn't exist");
	}
	
	public boolean has(String name) {
		for (VariableUpdate update : updates.getUpdates().reversed()) {
			if (update instanceof DeclareVariableUpdate declaration) {
				if (declaration.name().equals(name))
					return true;
			}
		}
		return false;
	}
	
	public VariableState setValue(String name, Tag value) {
		if (!has(name))
			throw new IllegalArgumentException("Variable doesn't exist");
		
		return update(new AssignVariableUpdate(name, value));
	}
	
	public VariableState setValuesToNull() {
		VariableState output = this;
		for (VariableUpdate update : updates.getUpdates().reversed()) {
			if (update instanceof DeclareVariableUpdate declaration)
				output = output.update(new AssignVariableUpdate(declaration.name(), null));
		}
		return output;
	}
	
	public Tag getValue(String name) {
		if (!has(name))
			throw new IllegalArgumentException("Variable doesn't exist");
		
		for (VariableUpdate update : updates.getUpdates().reversed()) {
			if (update instanceof AssignVariableUpdate assignment) {
				if (assignment.name().equals(name))
					return assignment.value();
			}
			if (update instanceof MayLoopVariableUpdate)
				break;
		}
		return null;
	}
	
	public boolean hasValue(String name) {
		return getValue(name) != null;
	}
	
	public VariableState mayLoop() {
		return update(new MayLoopVariableUpdate());
	}
	
	@Override
	public VariableState getMergeBase(VariableState branch) {
		return new VariableState(updates.getMergeBase(branch.updates));
	}
	
	@Override
	public VariableState update(VariableUpdate update) {
		return new VariableState(updates.update(update));
	}
	
	@Override
	public VariableState merge(VariableState branch, BranchType branchType) {
		return new VariableState(updates.merge(branch.updates, branchType));
	}
	
}
