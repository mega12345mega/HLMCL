package com.luneruniverse.minecraft.hlmcl.state;

import java.util.HashMap;
import java.util.Map;
import java.util.NavigableMap;
import java.util.TreeMap;

import org.antlr.v4.runtime.ParserRuleContext;

import com.luneruniverse.minecraft.hlmcl.types.Type;

import io.github.ensgijs.nbt.tag.Tag;

public class LocalVarState {
	
	public static Pointer<LocalVarState> newPointer() {
		Map<String, LocalVar> localVars = new HashMap<>();
		NavigableMap<Integer, Map<String, Tag<?>>> values = new TreeMap<>();
		return new Pointer<>(stateId -> new LocalVarState(localVars, values, stateId));
	}
	
	private final Map<String, LocalVar> localVars;
	private final NavigableMap<Integer, Map<String, Tag<?>>> values;
	private final int stateId;
	
	private LocalVarState(Map<String, LocalVar> localVars, NavigableMap<Integer, Map<String, Tag<?>>> values, int stateId) {
		this.localVars = localVars;
		this.values = values;
		this.stateId = stateId;
	}
	
	public void add(String name, ParserRuleContext declarationCtx, Type type) {
		if (localVars.containsKey(name))
			throw new IllegalArgumentException("Variable already exists");
		
		localVars.put(name, new LocalVar(declarationCtx, type));
	}
	
	public LocalVar get(String name) {
		return localVars.get(name);
	}
	
	public boolean has(String name) {
		return localVars.containsKey(name);
	}
	
	public void setValue(String name, Tag<?> value) {
		values.computeIfAbsent(stateId, key -> new HashMap<>()).put(name, value);
	}
	
	public void setValuesToNull() {
		Map<String, Tag<?>> state = values.computeIfAbsent(stateId, key -> new HashMap<>());
		for (String localVar : localVars.keySet())
			state.put(localVar, null);
	}
	
	public Tag<?> getValue(String name) {
		for (Map<String, Tag<?>> state : values.subMap(0, true, stateId, true).reversed().values()) {
			if (state.containsKey(name))
				return state.get(name);
		}
		return null;
	}
	
	public boolean hasValue(String name) {
		return getValue(name) != null;
	}
	
}
