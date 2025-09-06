package com.l2jserver.gameserver.dao.ch;

import com.clickhouse.client.api.Client;
import com.l2jserver.gameserver.audit.DealAudit;
import com.l2jserver.gameserver.config.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class ChDao {

    private static final Logger LOG = LoggerFactory.getLogger(ChDao.class);

    private final Client client;

    private ChDao() {
        client = new Client.Builder()
                .addEndpoint(Configuration.clickHouse().getURL())
                .setUsername(Configuration.clickHouse().getUser())
                .setPassword(Configuration.clickHouse().getPassword())
                .build();
        //client.register(Event.class, tableSchema); - вариант если бы писал не жсонами а пожошками(но они тогда не явно во что серализуются)
        //лучше вообще писать бинарным инпут стримом, делал так в одном из проектов, тут ради скорости сделал дефолтный бойлерплейтный подход
    }

    public void insertTradeDeals(List<String> batch) {
        insert("TRADE_DEALS", batch);
    }

    public void inertPrivateStoreDeals(List<String> batch) {
        insert("PRIVATE_STORE_DEALS", batch);
    }

    public void insertMailDeals(List<String> batch) {
        insert("MAIL_DEALS", batch);
    }

    private void insert(String tableName, List<String> batch) {
        try {
            client.insert(tableName, batch).get();
            LOG.debug(String.format("batch for table %s inserted", tableName));
        } catch (ExecutionException | InterruptedException e) {
            e.printStackTrace();
            LOG.error(e.getMessage());
        } catch (RuntimeException e) {
            LOG.error("unexpected error, check CH");
        }
    }

    private static class SingletonHelper {
        private static final ChDao INSTANCE = new ChDao();
    }

    public static ChDao getInstance() {
        return SingletonHelper.INSTANCE;
    }


}
