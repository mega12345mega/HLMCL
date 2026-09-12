package com.luneruniverse.minecraft.hlmcl;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.BiConsumer;

import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;

public class StringAndExprCompressor {
	
	private final Deque<Object> deque;
	
	public StringAndExprCompressor() {
		deque = new ArrayDeque<>();
	}
	
	public void appendString(String string) {
		if (!deque.isEmpty() && deque.getLast() instanceof String)
			deque.addLast(deque.removeLast() + string);
		else
			deque.addLast(string);
	}
	
	public void appendExpr(ValidExprNode<?> expr) {
		deque.addLast(expr);
	}
	
	public boolean isEmpty() {
		return deque.isEmpty();
	}
	
	public void forEach(BiConsumer<String, ValidExprNode<?>> consumer) {
		for (Object element : deque) {
			if (element instanceof String)
				consumer.accept((String) element, null);
			else
				consumer.accept(null, (ValidExprNode<?>) element);
		}
	}
	
}
