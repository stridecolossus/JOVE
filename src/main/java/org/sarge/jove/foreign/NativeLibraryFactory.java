package org.sarge.jove.foreign;

import static java.util.Objects.requireNonNull;
import static java.util.stream.Collectors.toMap;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;
import java.lang.reflect.*;
import java.util.*;
import java.util.function.*;

/**
 * The <i>native library factory</i> constructs a proxy implementation of a native library based on FFM.
 * <p>
 * A {@link NativeMethod} is generated for each public, non-static method of a given API.
 * The method parameters and return type are mapped to the corresponding transformers via the provided {@link Registry}.
 * <p>
 * By-reference parameters are denoted by the {@link Updated} annotation and are mapped to a {@link UpdateTransformer}.
 * <p>
 * The {@link #handler(Consumer)} method can be used to configure validation or logging of native return values.
 * <p>
 * @see NativeMethod
 * @author Sarge
 */
public class NativeLibraryFactory {
	/**
	 * Return value handler that does nothing.
	 */
	private static final Consumer<Object> IGNORE = _ -> {
		// Ignored
	};

	private final Linker linker = Linker.nativeLinker();
	private final SymbolLookup lookup;
	private final Registry registry;
	private Consumer<Object> handler = IGNORE;

	/**
	 * Constructor.
	 * @param lookup		Native lookup service
	 * @param registry		Registered transformers
	 */
	public NativeLibraryFactory(SymbolLookup lookup, Registry registry) {
		this.lookup = requireNonNull(lookup);
		this.registry = requireNonNull(registry);
	}

	/**
	 * Convenience constructor.
	 * @param name			Name of the native library
	 * @param registry		Transformer registry
	 */
	public NativeLibraryFactory(String name, Registry registry) {
		@SuppressWarnings("resource")
		final SymbolLookup lookup = SymbolLookup.libraryLookup(name, Arena.ofAuto());
		this(lookup, registry);
	}

	/**
	 * Configures the handler for native method return values.
	 * @param handler Return value handler
	 */
	public void handler(Consumer<Object> handler) {
		this.handler = requireNonNull(handler);
	}

	/**
	 * Constructs a proxy implementation of the given native API.
	 * @param api API interface(s)
	 * @return Native proxy
	 * @throws IllegalArgumentException if any {@link #api} is not an interface
	 * @throws IllegalArgumentException if any API method is not present in the native library
	 * @throws IllegalArgumentException if the return type or any parameter of an API method are unsupported
	 */
	@SuppressWarnings("unchecked")
	public <T> T build(List<Class<?>> api) {
		final Map<Method, NativeMethod> methods = enumerateMethods(api);
		final InvocationHandler invoker = createInvocationHandler(methods);
		return (T) proxy(api, invoker);
	}

	/**
	 * Creates an invocation handler that delegates method calls to the underlying native methods.
	 * @param methods Native methods indexed by API method
	 * @return Delegating invocation handler
	 */
	private InvocationHandler createInvocationHandler(Map<Method, NativeMethod> methods) {
		return new InvocationHandler() {
			@Override
			public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
				final NativeMethod delegate = methods.get(method);
				final Object result = delegate.invoke(args);
				handler.accept(result);
				return result;
			}
		};
	}

	/**
	 * Creates a proxy implementation of the given API.
	 * @param api			API
	 * @param invoker		Invocation handler
	 * @return Proxy
	 */
	private Object proxy(List<Class<?>> api, InvocationHandler invoker) {
		final ClassLoader loader = this.getClass().getClassLoader();
		final var interfaces = api.toArray(Class<?>[]::new);
    	return Proxy.newProxyInstance(loader, interfaces, invoker);
	}

	/**
	 * Builds the public, non-static native methods of the given API.
	 */
	private Map<Method, NativeMethod> enumerateMethods(List<Class<?>> api) {
		return api
    			.stream()
    			.peek(NativeLibraryFactory::validate)
    			.map(Class::getMethods)
    			.flatMap(Arrays::stream)
    			.filter(NativeLibraryFactory::isNativeMethod)
    			.collect(toMap(Function.identity(), this::build));
	}

	/**
	 * Checks that a declared API is indeed an interface.
	 */
	private static void validate(Class<?> api) {
		if(!api.isInterface()) {
			throw new IllegalArgumentException("Native API must be specified by an interface: " + api);
		}
	}

	/**
	 * @return Whether the given API method is an appropriate native method
	 */
	private static boolean isNativeMethod(Method method) {
		final int modifiers = method.getModifiers();
		return Modifier.isAbstract(modifiers) && !Modifier.isStatic(modifiers);
	}

	/**
	 * Builds a native method for the given API method.
	 * @param method API method
	 * @return Native method
	 */
	private NativeMethod build(Method method) {
		try {
			return buildLocal(method);
		}
		catch(Exception e) {
			final Class<?> type = method.getDeclaringClass();
			final String reason = String.format("%s in %s::%s", e.getMessage(), type, method.getName());
			throw new IllegalArgumentException(reason, e);
		}
	}

	@SuppressWarnings("rawtypes")
	private NativeMethod buildLocal(Method method) {
		// Lookup method address
		final MemorySegment symbol = lookup
				.find(method.getName())
				.orElseThrow(() -> new IllegalArgumentException("Unknown native method: " + method));

//		// Init transformer mapper that wraps by-reference parameters
//		final var mapper = new NativeMethodMapper(registry) {
//			@SuppressWarnings("unchecked")
//			@Override
//			protected Transformer parameter(Parameter parameter) {
//				final Transformer transformer = super.parameter(parameter);
//				final boolean updated = parameter.isAnnotationPresent(Updated.class);
//				if(updated) {
//					return new UpdateTransformer(transformer);
//				}
//				else {
//					return transformer;
//				}
//			}
//		};

		// Map return type
		final Transformer returns = returns(method);

		// Map method signature
		final List<Transformer> parameters = Arrays
				.stream(method.getParameters())
				.map(this::parameter)
				.toList();

		// Link native method
		final FunctionDescriptor descriptor = descriptor(returns, parameters);
		MethodHandle handle = linker.downcallHandle(descriptor).bindTo(symbol);
		return new NativeMethod(handle, returns, parameters);
	}

	/**
	 * @return Return type transformer or {@code null} for a {@code void} method
	 */
	@SuppressWarnings("rawtypes")
	private Transformer returns(Method method) {
		final Class<?> type = method.getReturnType();
		if(type == void.class) {
			return null;
		}

		try {
			return registry.transformer(type);
		}
		catch(IllegalArgumentException e) {
			throw new IllegalArgumentException("Unsupported return type: " + type, e);
		}
	}

	/**
	 * @return Transformer for the given parameter
	 */
	@SuppressWarnings("rawtypes")
	private Transformer parameter(Parameter parameter) {
		// TODO - @Updated
		try {
			return registry.transformer(parameter.getType());
		}
		catch(IllegalArgumentException e) {
			throw new IllegalArgumentException("Unsupported parameter type: " + parameter, e);
		}
	}

	/**
	 * @return FFM function descriptor for the given method signature
	 */
	@SuppressWarnings("rawtypes")
	private static FunctionDescriptor descriptor(Transformer returns, List<Transformer> parameters) {
		// Map method signature to FFM layout
		final MemoryLayout[] layouts = parameters
				.stream()
				.map(Transformer::layout)
				.toArray(MemoryLayout[]::new);

		// Determine return type
		final var descriptor = FunctionDescriptor.ofVoid(layouts);
		if(returns == null) {
			return descriptor;
		}
		else {
			return descriptor.changeReturnLayout(returns.layout());
		}
	}
}
