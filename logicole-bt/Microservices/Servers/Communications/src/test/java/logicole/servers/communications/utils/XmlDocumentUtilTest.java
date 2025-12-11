package logicole.servers.communications.utils;

import static logicole.servers.communications.utils.XmlValidator.EQUIPMENT_EXPORT_XSD;
import static logicole.servers.communications.utils.XmlValidator.E_COMMERCE_LONG_NOMENCLATURE_XSD;
import static logicole.servers.communications.utils.XmlValidator.E_COMMERCE_QC_ALERT_XSD;
import static logicole.servers.communications.utils.XmlValidator.E_COMMERCE_STOCKLIST_XSD;
import static logicole.servers.communications.utils.XmlValidator.E_COMMERCE_SUBSTITUTE_XSD;
import static logicole.servers.communications.utils.XmlValidator.GFEBS_2494_FUNDING_SOURCE_XSD;
import static logicole.servers.communications.utils.XmlValidator.MAXIMO_XSD;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.communications.cobie.CobieDocument;
import logicole.common.datamodels.communications.dcamlongnomenclature.LongNomenclatureDocument;
import logicole.common.datamodels.communications.dcamlongnomenclature.LongNomenclatureFactory;
import logicole.common.datamodels.communications.dcamqcalert.QCAlertDocument;
import logicole.common.datamodels.communications.dcamqcalert.QCAlertDocumentFactory;
import logicole.common.datamodels.communications.dcamstocklist.StockListDocument;
import logicole.common.datamodels.communications.dcamstocklist.StockListFactory;
import logicole.common.datamodels.communications.dcamsubstituteitemlist.SubstituteItemListDocument;
import logicole.common.datamodels.communications.dcamsubstituteitemlist.SubstituteItemListFactory;
import logicole.common.datamodels.communications.equipmentexport.CatalogRecordType;
import logicole.common.datamodels.communications.equipmentexport.DAASCRouteType;
import logicole.common.datamodels.communications.equipmentexport.DestinationDataType;
import logicole.common.datamodels.communications.equipmentexport.DeviceClassRecordType;
import logicole.common.datamodels.communications.equipmentexport.DeviceRecordType;
import logicole.common.datamodels.communications.equipmentexport.EquipmentExportDocument;
import logicole.common.datamodels.communications.equipmentexport.EquipmentExportDocumentFactory;
import logicole.common.datamodels.communications.equipmentexport.EquipmentExportType;
import logicole.common.datamodels.communications.equipmentexport.ExportFileType;
import logicole.common.datamodels.communications.equipmentexport.ExternalOrgRecordType;
import logicole.common.datamodels.communications.equipmentexport.GenericPartRecordType;
import logicole.common.datamodels.communications.equipmentexport.MENotesRecordType;
import logicole.common.datamodels.communications.equipmentexport.MaintCostRecordType;
import logicole.common.datamodels.communications.equipmentexport.MaintDataRecordType;
import logicole.common.datamodels.communications.equipmentexport.MaintenanceIntrvlType;
import logicole.common.datamodels.communications.equipmentexport.MaintenancePlanType;
import logicole.common.datamodels.communications.equipmentexport.MedicalEquipmentAdjunctDataType;
import logicole.common.datamodels.communications.equipmentexport.MedicalEquipmentRecordType;
import logicole.common.datamodels.communications.equipmentexport.MfrDivisionRecordType;
import logicole.common.datamodels.communications.equipmentexport.OriginatingDataType;
import logicole.common.datamodels.communications.equipmentexport.PocRecordType;
import logicole.common.datamodels.communications.equipmentexport.WOServiceTypeRecordType;
import logicole.common.datamodels.communications.equipmentexport.WOSrvNounsTypeRecordType;
import logicole.common.datamodels.communications.equipmentexport.WOTransactionRecordType;
import logicole.common.datamodels.communications.equipmentexport.WorkOrderAdjunctDataType;
import logicole.common.datamodels.communications.equipmentexport.WorkOrderPerformRecordType;
import logicole.common.datamodels.communications.equipmentexport.WorkOrderRecordType;
import logicole.common.datamodels.communications.maximo.MaximoDocument;
import logicole.common.datamodels.communications.maximo.MaximoDocumentFactory;
import logicole.common.datamodels.communications.gfebs.wbsfundingsource.FundingSourceDocument;
import logicole.common.general.util.FileUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.XmlUtil;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.xml.sax.SAXException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.concurrent.atomic.AtomicReference;
import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

@RunWith(MockitoJUnitRunner.class)
public class XmlDocumentUtilTest {
    @Spy
    @InjectMocks
    private XmlValidator xmlValidatorSpy;

    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private FileUtil fileUtil;
    @Mock
    private XmlUtil xmlUtil;

    @Test
    public void getXmlVersionShortTest() {
        String xmlVersion = null;
        xmlVersion = XmlDocumentUtil.getXmlVersion(XmlDocumentUtil.EXmlVersionType.S);

        assertTrue(xmlVersion != null);
    }
    @Test
    public void getXmlVersionLongTest() {
        String xmlVersion = null;
        xmlVersion = XmlDocumentUtil.getXmlVersion(XmlDocumentUtil.EXmlVersionType.L);

        assertTrue(xmlVersion != null);
    }

    @Test
    public void cleanXmlTest() {
        String xmlToTest = "<?xml version=\"1.0\"?>\n" +
                "<XmlInterfaceDocument\n" +
                "\txmlns=\"JMLFDC\">\n" +
                "\t<DocumentHeader interfaceVersionNumber=\"1.0\">\n" +
                "\t\t<ContentVersion interfaceName=\"Substitute\" interfaceVersionNumber=\"1.0\"/>\n" +
                "\t</DocumentHeader>\n" +
                "\t<DocumentContent>\n" +
                "\t\t<SubstituteList>\n" +
                "\t\t\t<Substitute>\n" +
                "\t\t\t\t<ProductItemNum>6505001050102</ProductItemNum>\n" +
                "\t\t\t\t<SubstituteProductItemNum>49281075222</SubstituteProductItemNum>\n" +
                "\t\t\t\t<SubstitutePackQty>1</SubstitutePackQty>\n" +
                "\t\t\t\t<PrimePackQty>1</PrimePackQty>\n" +
                "\t\t\t</Substitute>\n" +
                "\t\t\t<Substitute>\n" +
                "\t\t\t\t<ProductItemNum>39822995002</ProductItemNum>\n" +
                "\t\t\t\t<SubstituteProductItemNum>6505001069000</SubstituteProductItemNum>\n" +
                "\t\t\t\t<SubstitutePackQty>12</SubstitutePackQty>\n" +
                "\t\t\t\t<PrimePackQty/>\n" +
                "\t\t\t</Substitute>\n" +
                "\t\t</SubstituteList>\n" +
                "\t</DocumentContent>\n" +
                "</XmlInterfaceDocument>";

        int xmlToTestLength = xmlToTest.length();

        xmlToTest = XmlDocumentUtil.cleanXml(xmlToTest);

        assertTrue(xmlToTestLength > xmlToTest.length());
    }

    @Test
    public void addXmlVersionTest() {
        String xml = "<XmlInterfaceDocument\n" +
                "\txmlns=\"JMLFDC\">\n" +
                "\t<DocumentHeader interfaceVersionNumber=\"1.0\">\n" +
                "\t\t<ContentVersion interfaceName=\"Substitute\" interfaceVersionNumber=\"1.0\"/>\n" +
                "\t</DocumentHeader>\n" +
                "\t<DocumentContent>\n" +
                "\t\t<SubstituteList>\n" +
                "\t\t\t<Substitute>\n" +
                "\t\t\t\t<ProductItemNum>6505001050102</ProductItemNum>\n" +
                "\t\t\t\t<SubstituteProductItemNum>49281075222</SubstituteProductItemNum>\n" +
                "\t\t\t\t<SubstitutePackQty>1</SubstitutePackQty>\n" +
                "\t\t\t\t<PrimePackQty>1</PrimePackQty>\n" +
                "\t\t\t</Substitute>\n" +
                "\t\t\t<Substitute>\n" +
                "\t\t\t\t<ProductItemNum>39822995002</ProductItemNum>\n" +
                "\t\t\t\t<SubstituteProductItemNum>6505001069000</SubstituteProductItemNum>\n" +
                "\t\t\t\t<SubstitutePackQty>12</SubstitutePackQty>\n" +
                "\t\t\t\t<PrimePackQty>12</PrimePackQty>\n" +
                "\t\t\t</Substitute>\n" +
                "\t\t</SubstituteList>\n" +
                "\t</DocumentContent>\n" +
                "</XmlInterfaceDocument>";

        xml = XmlDocumentUtil.addXmlVersion(xml, true, XmlDocumentUtil.EXmlVersionType.S);

        assertTrue(xml.startsWith(XmlDocumentUtil.getXmlVersion(XmlDocumentUtil.EXmlVersionType.S)));
    }

    @Test
    public void getXmlDateTest() {
        XMLGregorianCalendar xgc = null;
        Date currentDate = new Date();
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(currentDate);
        try {
            xgc = DatatypeFactory.newInstance().newXMLGregorianCalendar(gc);
        } catch (DatatypeConfigurationException e) {}

        String currentDateString = XmlDocumentUtil.getXmlDate(xgc);

        assertTrue(currentDateString != null);
        assertTrue(xgc.toString().startsWith(currentDateString));
    }

    @Test
    public void getXmlDateTimeTest() {
        XMLGregorianCalendar xgc = null;
        Date currentDate = new Date();
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(currentDate);
        try {
            xgc = DatatypeFactory.newInstance().newXMLGregorianCalendar(gc);
        } catch (DatatypeConfigurationException e) {}

        String currentDateTimeString = XmlDocumentUtil.getXmlDateTime(xgc);

        assertTrue(currentDateTimeString != null);
        assertTrue(xgc.toString().startsWith(currentDateTimeString));
    }

    @Test
    public void createDcamQcAlertXmlTest() throws IOException {
        String qcAlertXml = "<XmlInterfaceDocument xmlns=\"JMLFDC\"><DocumentHeader interfaceVersionNumber=\"1.0\"><ContentVersion interfaceName=\"QCAlert\" interfaceVersionNumber=\"1.0\"/></DocumentHeader><DocumentContent><QCAlerts><QCAlert><ProductItemNum>6505011253248</ProductItemNum><MessageNum>041335044001001</MessageNum><Message>THE FOL MATL IS IN THE SLEP, PROJECT NO. 2004-13. REASON: MATL TESTED AND EXTENDED. DISP: ACTIVITIES WILL NOT LOCALLY EXTEND MATL UNTIL REQUIRED LABEL IS RECEIVED. PER REF MSG, MTFS WHO HAVE MATL BELOW ARE REQUIRED TO PROVIDE NSN, LOT NUMBER(S) ON HAND, QTY OF EACH LOT(S), STORAGE CONDITIONS (TEMPERATURE STORED), REPORTING FACILITY NAME, COMPLETE ADDRESS, POC AND COMMERCIAL/DSN PHONE NUMBER TO THE APPROPRIATE SERVICE POC SPECIFIED IN PARA 4, NLT 24 MAY 04. NEG REPORTS NOT REQUIRED.              </Message></QCAlert><QCAlert><ProductItemNum>6505011253248</ProductItemNum><MessageNum>010745038002006</MessageNum><Message>THE FOL MATL IS IN THE SLEP. REASON: MATL CURRENTLY UNDERGOING TESTING. DISPOSITION: SUSPEND MATL UPON REACHING ASSIGNED EXPIRATION DATE.  RESULTS WILL BE FORWARDED ONCE TESTING IS COMPLETE.                                                                                                                                                                                                                                                                                                                      </Message></QCAlert><QCAlert><ProductItemNum>44567080210</ProductItemNum><MessageNum>182152019001001</MessageNum><Message>REASON: Class I / Pharmaceutical / ECRI: P4879 / 01 / The FDA issued a Drug Recall on the following product(s). The FDA classified this recall as a Class I on 2 August 2018. Reason: Presence of Particulate Matter: identified as glass and silicone material. **Identify any affected product in inventory** DISPOSITION: Positive acknowledgement of product on hand requires the reporting of actions via the Patient Safety Reporting System (PSRS). Using the Patient Safety Reporting System (PSRS), the affected MTF patient care area should report all events where the recalled product was available in the facility. The Number of Times</Message></QCAlert></QCAlerts></DocumentContent></XmlInterfaceDocument>";
        QCAlertDocumentFactory factory = new QCAlertDocumentFactory();
        QCAlertDocument document = factory.createQCAlertDocument();
        QCAlertDocument.DocumentHeader documentHeader = factory.createDocumentHeader();
        QCAlertDocument.DocumentContent documentContent = factory.createDocumentContent();
        QCAlertDocument.DocumentContent.QCAlerts qcAlerts = factory.createQCAlerts();

        documentContent.qcAlerts = qcAlerts;
        document.documentContent = documentContent;

        documentHeader.contentVersion = factory.createContentVersion();
        document.documentHeader = documentHeader;

        QCAlertDocument.DocumentContent.QCAlerts.QCAlert qcAlert1 = factory.createQCAlert();
        qcAlert1.productItemNum = "6505011253248";
        qcAlert1.messageNum = "041335044001001";
        qcAlert1.message = "THE FOL MATL IS IN THE SLEP, PROJECT NO. 2004-13. REASON: MATL TESTED AND EXTENDED. DISP: ACTIVITIES WILL NOT LOCALLY EXTEND MATL UNTIL REQUIRED LABEL IS RECEIVED. PER REF MSG, MTFS WHO HAVE MATL BELOW ARE REQUIRED TO PROVIDE NSN, LOT NUMBER(S) ON HAND, QTY OF EACH LOT(S), STORAGE CONDITIONS (TEMPERATURE STORED), REPORTING FACILITY NAME, COMPLETE ADDRESS, POC AND COMMERCIAL/DSN PHONE NUMBER TO THE APPROPRIATE SERVICE POC SPECIFIED IN PARA 4, NLT 24 MAY 04. NEG REPORTS NOT REQUIRED.              ";

        if (document.documentContent.qcAlerts.qcAlert == null) {
            document.documentContent.qcAlerts.qcAlert = new ArrayList<>();
        }

        document.documentContent.qcAlerts.qcAlert.add(qcAlert1);

        QCAlertDocument.DocumentContent.QCAlerts.QCAlert qcAlert2 = factory.createQCAlert();
        qcAlert2.productItemNum = "6505011253248";
        qcAlert2.messageNum = "010745038002006";
        qcAlert2.message = "THE FOL MATL IS IN THE SLEP. REASON: MATL CURRENTLY UNDERGOING TESTING. DISPOSITION: SUSPEND MATL UPON REACHING ASSIGNED EXPIRATION DATE.  RESULTS WILL BE FORWARDED ONCE TESTING IS COMPLETE.                                                                                                                                                                                                                                                                                                                      ";

        if (document.documentContent.qcAlerts.qcAlert == null) {
            document.documentContent.qcAlerts.qcAlert = new ArrayList<>();
        }

        document.documentContent.qcAlerts.qcAlert.add(qcAlert2);


        QCAlertDocument.DocumentContent.QCAlerts.QCAlert qcAlert3 = factory.createQCAlert();
        qcAlert3.productItemNum = "44567080210";
        qcAlert3.messageNum = "182152019001001";
        qcAlert3.message = "REASON: Class I / Pharmaceutical / ECRI: P4879 / 01 / The FDA issued a Drug Recall on the following product(s). The FDA classified this recall as a Class I on 2 August 2018. Reason: Presence of Particulate Matter: identified as glass and silicone material. **Identify any affected product in inventory** DISPOSITION: Positive acknowledgement of product on hand requires the reporting of actions via the Patient Safety Reporting System (PSRS). Using the Patient Safety Reporting System (PSRS), the affected MTF patient care area should report all events where the recalled product was available in the facility. The Number of Times";

        if (document.documentContent.qcAlerts.qcAlert == null) {
            document.documentContent.qcAlerts.qcAlert = new ArrayList<>();
        }

        document.documentContent.qcAlerts.qcAlert.add(qcAlert3);

        when(xmlUtil.serialize(document, true)).thenReturn(qcAlertXml);

        qcAlertXml = xmlUtil.serialize(document, true);
        qcAlertXml = XmlDocumentUtil.cleanXml(qcAlertXml);
        qcAlertXml = XmlDocumentUtil.addXmlVersion(qcAlertXml, true, XmlDocumentUtil.EXmlVersionType.S);
        boolean result;

        try (InputStream inStream = new ByteArrayInputStream(qcAlertXml.getBytes())) {
            try {
                result = xmlValidatorSpy.validate(
                    E_COMMERCE_QC_ALERT_XSD,
                        inStream);
            } catch (SAXException e) {
                result = false;
            }
        }

        assertTrue(result);
        assertTrue(qcAlertXml != null);
    }

    @Test
    public void createDcamSubstituteItemListXmlTest() throws IOException {
        String substituteItemListXml = "<XmlInterfaceDocument xmlns=\"JMLFDC\"><DocumentHeader interfaceVersionNumber=\"1.0\"><ContentVersion interfaceName=\"Substitute\" interfaceVersionNumber=\"1.0\"/></DocumentHeader><DocumentContent><SubstituteList><Substitute><ProductItemNum>6505001050102</ProductItemNum><SubstituteProductItemNum>49281075222</SubstituteProductItemNum><SubstitutePackQty>1</SubstitutePackQty><PrimePackQty>1</PrimePackQty></Substitute><Substitute><ProductItemNum>39822995002</ProductItemNum><SubstituteProductItemNum>6505001069000</SubstituteProductItemNum><SubstitutePackQty>12</SubstitutePackQty><PrimePackQty>12</PrimePackQty></Substitute></SubstituteList></DocumentContent></XmlInterfaceDocument>";
        SubstituteItemListFactory factory = new SubstituteItemListFactory();
        SubstituteItemListDocument document = factory.createSubstituteItemListDocument();
        SubstituteItemListDocument.DocumentHeader documentHeader = factory.createDocumentHeader();
        SubstituteItemListDocument.DocumentContent documentContent = factory.createDocumentContent();
        SubstituteItemListDocument.DocumentContent.SubstituteList substituteList = factory.createSubstituteList();

        documentContent.substituteList = substituteList;
        document.documentContent = documentContent;

        documentHeader.contentVersion = factory.createDocumentHeaderContentVersion();
        document.documentHeader = documentHeader;

        SubstituteItemListDocument.DocumentContent.SubstituteList.Substitute substitute1 = factory.createSubstitute();
        substitute1.productItemNum = "6505001050102";
        substitute1.substituteProductItemNum = "49281075222";
        substitute1.substitutePackQty = 1;
        substitute1.primePackQty = 1;

        if (document.documentContent.substituteList.substitute == null) {
            document.documentContent.substituteList.substitute = new ArrayList<>();
        }

        document.documentContent.substituteList.substitute.add(substitute1);
        SubstituteItemListDocument.DocumentContent.SubstituteList.Substitute substitute2 = factory.createSubstitute();
        substitute2.productItemNum = "39822995002";
        substitute2.substituteProductItemNum = "6505001069000";
        substitute2.substitutePackQty = 12;
        substitute2.primePackQty = 12;

        if (document.documentContent.substituteList.substitute == null) {
            document.documentContent.substituteList.substitute = new ArrayList<>();
        }

        document.documentContent.substituteList.substitute.add(substitute2);

        when(xmlUtil.serialize(document, true)).thenReturn(substituteItemListXml);

        substituteItemListXml = xmlUtil.serialize(document, true);
        substituteItemListXml = XmlDocumentUtil.cleanXml(substituteItemListXml);
        substituteItemListXml = XmlDocumentUtil.addXmlVersion(substituteItemListXml, true, XmlDocumentUtil.EXmlVersionType.S);
        boolean result;

        try (InputStream inStream = new ByteArrayInputStream(substituteItemListXml.getBytes())) {
            try {
                result = xmlValidatorSpy.validate(
                    E_COMMERCE_SUBSTITUTE_XSD,
                        inStream);
            } catch (SAXException e) {
                result = false;
            }
        }

        assertTrue(result);
        assertNotNull(substituteItemListXml);
    }

    @Test
    public void createDcamLongNomenclatureXmlTest() throws IOException {
        String longNomenclatureXml = "<XmlInterfaceDocument xmlns=\"JMLFDC\"><DocumentHeader interfaceVersionNumber=\"1.0\"><ContentVersion interfaceName=\"LongNomenclature\" interfaceVersionNumber=\"1.0\"/></DocumentHeader><DocumentContent><LongNomenclatureList><LongNomenclatureEntry><ProductItemNum>7510200</ProductItemNum><LongNomenclature>KIT BONE GRAFT SPONGE INFUSE ABSORABLE COLLAGEN 2.5X5CM 2 IN KIT SM RHBMP-2 STER H2O-1VL SYRINGES 5ML-2 W/20G 1 1/2 NDL</LongNomenclature></LongNomenclatureEntry><LongNomenclatureEntry><ProductItemNum>00029608751</ProductItemNum><LongNomenclature>AMOX TR/POTASSIUM CLAVULANATE 200-28.5/5 SUSP RECON 100</LongNomenclature></LongNomenclatureEntry><LongNomenclatureEntry><ProductItemNum>00029609229</ProductItemNum><LongNomenclature>AMOX TR/POTASSIUM CLAVULANATE 400-57MG/5 SUSP RECON 50</LongNomenclature></LongNomenclatureEntry></LongNomenclatureList></DocumentContent></XmlInterfaceDocument>";
        LongNomenclatureFactory factory = new LongNomenclatureFactory();
        LongNomenclatureDocument document = factory.createLongNomenclatureDocument();
        LongNomenclatureDocument.DocumentHeader documentHeader = factory.createtDocumentHeader();
        LongNomenclatureDocument.DocumentContent documentContent = factory.createDocumentContent();
        LongNomenclatureDocument.DocumentContent.LongNomenclatureList longNomenclatureList = factory.createLongNomenclatureList();

        documentContent.longNomenclatureList = longNomenclatureList;
        document.documentContent = documentContent;

        documentHeader.contentVersion = factory.createContentVersion();
        document.documentHeader = documentHeader;

        LongNomenclatureDocument.DocumentContent.LongNomenclatureList.LongNomenclatureEntry entry1 = factory.createLongNomenclatureEntry();
        entry1.productItemNum = "7510200";
        entry1.longNomenclature = "KIT BONE GRAFT SPONGE INFUSE ABSORABLE COLLAGEN 2.5X5CM 2 IN KIT SM RHBMP-2 STER H2O-1VL SYRINGES 5ML-2 W/20G 1 1/2 NDL";

        if (document.documentContent.longNomenclatureList.longNomenclatureEntry == null) {
            document.documentContent.longNomenclatureList.longNomenclatureEntry = new ArrayList<>();
        }

        document.documentContent.longNomenclatureList.longNomenclatureEntry.add(entry1);

        LongNomenclatureDocument.DocumentContent.LongNomenclatureList.LongNomenclatureEntry entry2 = factory.createLongNomenclatureEntry();
        entry2.productItemNum = "00029608751";
        entry2.longNomenclature = "AMOX TR/POTASSIUM CLAVULANATE 200-28.5/5 SUSP RECON 100";

        if (document.documentContent.longNomenclatureList.longNomenclatureEntry == null) {
            document.documentContent.longNomenclatureList.longNomenclatureEntry = new ArrayList<>();
        }

        document.documentContent.longNomenclatureList.longNomenclatureEntry.add(entry2);

        LongNomenclatureDocument.DocumentContent.LongNomenclatureList.LongNomenclatureEntry entry3 = factory.createLongNomenclatureEntry();
        entry3.productItemNum = "00029609229";
        entry3.longNomenclature = "AMOX TR/POTASSIUM CLAVULANATE 400-57MG/5 SUSP RECON 50";

        if (document.documentContent.longNomenclatureList.longNomenclatureEntry == null) {
            document.documentContent.longNomenclatureList.longNomenclatureEntry = new ArrayList<>();
        }

        document.documentContent.longNomenclatureList.longNomenclatureEntry.add(entry3);

        when(xmlUtil.serialize(document, true)).thenReturn(longNomenclatureXml);

        longNomenclatureXml = xmlUtil.serialize(document, true);
        longNomenclatureXml = XmlDocumentUtil.cleanXml(longNomenclatureXml);
        longNomenclatureXml = XmlDocumentUtil.addXmlVersion(longNomenclatureXml, true, XmlDocumentUtil.EXmlVersionType.S);
        boolean result;

        try (InputStream inStream = new ByteArrayInputStream(longNomenclatureXml.getBytes())) {
            try {
                result = xmlValidatorSpy.validate(
                    E_COMMERCE_LONG_NOMENCLATURE_XSD,
                        inStream);
            } catch (SAXException e) {
                result = false;
            }
        }

        assertTrue(result);
        assertNotNull(longNomenclatureXml);
    }

    @Test
    public void createDcamStockListXmlTest() throws IOException {
        String stockListXml = "<XmlInterfaceDocument xmlns=\"JMLFDC\"><DocumentHeader interfaceVersionNumber=\"1.0\"><ContentVersion interfaceName=\"StockList\" interfaceVersionNumber=\"1.0\"/></DocumentHeader><DocumentContent><CatalogEntries><CatalogEntry><ProductItemNum>642730</ProductItemNum><ManufacturerNm>DENTSPLY INTL</ManufacturerNm><ManufacturerCatalogNum>642730</ManufacturerCatalogNum><CommodityClassCd>SUPPLY-EXPENDABLE MEDICAL</CommodityClassCd><HazardousMaterielCd>N</HazardousMaterielCd><ColdChainMgmtCd>AA</ColdChainMgmtCd><VendorItemNum>642730</VendorItemNum><VendorItemNumType>MFG/PN</VendorItemNumType><ControlledInventoryItemCd>BB</ControlledInventoryItemCd><Nomenclature>TPH3 FLOW SYRINGE A1 REFILL (2)</Nomenclature><PackCd>BX</PackCd><PackPriceAmt>29.66</PackPriceAmt><ActiveBalanceQty>1000</ActiveBalanceQty><StockedCd>N</StockedCd><MaxReleaseQty>100</MaxReleaseQty></CatalogEntry><CatalogEntry><ProductItemNum>642731</ProductItemNum><ManufacturerNm>DENTSPLY INTL</ManufacturerNm><ManufacturerCatalogNum>642731</ManufacturerCatalogNum><CommodityClassCd>SUPPLY-EXPENDABLE MEDICAL</CommodityClassCd><HazardousMaterielCd>N</HazardousMaterielCd><ColdChainMgmtCd>AA</ColdChainMgmtCd><VendorItemNum>642731</VendorItemNum><VendorItemNumType>MFG/PN</VendorItemNumType><ControlledInventoryItemCd>BB</ControlledInventoryItemCd><Nomenclature>TPH 3 FLOW LIQUID MICRO HYBRID RESTORATI</Nomenclature><PackCd>BX</PackCd><PackPriceAmt>29.66</PackPriceAmt><ActiveBalanceQty>1000</ActiveBalanceQty><StockedCd>N</StockedCd><MaxReleaseQty>100</MaxReleaseQty></CatalogEntry><CatalogEntry><ProductItemNum>00603576321</ProductItemNum><ManufacturerNm>QUALITEST PHARMACEUTICALS</ManufacturerNm><ManufacturerCatalogNum>642731</ManufacturerCatalogNum><CommodityClassCd>PHARMACEUTICAL</CommodityClassCd><HazardousMaterielCd>N</HazardousMaterielCd><ColdChainMgmtCd>AA</ColdChainMgmtCd><VendorItemNum>00603576321</VendorItemNum><VendorItemNumType>NDC</VendorItemNumType><ControlledInventoryItemCd>U</ControlledInventoryItemCd><Nomenclature>SPIRONOLACTONE 25 MG TABLET 100S</Nomenclature><PackCd>EA</PackCd><PackPriceAmt>14.87</PackPriceAmt><ActiveBalanceQty>0</ActiveBalanceQty><StockedCd>N</StockedCd><MaxReleaseQty>100</MaxReleaseQty></CatalogEntry></CatalogEntries></DocumentContent></XmlInterfaceDocument>";
        StockListFactory factory = new StockListFactory();
        StockListDocument document = factory.createStockListDocument();
        StockListDocument.DocumentHeader documentHeader = factory.createDocumentHeader();
        StockListDocument.DocumentContent documentContent = factory.createDocumentContent();
        StockListDocument.DocumentContent.CatalogEntries catalogEntries = factory.createCatalogEntries();

        documentContent.catalogEntries = catalogEntries;
        document.documentContent = documentContent;

        documentHeader.contentVersion = factory.createContentVersion();
        document.documentHeader = documentHeader;

        StockListDocument.DocumentContent.CatalogEntries.CatalogEntry entry1 = factory.createCatalogEntry();
        entry1.productItemNum = "642730";
        entry1.manufacturerNm = "DENTSPLY INTL";
        entry1.manufacturerCatalogNum = "642730";
        entry1.commodityClassCd = "SUPPLY-EXPENDABLE MEDICAL";
        entry1.hazardousMaterielCd = "N";
        entry1.coldChainMgmtCd = "AA";
        entry1.vendorItemNum = "642730";
        entry1.vendorItemNumType = "MFG/PN";
        entry1.controlledInventoryItemCd = "BB";
        entry1.nomenclature = "TPH3 FLOW SYRINGE A1 REFILL (2)";
        entry1.packCd = "BX";
        entry1.packPriceAmt = new MonetaryValue("29.66");
        entry1.activeBalanceQty = 1000;
        entry1.stockedCd = "N";
        entry1.maxReleaseQty = 100;

        if (document.documentContent.catalogEntries.catalogEntry == null) {
            document.documentContent.catalogEntries.catalogEntry = new ArrayList<>();
        }

        document.documentContent.catalogEntries.catalogEntry.add(entry1);

        StockListDocument.DocumentContent.CatalogEntries.CatalogEntry entry2 = factory.createCatalogEntry();
        entry2.productItemNum = "642731";
        entry2.manufacturerNm = "DENTSPLY INTL";
        entry2.manufacturerCatalogNum = "642731";
        entry2.commodityClassCd = "SUPPLY-EXPENDABLE MEDICAL";
        entry2.hazardousMaterielCd = "N";
        entry2.coldChainMgmtCd = "AA";
        entry2.vendorItemNum = "642731";
        entry2.vendorItemNumType = "MFG/PN";
        entry2.controlledInventoryItemCd = "BB";
        entry2.nomenclature = "TPH 3 FLOW LIQUID MICRO HYBRID RESTORATI";
        entry2.packCd = "BX";
        entry2.packPriceAmt = new MonetaryValue("29.66");
        entry2.activeBalanceQty = 1000;
        entry2.stockedCd = "N";
        entry2.maxReleaseQty = 100;

        if (document.documentContent.catalogEntries.catalogEntry == null) {
            document.documentContent.catalogEntries.catalogEntry = new ArrayList<>();
        }

        document.documentContent.catalogEntries.catalogEntry.add(entry2);

        StockListDocument.DocumentContent.CatalogEntries.CatalogEntry entry3 = factory.createCatalogEntry();
        entry3.productItemNum = "00603576321";
        entry3.manufacturerNm = "QUALITEST PHARMACEUTICALS";
        entry3.manufacturerCatalogNum = "642731";
        entry3.commodityClassCd = "PHARMACEUTICAL";
        entry3.hazardousMaterielCd = "N";
        entry3.coldChainMgmtCd = "AA";
        entry3.vendorItemNum = "00603576321";
        entry3.vendorItemNumType = "NDC";
        entry3.controlledInventoryItemCd = "U";
        entry3.nomenclature = "SPIRONOLACTONE 25 MG TABLET 100S";
        entry3.packCd = "EA";
        entry3.packPriceAmt = new MonetaryValue("14.87");
        entry3.activeBalanceQty = 0;
        entry3.stockedCd = "N";
        entry3.maxReleaseQty = 100;

        if (document.documentContent.catalogEntries.catalogEntry == null) {
            document.documentContent.catalogEntries.catalogEntry = new ArrayList<>();
        }

        document.documentContent.catalogEntries.catalogEntry.add(entry3);

        when(xmlUtil.serialize(document, true)).thenReturn(stockListXml);

        stockListXml = xmlUtil.serialize(document, true);
        stockListXml = XmlDocumentUtil.cleanXml(stockListXml);
        stockListXml = XmlDocumentUtil.addXmlVersion(stockListXml, true, XmlDocumentUtil.EXmlVersionType.S);
        boolean result;

        try (InputStream inStream = new ByteArrayInputStream(stockListXml.getBytes())) {
            try {
                result = xmlValidatorSpy.validate(
                    E_COMMERCE_STOCKLIST_XSD,
                        inStream);
            } catch (SAXException e) {
                result = false;
            }
        }

        assertTrue(result);
        assertNotNull(stockListXml);
    }

    @Test
    public void createEquipmentExportXml() throws IOException {
        String equipmentExportXml = "<DaascEnvelope><DaascRoute><Sender>114950892</Sender><SenderType>01</SenderType><Receiver>691732973</Receiver><ReceiverType>01</ReceiverType><ApplicationSender>114950892</ApplicationSender><ApplicationReceiver>691732973</ApplicationReceiver><Document>EquipmentExport</Document></DaascRoute><Payload><EquipmentExport exportTime=\"2019-12-16T08:15:16\" exportHost=\"MAMCAPDPA93\" exportInstance=\"dmlssdb\" exportType=\"Equipment Export\"><OriginatingData><ExportVersion>5</ExportVersion><EMDoDAAC>W68MX3</EMDoDAAC><CustomerName>PHPP   JBLM INDUSTRIAL HYGIENE DIVISION</CustomerName><CustomerID>Y03VE5</CustomerID><OrgName>MADIGAN ARMY MEDICAL CENTER, TACOMA, WA</OrgName><OrgDoDAAC>W68MX4</OrgDoDAAC><OrgMilSvcId>DA</OrgMilSvcId><SourceDoDAAC>W68MX4</SourceDoDAAC><LeadDocumentNumber>W68MX382279051</LeadDocumentNumber></OriginatingData><DestinationData><MADoDAAC>XXXXXX</MADoDAAC></DestinationData><Catalog count=\"1\"><ROW><ItemID>663000Q970381</ItemID><LongItemDesc>MONITOR PARTICLE SYS</LongItemDesc><ShortItemDesc>MONITOR PARTICLE SYS</ShortItemDesc><UOPCd>EA</UOPCd><CommodClsSerial>10</CommodClsSerial><TypeItemID>LOC</TypeItemID><HazardousMaterialInd>N</HazardousMaterialInd><HazmatCd/><COGCd>bbb</COGCd><RICC>ccc</RICC><DDaySignificant>N</DDaySignificant><CIICd/><DemilCd>A</DemilCd><AcqAdvCd>L</AcqAdvCd><ManufCatNum/><ManufacturerNm/><NSN/><CommodityClsNm>EQUIPMENT-EXPENSE NON-MEDICAL</CommodityClsNm><CommClassCapitalEquip>N</CommClassCapitalEquip><DeviceCd>L4108</DeviceCd><EquipItemAEC>Y</EquipItemAEC><EquipItemMRI>Y</EquipItemMRI><EILogsControlCd/><EiLineItemNum/><EiVoltageRate>110</EiVoltageRate><EiHertzRate>60</EiHertzRate><EiPhaseRate>SINGLE</EiPhaseRate><SystemTypeCd>I</SystemTypeCd><EiEqpmtSrc/><EiTMDEInd>N</EiTMDEInd><EndItemCd/><EqpmtCategoryCd/><EqpmtModelNum/><SOSCd>GPC</SOSCd><SupplierNm>BULK PURCHASES</SupplierNm><SOSTypeCd>NON</SOSTypeCd><SOSTypeDesc>NON-CONTRACTED</SOSTypeDesc><UOSCd>EA</UOSCd><UOSQty>1</UOSQty><PriceFactor>1</PriceFactor><SOSCatTypeItemID>LOC</SOSCatTypeItemID><DAPANum/><DMTypeCd/><IntermedPackQty>0</IntermedPackQty><MaxOrderQty>0</MaxOrderQty><MinOrderQty>0</MinOrderQty><VendItemNum/><SupplierID/><CatalogID/><UOPPrice>13253.40</UOPPrice><UOPQty>1</UOPQty><UOSPrice>13253.40</UOSPrice></ROW></Catalog><ExternalOrg count=\"1\"><ROW><ExtOrgSerial>17909</ExtOrgSerial><OrgName>REICHERT</OrgName></ROW></ExternalOrg><MfrDivison count=\"1\"><ROW><MfrDivSerial>6975</MfrDivSerial><ManufOrgSerial>17909</ManufOrgSerial><MfrDivNameTx>CORPORATE</MfrDivNameTx><MfrDivDelInd>N</MfrDivDelInd><MfrDivCorpInd>Y</MfrDivCorpInd><ManufOrgName/></ROW></MfrDivison><Device count=\"1\"><ROW><DeviceCd>L4032</DeviceCd><DeviceText>MONITOR, AEROSOL</DeviceText><RLTRiskLevelCd>3</RLTRiskLevelCd><SpecialtyCode/><DeviceClsCode>L0049</DeviceClsCode><DeviceAccntblCd>Y</DeviceAccntblCd><DevcMaintReqrCd>Y</DevcMaintReqrCd><FedrlSuplCode>6680</FedrlSuplCode><DevcLfExpctnQty>8</DevcLfExpctnQty></ROW></Device><DeviceClass count=\"1\"><ROW><DeviceClsCode>L0049</DeviceClsCode><DeviceClsText>MONITORS</DeviceClsText></ROW></DeviceClass><MaintenancePlan count=\"1\"><ROW><MPId>4044</MPId><ManufOrgSerial/><DeviceClsCode>17953</DeviceClsCode><DeviceCd>L0788</DeviceCd><MEId/><MPCentrlMgCd>N</MPCentrlMgCd><ManufMdlSerId/><ProcedureId/><ProcRevisionId/><MPMaintRespbCd>2</MPMaintRespbCd><MASerial>3814</MASerial><DeleteInd>N</DeleteInd><MPRevisionDate>2019-12-16T08:15:16</MPRevisionDate><LocalProcedureId/><LocalProcRvsnID/><MaintenanceIntervals><MaintenanceIntrvl count=\"2\"><ROW><MIId>28528</MIId><MITypeCode>1</MITypeCode><MPId>4044</MPId><MIInuseMonthQty>12</MIInuseMonthQty><MIMobltyMonthQty/><MIStoredMonthQty/></ROW><ROW><MIId>28529</MIId><MITypeCode>2</MITypeCode><MPId>4044</MPId><MIInuseMonthQty>12</MIInuseMonthQty><MIMobltyMonthQty/><MIStoredMonthQty/></ROW></MaintenanceIntrvl></MaintenanceIntervals></ROW></MaintenancePlan><WOServiceType count=\"1\"><ROW><WOServiceCd>1217</WOServiceCd><WOServiceTx>SUBMITTED</WOServiceTx><WOSvcSchdVrbCd>USV</WOSvcSchdVrbCd></ROW></WOServiceType><WOSrvNounsYype><ROW><WOSrvNounsCd>1333</WOSrvNounsCd><WOSrvNounsTx>WORK ORDER</WOSrvNounsTx></ROW></WOSrvNounsYype><poc count=\"1\"><ROW><POCSerial>10770</POCSerial><FirstName>MARK</FirstName><LastName>GRIMSHAW</LastName><RankGrade>GS-09</RankGrade><Title>EQUIPMENT MAINT COORDINATOR</Title></ROW></poc><MedicalEquipment count=\"1\"><ROW><MEID>113503</MEID><MEContrctrIndCd>N</MEContrctrIndCd><ManufOrgSerial/><MfrDivSerial/><DeviceCd>L4108</DeviceCd><MEEcnID>084332</MEEcnID><DeviceClsCode>L0049</DeviceClsCode><MEMfgSerialID>93061240004</MEMfgSerialID><MESystemID/><MEManufacturedDt/><MEWRMPeactmCd>N</MEWRMPeactmCd><EqpmtOwnerTypCd>1</EqpmtOwnerTypCd><ERTReadinessCd/><MEDownStatusCd>N</MEDownStatusCd><MEAcqCostQty>3995.0</MEAcqCostQty><MEAcqDt>2019-12-16T08:15:16</MEAcqDt><SOSSerial/><MEModificatnCd>1</MEModificatnCd><MEMrlcQty>0.0</MEMrlcQty><CommodClsSer>10</CommodClsSer><ItemSerial>183647</ItemSerial><MEManufModelId>9306V2</MEManufModelId><MEWarntyBegDt>2019-12-16T08:15:16</MEWarntyBegDt><MEWarntyLabrEdt>2019-12-16T08:15:16</MEWarntyLabrEdt><MEWarntyPartEdt>2019-12-16T08:15:16</MEWarntyPartEdt><SystemTypeCd>I</SystemTypeCd><SupplyCond>A</SupplyCond><MaintAssmntTyCd>9</MaintAssmntTyCd><MEAcnId/><AcqSpecialtyCode/><MEInstallationDt/><MEAccumDeprtAmt>0.00</MEAccumDeprtAmt><MEDiscountAmt>0.00</MEDiscountAmt><METradeInAmt>0.00</METradeInAmt><METransportAmt>0.00</METransportAmt><MEInstalltionAmt>0.00</MEInstalltionAmt><MEOtherMiscAmt>0.00</MEOtherMiscAmt><MEUpgradeCstAmt>0.00</MEUpgradeCstAmt><MELastSvcDt>2019-12-16T08:15:16</MELastSvcDt><MEFirmwareVerId/><AcqCommodClsTx>EQUIPMENT-EXPENSE NON-MEDICAL</AcqCommodClsTx><MEApprovalRefTx/><AcqFunctionID>D</AcqFunctionID><CFOAsstClsTtCd>1</CFOAsstClsTtCd><MEIUID/><UIDTypeCd/><MEDUIDTypeCd/><DUIIStatusCd>N</DUIIStatusCd><DateDUIIStatus>2019-12-16T08:15:16</DateDUIIStatus><MEDepRecoveryMonths>60</MEDepRecoveryMonths><AssetTypeCd>1750.20</AssetTypeCd><EntityInd>E</EntityInd><MEIUIDAffixedInd>N</MEIUIDAffixedInd><MEIUIDAffixedDt/><MELifeSafetyInd>N</MELifeSafetyInd><MEPatientDataInd>N</MEPatientDataInd><MEClinAlarmInd>N</MEClinAlarmInd><RcvdFromDocnum>W68MX382279051</RcvdFromDocnum><MfrDivECRICode>451227</MfrDivECRICode><ItemId>663000Q970381</ItemId><GUID>BDECE9FC2647465C92E4ED9861266609</GUID><LegacyBarcode/><DmlssBarcode>084332W68MX4</DmlssBarcode><MedicalEquipmentAdjunctData><MENotes count=\"1\"><ROW><MEID>113503</MEID><MENotesID>1139267</MENotesID><MENotesDate>2019-12-16T08:15:16</MENotesDate><MENotesText>CALIBRATION date due changed from none to Sep 2013.</MENotesText><MENoteAuthrNm>mgrimsha</MENoteAuthrNm><MENotesTypeCd>S</MENotesTypeCd></ROW></MENotes><MaintCost count=\"1\"><ROW><MEID>113503</MEID><MCFiscalYearTm>2019-12-16T08:15:16</MCFiscalYearTm><MCDownTime>0.0</MCDownTime><MCUnschdWOQty>1.0</MCUnschdWOQty><MCOPartCostAmt>0.00</MCOPartCostAmt><MCOUTimeQty>0.1</MCOUTimeQty><MCOULabCstAmt>3.20</MCOULabCstAmt><MCOSTimeQty>0.0</MCOSTimeQty><MCOSLabCstAmt>0.00</MCOSLabCstAmt><MCCPartCostAmt>0.00</MCCPartCostAmt><MCCUTimeQty>0.0</MCCUTimeQty><MCCULabCstAmt>0.00</MCCULabCstAmt><MCCSTimeQty>0.0</MCCSTimeQty><MCCSLabCstAmt>0.00</MCCSLabCstAmt></ROW></MaintCost><MaintData count=\"1\"><ROW><MEID>113503</MEID><MITypeCode>1</MITypeCode><MDDueDt/><MDLastSvcDt>2019-12-16T08:15:16</MDLastSvcDt></ROW></MaintData><WorkOrderList count=\"1\"><WorkOrder><WorkOrderID>410012</WorkOrderID><SourceWorkOrderId/><WOPriorityCd>3</WOPriorityCd><WOCategoryCd>U</WOCategoryCd><WOStatusCd>CP</WOStatusCd><QATID/><WORequesterName>DOGANIERO, DONNA</WORequesterName><WOPOCPhoneID/><WORequestTime>2019-12-16T08:15:16</WORequestTime><WOPOCName/><WOOnsitInshpInd>N</WOOnsitInshpInd><WOCompletionTime>2019-12-16T08:15:16</WOCompletionTime><WOContractIndCd/><MEID>113503</MEID><WOFailureCd/><WOSvcReqsterTx>ACCEPTANCE INSPECTION</WOSvcReqsterTx><WOTypeCd>18</WOTypeCd><WONumberId>201211299011</WONumberId><WODownTmQty>0</WODownTmQty><WODownTime/><WOResponseTime/><ProcedureID/><ProcRevisionID/><WODeviceText>MONITOR PARTICLE SYSTEM</WODeviceText><WOWorkLocTx/><WORequstrPhonID>410-436-4171</WORequstrPhonID><WOContrRespnTim/><WOCompInactInd>Y</WOCompInactInd><WOELaborHourQty>0.0</WOELaborHourQty><WOELaborCostAmt/><SupplyCondCd>A</SupplyCondCd><WOMRLCAmt>4993.75</WOMRLCAmt><WOMELAmt>2596.75</WOMELAmt><MaintAssmntTyCd>5</MaintAssmntTyCd><WOJMARTransmInd>Y</WOJMARTransmInd><WONoteTx>Inventoried equipment, made copy of calibration certificate</WONoteTx><WorkOrderAdjunctData><WorkOrderPerform count=\"1\"><ROW><WOPerformID>867068</WOPerformID><WOTypeCd>18</WOTypeCd><WOServiceCd>520</WOServiceCd><WOSrvNounsCd/><WorkOrderID>410012</WorkOrderID><POCSerial>10770</POCSerial><WOPDayRate>32.00</WOPDayRate><WOPDayHourQty>0.1</WOPDayHourQty><WOSrvResultCd>P</WOSrvResultCd><WOPDayDate>2019-12-16T08:15:16</WOPDayDate><WOCategoryCd>U</WOCategoryCd><WOPByOtherInd>N</WOPByOtherInd><WOPSysgenSvcInd>N</WOPSysgenSvcInd></ROW></WorkOrderPerform><WorkOrderNote/><WOTransaction count=\"2\"><ROW><WOTID>1553665</WOTID><WorkOrderID>410012</WorkOrderID><WOTStatChangeCd>UN</WOTStatChangeCd><WOTChangeDate>2019-12-16T08:15:16</WOTChangeDate><WOTUserID>SYSTEM</WOTUserID><WOTNotesText/></ROW><ROW><WOTID>1553666</WOTID><WorkOrderID>410012</WorkOrderID><WOTStatChangeCd>UD</WOTStatChangeCd><WOTChangeDate>2019-12-16T08:15:16</WOTChangeDate><WOTUserID>SYSTEM</WOTUserID><WOTNotesText/></ROW></WOTransaction><GenericPart count=\"1\"><ROW><WorkOrderID>64</WorkOrderID><GenPartSer>0</GenPartSer><GenPartTx>Part text</GenPartTx><GenPartQty>2</GenPartQty><GenPartCostQty>1.0</GenPartCostQty><GenPartDate>2019-12-16T08:15:16</GenPartDate><PartProviderID>3333</PartProviderID></ROW></GenericPart></WorkOrderAdjunctData></WorkOrder></WorkOrderList></MedicalEquipmentAdjunctData></ROW></MedicalEquipment></EquipmentExport></Payload></DaascEnvelope>\n";

        XMLGregorianCalendar xgc = null;
        Date currentDate = new Date();
        GregorianCalendar gc = new GregorianCalendar();
        gc.setTime(currentDate);
        try {
            xgc = DatatypeFactory.newInstance().newXMLGregorianCalendar(gc);
        } catch (DatatypeConfigurationException e) {}

        String currentDateTimeString = XmlDocumentUtil.getXmlDateTime(xgc);

        EquipmentExportDocumentFactory factory = new EquipmentExportDocumentFactory();
        EquipmentExportDocument document = factory.createEquipmentExportDocument();

        DAASCRouteType daascRouteType = factory.createDAASCRouteType();
        daascRouteType.sender = "114950892";
        daascRouteType.senderType = "01";
        daascRouteType.receiver = "691732973";
        daascRouteType.receiverType = "01";
        daascRouteType.applicationSender = "114950892";
        daascRouteType.applicationReceiver = "691732973";
        daascRouteType.document = "EquipmentExport";
        document.daascRoute = daascRouteType;

        EquipmentExportDocument.Payload payload = factory.createEquipmentExportDocumentPayload();
        EquipmentExportType equipmentExportType = factory.createEquipmentExportType();
        equipmentExportType.exportTime = currentDateTimeString;
        equipmentExportType.exportHost = "MAMCAPDPA93";
        equipmentExportType.exportInstance = "dmlssdb";
        equipmentExportType.exportType = ExportFileType.EQUIPMENT_EXPORT;

        OriginatingDataType originatingDataType = factory.createOriginatingDataType();
        originatingDataType.exportVersion = Integer.valueOf(5);
        originatingDataType.emDoDAAC = "W68MX3";
        originatingDataType.customerName = "PHPP   JBLM INDUSTRIAL HYGIENE DIVISION";
        originatingDataType.customerID = "Y03VE5";
        originatingDataType.orgName = "MADIGAN ARMY MEDICAL CENTER, TACOMA, WA";
        originatingDataType.orgDoDAAC = "W68MX4";
        originatingDataType.orgMilSvcId = "DA";
        originatingDataType.sourceDoDAAC = "W68MX4";
        originatingDataType.leadDocumentNumber = "W68MX382279051";
        equipmentExportType.originatingData = originatingDataType;

        DestinationDataType destinationDataType = factory.createDestinationDataType();
        destinationDataType.maDoDAAC = "XXXXXX";

        equipmentExportType.destinationData = destinationDataType;

        EquipmentExportType.Catalog catalog = factory.createEquipmentExportTypeCatalog();
        catalog.count = Integer.valueOf(1);
        CatalogRecordType catalogRecordTypeRow = factory.createCatalogRecordType();
        catalogRecordTypeRow.itemID = "663000Q970381";
        catalogRecordTypeRow.longItemDesc = "MONITOR PARTICLE SYS";
        catalogRecordTypeRow.shortItemDesc = "MONITOR PARTICLE SYS";
        catalogRecordTypeRow.uopCd = "EA";
        catalogRecordTypeRow.commodClsSerial = Long.valueOf(10);
        catalogRecordTypeRow.typeItemID = "LOC";
        catalogRecordTypeRow.hazardousMaterialInd = "N";
//        catalogRecordTypeRow.hazmatCd = "N";
        catalogRecordTypeRow.cogCd = "bbb";
        catalogRecordTypeRow.ricc = "ccc";
        catalogRecordTypeRow.dDaySignificant = "N";
        catalogRecordTypeRow.demilCd = "A";
        catalogRecordTypeRow.acqAdvCd = "L";
        catalogRecordTypeRow.commodityClsNm = "EQUIPMENT-EXPENSE NON-MEDICAL";
        catalogRecordTypeRow.commClassCapitalEquip = "N";
        catalogRecordTypeRow.deviceCd = "L4108";
        catalogRecordTypeRow.equipItemAEC = "Y";
        catalogRecordTypeRow.equipItemMRI = "Y";
        catalogRecordTypeRow.eiVoltageRate = "110";
        catalogRecordTypeRow.eiHertzRate = "60";
        catalogRecordTypeRow.eiPhaseRate = "SINGLE";
        catalogRecordTypeRow.systemTypeCd = "I";
        catalogRecordTypeRow.eiTMDEInd = "N";
        catalogRecordTypeRow.sosCd = "GPC";
        catalogRecordTypeRow.supplierNm = "BULK PURCHASES";
        catalogRecordTypeRow.sosTypeCd = "NON";
        catalogRecordTypeRow.sosTypeDesc = "NON-CONTRACTED";
        catalogRecordTypeRow.uosCd = "EA";
        catalogRecordTypeRow.uosQty = 1L;
        catalogRecordTypeRow.priceFactor = 1L;
        catalogRecordTypeRow.sosCatTypeItemID = "LOC";
        catalogRecordTypeRow.intermedPackQty = 0L;
        catalogRecordTypeRow.maxOrderQty = 0L;
        catalogRecordTypeRow.minOrderQty = 0L;
        catalogRecordTypeRow.uopPrice = new MonetaryValue("13253.40");
        catalogRecordTypeRow.uopQty = 1L;
        catalogRecordTypeRow.uosPrice = new MonetaryValue("13253.40");

        if (catalog.row == null) {
            catalog.row = new ArrayList<>();
        }

        catalog.row.add(catalogRecordTypeRow);
        equipmentExportType.catalog = catalog;

        EquipmentExportType.ExternalOrg externalOrg = factory.createEquipmentExportTypeExternalOrg();
        externalOrg.count = Integer.valueOf(1);
        ExternalOrgRecordType externalOrgRecordTypeRow = factory.createExternalOrgRecordType();
        externalOrgRecordTypeRow.extOrgSerial = Long.valueOf(17909);
        externalOrgRecordTypeRow.orgName = "REICHERT";

        if (externalOrg.row == null) {
            externalOrg.row = new ArrayList<>();
        }

        externalOrg.row.add(externalOrgRecordTypeRow);
        equipmentExportType.externalOrg = externalOrg;

        EquipmentExportType.MfrDivison mfrDivison = factory.createEquipmentExportTypeMfrDivison();
        MfrDivisionRecordType mfrDivisionRecordTypeRow = factory.createMfrDivisonRecordType();
        mfrDivisionRecordTypeRow.mfrDivSerial = Long.valueOf(6975);
        mfrDivisionRecordTypeRow.manufOrgSerial = Long.valueOf(17909);
        mfrDivisionRecordTypeRow.mfrDivNameTx = "CORPORATE";
        mfrDivisionRecordTypeRow.mfrDivDelInd = "N";
        mfrDivisionRecordTypeRow.mfrDivCorpInd = "Y";

        if (mfrDivison.row == null) {
            mfrDivison.row = new ArrayList<>();
        }

        mfrDivison.row.add(mfrDivisionRecordTypeRow);
        mfrDivison.count = Integer.valueOf(mfrDivison.row.size());
        equipmentExportType.mfrDivison = mfrDivison;

        EquipmentExportType.Device device = factory.createEquipmentExportTypeDevice();
        DeviceRecordType deviceRecordTypeRow = factory.createDeviceRecordType();
        deviceRecordTypeRow.deviceCd = "L4032";
        deviceRecordTypeRow.deviceText = "MONITOR, AEROSOL";
        deviceRecordTypeRow.rltRiskLevelCd = 3;
        deviceRecordTypeRow.deviceClsCode = "L0049";
        deviceRecordTypeRow.deviceAccntblCd = "Y";
        deviceRecordTypeRow.devcMaintReqrCd = "Y";
        deviceRecordTypeRow.fedrlSuplCode = "6680";
        deviceRecordTypeRow.devcLfExpctnQty = Long.valueOf(8);

        if (device.row == null) {
            device.row = new ArrayList<>();
        }

        device.row.add(deviceRecordTypeRow);
        device.count = Integer.valueOf(device.row.size());
        equipmentExportType.device = device;

        EquipmentExportType.DeviceClass deviceClass = factory.createEquipmentExportTypeDeviceClass();
        DeviceClassRecordType deviceClassRecordTypeRow = factory.createDeviceClassRecordType();
        deviceClassRecordTypeRow.deviceClsCode = "L0049";
        deviceClassRecordTypeRow.deviceClsText = "MONITORS";

        if (deviceClass.row == null) {
            deviceClass.row = new ArrayList<>();
        }

        deviceClass.row.add(deviceClassRecordTypeRow);
        deviceClass.count = Integer.valueOf(deviceClass.row.size());
        equipmentExportType.deviceClass = deviceClass;

        EquipmentExportType.MaintenancePlan maintenancePlan = factory.createEquipmentExportTypeMaintenancePlan();
        MaintenancePlanType maintenancePlanTypeRow = factory.createMaintenancePlanType();
        maintenancePlanTypeRow.mpId = Long.valueOf(4044);
        maintenancePlanTypeRow.deviceClsCode = "17953";
        maintenancePlanTypeRow.deviceCd = "L0788";
        maintenancePlanTypeRow.mpCentrlMgCd = "N";
        maintenancePlanTypeRow.mpMaintRespbCd = "2";
        maintenancePlanTypeRow.maSerial = Long.valueOf(3814);
        maintenancePlanTypeRow.deleteInd = "N";
        maintenancePlanTypeRow.mpRevisionDate = currentDateTimeString;
        MaintenancePlanType.MaintenanceIntervals maintenanceIntervals = factory.createMaintenancePlanTypeMaintenanceIntervals();
        MaintenancePlanType.MaintenanceIntervals.MaintenanceIntrvl maintenanceIntrvl = factory.createMaintenancePlanTypeMaintenanceIntervalsMaintenanceIntrvl();

        MaintenanceIntrvlType maintenanceIntrvlTypeRow1 = factory.createMaintenanceIntrvlType();
        maintenanceIntrvlTypeRow1.miId = Long.valueOf(28528);
        maintenanceIntrvlTypeRow1.miTypeCode = Integer.valueOf(1);
        maintenanceIntrvlTypeRow1.mpId = Long.valueOf(4044);
        maintenanceIntrvlTypeRow1.miInuseMonthQty = Integer.valueOf(12);

        if (maintenanceIntrvl.row == null) {
            maintenanceIntrvl.row = new ArrayList<>();
        }

        maintenanceIntrvl.row.add(maintenanceIntrvlTypeRow1);

        MaintenanceIntrvlType maintenanceIntrvlTypeRow2 = factory.createMaintenanceIntrvlType();
        maintenanceIntrvlTypeRow2.miId = Long.valueOf(28529);
        maintenanceIntrvlTypeRow2.miTypeCode = Integer.valueOf(2);
        maintenanceIntrvlTypeRow2.mpId = Long.valueOf(4044);
        maintenanceIntrvlTypeRow2.miInuseMonthQty = Integer.valueOf(12);

        if (maintenanceIntrvl.row == null) {
            maintenanceIntrvl.row = new ArrayList<>();
        }

        maintenanceIntrvl.row.add(maintenanceIntrvlTypeRow2);
        maintenanceIntrvl.count = Integer.valueOf(maintenanceIntrvl.row.size());
        maintenanceIntervals.maintenanceIntrvl = maintenanceIntrvl;
        maintenancePlanTypeRow.maintenanceIntervals = maintenanceIntervals;

        if (maintenancePlan.row == null) {
            maintenancePlan.row = new ArrayList<>();
        }

        maintenancePlan.row.add(maintenancePlanTypeRow);
        maintenancePlan.count = Integer.valueOf(maintenancePlan.row.size());
        equipmentExportType.maintenancePlan = maintenancePlan;

        EquipmentExportType.WOServiceType woServiceType = factory.createEquipmentExportTypeWOServiceType();
        WOServiceTypeRecordType woServiceTypeRecordTypeRow = factory.createWOServiceTypeRecordType();
        woServiceTypeRecordTypeRow.woServiceCd = Integer.valueOf(1217);
        woServiceTypeRecordTypeRow.woServiceTx = "SUBMITTED";
        woServiceTypeRecordTypeRow.woSvcSchdVrbCd = "USV";

        if (woServiceType.row == null) {
            woServiceType.row = new ArrayList<>();
        }

        woServiceType.row.add(woServiceTypeRecordTypeRow);
        woServiceType.count = Integer.valueOf(woServiceType.row.size());
        equipmentExportType.woServiceType = woServiceType;

        EquipmentExportType.WOSrvNounsType woSrvNounsType = factory.createEquipmentExportTypeWOSrvNounsType();
        WOSrvNounsTypeRecordType woSrvNounsTypeRecordTypeRow = factory.createWOSrvNounsTypeRecordType();
        woSrvNounsTypeRecordTypeRow.woSrvNounsCd = Integer.valueOf(1333);
        woSrvNounsTypeRecordTypeRow.woSrvNounsTx = "WORK ORDER";

        if (woSrvNounsType.row == null) {
            woSrvNounsType.row = new ArrayList<>();
        }

        woSrvNounsType.row.add(woSrvNounsTypeRecordTypeRow);
        woServiceType.count = Integer.valueOf(woSrvNounsType.row.size());
        equipmentExportType.woSrvNounsType = woSrvNounsType;

        EquipmentExportType.Poc poc = factory.createEquipmentExportTypePoc();
        PocRecordType pocRecordTypeRow = factory.createPocRecordType();
        pocRecordTypeRow.pocSerial = Long.valueOf(10770);
        pocRecordTypeRow.firstName = "MARK";
        pocRecordTypeRow.lastName = "GRIMSHAW";
        pocRecordTypeRow.rankGrade = "GS-09";
        pocRecordTypeRow.title = "EQUIPMENT MAINT COORDINATOR";

        if (poc.row == null) {
            poc.row = new ArrayList<>();
        }

        poc.row.add(pocRecordTypeRow);
        poc.count = Integer.valueOf(poc.row.size());
        equipmentExportType.poc = poc;

        EquipmentExportType.MedicalEquipment medicalEquipment = factory.createEquipmentExportTypeMedicalEquipment();
        MedicalEquipmentRecordType medicalEquipmentRecordTypeRow = factory.createMedicalEquipmentRecordType();
        medicalEquipmentRecordTypeRow.meid = Long.valueOf(113503);
        medicalEquipmentRecordTypeRow.meContrctrIndCd = "N";
        medicalEquipmentRecordTypeRow.deviceCd = "L4108";
        medicalEquipmentRecordTypeRow.meEcnID = "084332";
        medicalEquipmentRecordTypeRow.deviceClsCode = "L0049";
        medicalEquipmentRecordTypeRow.meMfgSerialID = "93061240004";
        medicalEquipmentRecordTypeRow.mewrmPeactmCd = "N";
        medicalEquipmentRecordTypeRow.eqpmtOwnerTypCd = Long.valueOf(1);
        medicalEquipmentRecordTypeRow.meDownStatusCd = "N";
        medicalEquipmentRecordTypeRow.meAcqCostQty = Float.valueOf(3995);
        medicalEquipmentRecordTypeRow.meAcqDt = currentDateTimeString;
        medicalEquipmentRecordTypeRow.meModificatnCd = 1;
        medicalEquipmentRecordTypeRow.meMrlcQty = Float.valueOf(0);
        medicalEquipmentRecordTypeRow.commodClsSer = Long.valueOf(10);
        medicalEquipmentRecordTypeRow.itemSerial = Long.valueOf(183647);
        medicalEquipmentRecordTypeRow.meManufModelId = "9306V2";
        medicalEquipmentRecordTypeRow.meWarntyBegDt = currentDateTimeString;
        medicalEquipmentRecordTypeRow.meWarntyLabrEdt = currentDateTimeString;
        medicalEquipmentRecordTypeRow.meWarntyPartEdt = currentDateTimeString;
        medicalEquipmentRecordTypeRow.systemTypeCd = "I";
        medicalEquipmentRecordTypeRow.supplyCond = "A";
        medicalEquipmentRecordTypeRow.maintAssmntTyCd = 9;
        medicalEquipmentRecordTypeRow.meAccumDeprtAmt = new MonetaryValue(0.00);
        medicalEquipmentRecordTypeRow.meDiscountAmt = new MonetaryValue(0.00);
        medicalEquipmentRecordTypeRow.meTradeInAmt = new MonetaryValue(0.00);
        medicalEquipmentRecordTypeRow.meTransportAmt = new MonetaryValue(0.00);
        medicalEquipmentRecordTypeRow.meInstalltionAmt = new MonetaryValue(0.00);
        medicalEquipmentRecordTypeRow.meOtherMiscAmt = new MonetaryValue(0.00);
        medicalEquipmentRecordTypeRow.meUpgradeCstAmt = new MonetaryValue(0.00);
        medicalEquipmentRecordTypeRow.meLastSvcDt = currentDateTimeString;
        medicalEquipmentRecordTypeRow.acqCommodClsTx = "EQUIPMENT-EXPENSE NON-MEDICAL";
        medicalEquipmentRecordTypeRow.acqFunctionID = "D";
        medicalEquipmentRecordTypeRow.cfoAsstClsTtCd = "1";
        medicalEquipmentRecordTypeRow.duiiStatusCd = "N";
        medicalEquipmentRecordTypeRow.dateDUIIStatus = currentDateTimeString;
        medicalEquipmentRecordTypeRow.meDepRecoveryMonths = 60;
        medicalEquipmentRecordTypeRow.assetTypeCd = "1750.20";
        medicalEquipmentRecordTypeRow.entityInd = "E";
        medicalEquipmentRecordTypeRow.meiuidAffixedInd = "N";
        medicalEquipmentRecordTypeRow.meLifeSafetyInd = "N";
        medicalEquipmentRecordTypeRow.mePatientDataInd = "N";
        medicalEquipmentRecordTypeRow.meClinAlarmInd = "N";
        medicalEquipmentRecordTypeRow.rcvdFromDocnum = "W68MX382279051";
        medicalEquipmentRecordTypeRow.mfrDivECRICode = "451227";
        medicalEquipmentRecordTypeRow.itemId = "663000Q970381";
        medicalEquipmentRecordTypeRow.guid = "BDECE9FC2647465C92E4ED9861266609";
        medicalEquipmentRecordTypeRow.dmlssBarcode = "084332W68MX4";

        MedicalEquipmentAdjunctDataType medicalEquipmentAdjunctDataType = factory.createMedicalEquipmentAdjunctDataType();
        MedicalEquipmentAdjunctDataType.MENotes meNotes = factory.createMedicalEquipmentAdjunctDataTypeMENotes();
        MENotesRecordType meNotesRecordTypeRow = factory.createMENotesRecordType();
        meNotesRecordTypeRow.meid = Long.valueOf(113503);
        meNotesRecordTypeRow.meNotesID = Long.valueOf(1139267);
        meNotesRecordTypeRow.meNotesDate = currentDateTimeString;
        meNotesRecordTypeRow.meNotesText = "CALIBRATION date due changed from none to Sep 2013.";
        meNotesRecordTypeRow.meNoteAuthrNm = "mgrimsha";
        meNotesRecordTypeRow.meNotesTypeCd = "S";

        if (meNotes.row == null) {
            meNotes.row = new ArrayList<>();
        }

        meNotes.row.add(meNotesRecordTypeRow);
        meNotes.count = Integer.valueOf(meNotes.row.size());
        medicalEquipmentAdjunctDataType.meNotes = meNotes;

        MedicalEquipmentAdjunctDataType.MaintCost maintCost = factory.createMedicalEquipmentAdjunctDataTypeMaintCost();
        MaintCostRecordType maintCostRecordTypeRow = factory.createMaintCostRecordType();
        maintCostRecordTypeRow.meid = Long.valueOf(113503);
        maintCostRecordTypeRow.mcFiscalYearTm = currentDateTimeString;
        maintCostRecordTypeRow.mcDownTime = Float.valueOf(0);
        maintCostRecordTypeRow.mcUnschdWOQty = Float.valueOf(1);
        maintCostRecordTypeRow.mcoPartCostAmt = new MonetaryValue(0);
        maintCostRecordTypeRow.mcouTimeQty = Float.valueOf(.1f);
        maintCostRecordTypeRow.mcouLabCstAmt = new MonetaryValue(3.2);
        maintCostRecordTypeRow.mcosTimeQty = Float.valueOf(0);
        maintCostRecordTypeRow.mcosLabCstAmt = new MonetaryValue(0);
        maintCostRecordTypeRow.mccPartCostAmt = new MonetaryValue(0);
        maintCostRecordTypeRow.mccuTimeQty = Float.valueOf(0);
        maintCostRecordTypeRow.mccuLabCstAmt = new MonetaryValue(0);
        maintCostRecordTypeRow.mccsTimeQty = Float.valueOf(0);
        maintCostRecordTypeRow.mccsLabCstAmt = new MonetaryValue(0);

        if (maintCost.row == null) {
            maintCost.row = new ArrayList<>();
        }

        maintCost.row.add(maintCostRecordTypeRow);
        maintCost.count = Integer.valueOf(maintCost.row.size());
        medicalEquipmentAdjunctDataType.maintCost = maintCost;

        MedicalEquipmentAdjunctDataType.MaintData maintData = factory.createMedicalEquipmentAdjunctDataTypeMaintData();
        MaintDataRecordType maintDataRecordTypeRow = factory.createMaintDataRecordType();
        maintDataRecordTypeRow.meid = Long.valueOf(113503);
        maintDataRecordTypeRow.miTypeCode = 1;
        maintDataRecordTypeRow.mdLastSvcDt = currentDateTimeString;

        if (maintData.row == null) {
            maintData.row = new ArrayList<>();
        }

        maintData.row.add(maintDataRecordTypeRow);
        maintData.count = Integer.valueOf(maintData.row.size());
        medicalEquipmentAdjunctDataType.maintData = maintData;

        MedicalEquipmentAdjunctDataType.WorkOrderList workOrderList = factory.createMedicalEquipmentAdjunctDataTypeWorkOrderList();
        WorkOrderRecordType workOrderRecordType = factory.createWorkOrderRecordType();
        workOrderRecordType.workOrderID = Long.valueOf(410012);
        workOrderRecordType.woPriorityCd = 3;
        workOrderRecordType.woCategoryCd = "U";
        workOrderRecordType.woStatusCd = "CP";
        workOrderRecordType.woRequesterName = "DOGANIERO, DONNA";
        workOrderRecordType.woRequestTime = currentDateTimeString;
        workOrderRecordType.woOnsitInshpInd = "N";
        workOrderRecordType.woCompletionTime = currentDateTimeString;
        workOrderRecordType.meid = Long.valueOf(113503);
        workOrderRecordType.woSvcReqsterTx = "ACCEPTANCE INSPECTION";
        workOrderRecordType.woTypeCd = 18;
        workOrderRecordType.woNumberId = "201211299011";
        workOrderRecordType.woDownTmQty = Long.valueOf(0);
        workOrderRecordType.woDeviceText = "MONITOR PARTICLE SYSTEM";
        workOrderRecordType.woRequstrPhonID = "410-436-4171";
        workOrderRecordType.woCompInactInd = "Y";
        workOrderRecordType.woeLaborHourQty = Float.valueOf(0);
        workOrderRecordType.supplyCondCd = "A";
        workOrderRecordType.womrlcAmt = new MonetaryValue(4993.75);
        workOrderRecordType.womelAmt = new MonetaryValue(2596.75);
        workOrderRecordType.maintAssmntTyCd = 5;
        workOrderRecordType.wojmarTransmInd = "Y";
        workOrderRecordType.woNoteTx = "Inventoried equipment, made copy of calibration certificate";

        if (workOrderList.workOrder == null) {
            workOrderList.workOrder = new ArrayList<>();
        }

        workOrderList.workOrder.add(workOrderRecordType);
        workOrderList.count = Integer.valueOf(workOrderList.workOrder.size());
        medicalEquipmentAdjunctDataType.workOrderList = workOrderList;

        WorkOrderAdjunctDataType workOrderAdjunctDataType = factory.createWorkOrderAdjunctDataType();
        WorkOrderAdjunctDataType.WorkOrderPerform workOrderPerform = factory.createWorkOrderAdjunctDataTypeWorkOrderPerform();
        WorkOrderPerformRecordType workOrderPerformRecordTypeRow = factory.createWorkOrderPerformRecordType();
        workOrderPerformRecordTypeRow.woPerformID = Long.valueOf(867068);
        workOrderPerformRecordTypeRow.woTypeCd = 18;
        workOrderPerformRecordTypeRow.woServiceCd = Integer.valueOf(520);
        workOrderPerformRecordTypeRow.workOrderID = Long.valueOf(410012);
        workOrderPerformRecordTypeRow.pocSerial = Long.valueOf(10770);
        workOrderPerformRecordTypeRow.wopDayRate = new MonetaryValue(32.00);
        workOrderPerformRecordTypeRow.wopDayHourQty = Float.valueOf(.1f);
        workOrderPerformRecordTypeRow.woSrvResultCd = "P";
        workOrderPerformRecordTypeRow.wopDayDate = currentDateTimeString;
        workOrderPerformRecordTypeRow.woCategoryCd = "U";
        workOrderPerformRecordTypeRow.wopByOtherInd = "N";
        workOrderPerformRecordTypeRow.wopSysgenSvcInd = "N";

        if (workOrderPerform.row == null) {
            workOrderPerform.row = new ArrayList<>();
        }

        workOrderPerform.row.add(workOrderPerformRecordTypeRow);
        workOrderPerform.count = Integer.valueOf(workOrderPerform.row.size());
        workOrderAdjunctDataType.workOrderPerform = workOrderPerform;

        WorkOrderAdjunctDataType.WOTransaction woTransaction = factory.createWorkOrderAdjunctDataTypeWOTransaction();
        WOTransactionRecordType woTransactionRecordTypeRow1 = factory.createWOTransactionRecordType();
        woTransactionRecordTypeRow1.wotid = Long.valueOf(1553665);
        woTransactionRecordTypeRow1.workOrderID = Long.valueOf(410012);
        woTransactionRecordTypeRow1.wotStatChangeCd = "UN";
        woTransactionRecordTypeRow1.wotChangeDate = currentDateTimeString;
        woTransactionRecordTypeRow1.wotUserID = "SYSTEM";

        if (woTransaction.row == null) {
            woTransaction.row = new ArrayList<>();
        }

        woTransaction.row.add(woTransactionRecordTypeRow1);

        WOTransactionRecordType woTransactionRecordTypeRow2 = factory.createWOTransactionRecordType();
        woTransactionRecordTypeRow2.wotid = Long.valueOf(1553666);
        woTransactionRecordTypeRow2.workOrderID = Long.valueOf(410012);
        woTransactionRecordTypeRow2.wotStatChangeCd = "UD";
        woTransactionRecordTypeRow2.wotChangeDate = currentDateTimeString;
        woTransactionRecordTypeRow2.wotUserID = "SYSTEM";

        if (woTransaction.row == null) {
            woTransaction.row = new ArrayList<>();
        }

        woTransaction.row.add(woTransactionRecordTypeRow2);
        woTransaction.count = Integer.valueOf(woTransaction.row.size());
        workOrderAdjunctDataType.woTransaction = woTransaction;

        WorkOrderAdjunctDataType.GenericPart genericPart = factory.createWorkOrderAdjunctDataTypeGenericPart();
        GenericPartRecordType genericPartRecordTypeRow = factory.createGenericPartRecordType();
        genericPartRecordTypeRow.genPartCostQty = Float.valueOf(1);
        genericPartRecordTypeRow.genPartDate = currentDateTimeString;
        genericPartRecordTypeRow.genPartQty = 2;
        genericPartRecordTypeRow.genPartSer = Long.valueOf(0);
        genericPartRecordTypeRow.genPartTx = "Part text";
        genericPartRecordTypeRow.partProviderID = 3333;
        genericPartRecordTypeRow.workOrderID = Long.valueOf(64);

        if (genericPart.row == null) {
            genericPart.row = new ArrayList<>();
        }

        genericPart.row.add(genericPartRecordTypeRow);
        genericPart.count = Integer.valueOf(genericPart.row.size());
        workOrderAdjunctDataType.genericPart = genericPart;

        workOrderRecordType.workOrderAdjunctData = workOrderAdjunctDataType;

        medicalEquipmentRecordTypeRow.medicalEquipmentAdjunctData = medicalEquipmentAdjunctDataType;

        if (medicalEquipment.row == null) {
            medicalEquipment.row = new ArrayList<>();
        }

        medicalEquipment.row.add(medicalEquipmentRecordTypeRow);
        medicalEquipment.count = Integer.valueOf(medicalEquipment.row.size());
        equipmentExportType.medicalEquipment = medicalEquipment;

        payload.equipmentExport = equipmentExportType;

        document.payload = payload;

        when(xmlUtil.serialize(document, true)).thenReturn(equipmentExportXml);

        equipmentExportXml = xmlUtil.serialize(document, true);
        equipmentExportXml = XmlDocumentUtil.cleanXml(equipmentExportXml);
        equipmentExportXml = XmlDocumentUtil.addXmlVersion(equipmentExportXml, true, XmlDocumentUtil.EXmlVersionType.S);
        InputStream inStream = new ByteArrayInputStream(equipmentExportXml.getBytes());
        boolean result;

        try {
            result = xmlValidatorSpy.validate(
                EQUIPMENT_EXPORT_XSD,
                    inStream);
        } catch (SAXException e) {
            result = false;
        } finally {
            if (inStream != null) {
                inStream.close();
            }
        }

        assertTrue(result);
        assertNotNull(equipmentExportXml);
    }

    @Test
    public void CobieXmlTest() throws IOException {
        String cobieXml = "<?xml version=\"1.0\"?>\n" +
                "<?mso-application progid=\"Excel.Sheet\"?>\n" +
                "<ss:Workbook xmlns=\"urn:schemas-microsoft-com:office:spreadsheet\" xmlns:o=\"urn:schemas-microsoft-com:office:office\" xmlns:x=\"urn:schemas-microsoft-com:office:excel\" xmlns:ss=\"urn:schemas-microsoft-com:office:spreadsheet\" xmlns:html=\"http://www.w3.org/TR/REC-html40\">\n" +
                "  <DocumentProperties xmlns=\"urn:schemas-microsoft-com:office:office\">\n" +
                "    <Author>tamrin.gamble</Author>\n" +
                "    <LastAuthor>Tamrin Hippensteel</LastAuthor>\n" +
                "    <Created>2018-08-02T11:35:45Z</Created>\n" +
                "    <Version>15.00</Version>\n" +
                "  </DocumentProperties>\n" +
                "  <ExcelWorkbook xmlns=\"urn:schemas-microsoft-com:office:excel\">\n" +
                "    <WindowHeight>11835</WindowHeight>\n" +
                "    <WindowWidth>28800</WindowWidth>\n" +
                "    <WindowTopX>0</WindowTopX>\n" +
                "    <WindowTopY>210</WindowTopY>\n" +
                "    <ActiveSheet>2</ActiveSheet>\n" +
                "    <ProtectStructure>False</ProtectStructure>\n" +
                "    <ProtectWindows>False</ProtectWindows>\n" +
                "  </ExcelWorkbook>\n" +
                "  <ss:Styles>\n" +
                "    <ss:Style ss:ID=\"Default\" ss:Name=\"Normal\">\n" +
                "      <ss:Alignment ss:Vertical=\"Top\" />\n" +
                "      <ss:Font ss:FontName=\"Arial\" x:Family=\"Swiss\" />\n" +
                "      <ss:Protection />\n" +
                "    </ss:Style>\n" +
                "    <ss:Style ss:ID=\"s63\">\n" +
                "      <ss:Alignment ss:Vertical=\"Top\" ss:WrapText=\"1\" />\n" +
                "      <ss:Borders>\n" +
                "        <ss:Border ss:Position=\"Bottom\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\" />\n" +
                "        <ss:Border ss:Position=\"Right\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\" />\n" +
                "        <ss:Border ss:Position=\"Top\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\" />\n" +
                "      </ss:Borders>\n" +
                "      <ss:Font ss:FontName=\"Arial\" x:Family=\"Swiss\" ss:Bold=\"1\" />\n" +
                "      <ss:Interior ss:Color=\"#C0C0C0\" ss:Pattern=\"Solid\" />\n" +
                "      <ss:Protection />\n" +
                "    </ss:Style>\n" +
                "    <ss:Style ss:ID=\"s64\">\n" +
                "      <ss:Alignment ss:Vertical=\"Top\" ss:WrapText=\"1\" />\n" +
                "      <ss:Borders>\n" +
                "        <ss:Border ss:Position=\"Bottom\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\" />\n" +
                "        <ss:Border ss:Position=\"Left\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\" />\n" +
                "        <ss:Border ss:Position=\"Right\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\" />\n" +
                "        <ss:Border ss:Position=\"Top\" ss:LineStyle=\"Continuous\" ss:Weight=\"1\" ss:Color=\"#000000\" />\n" +
                "      </ss:Borders>\n" +
                "      <ss:Font ss:FontName=\"Arial\" x:Family=\"Swiss\" ss:Bold=\"1\" />\n" +
                "      <ss:Interior ss:Color=\"#C0C0C0\" ss:Pattern=\"Solid\" />\n" +
                "      <ss:Protection />\n" +
                "    </ss:Style>\n" +
                "    <ss:Style ss:ID=\"s65\">\n" +
                "      <ss:NumberFormat ss:Format=\"Short Date\" />\n" +
                "    </ss:Style>\n" +
                "  </ss:Styles>\n" +
                "  <ss:Worksheet ss:Name=\"Facility\">\n" +
                "    <ss:Names>\n" +
                "      <ss:NamedRange ss:Name=\"_FilterDatabase\" ss:RefersTo=\"=Facility!R1C1:R1C22\" ss:Hidden=\"1\" />\n" +
                "    </ss:Names>\n" +
                "    <ss:Table ss:ExpandedColumnCount=\"22\" ss:ExpandedRowCount=\"3\" x:FullColumns=\"1\" x:FullRows=\"1\" ss:DefaultColumnWidth=\"60\">\n" +
                "      <ss:Column ss:Width=\"32.25\" />\n" +
                "      <ss:Column ss:Width=\"72\" ss:Span=\"1\" />\n" +
                "      <ss:Column ss:Index=\"4\" ss:Width=\"63.75\" />\n" +
                "      <ss:Column ss:Width=\"87.75\" />\n" +
                "      <ss:Column ss:Width=\"63.75\" />\n" +
                "      <ss:Column ss:Width=\"87.75\" />\n" +
                "      <ss:Column ss:Width=\"72\" />\n" +
                "      <ss:Column ss:Width=\"87.75\" />\n" +
                "      <ss:Column ss:Width=\"104.25\" />\n" +
                "      <ss:Column ss:Width=\"120\" />\n" +
                "      <ss:Column ss:Width=\"72\" ss:Span=\"1\" />\n" +
                "      <ss:Column ss:Index=\"14\" ss:Width=\"104.25\" ss:Span=\"1\" />\n" +
                "      <ss:Column ss:Index=\"16\" ss:Width=\"135.75\" ss:Span=\"1\" />\n" +
                "      <ss:Column ss:Index=\"18\" ss:Width=\"168\" />\n" +
                "      <ss:Column ss:Width=\"87.75\" />\n" +
                "      <ss:Column ss:Width=\"144\" />\n" +
                "      <ss:Column ss:Width=\"120\" />\n" +
                "      <ss:Column ss:Width=\"39.75\" />\n" +
                "      <ss:Row ss:Height=\"25.5\">\n" +
                "        <ss:Cell ss:StyleID=\"s63\">\n" +
                "          <ss:Data ss:Type=\"String\">Name</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">CreatedBy</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">CreatedOn</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">Category</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ProjectName</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">SiteName</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">LinearUnits</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">AreaUnits</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">VolumeUnits</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">CurrencyUnits</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">AreaMeasurement</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtSystem</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtObject</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtIdentifier</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtSiteObject</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtSiteIdentifier</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtFacilityObject</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtFacilityIdentifier</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">Description</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ProjectDescription</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">SiteDescription</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">Phase</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "      </ss:Row>\n" +
                "      <ss:Row>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\">J00123</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\">T_GAMBLE@dmlss.com</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s65\">\n" +
                "          <ss:Data ss:Type=\"DateTime\">2018-08-02T11:35:45.000</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\">VETERINARY CLINIC</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\">FT LEWIS-MCCHORD ANNEX</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\">FORT LEWIS</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\">SF</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\">Dollars</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"Number\">5272</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\">VETERINARY CLINIC</ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "      </ss:Row>\n" +
                "    </ss:Table>\n" +
                "    <WorksheetOptions xmlns=\"urn:schemas-microsoft-com:office:excel\">\n" +
                "      <PageSetup>\n" +
                "        <Footer x:Margin=\"0.51181102362200004\" x:Data=\"Controlled  Unclassified Information\" />\n" +
                "        <PageMargins x:Bottom=\"0.98425196850399999\" x:Left=\"0.98425196850399999\" x:Right=\"0.98425196850399999\" x:Top=\"0.98425196850399999\" />\n" +
                "      </PageSetup>\n" +
                "      <Selected />\n" +
                "      <FreezePanes />\n" +
                "      <FrozenNoSplit />\n" +
                "      <SplitHorizontal>1</SplitHorizontal>\n" +
                "      <TopRowBottomPane>1</TopRowBottomPane>\n" +
                "      <ActivePane>2</ActivePane>\n" +
                "      <Panes>\n" +
                "        <Pane>\n" +
                "          <Number>3</Number>\n" +
                "        </Pane>\n" +
                "        <Pane>\n" +
                "          <Number>2</Number>\n" +
                "        </Pane>\n" +
                "      </Panes>\n" +
                "      <ProtectObjects>False</ProtectObjects>\n" +
                "      <ProtectScenarios>False</ProtectScenarios>\n" +
                "    </WorksheetOptions>\n" +
                "    <AutoFilter x:Range=\"R1C1:R1C22\" xmlns=\"urn:schemas-microsoft-com:office:excel\"></AutoFilter>\n" +
                "  </ss:Worksheet>\n" +
                "  <ss:Worksheet ss:Name=\"Zone\">\n" +
                "    <ss:Names>\n" +
                "      <ss:NamedRange ss:Name=\"_FilterDatabase\" ss:RefersTo=\"=Zone!R1C1:R1C9\" ss:Hidden=\"1\" />\n" +
                "    </ss:Names>\n" +
                "    <ss:Table ss:ExpandedColumnCount=\"9\" ss:ExpandedRowCount=\"3\" x:FullColumns=\"1\" x:FullRows=\"1\" ss:DefaultColumnWidth=\"60\">\n" +
                "      <ss:Column ss:Width=\"32.25\" />\n" +
                "      <ss:Column ss:Width=\"72\" ss:Span=\"1\" />\n" +
                "      <ss:Column ss:Index=\"4\" ss:Width=\"63.75\" />\n" +
                "      <ss:Column ss:Width=\"80.25\" />\n" +
                "      <ss:Column ss:Width=\"72\" ss:Span=\"1\" />\n" +
                "      <ss:Column ss:Index=\"8\" ss:Width=\"104.25\" />\n" +
                "      <ss:Column ss:Width=\"87.75\" />\n" +
                "      <ss:Row ss:Height=\"25.5\">\n" +
                "        <ss:Cell ss:StyleID=\"s63\">\n" +
                "          <ss:Data ss:Type=\"String\">Name</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">CreatedBy</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">CreatedOn</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">Category</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">SpaceNames</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtSystem</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtObject</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">ExtIdentifier</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell ss:StyleID=\"s64\">\n" +
                "          <ss:Data ss:Type=\"String\">Description</ss:Data>\n" +
                "          <ss:NamedCell ss:Name=\"_FilterDatabase\" />\n" +
                "        </ss:Cell>\n" +
                "      </ss:Row>\n" +
                "      <ss:Row>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "      </ss:Row>\n" +
                "      <ss:Row>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "        <ss:Cell>\n" +
                "          <ss:Data ss:Type=\"String\"></ss:Data>\n" +
                "        </ss:Cell>\n" +
                "      </ss:Row>\n" +
                "    </ss:Table>\n" +
                "    <WorksheetOptions xmlns=\"urn:schemas-microsoft-com:office:excel\">\n" +
                "      <PageSetup>\n" +
                "        <Footer x:Margin=\"0.51181102362200004\" x:Data=\"Controlled  Unclassified Information\" />\n" +
                "        <PageMargins x:Bottom=\"0.98425196850399999\" x:Left=\"0.98425196850399999\" x:Right=\"0.98425196850399999\" x:Top=\"0.98425196850399999\" />\n" +
                "      </PageSetup>\n" +
                "      <FreezePanes />\n" +
                "      <FrozenNoSplit />\n" +
                "      <SplitHorizontal>1</SplitHorizontal>\n" +
                "      <TopRowBottomPane>1</TopRowBottomPane>\n" +
                "      <ActivePane>2</ActivePane>\n" +
                "      <Panes>\n" +
                "        <Pane>\n" +
                "          <Number>3</Number>\n" +
                "        </Pane>\n" +
                "        <Pane>\n" +
                "          <Number>2</Number>\n" +
                "        </Pane>\n" +
                "      </Panes>\n" +
                "      <ProtectObjects>False</ProtectObjects>\n" +
                "      <ProtectScenarios>False</ProtectScenarios>\n" +
                "    </WorksheetOptions>\n" +
                "    <AutoFilter x:Range=\"R1C1:R1C9\" xmlns=\"urn:schemas-microsoft-com:office:excel\"></AutoFilter>\n" +
                "  </ss:Worksheet>\n" +
                "</ss:Workbook>";

        when(xmlUtil.deserialize(cobieXml, CobieDocument.class, true)).thenReturn(new CobieDocument());

        CobieDocument document = xmlUtil.deserialize(cobieXml, CobieDocument.class, true);

        when(xmlUtil.serialize(document, true)).thenReturn(cobieXml);

        String backToXml = xmlUtil.serialize(document, true);

        backToXml = XmlDocumentUtil.fixCobieWorkbookNamespaces(backToXml);
        backToXml = XmlDocumentUtil.cleanXml(backToXml);
        backToXml = XmlDocumentUtil.addXmlVersionAndExcelProgramType(backToXml, true, XmlDocumentUtil.EXmlVersionType.S);

        assertTrue(backToXml != null);
    }

    @Test
    public void createFundingSourceFromXmlTest() throws IOException, SAXException {
        final String inXml = "<ns0:DMLSSWBSElements\n" +
                "\txmlns:ns0=\"urn:gfebs.army.mil:PPE_PS-INT-2494_DMLSSWBSElements\">\n" +
                "\t<WBSElements>\n" +
                "\t\t<Header>\n" +
                "\t\t\t<ns0:SourceSystemID>GFEBS</ns0:SourceSystemID>\n" +
                "\t\t\t<SystemDateTime>2018-07-19T21:09:00</SystemDateTime>\n" +
                "\t\t\t<ns0:RecordCount>19</ns0:RecordCount>\n" +
                "\t\t</Header>\n" +
                "\t\t<ResponsibleCostCenter>\n" +
                "\t\t\t<Header>\n" +
                "\t\t\t\t<ns0:SourceSystemID>GFEBS</ns0:SourceSystemID>\n" +
                "\t\t\t\t<SystemDateTime>2018-07-19T21:09:00</SystemDateTime>\n" +
                "\t\t\t\t<ns0:ResponsibleCostCenter>74II0001</ns0:ResponsibleCostCenter>\n" +
                "\t\t\t\t<ns0:RecordCount>4</ns0:RecordCount>\n" +
                "\t\t\t</Header>\n" +
                "\t\t\t<Detail>\n" +
                "\t\t\t\t<ns0:WBSElement>S.0018186.263</ns0:WBSElement>\n" +
                "\t\t\t\t<ns0:ShortDescription>System for Health Incentive Awards</ns0:ShortDescription>\n" +
                "\t\t\t\t<ns0:Fund>01302J1D18</ns0:Fund>\n" +
                "\t\t\t\t<ns0:FundsCenter>A74II</ns0:FundsCenter>\n" +
                "\t\t\t\t<ns0:FunctionalArea>101000847700</ns0:FunctionalArea>\n" +
                "\t\t\t\t<ns0:FundedProgram>ARMY</ns0:FundedProgram>\n" +
                "\t\t\t\t<ns0:SystemStatus>Released</ns0:SystemStatus>\n" +
                "\t\t\t\t<ns0:UserStatus>Funded</ns0:UserStatus>\n" +
                "\t\t\t\t<ns0:AvailableBudget>         500.01</ns0:AvailableBudget>\n" +
                "\t\t\t\t<ns0:ResponsibleCostCenter>74II0001</ns0:ResponsibleCostCenter>\n" +
                "\t\t\t\t<ns0:FundedProgramType>GENR</ns0:FundedProgramType>\n" +
                "\t\t\t\t<ns0:RequestingCostCenterNonOUID>W2DNAA</ns0:RequestingCostCenterNonOUID>\n" +
                "\t\t\t\t<ns0:RequestingCostCenter>74II0001</ns0:RequestingCostCenter>\n" +
                "\t\t\t\t<ns0:ReqCostCenterDescription>System for Health Incentive Awards</ns0:ReqCostCenterDescription>\n" +
                "\t\t\t\t<ns0:ReqCostCenterCountry>US</ns0:ReqCostCenterCountry>\n" +
                "\t\t\t\t<ns0:ReqCostCenterName4>74</ns0:ReqCostCenterName4>\n" +
                "\t\t\t\t<ns0:ReqCostCenterPostalCode>78234</ns0:ReqCostCenterPostalCode>\n" +
                "\t\t\t</Detail>\n" +
                "\t\t\t<Detail>\n" +
                "\t\t\t\t<ns0:WBSElement>S.0018186.374</ns0:WBSElement>\n" +
                "\t\t\t\t<ns0:ShortDescription>Best Medic &amp; EFMB</ns0:ShortDescription>\n" +
                "\t\t\t\t<ns0:Fund>01302J1D18</ns0:Fund>\n" +
                "\t\t\t\t<ns0:FundsCenter>A74II</ns0:FundsCenter>\n" +
                "\t\t\t\t<ns0:FunctionalArea>103000847724</ns0:FunctionalArea>\n" +
                "\t\t\t\t<ns0:FundedProgram>ARMY</ns0:FundedProgram>\n" +
                "\t\t\t\t<ns0:SystemStatus>Released</ns0:SystemStatus>\n" +
                "\t\t\t\t<ns0:UserStatus>Funded</ns0:UserStatus>\n" +
                "\t\t\t\t<ns0:AvailableBudget>35375900.00</ns0:AvailableBudget>\n" +
                "\t\t\t\t<ns0:ResponsibleCostCenter>74II0001</ns0:ResponsibleCostCenter>\n" +
                "\t\t\t\t<ns0:FundedProgramType>GENR</ns0:FundedProgramType>\n" +
                "\t\t\t\t<ns0:RequestingCostCenterNonOUID>W2DNAA</ns0:RequestingCostCenterNonOUID>\n" +
                "\t\t\t\t<ns0:RequestingCostCenter>74II0001</ns0:RequestingCostCenter>\n" +
                "\t\t\t\t<ns0:ReqCostCenterDescription>Best Medic &amp; EFMB</ns0:ReqCostCenterDescription>\n" +
                "\t\t\t\t<ns0:ReqCostCenterCountry>US</ns0:ReqCostCenterCountry>\n" +
                "\t\t\t\t<ns0:ReqCostCenterName4>74</ns0:ReqCostCenterName4>\n" +
                "\t\t\t\t<ns0:ReqCostCenterPostalCode>78234</ns0:ReqCostCenterPostalCode>\n" +
                "\t\t\t</Detail>\n" +
                "\t\t\t<Detail>\n" +
                "\t\t\t\t<ns0:WBSElement>S.0018186.888.1.1</ns0:WBSElement>\n" +
                "\t\t\t\t<ns0:ShortDescription>HH DMLSS</ns0:ShortDescription>\n" +
                "\t\t\t\t<ns0:Fund>01302J1D18</ns0:Fund>\n" +
                "\t\t\t\t<ns0:FundsCenter>A74II</ns0:FundsCenter>\n" +
                "\t\t\t\t<ns0:FunctionalArea>101000847700</ns0:FunctionalArea>\n" +
                "\t\t\t\t<ns0:FundedProgram>ARMY</ns0:FundedProgram>\n" +
                "\t\t\t\t<ns0:SystemStatus>Released</ns0:SystemStatus>\n" +
                "\t\t\t\t<ns0:UserStatus>Funded</ns0:UserStatus>\n" +
                "\t\t\t\t<ns0:AvailableBudget>692567388.00</ns0:AvailableBudget>\n" +
                "\t\t\t\t<ns0:ResponsibleCostCenter>74II0001</ns0:ResponsibleCostCenter>\n" +
                "\t\t\t\t<ns0:FundedProgramType>GENR</ns0:FundedProgramType>\n" +
                "\t\t\t\t<ns0:RequestingCostCenterNonOUID>W2DNAA</ns0:RequestingCostCenterNonOUID>\n" +
                "\t\t\t\t<ns0:RequestingCostCenter>74II0001</ns0:RequestingCostCenter>\n" +
                "\t\t\t\t<ns0:ReqCostCenterDescription>HH DMLSS</ns0:ReqCostCenterDescription>\n" +
                "\t\t\t\t<ns0:ReqCostCenterCountry>US</ns0:ReqCostCenterCountry>\n" +
                "\t\t\t\t<ns0:ReqCostCenterName4>74</ns0:ReqCostCenterName4>\n" +
                "\t\t\t\t<ns0:ReqCostCenterPostalCode>78234</ns0:ReqCostCenterPostalCode>\n" +
                "\t\t\t</Detail>\n" +
                "\t\t\t<Detail>\n" +
                "\t\t\t\t<ns0:WBSElement>S.0018186.888.1.3</ns0:WBSElement>\n" +
                "\t\t\t\t<ns0:ShortDescription>HH DMLSS - Non DOD Class VIII</ns0:ShortDescription>\n" +
                "\t\t\t\t<ns0:Fund>01302J1D18</ns0:Fund>\n" +
                "\t\t\t\t<ns0:FundsCenter>A74II</ns0:FundsCenter>\n" +
                "\t\t\t\t<ns0:FunctionalArea>101000847700</ns0:FunctionalArea>\n" +
                "\t\t\t\t<ns0:FundedProgram>ARMY</ns0:FundedProgram>\n" +
                "\t\t\t\t<ns0:SystemStatus>Released</ns0:SystemStatus>\n" +
                "\t\t\t\t<ns0:UserStatus>Funded</ns0:UserStatus>\n" +
                "\t\t\t\t<ns0:AvailableBudget>692567388.00</ns0:AvailableBudget>\n" +
                "\t\t\t\t<ns0:ResponsibleCostCenter>74II0001</ns0:ResponsibleCostCenter>\n" +
                "\t\t\t\t<ns0:FundedProgramType>GENR</ns0:FundedProgramType>\n" +
                "\t\t\t\t<ns0:RequestingCostCenterNonOUID>W2DNAA</ns0:RequestingCostCenterNonOUID>\n" +
                "\t\t\t\t<ns0:RequestingCostCenter>74II0001</ns0:RequestingCostCenter>\n" +
                "\t\t\t\t<ns0:ReqCostCenterDescription>HH DMLSS - Non DOD Class VIII</ns0:ReqCostCenterDescription>\n" +
                "\t\t\t\t<ns0:ReqCostCenterCountry>US</ns0:ReqCostCenterCountry>\n" +
                "\t\t\t\t<ns0:ReqCostCenterName4>74</ns0:ReqCostCenterName4>\n" +
                "\t\t\t\t<ns0:ReqCostCenterPostalCode>78234</ns0:ReqCostCenterPostalCode>\n" +
                "\t\t\t</Detail>\n" +
                "\t\t</ResponsibleCostCenter>\n" +
                "\t</WBSElements>\n" +
                "</ns0:DMLSSWBSElements>";

        when(xmlUtil.deserialize(inXml, FundingSourceDocument.class, true)).thenReturn(new FundingSourceDocument());

        FundingSourceDocument document = xmlUtil.deserialize(inXml, FundingSourceDocument.class, true);

        boolean result = false;

        try (InputStream inStream = new ByteArrayInputStream(inXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                GFEBS_2494_FUNDING_SOURCE_XSD,
                    inStream);
        }

        assertTrue(result);
        assertNotNull(document);
    }

    @Test
    public void createMaximoInboundFromXmlTest() throws IOException, SAXException {
        final String typicalInboundMaximoXml = "<ROOT>\n" +
            "\t<DOCINFO>\n" +
            "\t\t<ACTION>UPDATE</ACTION>\n" +
            "\t\t<VERSION>V1.0</VERSION>\n" +
            "\t\t<TIMESTAMP>2019-MAY-14 09:38</TIMESTAMP>\n" +
            "\t\t<SOURCE>N0085</SOURCE>\n" +
            "\t\t<CHANGEBY>MXINTADM</CHANGEBY>\n" +
            "\t</DOCINFO>\n" +
            "\t<WORKREQUEST>\n" +
            "\t\t<WORKREQNUM>CS1906887</WORKREQNUM>\n" +
            "\t\t<WORKORDER>DSHZWR</WORKORDER>\n" +
            "\t\t<SUBJECT>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</SUBJECT>\n" +
            "\t\t<WORKREQDESC>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</WORKREQDESC>\n" +
            "\t\t<FACILITYNUM>3</FACILITYNUM>\n" +
            "\t\t<RPUID>12345</RPUID>\n" +
            "\t\t<INSTALLNAME>PORTNMC</INSTALLNAME>\n" +
            "\t\t<LOCALROOMNUM>4.3-121</LOCALROOMNUM>\n" +
            "\t\t<OTHERWORKLOC>4.3-121</OTHERWORKLOC>\n" +
            "\t\t<EORCODE>1229185A2019</EORCODE>\n" +
            "\t\t<ESTEQCOST>0.0</ESTEQCOST>\n" +
            "\t\t<ESTLABCOST>0.0</ESTLABCOST>\n" +
            "\t\t<ESTMATCOST>0.0</ESTMATCOST>\n" +
            "\t\t<WORKTYPE>ROUTINE</WORKTYPE>\n" +
            "\t\t<WOPRIORITY>3</WOPRIORITY>\n" +
            "\t\t<LEADCRAFT>DMLSS_ML</LEADCRAFT>\n" +
            "\t\t<FAILURECODE>DMLSS</FAILURECODE>\n" +
            "\t\t<WORKREQSTAT>MAX_APPR</WORKREQSTAT>\n" +
            "\t\t<STATUSCHANGEDATE>2019-MAY-14</STATUSCHANGEDATE>\n" +
            "\t\t<ACTIONTEXT>MAX_APPR//</ACTIONTEXT>\n" +
            "\t\t<REQUESTDATE>2019-MAY-14 10:38</REQUESTDATE>\n" +
            "\t\t<REQUESTERNAME>TRACI SUMMERS</REQUESTERNAME>\n" +
            "\t\t<REQUESTERPHONE>3-28251705104</REQUESTERPHONE>\n" +
            "\t\t<WORKPERFORMED>\n" +
            "\t\t\t<ACTEQCOST>400.00</ACTEQCOST>\n" +
            "\t\t\t<ACTLABCOST>50.99</ACTLABCOST>\n" +
            "\t\t\t<ACTMATCOST>1005.98</ACTMATCOST>\n" +
            "\t\t\t<EORCODE>1229185A2019</EORCODE>\n" +
            "\t\t\t<HOURSSPENT>10.8</HOURSSPENT>\n" +
            "\t\t\t<LEADCRAFT>DMLSS_ML</LEADCRAFT>\n" +
            "\t\t\t<PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE>\n" +
            "\t\t</WORKPERFORMED>\n" +
            "\t\t<WORKPERFORMED>\n" +
            "\t\t\t<ACTEQCOST>0.0</ACTEQCOST>\n" +
            "\t\t\t<ACTLABCOST>300.00</ACTLABCOST>\n" +
            "\t\t\t<ACTMATCOST>0.0</ACTMATCOST>\n" +
            "\t\t\t<EORCODE>1229185B2019</EORCODE>\n" +
            "\t\t\t<HOURSSPENT>5.0</HOURSSPENT>\n" +
            "\t\t\t<LEADCRAFT>DMLSS_ML</LEADCRAFT>\n" +
            "\t\t\t<PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE>\n" +
            "\t\t\t<PERFSRVDATE></PERFSRVDATE>\n" +
            "\t\t\t<RPIEINDEXNUM></RPIEINDEXNUM>\n" +
            "\t\t</WORKPERFORMED>\n" +
            "\t</WORKREQUEST>\n" +
            "</ROOT>";

        MaximoDocumentFactory maximoDocumentFactory = new MaximoDocumentFactory();
        MaximoDocument workOrderDocument = maximoDocumentFactory.createMaximoDocument();
        workOrderDocument.workRequest = maximoDocumentFactory.createMaximoDocumentWorkrequest();
        workOrderDocument.workRequest.workPerformed = new ArrayList<>();
        workOrderDocument.docInfo = maximoDocumentFactory.createMaximoDocumentDocInfo();
        MaximoDocument.WORKREQUEST.WORKPERFORMED workPerformed = maximoDocumentFactory.createMaximoDocumentWorkrequestWorkPerformed();
        MaximoDocument.WORKREQUEST.WORKPERFORMED workPerformed1 = maximoDocumentFactory.createMaximoDocumentWorkrequestWorkPerformed();

        workPerformed.actEqCost = new MonetaryValue("5.00").getBigDecimalVal();
        workPerformed.actLabCost = new MonetaryValue("300.00").getBigDecimalVal();
        workPerformed.actMatCost = new MonetaryValue("10.00").getBigDecimalVal();
        workPerformed.eorCode = "test";
        workPerformed.hoursSpent = 5.0f;
        workPerformed.leadcraft = "DMLSS_ML";
        workPerformed.performedService = "DSHZWR//DMLSS_ML//MAX_APPR";
        workOrderDocument.workRequest.workPerformed.add(workPerformed);

        workPerformed1.actEqCost = new BigDecimal("5.00");
        workPerformed1.actLabCost = new BigDecimal("50.99");
        workPerformed1.actMatCost = new BigDecimal("10.00");
        workPerformed1.eorCode = "test";
        workPerformed1.hoursSpent = 5.0f;
        workPerformed1.leadcraft = "DMLSS_ML";
        workPerformed1.performedService = "DSHZWR//DMLSS_ML//MAX_APPR";
        workOrderDocument.workRequest.workPerformed.add(workPerformed1);

        when(xmlUtil.deserialize(typicalInboundMaximoXml, MaximoDocument.class, true)).thenReturn(workOrderDocument);

        MaximoDocument document = xmlUtil.deserialize(typicalInboundMaximoXml, MaximoDocument.class, true);

        when(xmlUtil.serialize(document, true)).thenReturn(typicalInboundMaximoXml);

        boolean result;

        try (InputStream inStream = new ByteArrayInputStream(typicalInboundMaximoXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                MAXIMO_XSD,
                inStream);
        }

        String backToXml = xmlUtil.serialize(document, true);

        backToXml = XmlDocumentUtil.cleanXml(backToXml);
        final AtomicReference<MonetaryValue> totalLaborCost = new AtomicReference<>();
        totalLaborCost.set(new MonetaryValue(0.00));

        document.workRequest.workPerformed.forEach(wp -> {
            System.out.println(String.format("EOR Code = %s\t\tLabor Cost = %s", wp.eorCode, wp.actLabCost.toString()));
            totalLaborCost.set(totalLaborCost.get().add(wp.actLabCost));
        });

        System.out.println(String.format("Total labor cost = %s", totalLaborCost.get().getStringVal()));

        when(xmlUtil.deserialize(backToXml, MaximoDocument.class, true)).thenReturn(document);
        MaximoDocument document1 = xmlUtil.deserialize(backToXml, MaximoDocument.class, true);

        assertTrue(result);
        assertNotNull(document1.workRequest.workPerformed);
        assertEquals(350.99, (totalLaborCost.get().getDoubleVal()).doubleValue(), 0.00);
    }

    @Test
    public void createMaximoOutboundXmlTest() throws IOException, SAXException {
        String xmlString = "<ROOT><DOCINFO><ACTION>UPDATE</ACTION><VERSION>V1.0</VERSION><TIMESTAMP>2019-MAY-14 09:38</TIMESTAMP><SOURCE>N0085</SOURCE><CHANGEBY>MXINTADM</CHANGEBY></DOCINFO><WORKREQUEST><WORKREQNUM>CS1906887</WORKREQNUM><WORKORDER>DSHZWR</WORKORDER><SUBJECT>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</SUBJECT><WORKREQDESC>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</WORKREQDESC><FACILITYNUM>3</FACILITYNUM><RPUID>12345</RPUID><INSTALLNAME>PORTNMC</INSTALLNAME><LOCALROOMNUM>4.3-121</LOCALROOMNUM><OTHERWORKLOC>4.3-121</OTHERWORKLOC><EORCODE>1229185A2019</EORCODE><ESTEQCOST>0.0</ESTEQCOST><ESTLABCOST>0.0</ESTLABCOST><ESTMATCOST>0.0</ESTMATCOST><WORKTYPE>ROUTINE</WORKTYPE><WOPRIORITY>3</WOPRIORITY><LEADCRAFT>DMLSS_ML</LEADCRAFT><FAILURECODE>DMLSS</FAILURECODE><WORKREQSTAT>MAX_APPR</WORKREQSTAT><STATUSCHANGEDATE>2019-MAY-14</STATUSCHANGEDATE><ACTIONTEXT>MAX_APPR//</ACTIONTEXT><REQUESTDATE>2019-MAY-14 10:38</REQUESTDATE><REQUESTERNAME>TRACI SUMMERS</REQUESTERNAME><REQUESTERPHONE>3-28251705104</REQUESTERPHONE><WORKPERFORMED><ACTEQCOST>400.00</ACTEQCOST><ACTLABCOST>50.99</ACTLABCOST><ACTMATCOST>1005.98</ACTMATCOST><EORCODE>1229185A2019</EORCODE><HOURSSPENT>10.8</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE></WORKPERFORMED><WORKPERFORMED><ACTEQCOST>0.0</ACTEQCOST><ACTLABCOST>300.00</ACTLABCOST><ACTMATCOST>0.0</ACTMATCOST><EORCODE>1229185B2019</EORCODE><HOURSSPENT>5.0</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE><PERFSRVDATE></PERFSRVDATE><RPIEINDEXNUM></RPIEINDEXNUM></WORKPERFORMED></WORKREQUEST></ROOT>";
        String maximoXml;
        MaximoDocumentFactory factory = new MaximoDocumentFactory();
        MaximoDocument document = factory.createMaximoDocument();
        document.docInfo = factory.createMaximoDocumentDocInfo();
        document.workRequest = factory.createMaximoDocumentWorkrequest();

        when(xmlUtil.serialize(document, true)).thenReturn(xmlString);

        maximoXml = xmlUtil.serialize(document, true);
        maximoXml = XmlDocumentUtil.cleanXml(maximoXml);
        maximoXml = XmlDocumentUtil.addXmlVersion(maximoXml, true, XmlDocumentUtil.EXmlVersionType.E);

        boolean result;

        try (InputStream inStream = new ByteArrayInputStream(maximoXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                MAXIMO_XSD,
                inStream);
        }

        assertTrue(result);
        assertTrue(maximoXml.contains("CS1906887"));
    }
}
