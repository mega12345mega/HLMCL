package com.luneruniverse.minecraft.hlmcl;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nbt.ByteTag;
import com.luneruniverse.minecraft.hlmcl.nbt.CompoundTag;
import com.luneruniverse.minecraft.hlmcl.nbt.DoubleTag;
import com.luneruniverse.minecraft.hlmcl.nbt.FloatTag;
import com.luneruniverse.minecraft.hlmcl.nbt.IntTag;
import com.luneruniverse.minecraft.hlmcl.nbt.ListTag;
import com.luneruniverse.minecraft.hlmcl.nbt.LongTag;
import com.luneruniverse.minecraft.hlmcl.nbt.SNBTForm;
import com.luneruniverse.minecraft.hlmcl.nbt.ShortTag;
import com.luneruniverse.minecraft.hlmcl.nbt.StringTag;
import com.luneruniverse.minecraft.hlmcl.nbt.Tag;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.expr.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.types.Type;

public class Util {
	
	public interface IOFunction<I, O> {
		public O apply(I input) throws IOException;
	}
	
	private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#", DecimalFormatSymbols.getInstance(Locale.ROOT));
	static {
		DECIMAL_FORMAT.setMaximumFractionDigits(15);
	}
	public static String toMacroString(Tag tag) {
		return switch (tag) {
			case ByteTag byteTag -> String.valueOf(byteTag.getValue());
			case ShortTag shortTag -> String.valueOf(shortTag.getValue());
			case IntTag intTag -> String.valueOf(intTag.getValue());
			case LongTag longTag -> String.valueOf(longTag.getValue());
			case FloatTag floatTag -> DECIMAL_FORMAT.format(floatTag.getValue());
			case DoubleTag doubleTag -> DECIMAL_FORMAT.format(doubleTag.getValue());
			case StringTag stringTag -> stringTag.getValue();
			
			// These can only be safely used in a macro if they are going to be interpreted as NBT
			// Thus minimization will not affect the result
			case ListTag listTag -> listTag.toString(SNBTForm.MINIMIZED);
			case CompoundTag compoundTag -> compoundTag.toString(SNBTForm.MINIMIZED);
			
			default -> tag.toString();
		};
	}
	public static String toUnsafeMacroString(Tag tag) {
		if (tag instanceof ListTag || tag instanceof CompoundTag)
			return tag.toString();
		return toMacroString(tag);
	}
	
	public static String castToString(Type type, Tag tag) {
		if (type.isAny() || type.asPrimitive().isComplex())
			return tag.toString(SNBTForm.TEXT);
		return Util.toMacroString(tag);
	}
	public static String castConstantToString(ValidExprNode<?> expr) {
		return castToString(expr.getType(), expr.getConstant());
	}
	
	public static <T> T processResourceFolder(String folder, IOFunction<Path, T> processor) throws IOException {
		try {
			URI uri = Util.class.getClassLoader().getResource(folder).toURI();
			if (uri.getScheme().equals("jar")) {
				try (FileSystem fileSystem = FileSystems.newFileSystem(uri, new HashMap<>())) {
					return processor.apply(fileSystem.getPath(folder));
				}
			}
			return processor.apply(Paths.get(uri));
		} catch (URISyntaxException e) {
			throw new IOException("Failed to find resource folder: " + folder, e);
		}
	}
	
	public static List<String> resourceFolderListDeep(String folder) throws IOException {
		return processResourceFolder(folder, resources -> {
			List<String> resourceNames = new ArrayList<>();
			Files.walkFileTree(resources, new SimpleFileVisitor<Path>() {
				@Override
				public FileVisitResult visitFile(Path resource, BasicFileAttributes attrs) throws IOException {
					resourceNames.add(resources.relativize(resource).toString());
					return FileVisitResult.CONTINUE;
				}
			});
			return resourceNames;
		});
	}
	
	@SafeVarargs
	public static <E extends Enum<E>> EnumSet<E> enumSetOf(Class<E> clazz, E... entries) {
		EnumSet<E> output = EnumSet.noneOf(clazz);
		for (E entry : entries)
			output.add(entry);
		return output;
	}
	
	public static <E extends Enum<E>> EnumSet<E> union(EnumSet<E> a, EnumSet<E> b) {
		EnumSet<E> output = a.clone();
		output.addAll(b);
		return output;
	}
	
	public static <E extends Enum<E>> EnumSet<E> subtract(EnumSet<E> a, EnumSet<E> b) {
		EnumSet<E> output = a.clone();
		output.removeAll(b);
		return output;
	}
	
	public static Optional<Boolean> getBoolExprConstant(ValidExprNode<?> expr) {
		if (expr.isConstant())
			return Optional.of(expr.getConstant().asByteTag().asBoolean());
		return Optional.empty();
	}
	
	public static String pathToString(Path path) {
		if (path.getFileSystem().getSeparator().equals("/"))
			return path.toString();
		return path.toString().replace(path.getFileSystem().getSeparator(), "/");
	}
	
	private static final MessageDigest MD5;
	static {
		try {
			MD5 = MessageDigest.getInstance("MD5");
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException("Failed to find MD5 hash algorithm", e);
		}
	}
	private static final HexFormat HEX = HexFormat.of();
	public static byte[] md5(byte[] bytes) {
		return MD5.digest(bytes);
	}
	public static String md5(String str) {
		return HEX.formatHex(md5(str.getBytes(StandardCharsets.UTF_8)));
	}
	
}
