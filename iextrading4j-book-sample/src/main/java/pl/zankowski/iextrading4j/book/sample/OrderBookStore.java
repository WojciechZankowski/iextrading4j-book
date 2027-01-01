package pl.zankowski.iextrading4j.book.sample;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import pl.zankowski.iextrading4j.book.IEXOrderBook;

public class OrderBookStore {

    private final Map<String, IEXOrderBook> orderBookMap = new HashMap<>();

    public Optional<IEXOrderBook> getOrderBook(String symbol) {
        return Optional.ofNullable(orderBookMap.get(symbol));
    }

    public void updateOrderBook(IEXOrderBook iexOrderBook) {
        orderBookMap.put(iexOrderBook.getSymbol(), iexOrderBook);
    }
}
