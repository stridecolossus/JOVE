package org.sarge.jove.foreign;

import static java.util.Objects.requireNonNull;

import java.lang.foreign.*;
import java.lang.reflect.Array;

/**
 *
 * @author Sarge
 */
@SuppressWarnings("rawtypes")
class ArrayTransformer extends AbstractReferenceTransformer<Object[]> {
	private final Transformer component;

	/**
	 * Constructor.
	 * @param component Component transformer
	 */
	ArrayTransformer(Transformer component) {
		this.component = requireNonNull(component);
	}

	@Override
	@SuppressWarnings("unchecked")
	protected MemorySegment marshalNonNull(Object[] array, SegmentAllocator allocator) {
		// Allocate off-heap array
		final MemoryLayout layout = component.layout();
		final int length = Array.getLength(array);
		final MemorySegment memory = allocator.allocate(layout, length);

		// Transform and write elements
		final var handle = Transformer.removeOffset(layout.arrayElementVarHandle());
		for(int n = 0; n < length; ++n) {
			final Object element = Array.get(array, n);
			final Object value = component.marshal(element, allocator);
			handle.set(memory, (long) n, value);
		}

		return memory;
	}
}
