package com.luneruniverse.minecraft.hlmcl.state;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class UpdateList<U extends Update<U>> implements UpdatableState<UpdateList<U>, U> {
	
	private final List<U> updates;
	
	private UpdateList(List<U> updates) {
		this.updates = updates;
	}
	public UpdateList() {
		this(new ArrayList<>());
	}
	
	public List<U> getUpdates() {
		return updates;
	}
	
	@Override
	public UpdateList<U> getMergeBase(UpdateList<U> branch) {
		int i = 0;
		for (; i < updates.size() && i < branch.updates.size(); i++) {
			if (updates.get(i) != branch.updates.get(i))
				break;
		}
		
		return new UpdateList<>(updates.subList(0, i));
	}
	
	@Override
	public UpdateList<U> update(U update) {
		return new UpdateList<>(Stream.concat(updates.stream(), Stream.of(update)).toList());
	}
	
	@Override
	public UpdateList<U> merge(UpdateList<U> branch, BranchType branchType) {
		return new UpdateList<>(Stream.concat(updates.stream(),
				branch.updates.subList(getMergeBase(branch).updates.size(), branch.updates.size()).stream()
				.map(update -> update.merge(branchType)).filter(Optional::isPresent).map(Optional::get)).toList());
	}
	
}
