package pl.zankowski.iextrading4j.book;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThat;
import static pl.zankowski.iextrading4j.book.builder.IEXPriceLevelUpdateMessageDataBuilder.anIEXPriceLevelUpdateMessage;
import static pl.zankowski.iextrading4j.book.builder.IEXPriceLevelUpdateMessageDataBuilder.defaultIEXPriceLevelUpdateMessage;

import java.util.List;
import org.junit.jupiter.api.Test;
import pl.zankowski.iextrading4j.book.api.PriceLevel;
import pl.zankowski.iextrading4j.hist.api.IEXMessageType;
import pl.zankowski.iextrading4j.hist.api.field.IEXPrice;
import pl.zankowski.iextrading4j.hist.deep.trading.field.IEXEventFlag;
import pl.zankowski.iextrading4j.hist.deep.trading.IEXPriceLevelUpdateMessage;

public class IEXOrderBookTest {

    private final String TEST_SYMBOL = "AAPL";

    @Test
    public void shouldSuccessfullyAddBidQuote() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage = defaultIEXPriceLevelUpdateMessage();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage);

        final List<PriceLevel> bidPriceLevels = orderBook.getBidLevels();
        assertThat(bidPriceLevels).hasSize(1);

        final PriceLevel priceLevel = bidPriceLevels.get(0);
        assertThat(priceLevel.getTimestamp()).isEqualTo(iexPriceLevelUpdateMessage.getTimestamp());
        assertThat(priceLevel.getSize()).isEqualTo(iexPriceLevelUpdateMessage.getSize());
        assertThat(priceLevel.getPrice()).isEqualTo(iexPriceLevelUpdateMessage.getPrice());
        assertThat(orderBook.getAskLevels()).isEmpty();
    }

    @Test
    public void shouldSuccessfullyAddAskQuote() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(IEXMessageType.PRICE_LEVEL_UPDATE_SELL)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage);

        final List<PriceLevel> askPriceLevels = orderBook.getAskLevels();
        assertThat(askPriceLevels).hasSize(1);

        final PriceLevel priceLevel = askPriceLevels.get(0);
        assertThat(priceLevel.getTimestamp()).isEqualTo(iexPriceLevelUpdateMessage.getTimestamp());
        assertThat(priceLevel.getSize()).isEqualTo(iexPriceLevelUpdateMessage.getSize());
        assertThat(priceLevel.getPrice()).isEqualTo(iexPriceLevelUpdateMessage.getPrice());
        assertThat(orderBook.getBidLevels()).isEmpty();
    }

    @Test
    public void shouldAddBidPriceLevelToQueueAndProcessItLater() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 = anIEXPriceLevelUpdateMessage()
                .withIEXPrice(new IEXPrice(17534L))
                .withIEXEventFlag(IEXEventFlag.ORDER_BOOK_IS_PROCESSING_EVENT)
                .build();
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = defaultIEXPriceLevelUpdateMessage();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_1);
        assertThat(orderBook.getBidLevels()).isEmpty();

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_2);
        assertThat(orderBook.getBidLevels()).hasSize(2);

        final List<PriceLevel> bidPriceLevels = orderBook.getBidLevels();
        assertThat(bidPriceLevels.get(0).getPrice()).isEqualTo(iexPriceLevelUpdateMessage_1.getPrice());
        assertThat(bidPriceLevels.get(1).getPrice()).isEqualTo(iexPriceLevelUpdateMessage_2.getPrice());
    }

    @Test
    public void shouldAddAskPriceLevelToQueueAndProcessItLater() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(IEXMessageType.PRICE_LEVEL_UPDATE_SELL)
                .withIEXPrice(new IEXPrice(17534L))
                .withIEXEventFlag(IEXEventFlag.ORDER_BOOK_IS_PROCESSING_EVENT)
                .build();
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(IEXMessageType.PRICE_LEVEL_UPDATE_SELL)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_1);
        assertThat(orderBook.getAskLevels()).isEmpty();

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_2);
        assertThat(orderBook.getAskLevels()).hasSize(2);

        final List<PriceLevel> askPriceLevels = orderBook.getAskLevels();
        assertThat(askPriceLevels.get(0).getPrice()).isEqualTo(iexPriceLevelUpdateMessage_2.getPrice());
        assertThat(askPriceLevels.get(1).getPrice()).isEqualTo(iexPriceLevelUpdateMessage_1.getPrice());
    }

    @Test
    public void shouldUpdateBidPriceLevel() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 =
                anIEXPriceLevelUpdateMessage().withSize(200).build();
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = defaultIEXPriceLevelUpdateMessage();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_1);
        assertThat(orderBook.getBidLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_1.getSize());

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_2);
        assertThat(orderBook.getBidLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_2.getSize());
    }

    @Test
    public void shouldUpdateAskPriceLevel() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(IEXMessageType.PRICE_LEVEL_UPDATE_SELL)
                .withSize(200)
                .build();
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(IEXMessageType.PRICE_LEVEL_UPDATE_SELL)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_1);
        assertThat(orderBook.getAskLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_1.getSize());

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_2);
        assertThat(orderBook.getAskLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_2.getSize());
    }

    @Test
    public void shouldRemoveBidPriceLevel() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 =
                anIEXPriceLevelUpdateMessage().withSize(200).build();
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 =
                anIEXPriceLevelUpdateMessage().withSize(0).build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_1);
        assertThat(orderBook.getBidLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_1.getSize());

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_2);
        assertThat(orderBook.getBidLevels()).isEmpty();
    }

    @Test
    public void shouldRemoveAskPriceLevel() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(IEXMessageType.PRICE_LEVEL_UPDATE_SELL)
                .withSize(200)
                .build();
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(IEXMessageType.PRICE_LEVEL_UPDATE_SELL)
                .withSize(0)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_1);
        assertThat(orderBook.getAskLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_1.getSize());

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_2);
        assertThat(orderBook.getAskLevels()).isEmpty();
    }

    @Test
    public void shouldSuccessfullyReturnBestAsk() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(IEXMessageType.PRICE_LEVEL_UPDATE_SELL)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage);

        final PriceLevel priceLevel = orderBook.getBestAskOffer();
        assertThat(priceLevel.getTimestamp()).isEqualTo(iexPriceLevelUpdateMessage.getTimestamp());
        assertThat(priceLevel.getSize()).isEqualTo(iexPriceLevelUpdateMessage.getSize());
        assertThat(priceLevel.getPrice()).isEqualTo(iexPriceLevelUpdateMessage.getPrice());
        assertThat(orderBook.getBidLevels()).isEmpty();
    }

    @Test
    public void shouldSuccessfullyReturnBestBid() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage = defaultIEXPriceLevelUpdateMessage();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage);

        final PriceLevel priceLevel = orderBook.getBestBidOffer();
        assertThat(priceLevel.getTimestamp()).isEqualTo(iexPriceLevelUpdateMessage.getTimestamp());
        assertThat(priceLevel.getSize()).isEqualTo(iexPriceLevelUpdateMessage.getSize());
        assertThat(priceLevel.getPrice()).isEqualTo(iexPriceLevelUpdateMessage.getPrice());
        assertThat(orderBook.getAskLevels()).isEmpty();
    }

    @Test
    public void shouldThrowExceptionForUnknownMessageType() {
        final IEXPriceLevelUpdateMessage iexPriceLevelUpdateMessage = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(IEXMessageType.OPERATIONAL_HALT_STATUS)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        assertThatThrownBy(() -> orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    public void shouldThrowAnExceptionForUnknownEventFlag() {
        assertThatThrownBy(() -> anIEXPriceLevelUpdateMessage().withIEXEventFlag(null).build())
                .isInstanceOf(IllegalArgumentException.class);
    }
}
