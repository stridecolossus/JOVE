package org.sarge.jove.foreign;
import java.lang.foreign.*;
import java.util.Objects;
import java.util.function.Function;

/**
 * A <i>primitive transformer</i> marshals primitive method arguments as-is, i.e. without transformation.
 * @param <T> Primitive type
 * @author Sarge
 */
public record PrimitiveTransformer<T>(ValueLayout layout) implements Transformer<T, T> {
	/**
	 * Constructor.
	 * @param layout Primitive memory layout
	 * @throws IllegalArgumentException if the layout is not primitive
	 */
	public PrimitiveTransformer {
		if(!layout.carrier().isPrimitive()) {
			throw new IllegalArgumentException();
		}
	}

	@Override
	public T marshal(T arg, SegmentAllocator allocator) {
		assert Objects.nonNull(arg);
		return arg;
	}

	@Override
	public Function<T, T> unmarshal() {
		return Function.identity();
	}
}

//	@Override
//	public AbstractArrayTransformer array() {
//		return array(this, layout);
//	}
//
//	/**
//	 * @param component		Component transformer
//	 * @param layout		Primitive layout
//	 * @return Primitive array transformer
//	 */
//	static AbstractArrayTransformer array(Transformer<?, ?> component, ValueLayout layout) {
//		return new AbstractArrayTransformer(component) {
//			@Override
//			protected void marshal(Object array, int length, MemorySegment address, SegmentAllocator allocator) {
//				MemorySegment.copy(array, 0, address, layout, 0L, length);
//			}
//
//			@Override
//			public BiConsumer<MemorySegment, Object> update() {
//				return (address, array) -> {
//					final int length = Array.getLength(array);
//					MemorySegment.copy(address, layout, 0L, array, 0, length);
//				};
//			}
//		};
//	}
//
//	/**
//	 * Registers transformers for the built-in primitive types.
//	 * @param registry Transformer registry
//	 * @see NativeBooleanTransformer
//	 */
//	@SuppressWarnings({"rawtypes", "unchecked"})
//	public static void register(Registry registry) {
//		final ValueLayout[] primitives = {
//	    		JAVA_BYTE,
//	    		JAVA_CHAR,
//	    		JAVA_SHORT,
//	    		JAVA_INT,
//	    		JAVA_LONG,
//	    		JAVA_FLOAT,
//	    		JAVA_DOUBLE
//		};
//
//		for(ValueLayout layout : primitives) {
//    		final var transformer = new PrimitiveTransformer<>(layout);
//			final Class carrier = layout.carrier();
//    		registry.add(carrier, transformer);
//    	}
//
//		registry.add(boolean.class, new NativeBooleanTransformer());
//    }
//	// TODO - also wrappers? otherwise add doc
//}
