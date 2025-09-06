package com.l2jserver.gameserver.audit;

import com.l2jserver.gameserver.audit.event.CodMailEvent;
import com.l2jserver.gameserver.audit.event.Event;
import com.l2jserver.gameserver.audit.event.PrivateStoreEvent;
import com.l2jserver.gameserver.audit.event.TradeEvent;
import com.l2jserver.gameserver.dao.ch.ChDao;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DealAudit {

    private static final Logger LOG = LoggerFactory.getLogger(DealAudit.class);


    private final Queue<Event> tradeDealBuffer = new ConcurrentLinkedQueue<>();
    private final Queue<Event> privateStoreDealBuffer = new ConcurrentLinkedQueue<>();
    private final Queue<Event> mailDealBuffer = new ConcurrentLinkedQueue<>();
    private final int BATCH_SIZE = 100;
    private final long MAX_INTERVAL_MS = 5000;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(3);

    private DealAudit() {
        scheduler.scheduleAtFixedRate(this::flushTradeDeal, 0, MAX_INTERVAL_MS, TimeUnit.MILLISECONDS);
        scheduler.scheduleAtFixedRate(this::flushPrivateStoreDeal, 0, MAX_INTERVAL_MS, TimeUnit.MILLISECONDS);
        scheduler.scheduleAtFixedRate(this::flushMailDeal, 0, MAX_INTERVAL_MS, TimeUnit.MILLISECONDS);
    }

    public void logTradeDeal(TradeEvent event) {
        tradeDealBuffer.add(event);
        LOG.debug("logTradeDeal event added to queue");
        if (tradeDealBuffer.size() >= BATCH_SIZE) {
            LOG.debug("tradeDealBuffer reached max size, try to flush");
            flushTradeDeal();
        }
    }

    public void logPrivateStoreDeal(PrivateStoreEvent event) {
        privateStoreDealBuffer.add(event);
        LOG.debug("logPrivateStoreDeal event added to queue");
        if (privateStoreDealBuffer.size() >= BATCH_SIZE) {
            LOG.debug("logPrivateStoreDeal reached max size, try to flush");
            flushPrivateStoreDeal();
        }
    }

    public void logMailDeal(CodMailEvent event) {
        mailDealBuffer.add(event);
        LOG.debug("logMailDeal event added to queue");
        if (mailDealBuffer.size() >= BATCH_SIZE) {
            LOG.debug("logMailDeal reached max size, try to flush");
            flushMailDeal();
        }
    }

    private void flushTradeDeal() {
        List<String> batch = batchQueueToEventList(tradeDealBuffer);
        if (!batch.isEmpty()) {
            ChDao.getInstance().insertTradeDeals(batch);
        }
    }

    private void flushPrivateStoreDeal() {
        List<String> batch = batchQueueToEventList(privateStoreDealBuffer);
        if (!batch.isEmpty()) {
            ChDao.getInstance().inertPrivateStoreDeals(batch);
        }
    }

    private void flushMailDeal() {
        List<String> batch = batchQueueToEventList(mailDealBuffer);
        if (!batch.isEmpty()) {
            ChDao.getInstance().insertMailDeals(batch);
        }
    }

    private List<String> batchQueueToEventList(Queue<Event> tradeDealBuffer) {
        List<String> batch = new ArrayList<>();
        while (!tradeDealBuffer.isEmpty() && batch.size() < BATCH_SIZE) {
            Event e = tradeDealBuffer.poll();
            if (e != null) {
                batch.add(e.toJson());//дешевле конечно не жсон будет инсертить, но уже время поджимало, там просто сделал быстрее
            }
        }
        return batch;
    }

    private static class SingletonHelper {
        private static final DealAudit INSTANCE = new DealAudit();
    }

    public static DealAudit getInstance() {
        return DealAudit.SingletonHelper.INSTANCE;
    }
}
