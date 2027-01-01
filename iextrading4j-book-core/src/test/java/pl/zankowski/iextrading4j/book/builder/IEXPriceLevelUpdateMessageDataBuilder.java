package pl.zankowski.iextrading4j.book.builder;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import pl.zankowski.iextrading4j.hist.api.IEXMessageType;
import pl.zankowski.iextrading4j.hist.api.field.IEXPrice;
import pl.zankowski.iextrading4j.hist.api.util.IEXByteConverter;
import pl.zankowski.iextrading4j.hist.deep.trading.field.IEXEventFlag;
import pl.zankowski.iextrading4j.hist.deep.trading.IEXPriceLevelUpdateMessage;

public class IEXPriceLevelUpdateMessageDataBuilder {

    private static final byte INVALID_EVENT_FLAG = (byte) 0xFF;

    private IEXMessageType iexMessageType = IEXMessageType.PRICE_LEVEL_UPDATE_BUY;
    private IEXEventFlag iexEventFlag = IEXEventFlag.EVENT_PROCESSING_COMPLETE;
    private long timestamp = 14875433212L;
    private String symbol = "AAPL";
    private int size = 100;
    private IEXPrice iexPrice = new IEXPrice(17532L);

    public static IEXPriceLevelUpdateMessage defaultIEXPriceLevelUpdateMessage() {
        return anIEXPriceLevelUpdateMessage().build();
    }

    public static IEXPriceLevelUpdateMessageDataBuilder anIEXPriceLevelUpdateMessage() {
        return new IEXPriceLevelUpdateMessageDataBuilder();
    }

    public IEXPriceLevelUpdateMessageDataBuilder withIEXMessageType(final IEXMessageType iexMessageType) {
        this.iexMessageType = iexMessageType;
        return this;
    }

    public IEXPriceLevelUpdateMessageDataBuilder withIEXEventFlag(final IEXEventFlag iexEventFlag) {
        this.iexEventFlag = iexEventFlag;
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

    public IEXPriceLevelUpdateMessageDataBuilder withIEXPrice(final IEXPrice iexPrice) {
        this.iexPrice = iexPrice;
        return this;
    }

    public IEXPriceLevelUpdateMessage build() {
        final ByteBuffer message = ByteBuffer.allocate(IEXPriceLevelUpdateMessage.LENGTH).order(ByteOrder.LITTLE_ENDIAN);
        message.put((byte) 0);
        message.put(iexEventFlag == null ? INVALID_EVENT_FLAG : iexEventFlag.getCode());
        message.putLong(timestamp);
        message.put(IEXByteConverter.convertToRightPaddedString(symbol, 8));
        message.putInt(size);
        message.putLong(iexPrice.getNumber());
        return IEXPriceLevelUpdateMessage.createIEXMessage(iexMessageType, message.array());
    }
}
