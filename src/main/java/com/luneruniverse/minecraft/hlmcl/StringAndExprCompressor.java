package com.luneruniverse.minecraft.hlmcl;

import java.util.ArrayList;
import java.util.List;

import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidExprNode;
import com.luneruniverse.minecraft.hlmcl.nodes.valid.ValidSideEffectExprNode;

public class StringAndExprCompressor {
	
	public interface Consumer {
		public void accept(String string, List<? extends ValidSideEffectExprNode<?>> sideEffects, ValidExprNode<?> expr);
	}
	
	private final List<Object> list;
	
	public StringAndExprCompressor() {
		list = new ArrayList<>();
	}
	
	public void appendString(String string) {
		if (!list.isEmpty() && list.getLast() instanceof String)
			list.addLast(list.removeLast() + string);
		else
			list.addLast(string);
	}
	
	public void appendSideEffects(List<? extends ValidSideEffectExprNode<?>> sideEffects) {
		if (!list.isEmpty() && list.getLast() instanceof String)
			list.add(list.size() - 1, sideEffects);
		else
			list.add(sideEffects);
	}
	
	public void appendExpr(ValidExprNode<?> expr) {
		list.addLast(expr);
	}
	
	public boolean isEmpty() {
		return list.isEmpty();
	}
	
	@SuppressWarnings("unchecked")
	public void forEach(Consumer consumer) {
		for (Object element : list) {
			if (element instanceof String)
				consumer.accept((String) element, null, null);
			else if (element instanceof ValidExprNode<?>)
				consumer.accept(null, null, (ValidExprNode<?>) element);
			else
				consumer.accept(null, (List<? extends ValidSideEffectExprNode<?>>) element, null);
		}
	}
	
}
