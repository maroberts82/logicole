package logicole.common.servers.persistence;

import com.mongodb.MongoClient;
import com.mongodb.MongoClientOptions;
import com.mongodb.MongoCredential;
import com.mongodb.ReadConcern;
import com.mongodb.ReadConcernLevel;
import com.mongodb.ReadPreference;
import com.mongodb.ServerAddress;
import com.mongodb.WriteConcern;
import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.converter.MonetaryValueCodecProvider;
import logicole.common.servers.persistence.converter.TreeLocationCodec;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

import static org.bson.codecs.configuration.CodecRegistries.fromCodecs;
import static org.bson.codecs.configuration.CodecRegistries.fromProviders;
import static org.bson.codecs.configuration.CodecRegistries.fromRegistries;

@ApplicationScoped
public class MongoProvider {

    private static final String LOG_FORMAT = "DB Hosts: %s, DB Replica-Set: %s, Database: %s";
    private static final String READ_CONCERN_LINEARIZABLE = "LINEARIZABLE";
    private static final String READ_CONCERN_LOCAL = "LOCAL";
    private static final String READ_CONCERN_MAJORITY = "MAJORITY";
    private static final String READ_PREF_SECONDARY_PREFERRED = "SECONDARYPREFERRED";
    private static final String READ_PREF_PRIMARY_PREFERRED = "PRIMARYPREFERRED";
    private MongoClient mongoClient;

    @Inject
    private ConfigurationManager configurationManager;
    @Inject
    private ILogger logger;

    private String database;
    private String mongoDbHosts = null;
    private String mongoDbRepSet = null;
    private String mongoUserId = null;
    private String mongoUserPw = null;
    private String mongoAdminDb = "admin";
    private String mongoSsl = "true";
    private int mongoConnectTimeoutMS = 10000;
    private int mongoSocketTimeoutMS = 0;
    private String mongoW = "majority";
    private String mongoJournal = null;
    private int mongoMaxPoolSize = 100;
    private int mongoMinPoolSize = 0;
    private int mongoLocalThresholdMs = 15;
    private int mongoServerSelectionTimeoutMs = 30000;
    private int mongoHeartbeatFreqMs = 10000;

    private ReadConcern readConcern;
    private ReadPreference readPreference;
    private boolean mongoRetryWrites = true;

    @PostConstruct
    public void start() {
        mongoDbHosts = configurationManager.getMongoHosts();
        mongoDbRepSet = configurationManager.getMongoRepSet();
        mongoUserId = configurationManager.getMongoUserId();
        mongoUserPw = configurationManager.getMongoUserPassword();
        mongoAdminDb = configurationManager.getMongoAdminDb();
        logger.info(String.format(LOG_FORMAT, mongoDbHosts, mongoDbRepSet, database));

        if (mongoAdminDb.isEmpty()) {
            mongoAdminDb = "admin";
        }

        mongoJournal = configurationManager.getMongoJournal();
        mongoW = configurationManager.getMongoW();
        mongoConnectTimeoutMS = configurationManager.getMongoConnectTimeoutMS();
        mongoSocketTimeoutMS = configurationManager.getMongoSocketTimeoutMS();
        mongoSsl = configurationManager.getMongoSsl();
        mongoMaxPoolSize = configurationManager.getMongoMaxPoolSize();
        mongoMinPoolSize = configurationManager.getMongoMinPoolSize();
        mongoLocalThresholdMs = configurationManager.getMongoLocalThresholdMs();
        mongoServerSelectionTimeoutMs = configurationManager.getMongoServerSelectionTimeoutMs();
        mongoHeartbeatFreqMs = configurationManager.getMongoHeartbeatFreqMs();
        mongoRetryWrites = configurationManager.getMongoRetryWrites();

        readConcern = getReadConcernObj(configurationManager.getMongoReadConcernLevel());
        readPreference = getReadPreferenceObj(configurationManager.getMongoReadPreference());

    }

    @PreDestroy
    public void stop() {
        if (mongoClient != null) {
            logger.info("********** Closing the mongo client and it's connections **********");
            mongoClient.close();
        }
    }

    private ReadConcern getReadConcernObj(@NotNull String mongoReadConcernLevel) {
        ReadConcern readConcernObj;
        String readConcernStr = mongoReadConcernLevel.toUpperCase();
        switch (readConcernStr) {
            case READ_CONCERN_MAJORITY:
                readConcernObj = ReadConcern.MAJORITY;
                break;
            case READ_CONCERN_LINEARIZABLE:
                readConcernObj = ReadConcern.LINEARIZABLE;
                break;
            case READ_CONCERN_LOCAL:
                readConcernObj = ReadConcern.LOCAL;
                break;
            default:
                readConcernObj = ReadConcern.DEFAULT;
        }
        return readConcernObj;
    }

    private ReadPreference getReadPreferenceObj(@NotNull String mongoReadPreference) {
        ReadPreference readPreference;
        String readPreferenceString = mongoReadPreference.toUpperCase();
        switch (readPreferenceString) {
            case READ_PREF_SECONDARY_PREFERRED:
                readPreference = ReadPreference.secondaryPreferred();
                break;
            case READ_PREF_PRIMARY_PREFERRED:
                readPreference = ReadPreference.primaryPreferred();
                break;
            default:
                readPreference = ReadPreference.secondaryPreferred();
        }
        return readPreference;
    }

    public MongoClient getMongoClient() {
        if (mongoClient == null) {
            if (!StringUtil.isEmptyOrNull(mongoUserId) && !StringUtil.isEmptyOrNull(mongoUserPw)) {
                mongoClient = new MongoClient(getHosts(), getCredential(), getClientOptions());
            } else {
                mongoClient = new MongoClient(getHosts(), getClientOptions());
            }
            logger.info("Starting new MongoClient, Hosts: {}, Replica-Set: {}, Database: {}", mongoDbHosts, mongoDbRepSet, database);
        }
        return mongoClient;
    }

    private CodecRegistry getCodecRegistry() {
        CodecRegistry defaultCodecRegistry = MongoClient.getDefaultCodecRegistry();

        MonetaryValueCodecProvider monetaryValueCodecProvider = new MonetaryValueCodecProvider();
        final CodecRegistry monetaryCodecRegistry = CodecRegistries.fromRegistries(CodecRegistries.fromProviders(monetaryValueCodecProvider));

        // Default POJO CodecRegistry to use for other Java classes (i.e. Pojos)
        final CodecRegistry pojoCodecRegistry = fromRegistries(defaultCodecRegistry,
                fromProviders(PojoCodecProvider.builder().automatic(true).build()));

        TreeLocationCodec treeLocationCode = new TreeLocationCodec(pojoCodecRegistry);


        // Combine them into a single, bigger CodecRegistry
        // NOTE: must put the monetaryCodecRegistry first, before the pojoCodeRegistry!
        return CodecRegistries.fromRegistries(
                monetaryCodecRegistry,
                fromCodecs(treeLocationCode),
                pojoCodecRegistry);

    }

    private MongoClientOptions getClientOptions() {
        MongoClientOptions.Builder builder = MongoClientOptions.builder();

        CodecRegistry pojoCodecRegistry = getCodecRegistry();
        builder.codecRegistry(pojoCodecRegistry);

        if (!StringUtil.isEmptyOrNull(mongoDbRepSet)) {
            builder.requiredReplicaSetName(mongoDbRepSet);
        }

        if (!StringUtil.isEmptyOrNull(mongoSsl)) {
            boolean sslEnabled = Boolean.parseBoolean(mongoSsl);
            builder.sslEnabled(sslEnabled);
        }

        if (!StringUtil.isEmptyOrNull(mongoJournal) && Boolean.parseBoolean(mongoJournal)) {
            builder.writeConcern(WriteConcern.JOURNALED);
        }

        if (!StringUtil.isEmptyOrNull(mongoW) && mongoW.equalsIgnoreCase(ReadConcernLevel.MAJORITY.toString())) {
            if (!StringUtil.isEmptyOrNull(mongoJournal) && Boolean.parseBoolean(mongoJournal)) {
                builder.writeConcern(WriteConcern.MAJORITY.withJournal(true));
            } else {
                builder.writeConcern(WriteConcern.MAJORITY.withJournal(false));
            }
        }

        if (mongoHeartbeatFreqMs > 0) {
            builder.heartbeatFrequency(mongoHeartbeatFreqMs);
        }
        if (mongoMaxPoolSize > 0) {
            builder.connectionsPerHost(mongoMaxPoolSize);
        }

        builder.connectTimeout(mongoConnectTimeoutMS);
        builder.socketTimeout(mongoSocketTimeoutMS);
        builder.localThreshold(mongoLocalThresholdMs);
        builder.serverSelectionTimeout(mongoServerSelectionTimeoutMs);

        builder.minConnectionsPerHost(mongoMinPoolSize);

        builder.readConcern(readConcern);
        builder.readPreference(readPreference);

        builder.retryWrites(mongoRetryWrites);

        return builder.build();

    }

    private MongoCredential getCredential() {
        return MongoCredential.createScramSha1Credential(mongoUserId,
                mongoAdminDb,
                mongoUserPw.toCharArray());
    }

    private List<ServerAddress> getHosts() {
        List<ServerAddress> hosts = new ArrayList<>();

        String[] items = mongoDbHosts.split("\\s*,\\s*");
        for (String item : items) {
            String[] host = item.split(":", 2);
            String hostName = host[0];
            Integer portNumber = Integer.parseInt(host[1]);
            hosts.add(new ServerAddress(hostName, portNumber));
        }

        return hosts;
    }

    public void setDatabase(String database) {
        this.database = database;
    }

}
