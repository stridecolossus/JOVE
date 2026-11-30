package org.sarge.jove.foreign;

import java.lang.foreign.*;

import org.sarge.jove.common.Handle;

/**
 * A <i>pointer</i> is an indirect reference to an off-heap address.
 * @author Sarge
 */
public class Pointer extends NativeReference<MemorySegment> {
	/**
	 * Default constructor for a simple pointer.
	 */
	public Pointer() {
		super(AddressLayout.ADDRESS);
	}

	/**
	 * Constructor for a memory block of the given size.
	 * @param size Block size (bytes)
	 */
	public Pointer(long size) {
		super(AddressLayout.ADDRESS.withTargetLayout(MemoryLayout.sequenceLayout(size, ValueLayout.JAVA_BYTE)));
	}

	/**
	 * Convenience accessor.
	 * @return Handle for this pointer
	 */
	public Handle handle() {
		return new Handle(super.get());
	}

	/**
	 * Helper.
	 * Sets the address of the referenced pointer.
	 * @param address Pointer address
	 */
	public void set(long address) {
		super.set(MemorySegment.ofAddress(address));
	}

	@Override
	protected MemorySegment unmarshal(MemorySegment address, AddressLayout layout) {
		return address.get(layout, 0L);
	}
}
