package com.l2jserver.gameserver.audit.event;

import static com.l2jserver.gameserver.audit.event.Item.itemsToJson;

import com.l2jserver.gameserver.model.TradeItem;
import java.util.List;
import java.util.stream.Collectors;

public class TradeEvent extends Event {
    private final int player1Id;
    private final int player2Id;
    private final List<Item> player1Items;
    private final List<Item> player2Items;

    public TradeEvent(int player1Id, int player2Id,
                      List<TradeItem> player1Items, List<TradeItem> player2Items) {
        super();
        this.player1Id = player1Id;
        this.player2Id = player2Id;
        this.player1Items = player1Items.stream().map(tradeItem -> new Item(tradeItem.getObjectId(), tradeItem.getCount())).collect(Collectors.toList());
        this.player2Items = player2Items.stream().map(tradeItem -> new Item(tradeItem.getObjectId(), tradeItem.getCount())).collect(Collectors.toList());
    }

    @Override
    public String toJson() {
        return String.format(
                "{\"event_id\":\"%s\",\"timestamp\":\"%s\",\"event_type\":\"TRADE\"," +
                        "\"player1_id\":%d,\"player2_id\":%d,\"player1_items\":%s,\"player2_items\":%s}",
                eventId, timestamp, player1Id, player2Id,
                itemsToJson(player1Items), itemsToJson(player2Items)
        );
    }
}
