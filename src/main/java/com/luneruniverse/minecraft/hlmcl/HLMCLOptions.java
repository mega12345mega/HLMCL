package com.luneruniverse.minecraft.hlmcl;

public record HLMCLOptions(boolean simplify) {
	
	public static class Builder {
		
		private boolean simplify;
		
		public Builder() {
			simplify = true;
		}
		
		public Builder withSimplify(boolean simplify) {
			this.simplify = simplify;
			return this;
		}
		
		public HLMCLOptions build() {
			return new HLMCLOptions(simplify);
		}
		
	}
	
	public static Builder builder() {
		return new Builder();
	}
	
}
