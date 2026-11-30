package org.sarge.jove.foreign;

import java.lang.foreign.*;
import java.util.function.Function;

/**
 * The <i>string transformer</i> marshals a Java string to/from a native pointer to a null-terminated character-array.
 * @author Sarge
 */
public class StringTransformer extends AbstractReferenceTransformer<String> {
	@Override
	protected MemorySegment marshalNonNull(String str, SegmentAllocator allocator) {
		// TODO - soft(?) cache
		return allocator.allocateFrom(str);
	}

	@Override
	public Function<MemorySegment, String> unmarshal() {
		return StringTransformer::unmarshal;
	}

	/**
	 * Helper.
	 * Unmarshals an off-heap string.
	 * @param address Off-heap string
	 * @return Unmarshalled string
	 */
	public static String unmarshal(MemorySegment address) {
		if(address.byteSize() == 0L) {
    		return address.reinterpret(Integer.MAX_VALUE).getString(0L);
		}
		else {
			return address.getString(0L);
		}
	}
}
