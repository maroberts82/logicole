package logicole.servers.communications.business.X12;

import logicole.common.general.util.DateUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.sql.Timestamp;
import java.util.Date;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class X12DateProcessorTest {
    @Spy
    @InjectMocks
    private X12DateProcessor dateProcessorSpy;

    @Mock
    private DateUtil dateUtil;

    @Test
    public void runSixDigitX12DateValueTest() {
        String isaDate;

        when(dateUtil.getCurrentUTCDate()).thenReturn(new Date());

        isaDate = dateProcessorSpy.getSixDigitX12DateValue();

        assertNotNull(isaDate);
        assertTrue(isaDate.length() == 6);

        System.out.println("ISA date = " + isaDate);
    }

    @Test
    public void runEightDigitX12DateValueTest() {
        String gsDate;

        when(dateUtil.getCurrentUTCDate()).thenReturn(new Date());
        gsDate = dateProcessorSpy.getEightDigitX12DateValue();

         assertNotNull(gsDate);
        assertTrue(gsDate.length() == 8);

        System.out.println("GS date = " + gsDate);
    }

    @Test
    public void runFourDigitX12TimeFormatTest() {
        String x12Time;

        when(dateUtil.getCurrentUTCTimestamp()).thenReturn(new Timestamp(new Date().getTime()));

        x12Time = dateProcessorSpy.getFourDigitX12TimeFormat();

        assertNotNull(x12Time);
        assertTrue(x12Time.length() == 4);

        System.out.println("X12 Time = " + x12Time);
    }
}
