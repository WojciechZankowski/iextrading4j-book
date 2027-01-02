package pl.zankowski.iextrading4j.book;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static pl.zankowski.iextrading4j.book.builder.IEXPriceLevelUpdateMessageDataBuilder.anIEXPriceLevelUpdateMessage;
import static pl.zankowski.iextrading4j.book.builder.IEXPriceLevelUpdateMessageDataBuilder.defaultIEXPriceLevelUpdateMessage;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.zankowski.iextrading4j.book.api.PriceLevel;
import pl.zankowski.iextrading4j.hist.api.CommonMessageType;
import pl.zankowski.iextrading4j.hist.api.field.Price;
import pl.zankowski.iextrading4j.hist.api.message.DeepMessage;
import pl.zankowski.iextrading4j.hist.api.message.MessageHeader;
import pl.zankowski.iextrading4j.hist.api.message.MessageProtocol;
import pl.zankowski.iextrading4j.hist.equities.deep.DeepMessageBlock;
import pl.zankowski.iextrading4j.hist.equities.deep.DeepMessageType;
import pl.zankowski.iextrading4j.hist.equities.deep.trading.PriceLevelUpdateMessage;
import pl.zankowski.iextrading4j.hist.equities.deep.trading.field.EventFlag;

public class IEXOrderBookTest {

    private final String TEST_SYMBOL = "AAPL";

    @Test
    public void shouldBuildBookFromParsedDeepSegment() {
        final int messageLength = PriceLevelUpdateMessage.LENGTH;
        final ByteBuffer packet = ByteBuffer.allocate(MessageHeader.LENGTH + 2 * (Short.BYTES + messageLength))
                .order(ByteOrder.LITTLE_ENDIAN);
        packet.putShort(2, (short) MessageProtocol.DEEP.getCode());
        packet.putShort(12, (short) (2 * (Short.BYTES + messageLength)));
        packet.putShort(14, (short) 2);
        packet.position(MessageHeader.LENGTH);
        putPriceLevelUpdate(packet, DeepMessageType.PRICE_LEVEL_UPDATE_BUY, 250000L, 100);
        putPriceLevelUpdate(packet, DeepMessageType.PRICE_LEVEL_UPDATE_SELL, 251000L, 200);

        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);
        for (DeepMessage message :
                DeepMessageBlock.createIEXSegment(packet.array()).getMessages()) {
            orderBook.priceLevelUpdate((PriceLevelUpdateMessage) message);
        }

        assertThat(orderBook.getBestBidOffer().getPrice()).isEqualTo(new Price(250000L));
        assertThat(orderBook.getBestBidOffer().getSize()).isEqualTo(100);
        assertThat(orderBook.getBestAskOffer().getPrice()).isEqualTo(new Price(251000L));
        assertThat(orderBook.getBestAskOffer().getSize()).isEqualTo(200);
        assertThat(orderBook.getBestAskOffer().getSymbol()).isEqualTo(TEST_SYMBOL);
        assertThat(orderBook.getBestAskOffer().getTimestamp()).isEqualTo(123456L);
    }

    private void putPriceLevelUpdate(ByteBuffer packet, DeepMessageType type, long price, int size) {
        packet.putShort((short) PriceLevelUpdateMessage.LENGTH);
        packet.put(type.getCode());
        packet.put(EventFlag.EVENT_PROCESSING_COMPLETE.getCode());
        packet.putLong(123456L);
        packet.put("AAPL    ".getBytes(StandardCharsets.US_ASCII));
        packet.putInt(size);
        packet.putLong(price);
    }

    @Test
    public void shouldSuccessfullyAddBidQuote() {
        final PriceLevelUpdateMessage priceLevelUpdateMessage = defaultIEXPriceLevelUpdateMessage();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(priceLevelUpdateMessage);

        final List<PriceLevel> bidPriceLevels = orderBook.getBidLevels();
        assertThat(bidPriceLevels).hasSize(1);

        final PriceLevel priceLevel = bidPriceLevels.get(0);
        assertThat(priceLevel.getTimestamp()).isEqualTo(priceLevelUpdateMessage.getTimestamp());
        assertThat(priceLevel.getSize()).isEqualTo(priceLevelUpdateMessage.getSize());
        assertThat(priceLevel.getPrice()).isEqualTo(priceLevelUpdateMessage.getPrice());
        assertThat(orderBook.getAskLevels()).isEmpty();
    }

    @Test
    public void shouldSuccessfullyAddAskQuote() {
        final PriceLevelUpdateMessage priceLevelUpdateMessage = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(DeepMessageType.PRICE_LEVEL_UPDATE_SELL)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(priceLevelUpdateMessage);

        final List<PriceLevel> askPriceLevels = orderBook.getAskLevels();
        assertThat(askPriceLevels).hasSize(1);

        final PriceLevel priceLevel = askPriceLevels.get(0);
        assertThat(priceLevel.getTimestamp()).isEqualTo(priceLevelUpdateMessage.getTimestamp());
        assertThat(priceLevel.getSize()).isEqualTo(priceLevelUpdateMessage.getSize());
        assertThat(priceLevel.getPrice()).isEqualTo(priceLevelUpdateMessage.getPrice());
        assertThat(orderBook.getBidLevels()).isEmpty();
    }

    @Test
    public void shouldAddBidPriceLevelToQueueAndProcessItLater() {
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 = anIEXPriceLevelUpdateMessage()
                .withIEXPrice(new Price(17534L))
                .withIEXEventFlag(EventFlag.ORDER_BOOK_IS_PROCESSING_EVENT)
                .build();
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = defaultIEXPriceLevelUpdateMessage();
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
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(DeepMessageType.PRICE_LEVEL_UPDATE_SELL)
                .withIEXPrice(new Price(17534L))
                .withIEXEventFlag(EventFlag.ORDER_BOOK_IS_PROCESSING_EVENT)
                .build();
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(DeepMessageType.PRICE_LEVEL_UPDATE_SELL)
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
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 =
                anIEXPriceLevelUpdateMessage().withSize(200).build();
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = defaultIEXPriceLevelUpdateMessage();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_1);
        assertThat(orderBook.getBidLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_1.getSize());

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_2);
        assertThat(orderBook.getBidLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_2.getSize());
    }

    @Test
    public void shouldUpdateAskPriceLevel() {
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(DeepMessageType.PRICE_LEVEL_UPDATE_SELL)
                .withSize(200)
                .build();
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(DeepMessageType.PRICE_LEVEL_UPDATE_SELL)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_1);
        assertThat(orderBook.getAskLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_1.getSize());

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_2);
        assertThat(orderBook.getAskLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_2.getSize());
    }

    @Test
    public void shouldRemoveBidPriceLevel() {
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 =
                anIEXPriceLevelUpdateMessage().withSize(200).build();
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 =
                anIEXPriceLevelUpdateMessage().withSize(0).build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_1);
        assertThat(orderBook.getBidLevels().get(0).getSize()).isEqualTo(iexPriceLevelUpdateMessage_1.getSize());

        orderBook.priceLevelUpdate(iexPriceLevelUpdateMessage_2);
        assertThat(orderBook.getBidLevels()).isEmpty();
    }

    @Test
    public void shouldRemoveAskPriceLevel() {
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_1 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(DeepMessageType.PRICE_LEVEL_UPDATE_SELL)
                .withSize(200)
                .build();
        final PriceLevelUpdateMessage iexPriceLevelUpdateMessage_2 = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(DeepMessageType.PRICE_LEVEL_UPDATE_SELL)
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
        final PriceLevelUpdateMessage priceLevelUpdateMessage = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(DeepMessageType.PRICE_LEVEL_UPDATE_SELL)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(priceLevelUpdateMessage);

        final PriceLevel priceLevel = orderBook.getBestAskOffer();
        assertThat(priceLevel.getTimestamp()).isEqualTo(priceLevelUpdateMessage.getTimestamp());
        assertThat(priceLevel.getSize()).isEqualTo(priceLevelUpdateMessage.getSize());
        assertThat(priceLevel.getPrice()).isEqualTo(priceLevelUpdateMessage.getPrice());
        assertThat(orderBook.getBidLevels()).isEmpty();
    }

    @Test
    public void shouldSuccessfullyReturnBestBid() {
        final PriceLevelUpdateMessage priceLevelUpdateMessage = defaultIEXPriceLevelUpdateMessage();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        orderBook.priceLevelUpdate(priceLevelUpdateMessage);

        final PriceLevel priceLevel = orderBook.getBestBidOffer();
        assertThat(priceLevel.getTimestamp()).isEqualTo(priceLevelUpdateMessage.getTimestamp());
        assertThat(priceLevel.getSize()).isEqualTo(priceLevelUpdateMessage.getSize());
        assertThat(priceLevel.getPrice()).isEqualTo(priceLevelUpdateMessage.getPrice());
        assertThat(orderBook.getAskLevels()).isEmpty();
    }

    @Test
    public void shouldThrowExceptionForUnknownMessageType() {
        final PriceLevelUpdateMessage priceLevelUpdateMessage = anIEXPriceLevelUpdateMessage()
                .withIEXMessageType(CommonMessageType.OPERATIONAL_HALT_STATUS)
                .build();
        final IEXOrderBook orderBook = new IEXOrderBook(TEST_SYMBOL);

        assertThatThrownBy(() -> orderBook.priceLevelUpdate(priceLevelUpdateMessage))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    public void shouldThrowAnExceptionForUnknownEventFlag() {
        assertThatThrownBy(() ->
                        anIEXPriceLevelUpdateMessage().withIEXEventFlag(null).build())
                .isInstanceOf(IllegalArgumentException.class);
    }
}
