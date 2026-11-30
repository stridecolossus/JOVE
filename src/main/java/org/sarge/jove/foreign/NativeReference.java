package org.sarge.jove.foreign;

import static java.util.Objects.requireNonNull;

import java.lang.foreign.*;
import java.util.Objects;
import java.util.function.Function;

/**
 * A <i>native reference</i> is a template implementation for <i>by reference</i> parameters with an <i>atomic</i> type, i.e. a primitive value or a simple pointer.
 * @param <T> Data type
 * @author Sarge
 */
public abstract class NativeReference<T> {
	private final AddressLayout layout;
	private MemorySegment address; // TODO - sync?
	private T value; // TODO - ditto?

	/**
	 * Constructor.
	 * @param layout Memory layout of the underlying pointer
	 */
	protected NativeReference(AddressLayout layout) {
		this.layout = requireNonNull(layout);
	}

	/**
	 * @return Memory layout of the underlying pointer
	 */
	public AddressLayout layout() {
		return layout;
	}

	/**
	 * @return Referenced value
	 */
	public T get() {
		if((value == null) && (address != null)) {
			value = unmarshal(address, layout);
		}

		return value;
	}

	/**
	 * Unmarshals the referenced value.
	 * @param address		Pointer address
	 * @param layout		Memory layout
	 * @return Value
	 */
	protected abstract T unmarshal(MemorySegment address, AddressLayout layout);

	/**
	 * Sets this reference.
	 * @param value New value
	 */
	public void set(T value) {
		this.value = value;
	}

	/**
	 * Allocates this reference on-demand.
	 * @param allocator Allocator
	 * @return Pointer
	 */
	private MemorySegment allocate(SegmentAllocator allocator) {
		if(address == null) {
			address = allocator.allocate(layout);
		}
		return address;
	}

	@Override
	public int hashCode() {
		return Objects.hash(layout, value);
	}

	@Override
	public boolean equals(Object obj) {
		return
				(obj == this) ||
				(obj instanceof NativeReference that) &&
				Objects.equals(this.value, that.value);
	}

	@Override
	public String toString() {
		return String.format("NativeReference[layout=%s value=%s]", layout, value);
	}

	/**
	 * Transformer for native references.
	 */
	@SuppressWarnings("rawtypes")
	public static class NativeReferenceTransformer extends AbstractReferenceTransformer<NativeReference> {
		@Override
		public MemorySegment marshalNonNull(NativeReference ref, SegmentAllocator allocator) {
			return ref.allocate(allocator);
		}

		@Override
		public Function<MemorySegment, NativeReference> unmarshal() {
			throw new UnsupportedOperationException();
		}
	}
}
