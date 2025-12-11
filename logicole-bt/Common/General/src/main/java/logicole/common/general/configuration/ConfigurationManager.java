package logicole.common.general.configuration;

import org.apache.commons.configuration2.Configuration;
import org.apache.commons.configuration2.PropertiesConfiguration;

import javax.enterprise.context.ApplicationScoped;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Properties;
import java.util.Set;

@ApplicationScoped
public class ConfigurationManager {

    private static String[] hiddenNamedConfigurationValues = {
            "dmles.mongo.admin.db",
            "dmles.es.db.userId",
            "dmles.mongo.user.id",
            "dmles.jwt.secretkey.saltstring",
            "dmles.es.keystore.password",
            "dmles.es.db.password",
            "dmles.mongo.user.pw",
            "dmles.postgres.password",
            "dmlss.db.id",
            "dmlss.db.pw",
            "dmles.keystore.password",
            "dmles.truststore.password"
    };

    private static List<String> hiddenNamedValues = Arrays.asList(hiddenNamedConfigurationValues);

    private Configuration configuration;

    public ConfigurationManager(){
        configuration = new PropertiesConfiguration();
        Properties properties = new Properties();
        try (InputStream stream = this.getClass().getResourceAsStream("/config.properties")) {
            properties.load(stream);
        } catch (IOException e) {
            throw new RuntimeException("Could not load configuration properties", e);
        }

        properties.entrySet().forEach(e->configuration.addProperty(e.getKey().toString(), e.getValue()));
    }

    public List<FileConfiguration> getAll() {
        List<FileConfiguration> fileConfigurations;
        Properties prop = new Properties();
        try (InputStream stream = this.getClass().getResourceAsStream("/config.properties")) {
            prop.load(stream);
        } catch (IOException e) {
            throw new RuntimeException("Could not load configuration properties", e);
        }

        fileConfigurations = new ArrayList<>();
        Set<Object> keys = prop.keySet();
        for (Object item : keys) {
            String key = (String) item;
            if(key.equals("btdebug")){
                continue;
            }
            String value = this.obfuscateValue(key, this.getDynamicString(key));
            fileConfigurations.add(new FileConfiguration(key, value));
        }
        return fileConfigurations;
    }

    public String getProjectVersion() {
        return getDynamicString("project.version", "1.0-SNAPSHOT");
    }

    public String getSwaggerHost() {
        return getDynamicString("swagger.host", "localhost");
    }

    public String getSwaggerPort() {
        return getDynamicString("swagger.port", "8080");
    }

    public String getSwaggerSchemes() {
        return getDynamicString("swagger.schemes", "http,https");
    }

    public String getMongoHosts() {
        return getDynamicString("dmles.mongo.hosts");
    }

    public String getLoggingConfigurationFile() {
        return getDynamicString("dmles.logging.configuration.file");
    }

    public String getMongoRepSet() {
        return getDynamicString("dmles.mongo.repset");
    }

    public String getMongoUserId() {
        return getDynamicString("dmles.mongo.user.id");
    }

    public String getMongoUserPassword() {
        return getDynamicString("dmles.mongo.user.pw");
    }

    public String getJwtSecretKeySaltString() {
        return getDynamicString("dmles.jwt.secretkey.saltstring");
    }

    public String getDmlesAppHost() {
        return getDynamicString("dmles.app.host");
    }

    public int getEsPort() {
        return getDynamicInt("dmles.es.db.port");
    }

    public List<String> getEsHost() {
        return getDynamicStrings("dmles.es.db.host");
    }

    public String getEsVersion() {
        return getDynamicString("dmles.es.db.version");
    }

    public String getEsUserId() {
        return getDynamicString("dmles.es.db.userId");
    }

    public String getEsPassword() {
        return getDynamicString("dmles.es.db.password");
    }

    public String getEsCommunicationProtocol() {
        return getDynamicString("dmles.es.protocol");
    }

    public String getEsKeyStorePath() {
        return getDynamicString("dmles.es.keystore.path");
    }

    public String getEsKeyStorePassword() {
        return getDynamicString("dmles.es.keystore.password");
    }

    public String getKeyStorePath() {
        return getDynamicString("dmles.keystore.path");
    }

    public String getKeyStorePassword() {
        return getDynamicString("dmles.keystore.password");
    }

    public String getTrustStorePath() {
        return getDynamicString("dmles.truststore.path");
    }

    public String getTrustStorePassword() {
        return getDynamicString("dmles.truststore.password");
    }

    public String getMailInviteURL() {
        return getDynamicString("dmles.invitation.url");
    }

    public String getPkiDnUpdateURL() {
        return getDynamicString("dmles.updatePkiDn.url");
    }

    public String getGroupMailInviteURL() {
        return getDynamicString("dmles.groupInvitation.url");
    }

    public String getUserRequestURL() {
        return getDynamicString("dmles.userRequest.url");
    }

    public int getEsMaxResults() {
        return getDynamicInt("dmles.es.maxResults");
    }

    public String getClusterName() {
        return getDynamicString("dmles.es.cluster.name");
    }

    public String getBtPermissionCheckMode() {
        return getDynamicString("dmles.bt.permission.check");
    }

    public String getMongoSsl() {
        return getDynamicString("dmles.mongo.ssl");
    }

    public int getMongoConnectTimeoutMS() {
        return getDynamicInt("dmles.mongo.connect.timeout.ms");
    }

    public int getMongoSocketTimeoutMS() {
        return getDynamicInt("dmles.mongo.socket.timeout.ms");
    }

    public String getMongoW() {
        return getDynamicString("dmles.mongo.w");
    }

    public String getMongoJournal() {
        return getDynamicString("dmles.mongo.journal");
    }

    public String getMongoAdminDb() {
        return getDynamicString("dmles.mongo.admin.db");
    }

    public int getMongoMaxPoolSize() {
        return getDynamicInt("dmles.mongo.maxPoolSize");
    }

    public int getMongoMinPoolSize() {
        return getDynamicInt("dmles.mongo.minPoolSize");
    }

    public int getMongoMaxStalenessSecs() {
        return getDynamicInt("dmles.mongo.maxStalenessSeconds");
    }

    public int getMongoLocalThresholdMs() {
        return getDynamicInt("dmles.mongo.localThresholdMS");
    }

    public int getMongoServerSelectionTimeoutMs() {
        return getDynamicInt("dmles.mongo.serverSelectionTimeoutMS");
    }

    public int getMongoHeartbeatFreqMs() {
        return getDynamicInt("dmles.mongo.heartbeatFrequencyMS");
    }

    public boolean getMongoRetryWrites() {
        return getDynamicBoolean("dmles.mongo.retryWrites", true);
    }

    public String getMongoReadConcernLevel() {
        return getDynamicString("dmles.mongo.readConcernLevel");
    }

    public String getMongoReadPreference() {
        return getDynamicString("dmles.mongo.readPreference");
    }

    public String getAppBaseUrl() {
        return getDynamicString("dmles.app.base.url");
    }

    public String getNifiBaseUrl() {
        return getDynamicString("dmles.nifi.base.url");
    }

    public String getEhrTempDirectory() {
        return this.getDynamicString("dmles.ehr.tempDirectory");
    }

    public String getDmlssDbId() {
        return this.getDynamicString("dmlss.db.id");
    }

    public String getDmlssDbPw() {
        return this.getDynamicString("dmlss.db.pw");
    }

    public String getPostgresqlServer() {
        return this.getDynamicString("postgresql.server");
    }

    public String getPostgresqlUserid() {
        return this.getDynamicString("postgresql.userid");
    }

    public String getPostgresqlPassword() {
        return this.getDynamicString("postgresql.password");
    }

    public String getRedisHostName() {
        return this.getDynamicString("dmles.redis.host.name");
    }

    public int getRedisPort() {
        return getDynamicInt("dmles.redis.host.port");
    }

    public String getRedisPassword() {
        return this.getDynamicString("dmles.redis.host.password");
    }

    public String getRedisClusterName() {
        return this.getDynamicString("dmles.redis.cluster.name");
    }

    public String getRedisSentinals() {
        return this.getDynamicString("dmles.redis.cluster.sentinals");
    }

    public String getKafkaBootstrapServers() {
        return this.getDynamicString("dmles.kafka.bootstrap.servers");
    }

    public String getKafkaSecurityProtocol() {
        return this.getDynamicString("dmles.kafka.security.protocol");
    }


    private String obfuscateValue(String name, String value) {
        if (ConfigurationManager.hiddenNamedValues.contains(name)) {
            return "**VALUE HIDDEN**";
        } else {
            return value;
        }

    }

    private List<String> getDynamicStrings(String key) {
        String[] strings = configuration.getString(key).split(",");
        return Arrays.asList(strings);
    }

    private String getDynamicString(String key) {
        return configuration.getString(key);
    }

    private String getDynamicString(String key, String defaultValue) {
        String result = configuration.getString(key);
        return Objects.isNull(result) ? result : key;
    }

    private boolean getDynamicBoolean(String key, boolean defaultIfNotFound) {
        return configuration.getBoolean(key, defaultIfNotFound);
    }

    private boolean getDynamicBoolean(String key) {
        return getDynamicBoolean(key, false);
    }

    private int getDynamicInt(String key) {
        return configuration.getInt(key);
    }

    public String getIasKeyStorePath() {
        return getDynamicString("dmles.ias.keystore.path");
    }

    public String getIasKeyStorePassword() {
        return getDynamicString("dmles.ias.keystore.password");
    }

    public List<String> getAllowedOriginList() {
        String commaSeparatedList = getDynamicString("dmles.allowed.origin.list");
        // Default list of allowed origins is:
        //   * localhost.3200 (Swagger)
        //   * jpsnts1003:44322 (LogiCole EHR Test Page)
        // the dmles.allowed.origin.list property in config.properties will be needed to support external interfaces,
        // such as Cerner/MHS Genesis using the EHR interface
        // Ensure that these entries are in the list even if other values are specified

        List<String> allowedOriginList = null;
        if (commaSeparatedList != null && !commaSeparatedList.isEmpty()) {
            allowedOriginList = Arrays.asList(commaSeparatedList.split(","));
        }

        return allowedOriginList;
    }
}
