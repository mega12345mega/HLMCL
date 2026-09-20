package com.luneruniverse.minecraft.hlmcl;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;

import io.github.ensgijs.nbt.io.ParseException;
import io.github.ensgijs.nbt.io.TextNbtHelpers;
import io.github.ensgijs.nbt.io.TextNbtParser;
import io.github.ensgijs.nbt.tag.ByteTag;
import io.github.ensgijs.nbt.tag.DoubleTag;
import io.github.ensgijs.nbt.tag.FloatTag;
import io.github.ensgijs.nbt.tag.IntTag;
import io.github.ensgijs.nbt.tag.LongTag;
import io.github.ensgijs.nbt.tag.ShortTag;
import io.github.ensgijs.nbt.tag.StringTag;
import io.github.ensgijs.nbt.tag.Tag;

public class Util {
	
	public interface IOFunction<I, O> {
		public O apply(I input) throws IOException;
	}
	
	public static Tag<?> fromSNBT(String snbt) throws ParseException {
		return new TextNbtParser(snbt).parse();
	}
	
	public static String toSNBT(Tag<?> tag) {
		return TextNbtHelpers.toTextNbt(tag, false, true);
	}
	
	private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#", DecimalFormatSymbols.getInstance(Locale.ROOT));
	static {
		DECIMAL_FORMAT.setMaximumFractionDigits(15);
	}
	public static String toMacroString(Tag<?> tag) {
		return switch (tag) {
			case ByteTag byteTag -> String.valueOf(byteTag.asByte());
			case ShortTag byteTag -> String.valueOf(byteTag.asShort());
			case IntTag byteTag -> String.valueOf(byteTag.asInt());
			case LongTag byteTag -> String.valueOf(byteTag.asLong());
			case FloatTag byteTag -> DECIMAL_FORMAT.format(byteTag.asFloat());
			case DoubleTag byteTag -> DECIMAL_FORMAT.format(byteTag.asDouble());
			case StringTag stringTag -> stringTag.getValue();
			default -> toSNBT(tag);
		};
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
			return Optional.of(((ByteTag) expr.getConstant()).asBoolean());
		return Optional.empty();
	}
	
}
