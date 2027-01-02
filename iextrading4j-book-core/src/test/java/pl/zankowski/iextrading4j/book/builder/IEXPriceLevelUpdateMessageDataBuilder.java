package pl.zankowski.iextrading4j.book.builder;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import pl.zankowski.iextrading4j.hist.api.MessageTypeCode;
import pl.zankowski.iextrading4j.hist.api.field.Price;
import pl.zankowski.iextrading4j.hist.api.util.ByteConverter;
import pl.zankowski.iextrading4j.hist.equities.deep.DeepMessageType;
import pl.zankowski.iextrading4j.hist.equities.deep.trading.PriceLevelUpdateMessage;
import pl.zankowski.iextrading4j.hist.equities.deep.trading.field.EventFlag;

public class IEXPriceLevelUpdateMessageDataBuilder {

    private static final byte INVALID_EVENT_FLAG = (byte) 0xFF;

    private MessageTypeCode iexMessageType = DeepMessageType.PRICE_LEVEL_UPDATE_BUY;
    private EventFlag eventFlag = EventFlag.EVENT_PROCESSING_COMPLETE;
    private long timestamp = 14875433212L;
    private String symbol = "AAPL";
    private int size = 100;
    private Price iexPrice = new Price(17532L);

    public static PriceLevelUpdateMessage defaultIEXPriceLevelUpdateMessage() {
        return anIEXPriceLevelUpdateMessage().build();
    }

    public static IEXPriceLevelUpdateMessageDataBuilder anIEXPriceLevelUpdateMessage() {
        return new IEXPriceLevelUpdateMessageDataBuilder();
    }

    public IEXPriceLevelUpdateMessageDataBuilder withIEXMessageType(final MessageTypeCode iexMessageType) {
        this.iexMessageType = iexMessageType;
        return this;
    }

    public IEXPriceLevelUpdateMessageDataBuilder withIEXEventFlag(final EventFlag eventFlag) {
        this.eventFlag = eventFlag;
        return this;
    }

    public IEXPriceLevelUpdateMessageDataBuilder withTimestamp(final long timestamp) {
        this.timestamp = timestamp;
        return this;
    }

    public IEXPriceLevelUpdateMessageDataBuilder withSize(final int size) {
        this.size = size;
        return this;
    }

    public IEXPriceLevelUpdateMessageDataBuilder withSymbol(final String symbol) {
        this.symbol = symbol;
        return this;
    }

    public IEXPriceLevelUpdateMessageDataBuilder withIEXPrice(final Price iexPrice) {
        this.iexPrice = iexPrice;
        return this;
    }

    public PriceLevelUpdateMessage build() {
        final ByteBuffer message =
                ByteBuffer.allocate(PriceLevelUpdateMessage.LENGTH).order(ByteOrder.LITTLE_ENDIAN);
        message.put((byte) 0);
        message.put(eventFlag == null ? INVALID_EVENT_FLAG : eventFlag.getCode());
        message.putLong(timestamp);
        message.put(ByteConverter.convertToRightPaddedString(symbol, 8));
        message.putInt(size);
        message.putLong(iexPrice.getNumber());
        return PriceLevelUpdateMessage.createIEXMessage(iexMessageType, message.array());
    }
}
