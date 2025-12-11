package logicole.servers.communications.business.outbound;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.communications.business.X12.X12DateProcessor;
import logicole.common.datamodels.communications.x12.X12Document;
import logicole.servers.communications.business.X12DocumentManager;
import logicole.servers.communications.business.translation.datamodel.LowLevelOutboundTranslationResponse;
import logicole.servers.communications.business.translation.datamodel.MaterialDueInAndReceiptTranslationInfo;
import logicole.servers.communications.business.translation.datamodel.MaterialDueinAndReceiptEdi527LineItem;
import logicole.servers.communications.business.translation.datamodel.Record100;
import logicole.servers.communications.business.translation.datamodel.Record112;
import logicole.servers.communications.business.translation.datamodel.Record125;
import logicole.servers.communications.business.translation.datamodel.Record225;
import logicole.servers.communications.business.translation.managers.outbound.MaterialDueInAndReceiptBsm527Manager;
import logicole.servers.communications.business.translation.utility.EdiEnvelopeManager;
import logicole.servers.communications.business.translation.utility.EdiValidationManager;
import logicole.servers.communications.business.translation.utility.UnitOfMeasureManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class MaterialDueInAndReceiptBsm527ManagerTest {

    @Mock
    private X12Document x12Document;
    @Mock
    private JSONUtil jsonUtil1;
    @Mock
    private X12DateProcessor x12DateProcessor;
    @Mock
    private UnitOfMeasureManager unitOfMeasureManager;
    @Mock
    private EdiEnvelopeManager ediEnvelopeManager;
    @Mock
    private X12DocumentManager x12DocumentManager;
    @Mock
    private EdiValidationManager ediValidationManager;
    @Mock
    private DateUtil dateUtil;

    @Spy
    @InjectMocks
    private MaterialDueInAndReceiptBsm527Manager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void Edi527VTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100BSMFTPE527V    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 527 TXN SET - TVR                 212811BSMTVR  10.0.0.7                                                                                                                                                 DMLSS-qlnl-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSM            ZZ        DMLSSBSM            000868920P\n");
        Record125 record125 = parseRecord125("125W45NQ8DRA   00 SPE2DX15D9244            SPE2DX20FCPFK                                                                                                                         \n");
        Record225 record225 = parseRecord225("225DRASMS 32909010510                     EA0000000W45XTR00454708       J0DQC     00000001397620200214             1               AZ000000000000                                                   SPE2DX15D9244            SPE2DX20FCPFK          A                             ");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MaterialDueInAndReceiptTranslationInfo translationInfo = new MaterialDueInAndReceiptTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        MaterialDueinAndReceiptEdi527LineItem lineItem = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem.record225 = record225;
        translationInfo.lineItems.add(lineItem);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1620");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateDueInReceipt("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BR\\u001D00\\u001DTH\\u001D20200217\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D1620\\u001C"));
        assertTrue(resp.contains("LIN\\u001D\\u001DA3\\u001D32909010510\\u001C"));
    }

    @Test
    public void Edi527MTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100BSMFTPE527M    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 527M TXN SET - AMMA                 7185BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSMFA          ZZ        170217061           001854410P\n");
        Record125 record125 = parseRecord125("125      D4SAZK00                                             953                                                                                                                \n");
        Record225 record225 = parseRecord225("225D4SSMS 69240                           CS0000002W45MXE00286009W81NWYA7HRRD     000000004125202002210651         2               AZ000000008250                                                   SPE2DV17D6030            SPE2DV20FCAK8      ZDPVA                             \n");
        Record225 record225_1 = parseRecord225("225D4SSMS 4022400                         CS0000004W45MXE00286022W81NWYA7HRRD     000000008824202002210651        15               A 000000035296                                                   SPE2DV17D6030            SPE2DV20FCAK8      ZDPVA                             \n");
        Record225 record225_2 = parseRecord225("225D4SSMS 69240                           CS0000002W45MXE00315865W81NWYA7HRRD     000000004125202002210653         5               AZ000000008250                                                   SPE2DV17D6030            SPE2DV20FCCM7       DPVA                             \n");
        Record225 record225_3 = parseRecord225("225D4SSMS NS30820                         CS0000006W45MXE00515685W81NWYA7HRRD     000000005788202002210735         3               AZ000000034728                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_4 = parseRecord225("225D4SSMS 425256002                       CS0000002W45MXE00515686W81NWYA7HRRD     000000024753202002210735         4               AZ000000049506                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_5 = parseRecord225("225D4SSMS MAX101                          BX0000006W45MXE00515691W81NWYA7HRRD     000000017708202002210735         9               AZ000000106248                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_6 = parseRecord225("225D4SSMS 433905                          CS0000002W45MXE00515692W81NWYA7HRRD     000000000254202002210735        10               AZ000000000508                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_7 = parseRecord225("225D4SSMS 8620F14PDO                      BX0000004W45MXE00515695W81NWYA7HRRD     000000001904202002210735        13               AZ000000007616                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_8 = parseRecord225("225D4SSMS 66020405                        CS0000002W45MXE00515696W81NWYA7HRRD     000000037271202002210735        14               AZ000000074542                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_9 = parseRecord225("225D4SSMS LTSP3000                        CS0000002W45MXE00515697W81NWYA7HRRD     000000022743202002210735        15               AZ000000045486                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_10 = parseRecord225("225D4SSMS Q55172                          CS0000004W45MXE00515698W81NWYA7HRRD     000000006132202002210735        16               AZ000000024528                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_11 = parseRecord225("225D4SSMS 510314IA                        BX0000010W45MXE00515702W81NWYA7HRRD     000000001439202002210736        20               AZ000000014390                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_12 = parseRecord225("225D4SSMS 305143                          BX0000002W45MXE00515663W81NWYA7HRRD     000000000460202002210624         1               AZ000000000920                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_13 = parseRecord225("225D4SSMS 302830                          CS0000010W45MXE00515666W81NWYA7HRRD     000000004593202002210624         4               AZ000000045930                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_14 = parseRecord225("225D4SSMS 372610                          CS0000002W45MXE00515667W81NWYA7HRRD     000000014809202002210624         5               AZ000000029618                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_15 = parseRecord225("225D4SSMS 3141                            CS0000002W45MXE00515672W81NWYA7HRRD     000000004363202002210624        10               AZ000000008726                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_16 = parseRecord225("225D4SSMS 20390                           CS0000010W45MXE00515673W81NWYA7HRRD     000000007934202002210624        11               AZ000000079340                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_17 = parseRecord225("225D4SSMS 209431TRAK2                     BX0000002W45MXE00515677W81NWYA7HRRD     000000088856202002210624        15               AZ000000177712                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_18 = parseRecord225("225D4SSMS 1015602M                        BX0000004W45MXE00515680W81NWYA7HRRD     000000002982202002210624        18               AZ000000011928                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_19 = parseRecord225("225D4SSMS 371110                          BX0000002W45MXE00515681W81NWYA7HRRD     000000001594202002210624        19               AZ000000003188                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_20 = parseRecord225("225D4SSMS 981002                          CS0000030W45MXE00515687W81NWYA7HRRD     000000001612202002210627         5               AZ000000048360                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_21 = parseRecord225("225D4SSMS 2B1323Q                         CS0000020W45MXE00515670W81NWYA7HRRD     000000003217202002210629         8               AZ000000064340                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_22 = parseRecord225("225D4SSMS 41734                           CS0000012W45MXE00506880W81NWYA7HRRD     000000008251202002210602         7               AZ000000099012                                                   SPE2DV17D6030            SPE2DV20FCLL0       DPVA                             \n");
        Record225 record225_23 = parseRecord225("225D4SSMS 44674                           CS0000006W45MXE00506881W81NWYA7HRRD     000000011021202002210602         8               AZ000000066126                                                   SPE2DV17D6030            SPE2DV20FCLL0      ZDPVA                             \n");
        Record225 record225_24 = parseRecord225("225D4SSMS 46827                           BX0000004W45MXE00506887W81NWYA7HRRD     000000001319202002210602        14               AZ000000005276                                                   SPE2DV17D6030            SPE2DV20FCLL0      ZDPVA                             \n");
        Record225 record225_25 = parseRecord225("225D4SSMS 2B1322Q                         CS0000020W45MXE00515671W81NWYA7HRRD     000000004533202002210629         9               AZ000000090660                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_26 = parseRecord225("225D4SSMS 41659                           BX0000053W45MXE00515849W45MXEA7HRRD     000000000700202002210632         1               A 000000037100                                                   SPE2DV17D6030            SPE2DV20FCMT5      ADPVA                             \n");
        Record225 record225_27 = parseRecord225("225D4SSMS DART10J10                       CS0000010W45MXE00515847W45MXEA7HRRD     000000004226202002210633         1               AZ000000042260                                                   SPE2DV17D6030            SPE2DV20FCMT4       DPVA                             \n");
        Record225 record225_28 = parseRecord225("225D4SSMS 41660NS                         BX0000100W45MXE00515851W45MXEA7HRRD     000000000700202002210633         1               AZ000000070000                                                   SPE2DV17D6030            SPE2DV20FCMT6       DPVA                             \n");
        Record225 record225_29 = parseRecord225("225D4SSMS 2F7114                          CS0000020W45MXE00515835W45MXEA7HRRD     000000002869202002210635         1               AZ000000057380                                                   SPE2DV17D6030            SPE2DV20FCMS7       DPVA                             \n");
        Record225 record225_30 = parseRecord225("225D4SSMS SOFT10                          BX0000012W45MXE00515683W81NWYA7HRRD     000000004893202002210735         1               AZ000000058716                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_31 = parseRecord225("225D4SSMS 00395200391                     EA0000060W45MXE00515654W81NWYA7HRRD     000000001409202002211144         1               AZ000000084540                                                   SPE2DX15D2206            SPE2DX20FV2EA       DPVA                             \n");
        Record225 record225_32 = parseRecord225("225D4SSMS BC1L                            CS0000020W45MXE00494359W81NWYA7HRRD     000000002100202002210137                         AZ000000042000XXXXXXXXXXX06856741     SF                         L96                      L960301             NONA             5568628455564337\n");
        Record225 record225_33 = parseRecord225("225D4SSMS 11500010                        CS0000010W45MXE00515844W45MXEA7HRRD     000000002568202002210651         1               AZ000000025680                                                   SPE2DV17D6030            SPE2DV20FCMT2       DPVA                             \n");
        Record225 record225_34 = parseRecord225("225D4SSMS 01232                           CS0000002W45MXE00515842W45MXEA7HRRD     000000003245202002210654         1               AZ000000006490                                                   SPE2DV17D6030            SPE2DV20FCMT1       DPVA                             \n");
        Record225 record225_35 = parseRecord225("225D4SSMS OC2001                          EA0000005W45MXE00494357W81NWYA7HRRD     000000003255202002211258                         AZ000000016275XXXXXXXXXXX06856739     SF                         LWH                      LWH1524             NONA             5568628455564337\n");
        Record225 record225_36 = parseRecord225("225D4SSMS 36488000                        BX0000010W45MXE00515665W81NWYA7HRRD     000000010560202002210643         3               AZ000000105600                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_37 = parseRecord225("225D4SSMS 15283                           BX0000010W45MXE00515668W81NWYA7HRRD     000000001285202002210643         6               AZ000000012850                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_38 = parseRecord225("225D4SSMS 030104                          CS0000040W45MXE00515669W81NWYA7HRRD     000000002158202002210643         7               AZ000000086320                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_39 = parseRecord225("225D4SSMS 0108                            BX0000004W45MXE00515674W81NWYA7HRRD     000000003288202002210643        12               AZ000000013152                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_40 = parseRecord225("225D4SSMS 134809                          CS0000002W45MXE00515675W81NWYA7HRRD     000000009732202002210643        13               AZ000000019464                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_41 = parseRecord225("225D4SSMS 002438                          CS0000006W45MXE00515676W81NWYA7HRRD     000000002602202002210643        14               AZ000000015612                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_42 = parseRecord225("225D4SSMS 10003M0                         BX0000012W45MXE00515678W81NWYA7HRRD     000000001591202002210643        16               AZ000000019092                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_43 = parseRecord225("225D4SSMS 251403                          CS0000001W45MXE00515679W81NWYA7HRRD     000000009934202002210643        17               A 000000009934                                                   SPE2DV17D6030            SPE2DV20FCMD9      ADPVA                             \n");
        Record225 record225_44 = parseRecord225("225D4SSMS 33453M                          CS0000004W45MXE00515682W81NWYA7HRRD     000000017361202002210643        20               AZ000000069444                                                   SPE2DV17D6030            SPE2DV20FCMD9       DPVA                             \n");
        Record225 record225_45 = parseRecord225("225D4SSMS P15111                          BX0000009W45MXE00455744W81NWYA7HRRD     000000000270202002210649         5               AZ000000002430                                                   SPE2DV17D6030            SPE2DV20FCKH5      ZDPVA                             \n");
        Record225 record225_46 = parseRecord225("225D4SSMS KPXLG                           CS0000010W45MXE00515853W45MXEA7HRRD     000000007642202002210650         1               AZ000000076420                                                   SPE2DV17D6030            SPE2DV20FCMT7       DPVA                             \n");
        Record225 record225_47 = parseRecord225("225D4SSMS 3040RPS                         EA0000200W45MXE00515836W45MXEA7HRRD     000000000890202002210651         1               AZ000000178000                                                   SPE2DV17D6030            SPE2DV20FCMS8       DPVA                             \n");
        Record225 record225_48 = parseRecord225("225D4SSMS P15111                          BX0000060W45MXE00515684W81NWYA7HRRD     000000000270202002210654         2               AZ000000016200                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_49 = parseRecord225("225D4SSMS P15111                          BX0000100W45MXE00494318W81NWYA7HRRD     000000000270202002210655         5               AZ000000027000                                                   SPE2DV17D6030            SPE2DV20FCKV2       DPVA                             \n");
        Record225 record225_50 = parseRecord225("225D4SSMS 751047PBX                       BX0000004W45MXE00515688W81NWYA7HRRD     000000003487202002210719         6               AZ000000013948                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_51 = parseRecord225("225D4SSMS PEW100                          BG0000060W45MXE00515689W81NWYA7HRRD     000000000574202002210719         7               AZ000000034440                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_52 = parseRecord225("225D4SSMS PEW250                          BX0000004W45MXE00515690W81NWYA7HRRD     000000013122202002210719         8               AZ000000052488                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_53 = parseRecord225("225D4SSMS RT380                           BX0000004W45MXE00515693W81NWYA7HRRD     000000032532202002210719        11               AZ000000130128                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_54 = parseRecord225("225D4SSMS PDY1606121                      CS0000002W45MXE00515694W81NWYA7HRRD     000000014439202002210719        12               AZ000000028878                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_55 = parseRecord225("225D4SSMS 99789                           BX0000012W45MXE00515699W81NWYA7HRRD     000000002499202002210719        17               AZ000000029988                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_56 = parseRecord225("225D4SSMS A303416A                        EA0000020W45MXE00515700W81NWYA7HRRD     000000002066202002210719        18               AZ000000041320                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_57 = parseRecord225("225D4SSMS 459000                          CS0000002W45MXE00515703W81NWYA7HRRD     000000013201202002210719        21               AZ000000026402                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_58 = parseRecord225("225D4SSMS 456018P                         CS0000004W45MXE00515704W81NWYA7HRRD     000000013823202002210719        22               AZ000000055292                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_59 = parseRecord225("225D4SSMS 454246                          CS0000002W45MXE00515705W81NWYA7HRRD     000000008391202002210719        23               AZ000000016782                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_60 = parseRecord225("225D4SSMS 41185                           CS0000002W45MXE00515706W81NWYA7HRRD     000000033638202002210719        24               AZ000000067276                                                   SPE2DV17D6030            SPE2DV20FCME0       DPVA                             \n");
        Record225 record225_61 = parseRecord225("225D4SSMS 22F81                           EA0000003W45MXE00366175W81NWYA7HRRD     000000003217202002210824                         A 000000009651XXXXXXXXXXX06856714     SF                                                  L523596            ZNONA             5568628455564337\n");
        Record225 record225_62 = parseRecord225("225D4SSMS 22F81                           EA0000001W45MXE00366175W81NWYA7HRRD     000000003217202002210847                         A 000000003217XXXXXXXXXXX06856714     SF                                                  L523596            CNONA             5568628455564337\n");
        Record225 record225_63 = parseRecord225("225D4SSMS RFP401                          CS0000092W45MXE00507172W81NWYA7HRRD     000000004750202002210922                         AZ000000437000XXXXXXXXXXX06856743     SF                                                  TJ40609             NONA             5568628455564337\n");
        Record225 record225_64 = parseRecord225("225D4SSMS 41734                           CS0000001W45MXE00425984W81NWYA7HRRD     000000008251202002210705         7               AZ000000008251                                                   SPE2DV17D6030            SPE2DV20FCHD8      ZDPVA                             \n");
        Record225 record225_65 = parseRecord225("225D4SSMS 41675                           CS0000002W45MXE00446076W81NWYA7HRRD     000000031523202002210711        21               AZ000000063046                                                   SPE2DV17D6030            SPE2DV20FCJN2      ZDPVA                             \n");
        Record225 record225_66 = parseRecord225("225D4SSMS 41734                           CS0000010W45MXE00455773W81NWYA7HRRD     000000008251202002210712         5               AZ000000082510                                                   SPE2DV17D6030            SPE2DV20FCKH6       DPVA                             \n");
        Record225 record225_67 = parseRecord225("225D4SSMS MDS094181                       CS0000006W45MXE00446177W81NWYA7HRRD     000000010518202002210930         1               AZ000000063108                                                   SPE2DE19D0004                                ECAA             5568628455593054\n");
        Record225 record225_68 = parseRecord225("225D4SSMS LTC02                           CS0000010W45MXE00455968W45MXEA7HRRD     000000007159202002211033                         AZ000000071590XXXXXXXXXXX06856738     NEWSOS(AUL)                AUL                      AUL0746             NONA             5568628455564337\n");
        Record225 record225_69 = parseRecord225("225D4SSMS 4022400                         CS-000004W45MXE00286022W81NWYA7HRRD     000000008824202002211044        15               A 000000035296                                                   SPE2DV17D6030            SPE2DV20FCAK8      ZDPVA                             \n");
        Record225 record225_70 = parseRecord225("225D4SSMS MP00953                         EA-000020W45MXE00506938W81NWYA7HRRD     000000008772202002210213         1               AZ000000175440                                                   SPE2D114D7000                                ECAA                             \n");
        Record225 record225_71 = parseRecord225("225D4SSMS MP00953                         EA0000020W45MXE00506938W81NWYA7HRRD     000000008772202002210213         1               AZ000000175440                                                   SPE2D114D7000                                ECAA                             \n");
        Record225 record225_72 = parseRecord225("225D4SSMS MP00953                         EA-000020W45MXE00506938W81NWYA7HRRD     000000008772202002210214         1               AZ000000175440                                                   SPE2D114D7000                                ECAA                             \n");
        Record225 record225_73 = parseRecord225("225D4SSMS MP00953                         EA0000020W45MXE00506938W81NWYA7HRRD     000000008772202002210214         1               AZ000000175440                                                   SPE2D114D7000                                ECAA                             \n");
        Record225 record225_74 = parseRecord225("225D4SSMS 22F81                           EA-000003W45MXE00366175W81NWYA7HRRD     000000003217202002210844                         A 000000009651XXXXXXXXXXX06856714     SF                                                  L523596            ZNONA             5568628455564337\n");
        Record225 record225_75 = parseRecord225("225D4SSMS 90300006                        CS0000002W45MXE00446174W81NWYA7HRRD     000000140820202002210124         1               AZ000000281640                                                   SPE2DV17D6030            SPE2DV20FCKD0       DPVA                             \n");
        Record225 record225_76 = parseRecord225("225D4SSMS 4027125                         CS0000001W45MXE00426036W81NWYA7HRRD     000000017137202002210748         2               A 000000017137                                                   SPE2DV17D6030            SPE2DV20FCHR0      ADPVA                             \n");
        Record225 record225_77 = parseRecord225("225D4SSMS 66021068                        CS0000002W45MXE00426037W81NWYA7HRRD     000000015415202002210748         3               AZ000000030830                                                   SPE2DV17D6030            SPE2DV20FCHR0       DPVA                             \n");
        Record225 record225_78 = parseRecord225("225D4SSMS 3600C050                        PG0000100W45MXE00515845W45MXEA7HRRD     000000000444202002210813         1               AZ000000044400                                                   SPE2DV17D6030            SPE2DV20FCMT3       DPVA                             \n");
        Record225 record225_79 = parseRecord225("225D4SSMS 02072                           CS0000004W45MXE00515838W45MXEA7HRRD     000000004004202002210819         1               AZ000000016016                                                   SPE2DV17D6030            SPE2DV20FCMS9       DPVA                             \n");
        Record225 record225_80 = parseRecord225("225D4SSMS 75641                           CS0000003W45MXE00416418W81NWYA7HRRD     000000006566202002210821         5               A 000000019698                                                   SPE2DV17D6030            SPE2DV20FCGL6      BDPVA                             \n");
        Record225 record225_81 = parseRecord225("225D4SSMS 69240                           CS0000002W45MXE00356184W81NWYA7HRRD     000000004125202002210826         1               A 000000008250                                                   SPE2DV17D6030            SPE2DV20FCEH5      ADPVA                             \n");
        Record225 record225_82 = parseRecord225("225D4SSMS MP00953                         EA0000020W45MXE00506938W81NWYA7HRRD     000000008772202002210206         1               AZ000000175440                                                   SPE2D114D7000                                ECAA             5568628455593401\n");
        Record225 record225_83 = parseRecord225("225D4SSMS 2701                            BX0000004W45MXE00515840W45MXEA7HRRD     000000004636202002210843         1               AZ000000018544                                                   SPE2DV17D6030            SPE2DV20FCMT0       DPVA                             \n");
        Record225 record225_84 = parseRecord225("225D4SSMS 4123905                         CS0000002W45MXE00494328W81NWYA7HRRD     000000035358202002210857        15               AZ000000070716                                                   SPE2DV17D6030            SPE2DV20FCKV2       DPVA                             \n");
        Record225 record225_85 = parseRecord225("225D4SSMS MP1000C                         BX0000006W45MXE00515854W45MXEA7HRRD     000000013117202002211046         1               AZ000000078702                                                   SPE2DV17D6030            SPE2DV20FCMT8       DPVA                             \n");
        Record225 record225_86 = parseRecord225("225D4SSMS M827506310S                     CT0000010W45MXE00506707W81NWYA7HRRD     000000038047202002210124         1               AZ000000380470                                                   SPE2DV17D6030            SPE2DV20FCLK0       DPVA                             \n");

        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MaterialDueInAndReceiptTranslationInfo translationInfo = new MaterialDueInAndReceiptTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        MaterialDueinAndReceiptEdi527LineItem lineItem = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem.record225 = record225;
        MaterialDueinAndReceiptEdi527LineItem lineItem_1 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_1.record225 = record225_1;
        MaterialDueinAndReceiptEdi527LineItem lineItem_2 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_2.record225 = record225_2;
        MaterialDueinAndReceiptEdi527LineItem lineItem_3 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_3.record225 = record225_3;
        MaterialDueinAndReceiptEdi527LineItem lineItem_4 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_4.record225 = record225_4;
        MaterialDueinAndReceiptEdi527LineItem lineItem_5 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_5.record225 = record225_5;
        MaterialDueinAndReceiptEdi527LineItem lineItem_6 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_6.record225 = record225_6;
        MaterialDueinAndReceiptEdi527LineItem lineItem_7 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_7.record225 = record225_7;
        MaterialDueinAndReceiptEdi527LineItem lineItem_8 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_8.record225 = record225_8;
        MaterialDueinAndReceiptEdi527LineItem lineItem_9 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_9.record225 = record225_9;
        MaterialDueinAndReceiptEdi527LineItem lineItem_10 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_10.record225 = record225_10;
        MaterialDueinAndReceiptEdi527LineItem lineItem_11 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_11.record225 = record225_11;
        MaterialDueinAndReceiptEdi527LineItem lineItem_12 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_12.record225 = record225_12;
        MaterialDueinAndReceiptEdi527LineItem lineItem_13 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_13.record225 = record225_13;
        MaterialDueinAndReceiptEdi527LineItem lineItem_14 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_14.record225 = record225_14;
        MaterialDueinAndReceiptEdi527LineItem lineItem_15 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_15.record225 = record225_15;
        MaterialDueinAndReceiptEdi527LineItem lineItem_16 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_16.record225 = record225_16;
        MaterialDueinAndReceiptEdi527LineItem lineItem_17 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_17.record225 = record225_17;
        MaterialDueinAndReceiptEdi527LineItem lineItem_18 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_18.record225 = record225_18;
        MaterialDueinAndReceiptEdi527LineItem lineItem_19 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_19.record225 = record225_19;
        MaterialDueinAndReceiptEdi527LineItem lineItem_20 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_20.record225 = record225_20;
        MaterialDueinAndReceiptEdi527LineItem lineItem_21 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_21.record225 = record225_21;
        MaterialDueinAndReceiptEdi527LineItem lineItem_22 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_22.record225 = record225_22;
        MaterialDueinAndReceiptEdi527LineItem lineItem_23 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_23.record225 = record225_23;
        MaterialDueinAndReceiptEdi527LineItem lineItem_24 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_24.record225 = record225_24;
        MaterialDueinAndReceiptEdi527LineItem lineItem_25 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_25.record225 = record225_25;
        MaterialDueinAndReceiptEdi527LineItem lineItem_26 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_26.record225 = record225_26;
        MaterialDueinAndReceiptEdi527LineItem lineItem_27 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_27.record225 = record225_27;
        MaterialDueinAndReceiptEdi527LineItem lineItem_28 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_28.record225 = record225_28;
        MaterialDueinAndReceiptEdi527LineItem lineItem_29 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_29.record225 = record225_29;
        MaterialDueinAndReceiptEdi527LineItem lineItem_30 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_30.record225 = record225_30;
        MaterialDueinAndReceiptEdi527LineItem lineItem_31 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_31.record225 = record225_31;
        MaterialDueinAndReceiptEdi527LineItem lineItem_32 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_32.record225 = record225_32;
        MaterialDueinAndReceiptEdi527LineItem lineItem_33 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_33.record225 = record225_33;
        MaterialDueinAndReceiptEdi527LineItem lineItem_34 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_34.record225 = record225_34;
        MaterialDueinAndReceiptEdi527LineItem lineItem_35 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_35.record225 = record225_35;
        MaterialDueinAndReceiptEdi527LineItem lineItem_36 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_36.record225 = record225_36;
        MaterialDueinAndReceiptEdi527LineItem lineItem_37 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_37.record225 = record225_37;
        MaterialDueinAndReceiptEdi527LineItem lineItem_38 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_38.record225 = record225_38;
        MaterialDueinAndReceiptEdi527LineItem lineItem_39 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_39.record225 = record225_39;
        MaterialDueinAndReceiptEdi527LineItem lineItem_40 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_40.record225 = record225_40;
        MaterialDueinAndReceiptEdi527LineItem lineItem_41 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_41.record225 = record225_41;
        MaterialDueinAndReceiptEdi527LineItem lineItem_42 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_42.record225 = record225_42;
        MaterialDueinAndReceiptEdi527LineItem lineItem_43 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_43.record225 = record225_43;
        MaterialDueinAndReceiptEdi527LineItem lineItem_44 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_44.record225 = record225_44;
        MaterialDueinAndReceiptEdi527LineItem lineItem_45 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_45.record225 = record225_45;
        MaterialDueinAndReceiptEdi527LineItem lineItem_46 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_46.record225 = record225_46;
        MaterialDueinAndReceiptEdi527LineItem lineItem_47 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_47.record225 = record225_47;
        MaterialDueinAndReceiptEdi527LineItem lineItem_48 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_48.record225 = record225_48;
        MaterialDueinAndReceiptEdi527LineItem lineItem_49 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_49.record225 = record225_49;
        MaterialDueinAndReceiptEdi527LineItem lineItem_50 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_50.record225 = record225_50;
        MaterialDueinAndReceiptEdi527LineItem lineItem_51 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_51.record225 = record225_51;
        MaterialDueinAndReceiptEdi527LineItem lineItem_52 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_52.record225 = record225_52;
        MaterialDueinAndReceiptEdi527LineItem lineItem_53 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_53.record225 = record225_53;
        MaterialDueinAndReceiptEdi527LineItem lineItem_54 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_54.record225 = record225_54;
        MaterialDueinAndReceiptEdi527LineItem lineItem_55 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_55.record225 = record225_55;
        MaterialDueinAndReceiptEdi527LineItem lineItem_56 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_56.record225 = record225_56;
        MaterialDueinAndReceiptEdi527LineItem lineItem_57 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_57.record225 = record225_57;
        MaterialDueinAndReceiptEdi527LineItem lineItem_58 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_58.record225 = record225_58;
        MaterialDueinAndReceiptEdi527LineItem lineItem_59 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_59.record225 = record225_59;
        MaterialDueinAndReceiptEdi527LineItem lineItem_60 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_60.record225 = record225_60;
        MaterialDueinAndReceiptEdi527LineItem lineItem_61 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_61.record225 = record225_61;
        MaterialDueinAndReceiptEdi527LineItem lineItem_62 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_62.record225 = record225_62;
        MaterialDueinAndReceiptEdi527LineItem lineItem_63 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_63.record225 = record225_63;
        MaterialDueinAndReceiptEdi527LineItem lineItem_64 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_64.record225 = record225_64;
        MaterialDueinAndReceiptEdi527LineItem lineItem_65 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_65.record225 = record225_65;
        MaterialDueinAndReceiptEdi527LineItem lineItem_66 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_66.record225 = record225_66;
        MaterialDueinAndReceiptEdi527LineItem lineItem_67 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_67.record225 = record225_67;
        MaterialDueinAndReceiptEdi527LineItem lineItem_68 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_68.record225 = record225_68;
        MaterialDueinAndReceiptEdi527LineItem lineItem_69 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_69.record225 = record225_69;
        MaterialDueinAndReceiptEdi527LineItem lineItem_70 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_70.record225 = record225_70;
        MaterialDueinAndReceiptEdi527LineItem lineItem_71 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_71.record225 = record225_71;
        MaterialDueinAndReceiptEdi527LineItem lineItem_72 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_72.record225 = record225_72;
        MaterialDueinAndReceiptEdi527LineItem lineItem_73 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_73.record225 = record225_73;
        MaterialDueinAndReceiptEdi527LineItem lineItem_74 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_74.record225 = record225_74;
        MaterialDueinAndReceiptEdi527LineItem lineItem_75 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_75.record225 = record225_75;
        MaterialDueinAndReceiptEdi527LineItem lineItem_76 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_76.record225 = record225_76;
        MaterialDueinAndReceiptEdi527LineItem lineItem_77 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_77.record225 = record225_77;
        MaterialDueinAndReceiptEdi527LineItem lineItem_78 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_78.record225 = record225_78;
        MaterialDueinAndReceiptEdi527LineItem lineItem_79 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_79.record225 = record225_79;
        MaterialDueinAndReceiptEdi527LineItem lineItem_80 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_80.record225 = record225_80;
        MaterialDueinAndReceiptEdi527LineItem lineItem_81 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_81.record225 = record225_81;
        MaterialDueinAndReceiptEdi527LineItem lineItem_82 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_82.record225 = record225_82;
        MaterialDueinAndReceiptEdi527LineItem lineItem_83 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_83.record225 = record225_83;
        MaterialDueinAndReceiptEdi527LineItem lineItem_84 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_84.record225 = record225_84;
        MaterialDueinAndReceiptEdi527LineItem lineItem_85 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_85.record225 = record225_85;
        MaterialDueinAndReceiptEdi527LineItem lineItem_86 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_86.record225 = record225_86;


        translationInfo.lineItems.add(lineItem);
        translationInfo.lineItems.add(lineItem_1);
        translationInfo.lineItems.add(lineItem_2);
        translationInfo.lineItems.add(lineItem_3);
        translationInfo.lineItems.add(lineItem_4);
        translationInfo.lineItems.add(lineItem_5);
        translationInfo.lineItems.add(lineItem_6);
        translationInfo.lineItems.add(lineItem_8);
        translationInfo.lineItems.add(lineItem_8);
        translationInfo.lineItems.add(lineItem_9);
        translationInfo.lineItems.add(lineItem_10);
        translationInfo.lineItems.add(lineItem_11);
        translationInfo.lineItems.add(lineItem_12);
        translationInfo.lineItems.add(lineItem_13);
        translationInfo.lineItems.add(lineItem_14);
        translationInfo.lineItems.add(lineItem_15);
        translationInfo.lineItems.add(lineItem_16);
        translationInfo.lineItems.add(lineItem_17);
        translationInfo.lineItems.add(lineItem_18);
        translationInfo.lineItems.add(lineItem_19);
        translationInfo.lineItems.add(lineItem_20);
        translationInfo.lineItems.add(lineItem_21);
        translationInfo.lineItems.add(lineItem_22);
        translationInfo.lineItems.add(lineItem_23);
        translationInfo.lineItems.add(lineItem_24);
        translationInfo.lineItems.add(lineItem_25);
        translationInfo.lineItems.add(lineItem_26);
        translationInfo.lineItems.add(lineItem_27);
        translationInfo.lineItems.add(lineItem_28);
        translationInfo.lineItems.add(lineItem_29);
        translationInfo.lineItems.add(lineItem_30);
        translationInfo.lineItems.add(lineItem_31);
        translationInfo.lineItems.add(lineItem_32);
        translationInfo.lineItems.add(lineItem_33);
        translationInfo.lineItems.add(lineItem_34);
        translationInfo.lineItems.add(lineItem_35);
        translationInfo.lineItems.add(lineItem_36);
        translationInfo.lineItems.add(lineItem_37);
        translationInfo.lineItems.add(lineItem_38);
        translationInfo.lineItems.add(lineItem_39);
        translationInfo.lineItems.add(lineItem_40);
        translationInfo.lineItems.add(lineItem_41);
        translationInfo.lineItems.add(lineItem_42);
        translationInfo.lineItems.add(lineItem_43);
        translationInfo.lineItems.add(lineItem_44);
        translationInfo.lineItems.add(lineItem_45);
        translationInfo.lineItems.add(lineItem_46);
        translationInfo.lineItems.add(lineItem_47);
        translationInfo.lineItems.add(lineItem_48);
        translationInfo.lineItems.add(lineItem_49);
        translationInfo.lineItems.add(lineItem_50);
        translationInfo.lineItems.add(lineItem_51);
        translationInfo.lineItems.add(lineItem_52);
        translationInfo.lineItems.add(lineItem_53);
        translationInfo.lineItems.add(lineItem_54);
        translationInfo.lineItems.add(lineItem_55);
        translationInfo.lineItems.add(lineItem_56);
        translationInfo.lineItems.add(lineItem_57);
        translationInfo.lineItems.add(lineItem_58);
        translationInfo.lineItems.add(lineItem_59);
        translationInfo.lineItems.add(lineItem_60);
        translationInfo.lineItems.add(lineItem_61);
        translationInfo.lineItems.add(lineItem_62);
        translationInfo.lineItems.add(lineItem_63);
        translationInfo.lineItems.add(lineItem_64);
        translationInfo.lineItems.add(lineItem_65);
        translationInfo.lineItems.add(lineItem_66);
        translationInfo.lineItems.add(lineItem_67);
        translationInfo.lineItems.add(lineItem_68);
        translationInfo.lineItems.add(lineItem_69);
        translationInfo.lineItems.add(lineItem_70);
        translationInfo.lineItems.add(lineItem_71);
        translationInfo.lineItems.add(lineItem_72);
        translationInfo.lineItems.add(lineItem_73);
        translationInfo.lineItems.add(lineItem_74);
        translationInfo.lineItems.add(lineItem_75);
        translationInfo.lineItems.add(lineItem_76);
        translationInfo.lineItems.add(lineItem_77);
        translationInfo.lineItems.add(lineItem_78);
        translationInfo.lineItems.add(lineItem_79);
        translationInfo.lineItems.add(lineItem_80);
        translationInfo.lineItems.add(lineItem_81);
        translationInfo.lineItems.add(lineItem_82);
        translationInfo.lineItems.add(lineItem_83);
        translationInfo.lineItems.add(lineItem_84);
        translationInfo.lineItems.add(lineItem_85);
        translationInfo.lineItems.add(lineItem_86);


        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1620");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateDueInReceipt("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("LIN\\u001DA\\u001DA3\\u001D69240\\u001C"));
        assertTrue(resp.contains("CS\\u001DSPE2DV20FCAK8\\u001D\\u001D\\u001DFJ\\u001D2\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D41.25\\u001C"));
    }

    @Test
    public void Edi527DTest() {
        LowLevelOutboundTranslationResponse response;
        Record100 record100 = parseRecord100("100BSMFTPE527D    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 527D TXN SET - AMMA                 7179BSMAMMA 10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSM            ZZ        DMLSSBSM            001852576P\n");
        Record125 record125 = parseRecord125("125W45MXEDRA   00                                             947                                                                                                                \n");
        Record225 record225 = parseRecord225("225DRASMS USAP2436LC1                     CS0000001W81NWY00484772W45MXEAJ0ISS                 202002180538                         AZ                                                                                                           A   A                             \n");
        Record225 record225_1 = parseRecord225("225DRASMS 1088                            EA0000001W81NWY00484773W45MXEAJ0ISS                 202002180538                         AZ                                                                                                           A   A                             \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MaterialDueInAndReceiptTranslationInfo translationInfo = new MaterialDueInAndReceiptTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        MaterialDueinAndReceiptEdi527LineItem lineItem = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem.record225 = record225;
        MaterialDueinAndReceiptEdi527LineItem lineItem_1 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_1.record225 = record225_1;


        translationInfo.lineItems.add(lineItem);
        translationInfo.lineItems.add(lineItem_1);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1620");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateDueInReceipt("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BR\\u001D00\\u001DTH\\u001D20200217\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D1620\\u001C"));
        assertTrue(resp.contains("LIN\\u001D\\u001DA3\\u001DUSAP2436LC1\\u001C"));
        assertTrue(resp.contains("N9\\u001DTN\\u001DW81NWY00484772\\u001C"));
    }

    @Test
    public void Edi527ETest() {
        LowLevelOutboundTranslationResponse response;
        MaterialDueInAndReceiptBsm527Manager tester = new MaterialDueInAndReceiptBsm527Manager();
        Record100 record100 = parseRecord100("100BSMFTPE527E    FILE TRANSFER PROTOCOL (FTP)ANSI X.12 527E TXN SET - TVR                  3289BSMTVR  10.0.0.7                                                                                                                                                 DMLSS-qlnk-S                        no_edi_pw                                                                   BSM            DA    \n");
        Record112 record112 = parseRecord112("112SL4701              10        SL4701              DMLSSBSM            ZZ        DMLSSBSM            001853597P\n");
        Record125 record125 = parseRecord125("125W45MXEDRA   00                                             292                                                                                                                \n");
        Record225 record225 = parseRecord225("225DRASMS P24METROSN                      EA0000001W81NWY00426275       J0        00000240000020200220                                                                                                                                                                            \n");
        Record225 record225_1 = parseRecord225("225DRASMS P50METROSN                      EA0000001W81NWY00426276       J0        00000500000020200220                                                                                                                                                                            \n");
        String transInfo = "";
        String resp = "";
        JSONUtil jsonUtil = new JSONUtil();

        MaterialDueInAndReceiptTranslationInfo translationInfo = new MaterialDueInAndReceiptTranslationInfo();
        translationInfo.record100 = record100;
        translationInfo.record112 = record112;
        translationInfo.record125 = record125;

        MaterialDueinAndReceiptEdi527LineItem lineItem = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem.record225 = record225;
        translationInfo.lineItems.add(lineItem);
        MaterialDueinAndReceiptEdi527LineItem lineItem_1 = new MaterialDueinAndReceiptEdi527LineItem();
        lineItem_1.record225 = record225_1;
        translationInfo.lineItems.add(lineItem_1);

        when(x12DocumentManager.fixControlCharacters("\u001D")).thenReturn("\u001D");
        when(x12DocumentManager.fixControlCharacters("\u001F")).thenReturn("\u001F");
        when(x12DocumentManager.fixControlCharacters("\u001C")).thenReturn("\u001C");
        when(x12DocumentManager.createX12Document(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createEmptyDocument(anyString(), anyString(), anyString(), anyString())).thenCallRealMethod();
        when(x12DocumentManager.createSegment(anyString())).thenCallRealMethod();
        when(x12DateProcessor.getEightDigitX12DateValue()).thenReturn("20200217");
        when(x12DateProcessor.getFourDigitX12TimeFormat()).thenReturn("1620");
        when(unitOfMeasureManager.getAnsiUnitOfMeasureByDodUnitOfMeasure(anyString())).thenReturn(record225.unitOfSaleCode);

        response = spy.translateDueInReceipt("\u001D", "\u001F", "\u001C", translationInfo);

        try {
            transInfo = jsonUtil.serialize(translationInfo);
            resp = jsonUtil.serialize(response);

        } catch (IOException e) {
            System.out.println(e.getCause());
        }

        System.out.println(transInfo);
        System.out.println(response.x12Document.getCurrentDocumentBuffer());

        assertTrue(resp.contains("BR\\u001D00\\u001DTH\\u001D20200217\\u001D\\u001D\\u001D\\u001D\\u001D\\u001D1620\\u001C"));
        assertTrue(resp.contains("LIN\\u001D\\u001DA3\\u001DP24METROSN\\u001C"));
        assertTrue(resp.contains("RCD\\u001D1\\u001D1\\u001DEA\\u001CG62\\u001DBV\\u001D20200220\\u001C"));
    }

    public static Record100 parseRecord100(String rec100) {
        Record100 record100 = new Record100();

        record100.tradingPartnerCode = rec100.substring(3, 3 + 15).trim();
        record100.sourceOfSupplyMethod = rec100.substring(18, 18 + 28);
        record100.sourceOfSupplyForm = rec100.substring(46, 46 + 40).trim();
        record100.serialNumber = rec100.substring(86, 86 + 10).trim();
        record100.dueinStatUserId = rec100.substring(96, 96 + 8);
        record100.destinationAddress = rec100.substring(104, 104 + 128).trim();
        record100.directAccountNum = rec100.substring(232, 232 + 25).trim();
        record100.login1 = rec100.substring(257, 257 + 18).trim();
        record100.login2 = rec100.substring(275, 275 + 18).trim();
        record100.password1 = rec100.substring(293, 293 + 18).trim();
        record100.password2 = rec100.substring(311, 311 + 18).trim();
        record100.defaultSubject = rec100.substring(329, 329 + 40).trim();
        record100.sourceOfSupplyCode = rec100.substring(369, 369 + 3).trim();
        record100.serviceOrgId = rec100.substring(372, 372 + 6).trim();
        record100.customerOrgId = rec100.substring(378, 378 + 6).trim();
        record100.militaryServiceId = rec100.substring(384, 384 + 2).trim();
        if (rec100.length() > 386) {
            record100.ddnIndicator = rec100.substring(386, 386 + 1).trim();
        }

        return record100;
    }

    public static Record112 parseRecord112(String rec112) {
        Record112 record112 = new Record112();

        record112.partnerId = rec112.substring(3, 3 + 20).trim();
        record112.partnerTypeId = rec112.substring(23, 23 + 10).trim();
        record112.partnerAppId = rec112.substring(33, 33 + 20).trim();
        record112.dmlssId = rec112.substring(53, 53 + 20).trim();
        record112.dmlssTypeId = rec112.substring(73, 73 + 10).trim();
        record112.dmlssAppId = rec112.substring(83, 83 + 20).trim();
        record112.controlNumber = removeLeadingZerosFromControlNumber(rec112.substring(103, 103 + 9).trim());
        record112.testIndicator = rec112.substring(112, 112 + 1).trim();

        return record112;
    }

    public static String removeLeadingZerosFromControlNumber(String controlNumber) {
        String returnControlNumber = controlNumber;

        for (int i = 0; i <= controlNumber.length(); i++) {
            String controlNumberChar = controlNumber.substring(i, i + 1);
            if (!controlNumberChar.equalsIgnoreCase("0")) {
                break;
            } else {
                returnControlNumber = returnControlNumber.replaceFirst("0", " ");
            }
        }

        return returnControlNumber.trim();
    }

    public static Record125 parseRecord125(String rec125) {
        Record125 record125 = new Record125();

        record125.organizationId = rec125.substring(3, 3 + 6).trim();
        record125.documentIdentifierCode = rec125.substring(9, 9 + 3).trim();
        record125.routingIdentifierCode = rec125.substring(12, 12 + 3).trim();
        record125.transactionPurposeCode = rec125.substring(15, 15 + 2).trim();
        record125.locationReconciliationType = rec125.substring(17, 17 + 1).trim();
        record125.contractNumber = rec125.substring(18, 18 + 25).trim();
        record125.callNumber = rec125.substring(43, 43 + 19).trim();
        record125.blockNumber = rec125.substring(62, 62 + 3).trim();
        record125.aoName = rec125.substring(65, 65 + 32).trim();
        record125.aoPhone = rec125.substring(97, 97 + 16).trim();
        record125.purchaseCardVendor = rec125.substring(113, 113 + 32).trim();
        record125.purchaseCardNumber = rec125.substring(145, 145 + 16).trim();
        record125.billingOfficeAccountingNumber = rec125.substring(161, 161 + 16).trim();

        return record125;
    }

    public static Record225 parseRecord225(String rec225) {
        Record225 record225 = new Record225();

        record225.documentIdentifierCode = rec225.substring(3, 3 + 3).trim();
        record225.routingIdentifierCode = rec225.substring(6, 6 + 3).trim();
        record225.mediaStatusCode = rec225.substring(9, 9 + 1).trim();
        record225.itemIdentifierCode = rec225.substring(10, 10 + 32).trim();
        record225.unitOfSaleCode = rec225.substring(42, 42 + 2).trim();
        record225.quantity = convertToEdiQuantity(rec225.substring(44, 44 + 7).trim());

        record225.documentNumber = rec225.substring(51, 51 + 14).trim();
        record225.supplementalAddress = rec225.substring(65, 65 + 6).trim();
        record225.signalCode = rec225.substring(71, 71 + 1).trim();
        record225.fundCode = rec225.substring(72, 72 + 2).trim();
        record225.distributionCode = rec225.substring(74, 74 + 3).trim();
        record225.projectCode = rec225.substring(77, 77 + 3).trim();
        record225.priorityCode = rec225.substring(80, 80 + 2).trim();
        record225.unitPrice = convertToEdiCurrency(rec225.substring(82, 82 + 12).trim());

        record225.dateCreated = rec225.substring(94, 94 + 8).trim();
        record225.timeCreated = rec225.substring(102, 102 + 4).trim();
        record225.contractLineItemNumber = rec225.substring(106, 106 + 10).trim();
        record225.nationalStockNumber = rec225.substring(116, 116 + 15).trim();
        record225.purposeCode = rec225.substring(131, 131 + 1).trim();
        record225.finalReceiptIndicator = rec225.substring(132, 132 + 1).trim();
        record225.totalAmount = convertToEdiCurrency(rec225.substring(133, 133 + 12).trim());

        record225.purchaseCardAccountNumber = rec225.substring(145, 145 + 16).trim();
        record225.purchaseCardCallNumber = rec225.substring(161, 161 + 8).trim();
        record225.vendorReferenceNumber = rec225.substring(169, 169 + 15).trim();
        record225.shelfLifeCode = rec225.substring(184, 184 + 1).trim();
        record225.controlledItemCode = rec225.substring(185, 185 + 1).trim();
        record225.numberOfDICode = convertToEdiQuantity(rec225.substring(186, 186 + 10).trim());
        record225.contractNumber = rec225.substring(196, 196 + 25).trim();
        record225.callNumber = rec225.substring(221, 221 + 19).trim();
        record225.suffixCode = rec225.substring(240, 240 + 1).trim();
        record225.sourceOfSupplyCode = rec225.substring(241, 241 + 3).trim();
        record225.conditionCodeFrom = rec225.substring(244, 244 + 1).trim();
        record225.conditionCodeTo = rec225.substring(245, 245 + 1).trim();
        record225.typePhysicalInventoryCode = rec225.substring(246, 246 + 1).trim();
        record225.purchaseCardExpenseCenter = rec225.substring(247, 247 + 11).trim();
        record225.billingOfficialAccountNumber = rec225.substring(258, 258 + 16).trim();

        return record225;
    }

    public static String convertToEdiCurrency(String dollarValue) {
        String convertedDollarValue;
        MonetaryValue monetaryValue = new MonetaryValue(dollarValue, 2);
        if (monetaryValue.getBigDecimalVal().doubleValue() != 0.00) {
            convertedDollarValue = monetaryValue.divide(100, 2).toString();
            convertedDollarValue = convertedDollarValue.replace(".00", "");
            if (convertedDollarValue.contains(".") && convertedDollarValue.endsWith("0")) {
                convertedDollarValue = convertedDollarValue.substring(0, convertedDollarValue.length() - 1);
            }
        } else {
            convertedDollarValue = "0";
        }
        return convertedDollarValue;
    }

    public static String convertToEdiQuantity(String intValue) {
        String returnValue = "";

        if (!StringUtil.isBlankOrNull(intValue)) {
            Integer qty = Integer.parseInt(intValue);
            returnValue = qty.toString();
        }

        return returnValue;
    }
}
