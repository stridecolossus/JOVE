package org.sarge.jove.foreign;

import static java.lang.foreign.ValueLayout.*;

import java.lang.foreign.ValueLayout;

import org.sarge.jove.common.*;
import org.sarge.jove.common.Handle.HandleTransformer;
import org.sarge.jove.common.NativeObject.NativeObjectTransformer;
import org.sarge.jove.foreign.NativeReference.NativeReferenceTransformer;
import org.sarge.jove.util.*;
import org.sarge.jove.util.BitField.BitFieldTransformer;
import org.sarge.jove.util.IntEnum.IntEnumTransformer;

/**
 * The <i>default registry</i> is a utility class used to register transformers for commonly supported types.
 * @author Sarge
 */
public class DefaultRegistry extends Registry {
	/**
	 * Creates a default registry with transformers for the following common use cases:
	 * <ul>
	 * <li>primitives</li>
	 * <li>strings</li>
	 * <li>enumerations</li>
	 * <li>standard JOVE types, e.g. {@link Handle}</li>
	 * <li>by-reference parameters</li>
	 * <li>structures</li>
	 * </ul>
	 * @return Default registry
	 * @see DefaultRegistry#primitives(Registry)
	 * @see NativeReference
	 * @see StructureTransformer
	 */
	public static Registry create() {
		// Create registry
		final var registry = new Registry();

		// Primitive types
		primitives(registry);
		// TODO - wrappers?

		// Common types
		registry.register(String.class, new StringTransformer());
		registry.register(NativeReference.class, new NativeReferenceTransformer());

		// Enumerations
		registry.register(IntEnum.class, IntEnumTransformer::new);
		registry.register(BitField.class, new BitFieldTransformer());

		// JOVE types
		registry.register(Handle.class, new HandleTransformer());
		registry.register(NativeObject.class, new NativeObjectTransformer());
		registry.register(NativeStructure.class, new StructureTransformer.StructureTransformerFactory(registry));

		return registry;
	}

	/**
	 * Registers transformers for the built-in primitive types.
	 * @param registry Transformer registry
	 * @see NativeBooleanTransformer
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	public static void primitives(Registry registry) {
		final ValueLayout[] primitives = {
	    		JAVA_BYTE,
	    		JAVA_CHAR,
	    		JAVA_SHORT,
	    		JAVA_INT,
	    		JAVA_LONG,
	    		JAVA_FLOAT,
	    		JAVA_DOUBLE
		};

		for(ValueLayout layout : primitives) {
    		final var transformer = new PrimitiveTransformer<>(layout);
			final Class carrier = layout.carrier();
    		registry.register(carrier, transformer);
    	}

		registry.register(boolean.class, new NativeBooleanTransformer());
    }
	// TODO - also wrappers? otherwise add doc
}
