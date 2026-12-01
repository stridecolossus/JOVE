package org.sarge.jove.foreign;

import static java.util.Objects.requireNonNull;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A <i>registry</i> maps built-in and domain types to a corresponding native transformer.
 * @author Sarge
 */
public class Registry {
	/**
	 * A <i>transformer factory</i> generates a transformer for a given sub-type.
	 * @param <T> Super-type
	 */
	@FunctionalInterface
	public interface TransformerFactory<T> {
		/**
		 * Determines the transformer for the given type.
		 * @param type Type to transform
		 * @return Transformer
		 */
		Transformer<T, ?> transformer(Class<? extends T> type);
	}

	@SuppressWarnings("rawtypes")
	private final Map<Class, TransformerFactory> factories = new HashMap<>();

	@SuppressWarnings("rawtypes")
	private final Map<Class, Transformer> registry = new ConcurrentHashMap<>();

	/**
	 * Determines the transformer for the given type.
	 * @param <T> Type
	 * @param type Type to be transformed
	 * @return Transformer
	 * @throws IllegalArgumentException if the type is not supported
	 */
	@SuppressWarnings("unchecked")
	public <T> Transformer<T, ?> transformer(Class<? extends T> type) {
		requireNonNull(type);
		return registry.computeIfAbsent(type, this::find);
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	private Transformer find(Class<?> type) {
		// Check for arrays of supported types
		if(type.isArray()) {
			final var component = find(type.componentType());
			return new ArrayTransformer(component);
		}

		// Lookup factory for this sub-type
		final var factory = factories
				.keySet()
				.stream()
				.filter(e -> e.isAssignableFrom(type))
				.map(factories::get)
				.findAny()
				.orElseThrow(() -> new IllegalArgumentException("Unsupported type: " + type));

		// Derive transformer
		final var transformer = factory.transformer(type);
		if(transformer == null) {
			throw new NullPointerException("Factory returned null transformer: " + type);
		}

		return transformer;
	}

	/**
	 * Registers a transformer for the given type.
	 * Note that sub-classes of the given type are automatically handled by this transformer unless specifically over-ridden.
	 * @param <T> Type
	 * @param type				Type
	 * @param transformer		Transformer
	 */
	public <T> void register(Class<T> type, Transformer<T, ?> transformer) {
		// TODO - only factory if non-final and not-interface???
		register(type, _ -> transformer);
	}

	/**
	 * Registers a transformer factory for the given super-type.
	 * @param <T> Type
	 * @param type				Type
	 * @param factory			Transformer factory
	 */
	public <T, N> void register(Class<? extends T> type, TransformerFactory<T> factory) {
		requireNonNull(type);
		requireNonNull(factory);
		factories.put(type, factory);
	}
}
