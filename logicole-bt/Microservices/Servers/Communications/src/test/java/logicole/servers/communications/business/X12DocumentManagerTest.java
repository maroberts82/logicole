package logicole.servers.communications.business;

import static org.junit.Assert.*;

import logicole.common.datamodels.communications.EdiConstants;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.common.datamodels.communications.x12.SeparatorStatusResponse;
import logicole.common.datamodels.communications.x12.X12Segment;
import logicole.servers.communications.dao.*;
import org.junit.Assert;
import org.junit.runner.RunWith;
import org.junit.Test;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import javax.inject.Inject;
import java.util.List;
import java.util.TreeSet;

@RunWith(MockitoJUnitRunner.class)
public class X12DocumentManagerTest {

    @Inject
    private X12CodeFieldCommunicationsDao x12CodeFieldDao;
    @Inject
    private X12CodeValueCommunicationsDao x12CodeValueDao;
    @Inject
    private X12DataFieldCommunicationsDao x12DataFieldDao;
    @Inject
    private X12DataFieldReferenceCommunicationsDao x12DataFieldReferenceDao;
    @Inject
    private X12DocumentCommunicationsDao x12DocumentDao;
    @Inject
    private X12ElementCommunicationsDao x12ElementDao;
    @Inject
    private X12GroupCommunicationsDao x12GroupDao;

    @Spy
    @InjectMocks
    private X12DocumentManager spy;

    @Test
    public void runTestWithStringInput() {
        String x12DocWith5Splits = "ISA*00*0000000000*00*0000000000*10*S36121         *01*097696017      *180613*0051*U*00401*639910542*0*P*\u001F\u001CGS*RS*S36121*097696017*20180613*0051*639910542*X*004010\u001CST*870*0001\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****CA\u001CREF*TN*WX3JN78163PTCD\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*CA*54.25**MG*HO2A201931*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0001\u001CST*870*0002\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****PK\u001CREF*TN*WX3JN78163PTCG\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*PK*6.16**MG*HO2AOD9074-0406*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0002\u001CST*870*0003\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****BX\u001CREF*TN*WX3JN78163PTCH\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*BX*15.85**MG*HO2AQUA62903*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0003\u001CST*870*0004\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****PK\u001CREF*TN*WX3JN78163PTCF\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*PK*15.58**MG*HO2ASAN81045*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0004\u001CST*870*0005\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0804*0*GS00FQS0804******0*0****EA\u001CREF*TN*WX3JN78163PTCE\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*EA*38.19**MG*TLAB26821*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0005\u001CGE*5*639910542\u001CIEA*1*639910542\u001C";
        SeparatorStatusResponse statusResponse;
        statusResponse = spy.splitX12Document(x12DocWith5Splits, "DAASCEDIINA.025946");

        assertEquals(5, statusResponse.separatorCount);
        dumpStatusResponse(statusResponse);
    }

    @Test
    public void runTestWithByteArrayInput() {
        byte[] x12DocWith5Splits = "ISA*00*0000000000*00*0000000000*10*S36121         *01*097696017      *180613*0051*U*00401*639910542*0*P*\u001F\u001CGS*RS*S36121*097696017*20180613*0051*639910542*X*004010\u001CST*870*0001\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****CA\u001CREF*TN*WX3JN78163PTCD\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*CA*54.25**MG*HO2A201931*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0001\u001CST*870*0002\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****PK\u001CREF*TN*WX3JN78163PTCG\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*PK*6.16**MG*HO2AOD9074-0406*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0002\u001CST*870*0003\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****BX\u001CREF*TN*WX3JN78163PTCH\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*BX*15.85**MG*HO2AQUA62903*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0003\u001CST*870*0004\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****PK\u001CREF*TN*WX3JN78163PTCF\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*PK*15.58**MG*HO2ASAN81045*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0004\u001CST*870*0005\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0804*0*GS00FQS0804******0*0****EA\u001CREF*TN*WX3JN78163PTCE\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*EA*38.19**MG*TLAB26821*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0005\u001CGE*5*639910542\u001CIEA*1*639910542\u001C".getBytes();
        SeparatorStatusResponse statusResponse;
        statusResponse = spy.splitX12Document(x12DocWith5Splits, "DAASCEDIINA.025947");

        assertEquals(5, statusResponse.separatorCount);

        dumpStatusResponse(statusResponse);
    }

    @Test
    public void runTestWithInvalidInput() {
        byte[] x12DocInvalid = "GS*RS*S36121*097696017*20180613*0051*639910542*X*004010\u001CST*870*0001\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****CA\u001CREF*TN*WX3JN78163PTCD\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*CA*54.25**MG*HO2A201931*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0001\u001CST*870*0002\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****PK\u001CREF*TN*WX3JN78163PTCG\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*PK*6.16**MG*HO2AOD9074-0406*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0002\u001CST*870*0003\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****BX\u001CREF*TN*WX3JN78163PTCH\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*BX*15.85**MG*HO2AQUA62903*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0003\u001CST*870*0004\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****PK\u001CREF*TN*WX3JN78163PTCF\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*PK*15.58**MG*HO2ASAN81045*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0004\u001CST*870*0005\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0804*0*GS00FQS0804******0*0****EA\u001CREF*TN*WX3JN78163PTCE\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*EA*38.19**MG*TLAB26821*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0005\u001CGE*5*639910542\u001CIEA*1*639910542\u001C".getBytes();

        SeparatorStatusResponse statusResponse;
        statusResponse = spy.splitX12Document(x12DocInvalid, "DAASCEDIINA.025948");

        assertEquals(statusResponse.separatorCount,-2);
    }

    @Test
    public void runTestWithZeroSplits() {
        String x12DocWithZeroSplits = "ISA*00*0000000000*00*0000000000*10*S36121         *01*097696017      *180613*0051*U*00401*639910542*0*P*\u001F\u001CGS*RS*S36121*097696017*20180613*0051*639910542*X*004010\u001CST*870*0001\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****CA\u001CREF*TN*WX3JN78163PTCD\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*CA*54.25**MG*HO2A201931*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0001\u001CGE*1*639910542\u001CIEA*1*639910542\u001C";

        SeparatorStatusResponse statusResponse;
        statusResponse = spy.splitX12Document(x12DocWithZeroSplits, "DAASCEDIINA.025949");

        assertEquals(0, statusResponse.separatorCount);
        assertNotNull(statusResponse.x12DocumentBuffers);
        assertEquals(0, statusResponse.x12DocumentBuffers.size());

        dumpStatusResponse(statusResponse);
    }

    @Test
    public void runTestWithMissingIeaSegment() {
        String x12DocWithMissingIeaSegment = "ISA*00*0000000000*00*0000000000*10*S36121         *01*097696017      *180613*0051*U*00401*639910542*0*P*\u001F\u001CGS*RS*S36121*097696017*20180613*0051*639910542*X*004010\u001CST*870*0001\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****CA\u001CREF*TN*WX3JN78163PTCD\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*CA*54.25**MG*HO2A201931*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0001\u001CGE*1*639910542\u001C";

        SeparatorStatusResponse statusResponse;
        statusResponse = spy.splitX12Document(x12DocWithMissingIeaSegment, "DAASCEDIINA.025950");

        assertEquals(statusResponse.separatorCount,-200);
    }

    @Test
    public void parseTest() {
        String buffer =
                "ISA*00*          *00*          *01*083766931      *01*007941230      *980928*1241*U*00401*000024935*0*P*>~" +
                        "GS*FR*083766931*007941230*19980928*1241*24935*X*004010~" +
                        "ST*821*24935001~" +
                        "B2A*00~" +
                        "DTM*097*19980928~" +
                        "TRN*1*ZZ~" +
                        "N1*BY**1*083766931~" +
                        "ENT*1*BT*10*N86068~" +
                        "ACT*1~" +
                        "TSU*52*AA*1237.56~" +
                        "FIR*10*AA*334.12~" +
                        "REF*FU*ZB~" +
                        "REF*RQ*N6806851110032~" +
                        "REF*CT*SP020005D1430~" +
                        "REF*DO*A564~" +
                        "REF*FSN*001~" +
                        "REF*TD*855~" +
                        "SE*17*24935001~" +
                        "GE*1*24935~" +
                        "IEA*1*000024935~";

        try {
            System.out.println("Parsing an EDI Document 1.");
            X12Document doc = spy.parseX12Document(buffer);
            Assert.assertNotNull(doc);

            dumpX12Document(doc);

            List<X12Segment> refRecords = doc.findSegmentsBySegmentId(EdiConstants.REF_SEGMENT);
            Assert.assertNotNull(refRecords);
            Assert.assertTrue(refRecords.size() == 6);

            List<X12Segment> gsRecords = doc.findSegmentsBySegmentId(EdiConstants.GS_SEGMENT);
            Assert.assertNotNull(gsRecords);
            Assert.assertTrue(gsRecords.size() == 1);
            Assert.assertTrue(gsRecords.get(0).getSegmentName().equals(EdiConstants.GS_SEGMENT));
            Assert.assertTrue(gsRecords.get(0).lookupElement(EdiConstants.GS_SEGMENT, 1).equals("FR"));

            System.out.println("Fields for GS record:");
            for (String field : gsRecords.get(0).getElements()) {
                System.out.println("  > " + field);
            }

        } catch (Exception ex) {
            Assert.fail(ex.getMessage());
        }
    }

    @Test
    public void parseTestDeux() {
        String buffer = "ISA*00*0000000000*00*0000000000*10*S36121         *01*097696017      *180613*0051*U*00401*639910542*0*P*\u001F\u001CGS*RS*S36121*097696017*20180613*0051*639910542*X*004010\u001CST*870*0001\u001CBSR*4*CO*Z*20180613***005100****00\u001CN1*Z4**M4*GSA**FR\u001CHL*1**W\u001CDTM*097*20180612\u001CCS*GS00FQS0729*0*GS00FQS0729******0*0****CA\u001CREF*TN*WX3JN78163PTCD\u001CN1*Z1**10*WX3JN7**TO\u001CLM*DF\u001CLQ*0*AE1\u001CLQ*0*AB8\u001CLQ*DE*A\u001CPO1**1*CA*54.25**MG*HO2A201931*ZB*80244\u001CISR*UR\u001CLM*DF\u001CLQ*81*BV\u001CSE*17*0001\u001CGE*1*639910542\u001CIEA*1*639910542\u001C";
        try {
            System.out.println("Parsing an EDI Document 2.");
            X12Document doc = spy.parseX12Document(buffer);
            dumpX12Document(doc);
        } catch (Exception ex) {
            Assert.fail(ex.getMessage());
        }
    }


    @Test
    public void parseTestTres() {
        String buffer = "ISA*00*0000000000*00*0000000000*10*S36121         *01*097696017      *180613*0051*U*00401*639910542*0*P*\u001F~" +
                        "GS*RS*S36121*097696017*20180613*0051*639910542*X*004010~" +
                        "ST*870*0001~" +
                        "BSR*4*CO*Z*20180613***005100****00~" +
                        "N1*Z4**M4*GSA**FR~" +
                        "HL*1**W~" + "DTM*097*20180612~" +
                        "CS*GS00FQS0729*0*GS00FQS0729******0*0****CA~" +
                        "REF*TN*WX3JN78163PTCD~" +
                        "N1*Z1**10*WX3JN7**TO~" +
                        "LM*DF~" +
                        "LQ*0*AE1~" +
                        "LQ*0*AB8~" +
                        "LQ*DE*A~" +
                        "PO1**1*CA*54.25**MG*HO2A201931*ZB*80244~" +
                        "ISR*UR~" +
                        "LM*DF~" +
                        "LQ*81*BV~" +
                        "SE*17*0001~" +
                        "GE*1*639910542~" +
                        "IEA*1*639910542~";
        try {
            System.out.println("Updating an EDI Document.");
            X12Document doc = spy.parseX12Document(buffer);
            doc.setDocumentName("TestUpdating870");

            List<X12Segment> list = doc.findSegmentsBySegmentId("ISA");
            X12Segment isaSeg = list.get(0);
            isaSeg.setElementValue("ISA02", "1111111111");
            isaSeg.setElementValue("ISA07", "66");

            list = doc.findSegmentsBySegmentId("REF");
            X12Segment refSegment = list.get(0);
            refSegment.setElementValue("REF01",  "XX");
            dumpX12Document(doc);
        } catch (Exception ex) {
            Assert.fail(ex.getMessage());
        }
    }

    private void dumpX12Document(X12Document doc) {
        System.out.println("***** X12Document Object *****");
        System.out.println("              Document Name: " + doc.getDocumentName());
        System.out.println("                     Buffer: " + doc.getParsedDocumentBuffer());
        System.out.println("             Current Buffer: " + doc.getCurrentDocumentBuffer());
        System.out.println("Component Element Separator: " + doc.getComponentElementSeparator());
        System.out.println("     Data Element Separator: " + doc.getDataElementSeparator());
        System.out.println("         Segment Terminator: " + doc.getSegmentTerminator());
        for (X12Segment segment: doc.getSegments()) {
            dumpX12Segment(doc.getDataElementSeparator(), doc.getComponentElementSeparator(), segment);
        }
        System.out.println("----------------------------------------");
    }

    private void dumpX12Segment(String dataElementSeparator, String componentElementSeparator, X12Segment seg) {
        System.out.println("***** X12Segment Object *****");
        System.out.println("   Segment Name: " + seg.getSegmentName());
        System.out.println(" Segment Buffer: " + seg.getParsedSegmentBuffer());
        System.out.println(" Current Buffer: " + seg.getCurrentSegmentBuffer(dataElementSeparator, componentElementSeparator));
        System.out.println("       Elements: ");
        for (String element: seg.getElements()) {
            System.out.println("  > " + element);
        }
        System.out.println("----------------------------------------");
    }

    private void dumpStatusResponse(SeparatorStatusResponse statusResponse) {
        System.out.println("***** SeparatorStatusResponse Object *****");
        System.out.println(" Inbound X12 Document Base Name: " + statusResponse.inboundX12DocumentBaseName);
        System.out.println("              X12 Document Type: " + statusResponse.x12DocumentType);
        System.out.println("                Separator Count: " + statusResponse.separatorCount);
        System.out.println("        Number of X12 Documents: " + statusResponse.x12Documents.size());
        System.out.println("            Document Has Errors: " + statusResponse.getDocumentHasErrors());
        System.out.println("Envelope Contains Multiple Docs: " + statusResponse.getEnvelopeContainsMultipleDocuments());
        System.out.println("            Number of Documents: " + statusResponse.getNumberOfDocuments());
        for (String key : new TreeSet<String>(statusResponse.x12Documents.keySet())) {
            X12Document doc = statusResponse.x12Documents.get(key);
            System.out.println("  -- Document for key " + key + " --");
            dumpX12Document(doc);
        }
        System.out.println("Number of X12 Document Buffers: " + statusResponse.x12DocumentBuffers.size());
        for (String key : new TreeSet<String>(statusResponse.x12DocumentBuffers.keySet())) {
            String buffer = statusResponse.x12DocumentBuffers.get(key);
            System.out.println("  -- Buffer for key " + key + " --");
            System.out.println(buffer);
        }
        System.out.println("----------------------------------------");
    }
}
