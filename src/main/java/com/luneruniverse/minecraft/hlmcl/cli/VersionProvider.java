package com.luneruniverse.minecraft.hlmcl.cli;

import com.luneruniverse.minecraft.hlmcl.Version;

import picocli.CommandLine.IVersionProvider;

public class VersionProvider implements IVersionProvider {
	
	@Override
	public String[] getVersion() throws Exception {
		return new String[] {Version.VERSION + "+" + Version.COMMIT_HASH.substring(0, 7)};
	}
	
}
