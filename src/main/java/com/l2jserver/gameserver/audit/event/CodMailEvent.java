package com.l2jserver.gameserver.audit.event;

import static com.l2jserver.gameserver.audit.event.Item.itemsToJson;

import com.l2jserver.gameserver.model.items.instance.L2ItemInstance;
import java.util.List;
import java.util.stream.Collectors;

public class CodMailEvent extends Event {
    private final int senderId;
    private final int receiverId;
    private final List<Item> items;
    private final long adenaPaid; // сумма адены, уплаченная получателем

    public CodMailEvent(int senderId, int receiverId, List<L2ItemInstance> items, long adenaPaid) {
        super();
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.items = items.stream().map(item -> new Item(item.getObjectId(), item.getCount())).collect(Collectors.toList());
        this.adenaPaid = adenaPaid;
    }

    @Override
    public String toJson() {
        return String.format(
                "{\"event_id\":\"%s\",\"timestamp\":\"%s\",\"event_type\":\"COD_MAIL\"," +
                        "\"sender_id\":%d,\"receiver_id\":%d,\"items\":%s,\"adena_paid\":%d}",
                eventId, timestamp, senderId, receiverId, itemsToJson(items), adenaPaid
        );
    }
}
