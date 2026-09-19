package com.luneruniverse.minecraft.hlmcl.state;

import java.util.ArrayList;
import java.util.List;

public interface Branch<T extends Branch<T>> extends Comparable<Branch<T>> {
	public record Branches<T extends Branch<T>>(T branch, T merge) {}
	
	public T getParent();
	public T getBranchMerge();
	public BranchType getBranchType();
	public T next();
	public Branches<T> branch(BranchType type);
	
	@Override
	public default int compareTo(Branch<T> other) {
		if (this == other)
			return 0;
		
		List<Branch<T>> thisHistory = new ArrayList<>();
		List<Branch<T>> otherHistory = new ArrayList<>();
		Branch<T> lastCommonAncestor = null;
		
		thisHistory.add(this);
		otherHistory.add(other);
		
		while (thisHistory.getLast() != null && otherHistory.getLast() != null) {
			thisHistory.add(thisHistory.getLast().getParent());
			otherHistory.add(otherHistory.getLast().getParent());
			
			if (otherHistory.contains(thisHistory.getLast())) {
				lastCommonAncestor = thisHistory.getLast();
				break;
			}
			
			if (thisHistory.contains(otherHistory.getLast())) {
				lastCommonAncestor = otherHistory.getLast();
				break;
			}
		}
		
		if (lastCommonAncestor == null) {
			while (thisHistory.getLast() != null) {
				thisHistory.add(thisHistory.getLast().getParent());
				
				if (otherHistory.contains(thisHistory.getLast())) {
					lastCommonAncestor = thisHistory.getLast();
					break;
				}
			}
			
			if (lastCommonAncestor == null) {
				while (otherHistory.getLast() != null) {
					otherHistory.add(otherHistory.getLast().getParent());
					
					if (thisHistory.contains(otherHistory.getLast())) {
						lastCommonAncestor = otherHistory.getLast();
						break;
					}
				}
			}
		}
		
		if (lastCommonAncestor == null)
			throw new IllegalArgumentException("Unrelated branches");
		if (this == lastCommonAncestor)
			return -1;
		if (other == lastCommonAncestor)
			return 1;
		
		boolean thisBranchedOff = (thisHistory.get(thisHistory.indexOf(lastCommonAncestor) - 1).getBranchMerge().getParent() == lastCommonAncestor);
		boolean otherBranchedOff = (otherHistory.get(otherHistory.indexOf(lastCommonAncestor) - 1).getBranchMerge().getParent() == lastCommonAncestor);
		
		if (thisBranchedOff == otherBranchedOff)
			throw new IllegalArgumentException("Illegal tree configuration");
		
		return thisBranchedOff ? -1 : 1;
	}
}
