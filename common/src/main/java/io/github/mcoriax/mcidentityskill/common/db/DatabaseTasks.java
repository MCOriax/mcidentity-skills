package io.github.mcoriax.mcidentityskill.common.db;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The worker pool every storage backend runs its operations on, and the three
 * ways an operation may fail.
 *
 * <p>Every call leaves the game thread. A schema step fails its future so
 * startup can report it; a write logs its failure and completes normally; a
 * read logs its failure and completes with a fallback, so a briefly unreachable
 * database shows "nothing equipped" rather than breaking the caller.</p>
 *
 * <p>Only failures of the backend's own {@code failureType} are logged and
 * absorbed. Anything else fails the future, exactly as an unexpected error did
 * before the backends shared this class.</p>
 */
final class DatabaseTasks {

    /**
     * Dedicated daemon executor running every database operation.
     */
    private final ExecutorService executor;

    /**
     * The owning backend's logger, so log lines keep naming that backend.
     */
    private final Logger logger;

    /**
     * The failure a backend's driver raises, which reads and writes absorb.
     */
    private final Class<? extends RuntimeException> failureType;

    /**
     * Creates the pool.
     *
     * @param poolSize    The number of worker threads. SQLite must use 1 so file
     *                    writes never contend; client-server databases may use more.
     * @param poolName    The base name given to the worker threads.
     * @param logger      The backend's logger.
     * @param failureType The driver failure reads and writes log and absorb.
     */
    DatabaseTasks(int poolSize, String poolName, Logger logger, Class<? extends RuntimeException> failureType) {
        AtomicInteger counter = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(poolSize, runnable -> {
            Thread thread = new Thread(runnable, poolName + "-" + counter.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        });
        this.logger = logger;
        this.failureType = failureType;
    }

    /**
     * Runs an operation whose failure completes the future exceptionally.
     *
     * @param action The operation.
     * @return A future that completes once the operation finishes.
     */
    CompletableFuture<Void> run(Runnable action) {
        return CompletableFuture.runAsync(action, executor);
    }

    /**
     * Runs a write, logging a driver failure without failing the future.
     *
     * @param action The write.
     * @return A future that completes once the write finishes.
     */
    CompletableFuture<Void> write(Runnable action) {
        return read(null, () -> {
            action.run();
            return null;
        }, "Skill database write failed");
    }

    /**
     * Supplies a read, returning a fallback on a driver failure.
     *
     * @param fallback The value to return if the read fails.
     * @param action   The read.
     * @param <T>      The result type.
     * @return A future completing with the result, or the fallback on failure.
     */
    <T> CompletableFuture<T> read(T fallback, Supplier<T> action) {
        return read(fallback, action, "Skill database read failed");
    }

    /**
     * Stops accepting work; queued operations still finish.
     */
    void shutdown() {
        executor.shutdown();
    }

    /**
     * Runs an operation, logging and absorbing a driver failure.
     *
     * @param fallback The value to complete with on failure.
     * @param action   The operation.
     * @param message  The log line written on failure.
     * @param <T>      The result type.
     * @return A future completing with the result, or the fallback on failure.
     */
    private <T> CompletableFuture<T> read(T fallback, Supplier<T> action, String message) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return action.get();
            } catch (RuntimeException e) {
                if (!failureType.isInstance(e)) {
                    throw e;
                }
                logger.log(Level.WARNING, message, e);
                return fallback;
            }
        }, executor);
    }
}
