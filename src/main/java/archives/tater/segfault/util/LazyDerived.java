package archives.tater.segfault.util;

import org.jspecify.annotations.Nullable;

import java.util.function.Function;

public class LazyDerived<T, U> implements Function<T, U> {
    private final Function<T, U> calculate;

    private @Nullable T lastKey;
    private int lastKeyHash = 0;

    private @Nullable U value;

    public LazyDerived(Function<T, U> calculate) {
        this.calculate = calculate;
    }

    @Override
    public U apply(T key) {
        var hash = key.hashCode();
        if (value != null && hash == lastKeyHash && key.equals(lastKey))
            return value;

        lastKey = key;
        lastKeyHash = hash;
        return value = calculate.apply(key);
    }
}
