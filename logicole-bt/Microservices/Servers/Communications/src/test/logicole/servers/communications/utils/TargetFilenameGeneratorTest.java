package logicole.servers.communications.utils;

import static org.junit.Assert.assertNotNull;

import logicole.common.general.util.DateUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Date;

@RunWith(MockitoJUnitRunner.class)
public class TargetFilenameGeneratorTest {
    private String orgId;
    private String orgLabel;
    private String dayAndSequence;

    @Spy
    @InjectMocks
    private TargetFilenameGenerator targetFilenameGeneratorSpy;

    @Mock
    private DateUtil dateUtil;

    @Before
    public void setup() {
        orgId = "58d05811df121dce611aaa2f";
        orgLabel = "W45MXE";
        dayAndSequence = ".001001";
    }

    @Test
    public void getTargetFilenameForGFEBSTest() {
        doReturn(dayAndSequence).when(targetFilenameGeneratorSpy)
            .getDayOfYearAndSequenceFileExtention(orgId, true);
        String gfebsTargetFilename = targetFilenameGeneratorSpy
            .getTargetFilenameForGFEBS("2091", orgLabel, orgId);

        assertNotNull(gfebsTargetFilename);
        assertTrue(gfebsTargetFilename.equalsIgnoreCase("IGFEBS-2091-W45MXE.001001"));

        System.out.println("GFEBS target filename = " + gfebsTargetFilename);
    }

    @Test
    public void getTargetFilenameForDLATSUserTest() {
        doReturn(dayAndSequence).when(targetFilenameGeneratorSpy)
            .getDayOfYearAndSequenceFileExtention(orgId, true);
        String dlatsUserTargetFilenameEdi = targetFilenameGeneratorSpy.getTargetFilenameForDLATSUser(
            "EDI",
            "DMLSS-xxxx-S",
            orgId);

        String dlatsUserTargetFilenameXml = targetFilenameGeneratorSpy.getTargetFilenameForDLATSUser(
            "XML",
            "DMLSS-xxxx-O",
            orgId);

        String dlatsUserTargetFilenameMils = targetFilenameGeneratorSpy.getTargetFilenameForDLATSUser(
            "MILS",
            "DMLSS-xxxx_mil",
            orgId);

        assertNotNull(dlatsUserTargetFilenameEdi);
        assertTrue(dlatsUserTargetFilenameEdi.equalsIgnoreCase("IDMLSS-xxxx-S.001001"));

        assertNotNull(dlatsUserTargetFilenameXml);
        assertTrue(dlatsUserTargetFilenameXml.equalsIgnoreCase("IXMLDMLSS-xxxx-O.001001"));

        assertNotNull(dlatsUserTargetFilenameXml);
        assertTrue(dlatsUserTargetFilenameMils.equalsIgnoreCase("IMILSDMLSS-xxxx_mil.001001"));

        System.out.println("DLATS EDI User Filename = " + dlatsUserTargetFilenameEdi);
        System.out.println("DSATS XML User Filename = " + dlatsUserTargetFilenameXml);
        System.out.println("DSATS MILS User Filename = " + dlatsUserTargetFilenameMils);
    }

    @Test
    public void getTargetFilenameForSABRSTest() {
        String sabrsTargetFilename821 = targetFilenameGeneratorSpy.getTargetFilenameForSABRS("821", orgLabel);
        String sabrsTargetFilename861 = targetFilenameGeneratorSpy.getTargetFilenameForSABRS("861", orgLabel);
        String sabrsTargetFilenameOBG = targetFilenameGeneratorSpy.getTargetFilenameForSABRS("OBG", orgLabel);
        String sabrsTargetFilenameRCP = targetFilenameGeneratorSpy.getTargetFilenameForSABRS("RCP", orgLabel);

        assertNotNull(sabrsTargetFilename821);
        assertTrue(sabrsTargetFilename821.equalsIgnoreCase("ISABRS-821-W45MXE.TXT"));

        assertNotNull(sabrsTargetFilename861);
        assertTrue(sabrsTargetFilename861.equalsIgnoreCase("ISABRS-861-W45MXE.TXT"));

        assertNotNull(sabrsTargetFilenameOBG);
        assertTrue(sabrsTargetFilenameOBG.equalsIgnoreCase("ISABRS-821-W45MXE.TXT"));

        assertNotNull(sabrsTargetFilenameRCP);
        assertTrue(sabrsTargetFilenameRCP.equalsIgnoreCase("ISABRS-861-W45MXE.TXT"));

        System.out.println("SABRS 821 Target Filename = " + sabrsTargetFilename821);
        System.out.println("SABRS 861 Target Filename = " + sabrsTargetFilename861);
        System.out.println("SABRS OBG Target Filename = " + sabrsTargetFilenameOBG);
        System.out.println("SABRS RCP Target Filename = " + sabrsTargetFilenameRCP);
    }

    @Test
    public void getTargetFilenameForECATTest() {
        doReturn(dayAndSequence).when(targetFilenameGeneratorSpy)
            .getDayOfYearAndSequenceFileExtention(orgId, true);
        String ecatTargetFilenameXml = targetFilenameGeneratorSpy.getTargetFilenameForECAT(
            "XML",
            orgLabel,
            orgId);

        String ecatTargetFilenameEcat = targetFilenameGeneratorSpy.getTargetFilenameForECAT(
            null,
            orgLabel,
            orgId);

        assertNotNull(ecatTargetFilenameXml);
        assertTrue(ecatTargetFilenameXml.equalsIgnoreCase("IXMLW45MXE.001001"));

        assertNotNull(ecatTargetFilenameEcat);
        assertTrue(ecatTargetFilenameEcat.equalsIgnoreCase("IECATW45MXE.001001"));

        System.out.println("ECAT XML Target Filename = " + ecatTargetFilenameXml);
        System.out.println("ECAT MILS Target Filename = " + ecatTargetFilenameEcat);
    }

    @Test
    public void getTargetFilenameForIUITest() {
        when(dateUtil.getCurrentUTCDate()).thenReturn(new Date());
        String iuiTargetFilename = targetFilenameGeneratorSpy.getTargetFilenameForIUI(orgLabel);

        assertNotNull(iuiTargetFilename);
        assertTrue(iuiTargetFilename.startsWith("IUID-W45MXE-"));

        System.out.println("IUI Target Filename = " + iuiTargetFilename);
    }

    @Test
    public void getTargetFilenameForSPSTest() {
        doReturn(dayAndSequence).when(targetFilenameGeneratorSpy)
            .getDayOfYearAndSequenceFileExtention(orgId, true);
        String spsTargetFilename = targetFilenameGeneratorSpy.getTargetFilenameForSPS(orgLabel, orgId);

        assertNotNull(spsTargetFilename);
        assertTrue(spsTargetFilename.equalsIgnoreCase("ISPS-W45MXE.001001"));

        System.out.println("SPS Target Filename = " + spsTargetFilename);

    }

    @Test
    public void getTargetFilenameForMaximoTest() {
        doReturn(dayAndSequence).when(targetFilenameGeneratorSpy)
            .getDayOfYearAndSequenceFileExtention(orgId, true);
        String maximoTargetFilename = targetFilenameGeneratorSpy.getTargetFilenameForMaximo(orgLabel, orgId);

        assertNotNull(maximoTargetFilename);
        assertTrue(maximoTargetFilename.equalsIgnoreCase("FMWRW45MXE.001001"));

        System.out.println("Maximo Target Filename = " + maximoTargetFilename);
    }

    @Test
    public void getTargetFilenameForDEAMSTest() {
        doReturn(dayAndSequence).when(targetFilenameGeneratorSpy)
            .getDayOfYearAndSequenceFileExtention(orgId, true);
        String deamsTargetFilename = targetFilenameGeneratorSpy.getTargetFilenameForDEAMS(
            "2091",
            orgLabel,
            orgId);

        assertNotNull(deamsTargetFilename);
        assertTrue(deamsTargetFilename.equalsIgnoreCase("IDEAMS-2091-W45MXE.001001"));

        System.out.println("DEAMS Target Filename = " + deamsTargetFilename);
    }

    @Test
    public void getTargetFilenameForATSTest() {
        when(dateUtil.getCurrentUTCDate()).thenReturn(new Date());
        String atsTargetFilename = targetFilenameGeneratorSpy.getTargetFilenameForATS();

        assertNotNull(atsTargetFilename);
        assertTrue(atsTargetFilename.startsWith("DMLSS_Equip_Ident_") && atsTargetFilename.endsWith(".xml"));

        System.out.println("ATS Target Filename = " + atsTargetFilename);
    }
}
