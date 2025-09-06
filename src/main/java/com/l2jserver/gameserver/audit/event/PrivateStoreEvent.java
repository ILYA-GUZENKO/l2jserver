package com.l2jserver.gameserver.audit.event;

import static com.l2jserver.gameserver.audit.event.Item.itemsToJson;

import com.l2jserver.gameserver.model.ItemRequest;
import java.util.List;
import java.util.stream.Collectors;

public class PrivateStoreEvent extends Event {
    private final int sellerId;
    private final int buyerId;
    private final List<Item> items;
    private final long totalPrice; // суммарная цена всех предметов

    public PrivateStoreEvent(int sellerId, int buyerId, List<ItemRequest> items, long totalPrice) {
        super();
        this.sellerId = sellerId;
        this.buyerId = buyerId;
        this.items = items.stream().map(itemRequest -> new Item(itemRequest.getObjectId(), itemRequest.getCount())).collect(Collectors.toList());
        this.totalPrice = totalPrice;
    }

    @Override
    public String toJson() {
        return String.format(
                "{\"event_id\":\"%s\",\"timestamp\":\"%s\",\"event_type\":\"PRIVATE_STORE\"," +
                        "\"seller_id\":%d,\"buyer_id\":%d,\"items\":%s,\"total_price\":%d}",
                eventId, timestamp, sellerId, buyerId, itemsToJson(items), totalPrice
        );
    }
}
