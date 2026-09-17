package com.luneruniverse.minecraft.hlmcl;

public record HLMCLOptions(String namespace, boolean simplify) {
	
	public static class Builder {
		
		private String namespace;
		private boolean simplify;
		
		public Builder() {
			namespace = "default";
			simplify = true;
		}
		
		public Builder withNamespace(String namespace) {
			this.namespace = namespace;
			return this;
		}
		
		public Builder withSimplify(boolean simplify) {
			this.simplify = simplify;
			return this;
		}
		
		public HLMCLOptions build() {
			return new HLMCLOptions(namespace, simplify);
		}
		
	}
	
	public static Builder builder() {
		return new Builder();
	}
	
}
