package logicole.gateway.services.user.sync;

import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.user.UserRequirementRef;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.services.user.UserRequestService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class UserRequirementSyncProcessorTest {

    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private UserRequestService userRequestService;

    private UserRequirementRef userRequirementRefUpdate;

    @Spy
    @InjectMocks
    private UserRequestRequirementSyncProcessor spy;

    @Before
    public void before() {
        setup();
    }

    private void setup() {
        userRequirementRefUpdate = new UserRequirementRef();
        userRequirementRefUpdate.id = "5c3653cc93f521351a7770f6";
        userRequirementRefUpdate.name = "Upload Training Cert";
    }

    @Test
    public void testProcessUpdate() throws IOException, ObjectNotFoundException {

        JSONUtil localJsonUtil = new JSONUtil();

        DataReferenceUpdate dataReferenceUpdate = new DataReferenceUpdate(
                EReferences.USER_REQUEST_REQUIREMENT.name(), localJsonUtil.serialize(userRequirementRefUpdate), false);

        // Setup expected behavior
        when(jsonUtil.deserialize(anyString(), any())).thenCallRealMethod();

        // Run the method
        spy.process(dataReferenceUpdate);

        verify(spy).process(dataReferenceUpdate);
    }
}
