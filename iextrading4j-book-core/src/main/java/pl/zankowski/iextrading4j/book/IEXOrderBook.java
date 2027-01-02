package pl.zankowski.iextrading4j.book;

import java.util.Comparator;
import java.util.List;
import pl.zankowski.iextrading4j.book.api.OrderBook;
import pl.zankowski.iextrading4j.book.api.PriceLevel;
import pl.zankowski.iextrading4j.hist.equities.deep.DeepMessageType;
import pl.zankowski.iextrading4j.hist.equities.deep.trading.PriceLevelUpdateMessage;

public class IEXOrderBook implements OrderBook {

    private final String symbol;

    private final BookSide bidSide;
    private final BookSide askSide;

    public IEXOrderBook(final String symbol) {
        this.symbol = symbol;
        this.bidSide = new BookSide(Comparator.reverseOrder());
        this.askSide = new BookSide(Comparator.naturalOrder());
    }

    public void priceLevelUpdate(final PriceLevelUpdateMessage priceLevelUpdateMessage) {
        if (priceLevelUpdateMessage.getMessageType() == DeepMessageType.PRICE_LEVEL_UPDATE_SELL) {
            askSide.priceLevelUpdate(priceLevelUpdateMessage);
        } else if (priceLevelUpdateMessage.getMessageType() == DeepMessageType.PRICE_LEVEL_UPDATE_BUY) {
            bidSide.priceLevelUpdate(priceLevelUpdateMessage);
        } else {
            throw new IllegalArgumentException("Unknown Price Level Update type. Cannot process.");
        }
    }

    @Override
    public String getSymbol() {
        return symbol;
    }

    @Override
    public List<PriceLevel> getBidLevels() {
        return bidSide.getLevels();
    }

    @Override
    public List<PriceLevel> getAskLevels() {
        return askSide.getLevels();
    }

    @Override
    public PriceLevel getBestAskOffer() {
        return askSide.getBestOffer();
    }

    @Override
    public PriceLevel getBestBidOffer() {
        return bidSide.getBestOffer();
    }

    @Override
    public String toString() {
        return OrderBookPrinter.printBook(this);
    }
}
