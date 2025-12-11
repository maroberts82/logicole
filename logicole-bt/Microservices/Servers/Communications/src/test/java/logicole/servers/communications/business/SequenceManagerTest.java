package logicole.servers.communications.business;

import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.commssequence.CommunicationsSequence;
import logicole.servers.communications.dao.CommunicationsSequenceDao;
import logicole.servers.communications.utils.SequenceUtil;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.time.LocalDateTime;
import java.util.Date;

@RunWith(MockitoJUnitRunner.class)
public class SequenceManagerTest {

    @Mock
    private CommunicationsSequenceDao communicationsSequenceDao;

    @Mock
    private CommunicationsSequence communicationsSequence;

    @InjectMocks
    private SequenceManager sequenceManager;

    private SequenceManager sequenceManagerSpy;

    @BeforeClass
    public static void beforeClass() {
    }

    @AfterClass
    public static void afterClass() {
    }

    @Before
    public void setup() {
        sequenceManagerSpy = spy(sequenceManager);
    }

    @After
    public void after() {
    }

    @Test
    public void getNextSequenceForOrgIdTest() {
        String dayOfYear = SequenceUtil.formattedLongToFixedLengthString(LocalDateTime.now().getDayOfYear(), 3);
        communicationsSequence.sequenceName = "58d05811df121dce611abd64_sequence." + dayOfYear;
        communicationsSequence.modifiedDate = new Date();
        communicationsSequence.sequence = 1L;

        when(communicationsSequenceDao.getNextSequence("58d05811df121dce611abd64_sequence." + dayOfYear)).thenReturn(communicationsSequence);

        CommunicationsSequence seq = sequenceManagerSpy.getNextSequenceForOrgId("58d05811df121dce611abd64", "");

        Assert.assertNotNull(seq);
    }

    @Test
    public void getNextUniqueIdForOrgIdTest() {
        communicationsSequence.sequenceName = "58d05811df121dce611abd64_uniqueId";
        communicationsSequence.modifiedDate = new Date();
        communicationsSequence.sequence = 1L;

        when(communicationsSequenceDao.getNextSequence("58d05811df121dce611abd64_uniqueId")).thenReturn(communicationsSequence);

        CommunicationsSequence seq = sequenceManagerSpy.getNextUniqueIdForOrgId("58d05811df121dce611abd64");

        Assert.assertNotNull(seq);
    }

    @Test
    public void getNextCallNumberForOrgIdTest() {
        communicationsSequence.sequenceName = "58d05811df121dce611abd64_callNumber";
        communicationsSequence.modifiedDate = new Date();
        communicationsSequence.sequence = 1L;

        when(communicationsSequenceDao.getNextSequence("58d05811df121dce611abd64_callNumber")).thenReturn(communicationsSequence);

        CommunicationsSequence seq = sequenceManagerSpy.getNextCallNumberForOrgId("58d05811df121dce611abd64");

        Assert.assertNotNull(seq);
    }
}
