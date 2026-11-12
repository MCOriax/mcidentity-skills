package io.github.mcoriax.mcidentityskill.tools;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

/**
 * Exposes a {@link PluginTool} to MCAgents as its own {@code AITool} type.
 *
 * <p>MCAgents is an optional plugin from a different organisation's package
 * registry, so this add-on never compiles against it. Instead the
 * {@code AITool} interface is loaded from the MCAgents plugin's class loader at
 * runtime and implemented with a {@link Proxy} that forwards to the local tool.
 * The {@code AIAccount} argument is read reflectively — only its
 * {@code accountType()} and {@code accountUuid()} accessors — and handed to the
 * tool as a {@link ToolCaller}.</p>
 *
 * <p>A tool failure never escapes into MCAgents: an exception, or a future that
 * completes exceptionally, becomes an {@code "Error: ..."} string for the AI.</p>
 */
public final class MCAgentsToolAdapter {

    /**
     * The fully qualified name of MCAgents' tool interface.
     */
    public static final String AI_TOOL_CLASS = "io.github.mcpaimon.mcagents.tools.AITool";

    private MCAgentsToolAdapter() {
    }

    /**
     * Loads MCAgents' {@code AITool} interface from the given class loader.
     *
     * @param loader The MCAgents plugin's class loader.
     * @return The interface.
     * @throws ClassNotFoundException When the loader does not provide it.
     */
    public static Class<?> loadAiToolInterface(ClassLoader loader) throws ClassNotFoundException {
        Class<?> type = Class.forName(AI_TOOL_CLASS, false, loader);
        if (!type.isInterface()) {
            throw new ClassNotFoundException(AI_TOOL_CLASS + " is not an interface");
        }
        return type;
    }

    /**
     * Builds an {@code AITool} proxy from MCAgents' class loader.
     *
     * @param loader The MCAgents plugin's class loader.
     * @param tool   The tool to expose.
     * @return An object implementing {@code AITool}.
     * @throws ClassNotFoundException When the loader does not provide {@code AITool}.
     */
    public static Object adapt(ClassLoader loader, PluginTool tool) throws ClassNotFoundException {
        return adapt(loadAiToolInterface(loader), tool);
    }

    /**
     * Builds a proxy implementing an already loaded tool interface.
     *
     * @param aiToolInterface MCAgents' {@code AITool} interface, or any interface
     *                        with the same method names.
     * @param tool            The tool to expose.
     * @return An object implementing {@code aiToolInterface}.
     */
    public static Object adapt(Class<?> aiToolInterface, PluginTool tool) {
        Objects.requireNonNull(aiToolInterface, "aiToolInterface");
        Objects.requireNonNull(tool, "tool");
        return Proxy.newProxyInstance(aiToolInterface.getClassLoader(),
                new Class<?>[]{aiToolInterface}, new Handler(tool));
    }

    /**
     * Copies the caller fields off an {@code AIAccount}.
     *
     * <p>Package-private so it can be exercised with a stand-in record. Any
     * account that cannot be read yields a caller with neither field set, which
     * every tool rejects.</p>
     *
     * @param account The {@code AIAccount} instance; may be null.
     * @return The caller, never null.
     */
    static ToolCaller toCaller(Object account) {
        if (account == null) {
            return new ToolCaller(null, null);
        }
        return new ToolCaller(readText(account, "accountType"), readText(account, "accountUuid"));
    }

    /**
     * Reads one no-argument accessor off an object.
     *
     * @param target   The object.
     * @param accessor The accessor name.
     * @return Its value as text, or null when it is absent or fails.
     */
    private static String readText(Object target, String accessor) {
        try {
            Method method = target.getClass().getMethod(accessor);
            Object value = method.invoke(target);
            return value == null ? null : value.toString();
        } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Forwards proxy calls to the local tool.
     */
    private static final class Handler implements InvocationHandler {

        private final PluginTool tool;

        private Handler(PluginTool tool) {
            this.tool = tool;
        }

        @Override
        public Object invoke(Object proxy, Method method, Object[] args) {
            return switch (method.getName()) {
                case "getName" -> tool.getName();
                case "getDescription" -> tool.getDescription();
                case "getParametersJsonSchema" -> tool.getParametersJsonSchema();
                case "getPermission" -> tool.getPermission();
                case "getCategories" -> tool.getCategories();
                case "execute" -> execute(args);
                case "equals" -> args != null && args.length == 1 && proxy == args[0];
                case "hashCode" -> System.identityHashCode(proxy);
                case "toString" -> "MCIdentitySkillTool[" + tool.getName() + "]";
                default -> throw new UnsupportedOperationException(method.getName());
            };
        }

        /**
         * Runs the tool, converting every failure into an error string.
         *
         * @param args The proxy arguments: the argument map and the account.
         * @return A future completing with the tool's text.
         */
        private CompletableFuture<String> execute(Object[] args) {
            Map<String, Object> arguments = argumentsOf(args);
            ToolCaller caller = toCaller(args != null && args.length > 1 ? args[1] : null);
            try {
                CompletableFuture<String> result = tool.execute(arguments, caller);
                if (result == null) {
                    return CompletableFuture.completedFuture("Error: The tool returned no result.");
                }
                return result.exceptionally(error ->
                        "Error: " + tool.getName() + " failed: " + describe(error));
            } catch (RuntimeException e) {
                return CompletableFuture.completedFuture(
                        "Error: " + tool.getName() + " failed: " + describe(e));
            }
        }

        @SuppressWarnings("unchecked")
        private static Map<String, Object> argumentsOf(Object[] args) {
            if (args != null && args.length > 0 && args[0] instanceof Map<?, ?> map) {
                return (Map<String, Object>) map;
            }
            return Map.of();
        }

        private static String describe(Throwable error) {
            Throwable root = error;
            while (root.getCause() != null && root.getCause() != root) {
                root = root.getCause();
            }
            String message = root.getMessage();
            return message == null || message.isBlank() ? root.getClass().getSimpleName() : message;
        }
    }
}
