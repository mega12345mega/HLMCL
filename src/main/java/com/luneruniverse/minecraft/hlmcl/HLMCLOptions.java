package com.luneruniverse.minecraft.hlmcl;

public record HLMCLOptions(
		String namespace, boolean simplify, boolean hashInternalPaths,
		boolean printTokens, boolean printAntlrTree, boolean printSyntaxTree, boolean printValidTree, boolean printSimplifiedTree) {
	
	public static class Builder {
		
		private String namespace;
		private boolean simplify;
		private boolean hashInternalPaths;
		
		private boolean printTokens;
		private boolean printAntlrTree;
		private boolean printSyntaxTree;
		private boolean printValidTree;
		private boolean printSimplifiedTree;
		
		public Builder() {
			namespace = "default";
			simplify = true;
			
			printTokens = false;
			printAntlrTree = false;
			printSyntaxTree = false;
			printValidTree = false;
			printSimplifiedTree = false;
		}
		
		public Builder withNamespace(String namespace) {
			this.namespace = namespace;
			return this;
		}
		
		public Builder withSimplify(boolean simplify) {
			this.simplify = simplify;
			return this;
		}
		
		public Builder withHashInternalPaths(boolean hashInternalPaths) {
			this.hashInternalPaths = hashInternalPaths;
			return this;
		}
		
		public Builder withPrintTokens(boolean printTokens) {
			this.printTokens = printTokens;
			return this;
		}
		
		public Builder withPrintAntlrTree(boolean printAntlrTree) {
			this.printAntlrTree = printAntlrTree;
			return this;
		}
		
		public Builder withPrintSyntaxTree(boolean printSyntaxTree) {
			this.printSyntaxTree = printSyntaxTree;
			return this;
		}
		
		public Builder withPrintValidTree(boolean printValidTree) {
			this.printValidTree = printValidTree;
			return this;
		}
		
		public Builder withPrintSimplifiedTree(boolean printSimplifiedTree) {
			this.printSimplifiedTree = printSimplifiedTree;
			return this;
		}
		
		public HLMCLOptions build() {
			return new HLMCLOptions(
					namespace, simplify, hashInternalPaths,
					printTokens, printAntlrTree, printSyntaxTree, printValidTree, printSimplifiedTree);
		}
		
	}
	
	public static Builder builder() {
		return new Builder();
	}
	
}
