package logicole.servers.search.rest;

import logicole.common.general.exception.FatalProcessingException;
import logicole.servers.search.security.KeyStoreFactory;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.CredentialsProvider;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.nio.client.HttpAsyncClientBuilder;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.ssl.SSLContexts;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.client.RestClientBuilder;

import java.security.*;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.net.ssl.SSLContext;

@ApplicationScoped
public class RestClientBuilderFacade {

    @Inject
    private KeyStoreFactory keyStoreFactory;

    public RestClient getRestClient(List<String> esHostNames, int clientPort, String esUsername, String esPassword) {

        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(AuthScope.ANY, new UsernamePasswordCredentials(esUsername, esPassword));

        HttpHost[] hostArray = getHttpHostArray(esHostNames, clientPort, "http");

        RestClientBuilder builder = RestClient.builder(hostArray).setHttpClientConfigCallback(new RestClientBuilder.HttpClientConfigCallback() {
            @Override
            public HttpAsyncClientBuilder customizeHttpClient(HttpAsyncClientBuilder httpClientBuilder) {
                return httpClientBuilder.setDefaultCredentialsProvider(credentialsProvider);
            }
        });

        return builder.build();

    }

    HttpHost[] getHttpHostArray(List<String> esHostNames, int clientPort, String protocol) {
        HttpHost[] hostArray = new HttpHost[esHostNames.size()];
        for (int i = 0; i < esHostNames.size(); i++) {
            String name = esHostNames.get(i);
            hostArray[i] = new HttpHost(name, clientPort, protocol);
        }
        return hostArray;
    }

    public RestClient getSecuredRestClient(List<String> esHostNames, int clientPort, String esUsername, String esPassword) {

        HttpHost[] hostArray = getHttpHostArray(esHostNames, clientPort, "https");

        KeyStore trustStore = keyStoreFactory.getKeyStore();
        final SSLContext sslContext;
        try {
            SSLContextBuilder sslBuilder = SSLContexts.custom().loadTrustMaterial(trustStore, null);
            sslContext = sslBuilder.build();
        } catch (NoSuchAlgorithmException | KeyStoreException | KeyManagementException e) {
            throw new FatalProcessingException("Unable to build secure client", e);
        }
        final CredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        UsernamePasswordCredentials creds = new UsernamePasswordCredentials(esUsername, esPassword);
        credentialsProvider.setCredentials(AuthScope.ANY, creds);

        RestClientBuilder restClientBuilder = RestClient.builder(hostArray).setHttpClientConfigCallback(new RestClientBuilder.HttpClientConfigCallback() {
            public HttpAsyncClientBuilder customizeHttpClient(HttpAsyncClientBuilder httpClientBuilder) {
                return httpClientBuilder.setSSLContext(sslContext).setDefaultCredentialsProvider(credentialsProvider);
            }
        });

        return restClientBuilder.build();
    }
}
