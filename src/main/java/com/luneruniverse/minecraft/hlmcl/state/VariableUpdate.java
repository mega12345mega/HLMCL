package com.luneruniverse.minecraft.hlmcl.state;

public sealed interface VariableUpdate extends Update<VariableUpdate> permits DeclareVariableUpdate, AssignVariableUpdate, MayLoopVariableUpdate {
	
}
