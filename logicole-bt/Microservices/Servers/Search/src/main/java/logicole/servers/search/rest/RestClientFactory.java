package logicole.servers.search.rest;

import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.logging.ILogger;
import org.elasticsearch.client.RestClient;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;
import javax.inject.Inject;

@ApplicationScoped
public class RestClientFactory {

    private static final String HTTPS = "https";
    @Inject
    private ConfigurationManager configurationManager;
    @Inject
    private RestClientBuilderFacade restClientBuilderFacade;
    @Inject
    private ILogger log;

    @Produces
    public RestClient buildRestClient() {
        // when we go to clustering we will want to consider adding the client.transport.sniff property
        //https://www.elastic.co/blog/found-java-clients-for-elasticsearch
        List<String> esHostNames = configurationManager.getEsHost();
        int clientPort = configurationManager.getEsPort();
        String userId = configurationManager.getEsUserId();
        String password = configurationManager.getEsPassword();
        log.info("esHostName:" + esHostNames + " esClientPort:" + clientPort + " esClientUserId:" + userId);

        //Elastic Search implementationVersion 5.1.2
        //Settings settings = Settings.builder().put("client.transport.sniff", true).put("cluster.name", clusterName).build();
        //client = new PreBuiltTransportClient(settings).addTransportAddress(new InetSocketTransportAddress(InetAddress.getByName(esHostName), clientPort));
        String protocol = configurationManager.getEsCommunicationProtocol();
        RestClient client;
        if (HTTPS.equalsIgnoreCase(protocol)) {
            client = restClientBuilderFacade.getSecuredRestClient(esHostNames, clientPort, userId, password);
        } else {
            client = restClientBuilderFacade.getRestClient(esHostNames, clientPort, userId, password);
        }
        return client;
    }
}
