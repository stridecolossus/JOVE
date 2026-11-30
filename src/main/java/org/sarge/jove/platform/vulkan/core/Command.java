package org.sarge.jove.platform.vulkan.core;

import static java.util.Objects.requireNonNull;
import static org.sarge.jove.platform.vulkan.VkCommandBufferLevel.*;
import static org.sarge.jove.platform.vulkan.core.Command.Buffer.Stage.*;
import static org.sarge.jove.util.Validation.requireOneOrMore;

import java.util.*;

import org.sarge.jove.common.*;
import org.sarge.jove.foreign.*;
import org.sarge.jove.platform.vulkan.*;
import org.sarge.jove.platform.vulkan.core.Command.Buffer.Stage;
import org.sarge.jove.util.BitField;

/**
 * A <i>command</i> defines an operation performed on a work queue.
 * @author Sarge
 */
@FunctionalInterface
public interface Command {
	/**
	 * Records this command to the given buffer.
	 * @param buffer Command buffer
	 */
	void execute(Buffer buffer);

//	/**
//	 * Helper.
//	 * Submits this command to the given pool as a {@link VkCommandBufferUsage#ONE_TIME_SUBMIT} primary command buffer and blocks until completion.
//	 * @param pool Command pool
//	 * @see Work#submit(Command, Pool)
//	 */
//	default void submit(Command.Pool pool) {
//		Work.submit(this, pool);
//	}

	/**
	 * A <i>command buffer</i> records a command sequence.
	 * Buffers are allocated by a {@link Pool}.
	 */
	class Buffer implements NativeObject {
		/**
		 * Buffer recording states.
		 * @see <a href="https://www.khronos.org/registry/vulkan/specs/1.2-extensions/html/vkspec.html#commandbuffers-lifecycle">lifecycle</a>
		 */
		enum Stage {
			INITIAL,
			RECORDING,
			EXECUTABLE,
			INVALID
		}

		private final Handle handle;
		private final Pool pool;
		private final boolean primary;

		private Stage stage = INITIAL;

		/**
		 * Constructor.
		 * @param handle 		Command buffer handle
		 * @param pool			Parent pool
		 * @param primary		Whether this is a primary or secondary buffer
		 */
		Buffer(Handle handle, Pool pool, boolean primary) {
			this.handle = requireNonNull(handle);
			this.pool = requireNonNull(pool);
			this.primary = primary;
		}

		@Override
		public Handle handle() {
			return handle;
		}

		/**
		 * @return Parent command pool
		 */
		public Pool pool() {
			return pool;
		}

		/**
		 * @return Whether this is a primary or secondary buffer
		 */
		public boolean isPrimary() {
			return primary;
		}

		/**
		 * @return Recording stage of this buffer
		 */
		Stage stage() {
			return stage;
		}

		/**
		 * @return Whether this buffer is ready for submission
		 */
		public boolean isReady() {
			return stage == EXECUTABLE;
		}

		/**
		 * Validates the state of this buffer.
		 * @param expected Expected state
		 * @throws IllegalStateException if this buffer is not in the expected state
		 */
		private void check(Stage expected) {
			if(stage != expected) {
				throw new IllegalStateException(String.format("Invalid buffer state: expected=%s actual=%s", expected, stage));
			}
		}

		/**
		 * Transitions to the given stage.
		 * @stage Next stage
		 */
		protected void transition(Stage stage) {
			this.stage = requireNonNull(stage);
		}

		/**
		 * Starts recording this primary buffer.
		 * @param flags Usage flags
		 * @see #begin(VkCommandBufferInheritanceInfo, Set)
		 * @throws IllegalStateException if this buffer is not ready for recording
		 */
		public Buffer begin(VkCommandBufferUsageFlags... flags) {
			return begin(null, Set.of(flags));
		}

		/**
		 * Starts recording this buffer.
		 * @param inheritance		Inheritance descriptor
		 * @param flags				Usage flags
		 * @throws IllegalArgumentException if {@link #inheritance} is provided for a primary buffer
		 * @throws IllegalStateException if this buffer is not ready for recording
		 */
		protected Buffer begin(VkCommandBufferInheritanceInfo inheritance, Set<VkCommandBufferUsageFlags> flags) {
			// Check buffer can be recorded
			check(INITIAL);

			// Check inheritance descriptor is only provided for secondary buffers
			if(primary ^ Objects.isNull(inheritance)) {
				throw new IllegalArgumentException("Mismatched inheritance descriptor: " + this);
			}

			// Init descriptor
			final var info = new VkCommandBufferBeginInfo();
			info.sType = VkStructureType.COMMAND_BUFFER_BEGIN_INFO;
			info.flags = new BitField<>(flags);
			info.pInheritanceInfo = inheritance;

			// Start buffer recording
			pool.library.vkBeginCommandBuffer(this, info);
			transition(RECORDING);

			return this;
		}

		/**
		 * Records a command to this buffer.
		 * @param command Command
		 * @throws IllegalStateException if this buffer is not recording
		 */
		public Buffer add(Command command) {
			check(RECORDING);
			command.execute(this);
			return this;
		}

		/**
		 * Records secondary command buffers to this buffer.
		 * TODO - can this ONLY be done on a primary buffer?
		 * @param buffers Secondary command buffers
		 * @throws IllegalStateException if this buffer is not recording
		 * @throws IllegalArgumentException if any of {@link #buffers} is not a secondary buffer or is not ready for execution
		 */
		public void add(List<Buffer> buffers) {
			// Validate secondary buffers can be executed
			for(var buffer : buffers) {
				if(buffer.isPrimary()) {
					throw new IllegalArgumentException("Not a secondary buffer: " + buffer);
				}
    			buffer.check(EXECUTABLE);
    		}

			// Record secondary buffers
			check(RECORDING);
			final Buffer[] array = buffers.toArray(Buffer[]::new);
    		pool.library.vkCmdExecuteCommands(this, array.length, array);
    	}

		/**
		 * Ends recording.
		 * @throws IllegalStateException if this buffer is not recording
		 */
		public Buffer end() {
			check(RECORDING);
			pool.library.vkEndCommandBuffer(Buffer.this);
			transition(EXECUTABLE);
			return this;
		}

		/**
		 * Resets this command buffer.
		 * @param flags Reset flags
		 * @throws IllegalStateException if this buffer has not been recorded
		 */
		public void reset(VkCommandBufferResetFlags... flags) {
			check(EXECUTABLE);
			// TODO - check pool has flag
			final BitField<VkCommandBufferResetFlags> mask = new BitField<>(flags);
			pool.library.vkResetCommandBuffer(this, mask);
			transition(INITIAL);
		}
		// TODO - should allocated buffers be invalidated? (ditto free)

		/**
		 * Releases this buffer back to the pool.
		 * @see CommandPool#free(Collection)
		 */
		public void free() {
			pool.free(Set.of(this));
			transition(INVALID);
		}

		@Override
		public int hashCode() {
			return handle.hashCode();
		}

		@Override
		public boolean equals(Object obj) {
			return
					(obj == this) ||
					(obj instanceof Buffer that) &&
					this.handle.equals(that.handle);
		}

		@Override
		public String toString() {
			return String.format("CommandBuffer[handle=%s primary=%b stage=%s pool=%s]", this.handle(), primary, stage, pool);
		}
	}

	/**
	 * A <i>command pool</i> allocates command buffers used to perform work on a given {@link WorkQueue}.
	 */
	class Pool extends VulkanObject {
		/**
		 * Creates a command pool for the given queue.
		 * @param device		Logical device
		 * @param queue			Work queue
		 * @param flags			Creation flags
		 */
		public static Pool create(LogicalDevice device, WorkQueue queue, VkCommandPoolCreateFlags... flags) {
			// Init pool descriptor
			final var info = new VkCommandPoolCreateInfo();
			info.sType = VkStructureType.COMMAND_POOL_CREATE_INFO;
			info.flags = new BitField<>(flags);
			info.queueFamilyIndex = queue.family().index();

			// Create pool
			final CommandLibrary library = device.library();
			final Pointer pointer = new Pointer();
			library.vkCreateCommandPool(device, info, null, pointer);

			// Create domain object
			return new Pool(pointer.handle(), device, queue);
		}

		private final WorkQueue queue;
		private final CommandLibrary library;
		private final List<Buffer> buffers = new ArrayList<>();

		/**
		 * Constructor.
		 * @param handle 		Command pool handle
		 * @param device		Logical device
		 * @param queue			Work queue
		 */
		Pool(Handle handle, LogicalDevice device, WorkQueue queue) {
			super(handle, device);
			this.queue = requireNonNull(queue);
			this.library = device.library();
		}

		/**
		 * @return Work queue for this pool
		 */
		public WorkQueue queue() {
			return queue;
		}

		/**
		 * @return Buffers allocated by this pool
		 */
		public List<Buffer> buffers() {
			return Collections.unmodifiableList(buffers);
		}

		/**
		 * Allocates a number of command buffers from this pool.
		 * @param number		Number of buffers to allocate
		 * @param primary		Whether allocating primary or secondary buffers
		 * @return Allocated buffers
		 * @see VkCommandBufferLevel
		 */
		public List<Buffer> allocate(int number, boolean primary) {
			// Init descriptor
			final var info = new VkCommandBufferAllocateInfo();
			info.sType = VkStructureType.COMMAND_BUFFER_ALLOCATE_INFO;
			info.level = primary ? PRIMARY : SECONDARY;
			info.commandBufferCount = requireOneOrMore(number);
			info.commandPool = this.handle();

			// Allocate buffers
			final Handle[] handles = new Handle[number];
			library.vkAllocateCommandBuffers(this.device(), info, handles);

			// Create buffers
			final List<Buffer> allocated = Arrays
					.stream(handles)
					.map(handle -> new Buffer(handle, this, primary))
					.toList();

			// Record buffers allocated by this pool
			buffers.addAll(allocated);

			return allocated;
		}

		/**
		 * Convenience method to allocate a single primary command buffer.
		 * @return Allocated command buffer
		 * @see #allocate(int, boolean)
		 */
		public Buffer allocate() {
			return allocate(1, true).getFirst();
		}

		/**
		 * Resets this command pool.
		 * @param flags Reset flags
		 */
		public void reset(VkCommandPoolResetFlags... flags) {
			final var bits = new BitField<>(flags);
			library.vkResetCommandPool(this.device(), this, bits);
			update(buffers, INITIAL);
		}

		/**
		 * Releases a set of command buffers back to this pool.
		 * @param buffers Buffers to release
		 */
		public void free(Collection<Buffer> buffers) {
			final Buffer[] array = buffers.toArray(Buffer[]::new);
			library.vkFreeCommandBuffers(this.device(), this, array.length, array);
			update(buffers, INVALID);
			this.buffers.removeAll(buffers);
		}

		@Override
		protected Destructor<Pool> destructor() {
			return library::vkDestroyCommandPool;
		}

		@Override
		protected void release() {
			update(buffers, INVALID);
			buffers.clear();
		}

		private static void update(Collection<Buffer> buffers, Stage stage) {
    		for(Buffer b : buffers) {
    			b.stage = stage;
    		}
		}

		@Override
		public String toString() {
			return String.format("CommandPool[handle=%s queue=%s buffers=%d]", this.handle(), queue, buffers.size());
		}
	}

	/**
	 * Command pool and buffer API.
	 */
	interface CommandLibrary {
		/**
		 * Creates a command pool.
		 * @param device			Logical device
		 * @param pCreateInfo		Descriptor
		 * @param pAllocator		Allocator
		 * @param pCommandPool		Returned command pool handle
		 */
		VkResult vkCreateCommandPool(LogicalDevice device, VkCommandPoolCreateInfo pCreateInfo, Handle pAllocator, Pointer pCommandPool);

		/**
		 * Destroys a command pool (and its buffers).
		 * @param device			Logical device
		 * @param commandPool		Command pool
		 * @param pAllocator		Allocator
		 */
		void vkDestroyCommandPool(LogicalDevice device, Pool commandPool, Handle pAllocator);

		/**
		 * Resets a command pool.
		 * @param device			Logical device
		 * @param commandPool		Command pool
		 * @param flags				Flags
		 */
		VkResult vkResetCommandPool(LogicalDevice device, Pool commandPool, BitField<VkCommandPoolResetFlags> flags);

		/**
		 * Allocates a number of command buffers.
		 * @param device			Logical device
		 * @param pAllocateInfo		Descriptor
		 * @param pCommandBuffers	Returned buffer handles
		 */
		VkResult vkAllocateCommandBuffers(LogicalDevice device, VkCommandBufferAllocateInfo pAllocateInfo, @Updated Handle[] pCommandBuffers);

		/**
		 * Releases a set of command buffers back to the pool.
		 * @param device				Logical device
		 * @param commandPool			Command pool
		 * @param commandBufferCount	Number of buffers
		 * @param pCommandBuffers		Command buffers
		 */
		void vkFreeCommandBuffers(LogicalDevice device, Pool commandPool, int commandBufferCount, Buffer[] pCommandBuffers);

		/**
		 * Starts recording.
		 * @param commandBuffer			Command buffer
		 * @param pBeginInfo			Descriptor
		 */
		VkResult vkBeginCommandBuffer(Buffer commandBuffer, VkCommandBufferBeginInfo pBeginInfo);

		/**
		 * Stops recording.
		 * @param commandBuffer Command buffer
		 */
		VkResult vkEndCommandBuffer(Buffer commandBuffer);

		/**
		 * Resets a command buffer.
		 * @param commandBuffer			Command buffer
		 * @param flags					Flags
		 */
		VkResult vkResetCommandBuffer(Buffer commandBuffer, BitField<VkCommandBufferResetFlags> flags);

		/**
		 * Executes secondary command buffers.
		 * @param commandBuffer			Primary command buffer
		 * @param commandBufferCount	Number of secondary buffers
		 * @param pCommandBuffers		Secondary buffers to execute
		 */
		void vkCmdExecuteCommands(Buffer commandBuffer, int commandBufferCount, Buffer[] pCommandBuffers);

		/**
		 * Submits work to a queue.
		 * @param queue					Queue
		 * @param submitCount			Number of submissions
		 * @param pSubmits				Work submissions
		 * @param fence					Optional fence
		 */
		VkResult vkQueueSubmit(WorkQueue queue, int submitCount, VkSubmitInfo[] pSubmits, Fence fence);
	}
}
