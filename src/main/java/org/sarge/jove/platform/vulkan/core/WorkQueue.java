package org.sarge.jove.platform.vulkan.core;

import static java.util.Objects.requireNonNull;
import static org.sarge.jove.util.Validation.requireOneOrMore;

import java.util.*;

import org.sarge.jove.common.*;
import org.sarge.jove.platform.vulkan.*;

/**
 * A <i>work queue</i> is used to submit tasks to the hardware.
 * @see Work
 * @author Sarge
 */
public record WorkQueue(Handle handle, Family family) implements NativeObject {
	/**
	 * A <i>queue family</i> specifies the properties of a group of work queues.
	 */
	public record Family(int index, int count, Set<VkQueueFlags> flags) {
		/**
		 * Ignored queue family.
		 */
		public static final Family IGNORED = new Family(-1, 1, Set.of());

		/**
		 * Constructor.
		 * @param index		Family index
		 * @param count		Number of queues in this family
		 * @param flags		Queue flags
		 */
		public Family {
			requireOneOrMore(count);
			flags = Set.copyOf(flags);
		}
	}

	/**
	 * Constructor.
	 * @param handle	Handle
	 * @param family	Family that this queue belongs to
	 */
	public WorkQueue {
		requireNonNull(handle);
		requireNonNull(family);
	}

	/**
	 * Submits work for execution to this queue.
	 * @param work		Work batch
	 * @param fence		Optional fence signalled once <b>all</b> submitted buffers have been executed
	 * @throws NoSuchElementException if the batch is empty
	 * @throws IllegalStateException unless <b>all</b> batches submit to the family of this queue
	 */
	public void submit(List<Work> work, Fence fence) {
		// Check all work submits to this queue family
		if(!matches(work)) {
    		throw new IllegalStateException("Expected all command buffers to submit to this queue family: " + this);
		}

		// Build submission descriptors
		final VkSubmitInfo[] submissions = work
				.stream()
				.map(Work::submission)
				.toArray(VkSubmitInfo[]::new);

		// Submit work
		final Command.Pool pool = work.getFirst().pool();
		final Command.CommandLibrary library = pool.device().library();
		library.vkQueueSubmit(pool.queue(), submissions.length, submissions, fence);
	}

	/**
	 * @return Whether all the given work submits to this queue family
	 */
	private boolean matches(List<Work> work) {
		return work
				.stream()
				.map(Work::pool)
				.map(Command.Pool::queue)
				.map(WorkQueue::family)
				.allMatch(this.family::equals);
	}
}
