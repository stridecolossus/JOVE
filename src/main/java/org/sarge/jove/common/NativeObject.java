package org.sarge.jove.common;

import java.lang.foreign.*;
import java.util.Collection;
import java.util.function.Function;

import org.sarge.jove.foreign.AbstractReferenceTransformer;

/**
 * A <i>native object</i> is a resource created by the native layer and referenced by a {@link Handle}.
 * @author Sarge
 */
public interface NativeObject {
	/**
	 * @return Handle
	 */
	Handle handle();

	/**
	 * Helper.
	 * Transforms the given collection of native objects to an array of handles.
	 * @param objects Native objects
	 * @return Handles
	 */
	static Handle[] handles(Collection<? extends NativeObject> objects) {
		return objects
				.stream()
				.map(NativeObject::handle)
				.toArray(Handle[]::new);
	}

	/**
	 * Transformer for native objects.
	 */
	class NativeObjectTransformer extends AbstractReferenceTransformer<NativeObject> {
		@Override
		public MemorySegment marshalNonNull(NativeObject object, SegmentAllocator allocator) {
			return object.handle().address();
		}

		@Override
		public Function<MemorySegment, NativeObject> unmarshal() {
			throw new UnsupportedOperationException();
		}
	}
}
