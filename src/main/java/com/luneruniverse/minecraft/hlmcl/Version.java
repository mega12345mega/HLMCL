package com.luneruniverse.minecraft.hlmcl;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class Version {
	public static final String VERSION;
	public static final String COMMIT_HASH;
	
	static {
		try (InputStream versionStream = Version.class.getClassLoader().getResourceAsStream("version.json");
				Reader versionReader = new InputStreamReader(versionStream)) {
			JsonObject versionJson = new Gson().fromJson(versionReader, JsonObject.class);
			VERSION = versionJson.get("version").getAsString();
			COMMIT_HASH = versionJson.get("commit_hash").getAsString();
		} catch (Exception e) {
			throw new RuntimeException("Failed to read version.json", e);
		}
	}
}
