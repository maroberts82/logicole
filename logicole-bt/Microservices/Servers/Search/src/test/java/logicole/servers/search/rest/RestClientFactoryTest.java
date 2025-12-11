package logicole.servers.search.rest;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import logicole.common.general.configuration.ConfigurationManager;
import logicole.common.general.logging.ILogger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class RestClientFactoryTest {

    @Mock
    private ConfigurationManager configurationManager;
    @Mock
    private RestClientBuilderFacade restClientBuilderFacade;

    @Mock private ILogger log;

    @InjectMocks
    private RestClientFactory factory;

    @Test
    public void buildRestClientTest() {

        List<String> hosts = new ArrayList<>();
        hosts.add("host");
        when(configurationManager.getEsHost()).thenReturn(hosts);
        int port = 10;
        when(configurationManager.getEsPort()).thenReturn(port);
        String user = "user";
        when(configurationManager.getEsUserId()).thenReturn(user);
        String pass = "pass";
        when(configurationManager.getEsPassword()).thenReturn(pass);

        factory.buildRestClient();

        verify(configurationManager).getEsHost();
        verify(configurationManager).getEsPort();
        verify(restClientBuilderFacade).getRestClient(hosts, port, user, pass);
    }
}
