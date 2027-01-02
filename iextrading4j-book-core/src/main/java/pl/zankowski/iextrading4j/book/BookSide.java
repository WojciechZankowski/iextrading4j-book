package pl.zankowski.iextrading4j.book;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.TreeMap;
import pl.zankowski.iextrading4j.book.api.PriceLevel;
import pl.zankowski.iextrading4j.hist.api.field.Price;
import pl.zankowski.iextrading4j.hist.equities.deep.trading.PriceLevelUpdateMessage;
import pl.zankowski.iextrading4j.hist.equities.deep.trading.field.EventFlag;

class BookSide {

    private final TreeMap<Price, PriceLevel> offers;
    private final Queue<PriceLevel> queue = new LinkedList<>();

    BookSide(final Comparator<Price> comparator) {
        this.offers = new TreeMap<>(comparator);
    }

    void priceLevelUpdate(final PriceLevelUpdateMessage priceLevelUpdateMessage) {
        if (priceLevelUpdateMessage.getEventFlag() == EventFlag.EVENT_PROCESSING_COMPLETE) {
            drainPriceLevelQueue();
            processPriceLevelToOffers(toPriceLevel(priceLevelUpdateMessage));
        } else if (priceLevelUpdateMessage.getEventFlag() == EventFlag.ORDER_BOOK_IS_PROCESSING_EVENT) {
            addEventToQueue(priceLevelUpdateMessage);
        } else {
            throw new IllegalArgumentException("Unknown Event Flag. Cannot process price level update");
        }
    }

    List<PriceLevel> getLevels() {
        return new ArrayList<>(offers.values());
    }

    PriceLevel getBestOffer() {
        return offers.firstEntry().getValue();
    }

    private void drainPriceLevelQueue() {
        while (!queue.isEmpty()) {
            final PriceLevel priceLevel = queue.poll();
            processPriceLevelToOffers(priceLevel);
        }
    }

    private void processPriceLevelToOffers(final PriceLevel priceLevel) {
        if (priceLevel.getSize() == 0) {
            offers.remove(priceLevel.getPrice());
        } else {
            offers.put(priceLevel.getPrice(), priceLevel);
        }
    }

    private void addEventToQueue(final PriceLevelUpdateMessage priceLevelUpdateMessage) {
        queue.add(toPriceLevel(priceLevelUpdateMessage));
    }

    private PriceLevel toPriceLevel(final PriceLevelUpdateMessage priceLevelUpdateMessage) {
        return new PriceLevel(
                priceLevelUpdateMessage.getSymbol(),
                priceLevelUpdateMessage.getTimestamp(),
                priceLevelUpdateMessage.getPrice(),
                priceLevelUpdateMessage.getSize());
    }
}
