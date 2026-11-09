package com.luneruniverse.minecraft.hlmcl.state;

public sealed interface FunctionUpdate extends Update<FunctionUpdate> permits LoopTypeFunctionUpdate, StringQuoteTypeFunctionUpdate {
	
}
