package primalcat.integrated_api.events.base;


import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import org.jetbrains.annotations.Nullable;

public class ReturnableEventHandler<T, R> {
    private final List<ReturnableFunction<T, R>> listeners = new ArrayList<>();

    public void addListener(ReturnableFunction<T, R> listener) {
        this.listeners.add(listener);
    }

    @SuppressWarnings("unchecked")
    public void addListener(Function<T, R> listener) {
        this.listeners.add((ReturnableFunction<T, R>)(value, event) -> listener.apply(event));
    }

    @SuppressWarnings("unchecked")
    public void addListener(BiConsumer<R, T> listener) {
        this.addListener((ReturnableFunction<T, R>)((value, event) -> {
            listener.accept(value, event);
            return null;
        }));
    }

    public void removeListener(ReturnableFunction<T, R> listener) {
        this.listeners.remove(listener);
    }

    public R invoke(T event, R defaultValue) {
        R value = defaultValue;

        for(ReturnableFunction<T, R> listener : this.listeners) {
            R result = listener.apply(value, event);
            if (result != null) {
                value = result;
            }
        }

        return value;
    }

    @SuppressWarnings("unchecked")
    public R invoke(T event) {
        return this.invoke(event, null);
    }

    @FunctionalInterface
    public interface ReturnableFunction<T, R> {
        @Nullable R apply(R var1, T var2);
    }
}
