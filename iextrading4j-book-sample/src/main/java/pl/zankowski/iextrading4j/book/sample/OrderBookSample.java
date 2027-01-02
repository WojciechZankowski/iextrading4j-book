package pl.zankowski.iextrading4j.book.sample;

import java.io.IOException;
import org.pcap4j.core.NotOpenException;
import org.pcap4j.core.PacketListener;
import org.pcap4j.core.PcapHandle;
import org.pcap4j.core.PcapNativeException;
import org.pcap4j.core.Pcaps;
import org.pcap4j.packet.Packet;
import pl.zankowski.iextrading4j.book.IEXOrderBook;
import pl.zankowski.iextrading4j.hist.api.message.DeepMessage;
import pl.zankowski.iextrading4j.hist.equities.deep.DeepMessageBlock;
import pl.zankowski.iextrading4j.hist.equities.deep.trading.PriceLevelUpdateMessage;

public class OrderBookSample {

    private final OrderBookStore orderBookStore = new OrderBookStore();

    public static void main(String[] args)
            throws IOException, PcapNativeException, InterruptedException, NotOpenException {
        final OrderBookSample orderBookSample = new OrderBookSample();
        orderBookSample.readDEEPSample();
    }

    private void readDEEPSample() throws PcapNativeException, NotOpenException, InterruptedException {
        final PcapHandle handle = Pcaps.openOffline("path_to_pcap", PcapHandle.TimestampPrecision.NANO);

        handle.loop(-1, new PacketListener() {
            @Override
            public void gotPacket(Packet packet) {
                final byte[] data =
                        packet.getPayload().getPayload().getPayload().getRawData();
                final DeepMessageBlock block = DeepMessageBlock.createIEXSegment(data);

                for (final DeepMessage iexMessage : block.getMessages()) {
                    if (iexMessage instanceof PriceLevelUpdateMessage) {
                        final PriceLevelUpdateMessage priceLevelUpdateMessage = (PriceLevelUpdateMessage) iexMessage;
                        final IEXOrderBook iexOrderBook = orderBookStore
                                .getOrderBook(priceLevelUpdateMessage.getSymbol())
                                .orElseGet(() -> new IEXOrderBook(priceLevelUpdateMessage.getSymbol()));
                        iexOrderBook.priceLevelUpdate(priceLevelUpdateMessage);
                        orderBookStore.updateOrderBook(iexOrderBook);

                        if (iexOrderBook.getSymbol().equals("AAPL")) {
                            System.out.println(iexOrderBook);
                        }
                    }
                }
            }
        });

        handle.close();
    }
}
