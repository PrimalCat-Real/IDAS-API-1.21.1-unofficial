package primalcat.integrated_api.events.base;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CancellableEventHandler<T> {
    private final List<CancellableFunction<T>> listeners = new ArrayList<>();

    public void addListener(CancellableFunction<T> listener) {
        this.listeners.add(listener);
    }

    @SuppressWarnings("unchecked")
    public void addListener(CancellableFunctionNoReturn<T> listener) {
        this.addListener((CancellableFunction<T>)((b, t) -> {
            listener.apply(b, t);
            return false;
        }));
    }

    @SuppressWarnings("unchecked")
    public void addListener(CancellableFunctionOnlyReturn<T> listener) {
        this.addListener((CancellableFunction<T>)((b, t) -> listener.apply(t)));
    }

    @SuppressWarnings("unchecked")
    public void addListener(Consumer<T> listener) {
        this.addListener((CancellableFunctionOnlyReturn<T>)((t) -> {
            listener.accept(t);
            return false;
        }));
    }

    public void removeListener(CancellableFunction<T> listener) {
        this.listeners.remove(listener);
    }

    public boolean invoke(T event, boolean isCancelled) {
        for(CancellableFunction<T> listener : this.listeners) {
            if (listener.apply(isCancelled, event)) {
                isCancelled = true;
            }
        }

        return isCancelled;
    }

    public boolean invoke(T event) {
        return this.invoke(event, false);
    }

    @FunctionalInterface
    public interface CancellableFunction<T> {
        boolean apply(boolean var1, T var2);
    }

    @FunctionalInterface
    public interface CancellableFunctionNoReturn<T> {
        void apply(boolean var1, T var2);
    }

    @FunctionalInterface
    public interface CancellableFunctionOnlyReturn<T> {
        boolean apply(T var1);
    }
}
