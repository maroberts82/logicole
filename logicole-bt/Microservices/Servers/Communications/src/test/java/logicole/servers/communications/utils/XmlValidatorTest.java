package logicole.servers.communications.utils;

import static logicole.servers.communications.utils.XmlValidator.*;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import logicole.common.general.util.FileUtil;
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

@RunWith(MockitoJUnitRunner.class)
public class XmlValidatorTest {
    @Spy
    @InjectMocks
    private XmlValidator xmlValidatorSpy;

    @Mock
    private FileUtil fileUtil;

    @Test (expected = SAXException.class)
    public void parseSchemaExceptionTest() throws IOException, SAXException {
        xmlValidatorSpy.parseSchema("XmlSchemas/GFEBS/missing.xsd");
    }

    @Test
    public void parseSchemaTestValid() throws IOException, SAXException {
        xmlValidatorSpy.parseSchema(GFEBS_2128_OBLIGATION_XSD);
    }

    @Test
    public void validateDaascEnvelopeSchemaTest() throws SAXException {
        boolean result;
        final String inXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<DaascEnvelope xmlns=\"JMLFDC\">\n" +
                "  <DaascRoute>\n" +
                "    <Sender>114950892</Sender>\n" +
                "    <SenderType>01</SenderType>\n" +
                "    <Receiver>SC0209</Receiver>\n" +
                "    <ReceiverType>10</ReceiverType>\n" +
                "    <ApplicationSender>114950892</ApplicationSender>\n" +
                "    <ApplicationReceiver>SC0209</ApplicationReceiver>\n" +
                "    <Document>ECAT</Document>\n" +
                "  </DaascRoute>\n" +
                "  <Payload>\n" +
                "    <XmlInterfaceDocument xmlns=\"JMLFDC\">\n" +
                "      <DocumentHeader interfaceVersionNumber=\"1.0\">\n" +
                "        <ContentVersion interfaceName=\"MILSTRIP\" interfaceVersionNumber=\"1.0\"/>\n" +
                "      </DocumentHeader>\n" +
                "      <DocumentContent>\n" +
                "        <MilstripRecords>\n" +
                "          <MilstripRecord>\n" +
                "            <AdviceCd>2D</AdviceCd>\n" +
                "            <ContractNum>SPE2DE15D0005</ContractNum>\n" +
                "            <DemandCd>R</DemandCd>\n" +
                "            <DIC>A0A</DIC>\n" +
                "            <DocumentNum>W586lk82080005</DocumentNum>\n" +
                "            <FundCd>81</FundCd>\n" +
                "            <ManufacturerPartNum>6903A-M</ManufacturerPartNum>\n" +
                "            <MediaStatusCd>U</MediaStatusCd>\n" +
                "            <PackCd>CA</PackCd>\n" +
                "            <PackPriceAmt>84.91</PackPriceAmt>\n" +
                "            <PriorityCd>06</PriorityCd>\n" +
                "            <ProductItemNum>6550010440315</ProductItemNum>\n" +
                "            <ProjectCd>ATP</ProjectCd>\n" +
                "            <Quantity>1</Quantity>\n" +
                "            <RIC>ECA</RIC>\n" +
                "            <ShortDescription>REAGENT REPLACEMENT F/LAMOTTE TEST KIT C</ShortDescription>\n" +
                "            <SignalCd>J</SignalCd>\n" +
                "            <SupplementalAddress>W68MX4</SupplementalAddress>\n" +
                "            <TransactionDt>2020-12-31T13:47:27</TransactionDt>\n" +
                "            <VendorItemNum>1188D98</VendorItemNum>\n" +
                "          </MilstripRecord>\n" +
                "          <MilstripRecord>\n" +
                "            <AdviceCd>2D</AdviceCd>\n" +
                "            <ContractNum>SPE2DE15D0005</ContractNum>\n" +
                "            <DemandCd>R</DemandCd>\n" +
                "            <DIC>A0A</DIC>\n" +
                "            <DocumentNum>W586lk82080006</DocumentNum>\n" +
                "            <FundCd>81</FundCd>\n" +
                "            <ManufacturerPartNum>6903B-M</ManufacturerPartNum>\n" +
                "            <MediaStatusCd>U</MediaStatusCd>\n" +
                "            <PackCd>CA</PackCd>\n" +
                "            <PackPriceAmt>84.91</PackPriceAmt>\n" +
                "            <PriorityCd>06</PriorityCd>\n" +
                "            <ProductItemNum>6550010440316</ProductItemNum>\n" +
                "            <ProjectCd>ATP</ProjectCd>\n" +
                "            <Quantity>1</Quantity>\n" +
                "            <RIC>ECA</RIC>\n" +
                "            <ShortDescription>SOMETHING FUN AND FUNNY</ShortDescription>\n" +
                "            <SignalCd>J</SignalCd>\n" +
                "            <SupplementalAddress>W68MX4</SupplementalAddress>\n" +
                "            <TransactionDt>2020-12-31T13:47:27</TransactionDt>\n" +
                "            <VendorItemNum>1188D99</VendorItemNum>\n" +
                "          </MilstripRecord>\n" +
                "        </MilstripRecords>\n" +
                "      </DocumentContent>\n" +
                "    </XmlInterfaceDocument>\n" +
                "  </Payload>\n" +
                "</DaascEnvelope>\n";

        try {
            result = xmlValidatorSpy.validate(E_COMMERCE_DAASC_ENVELOPE_XSD, inXml);
        } catch (IOException | SAXException e) {
            result = false;
        }

        assertTrue(result);
    }

    @Test
    public void validateFalseTest() throws SAXException {
        boolean result;
        final String inXml = "<XmlInterfaceDocument xmlns=\"JMLFDC\">" +
                "  <DocumentHeader interfaceVersionNumber=\"1.0\">" +
                "    <ContentVersion interfaceName=\"MILSTRIP\" interfaceVersionNumber=\"1.0\" />" +
                "  </DocumentHeader>" +
                "  <DocumentContent>" +
                "    <MilstripRecords>" +
                "      <MilstripRecord>" +
                "        <DIC>AE1</DIC>" +
                "        <RIC>ECA</RIC>" +
                "        <MediaStatusCd>S</MediaStatusCd>" +
                "        <Quantity>10</Quantity>" +
                "        <NSNX>hhhh</NSNX>" +                       // this is where the invalid tag is
                "        <PackCd>BX</PackCd>" +
                "        <DocumentNum>W808LN30664200</DocumentNum>" +
                "        <SupplementalAddress>YMEEG5</SupplementalAddress>" +
                "        <SignalCd>A</SignalCd>" +
                "        <FundCd>WZ</FundCd>" +
                "        <ProjectCd></ProjectCd>" +
                "        <DistributionCd></DistributionCd>" +
                "        <EstimatedShipDt>2013-03-09T16:41:22</EstimatedShipDt>" +
                "        <PriorityCd>13</PriorityCd>" +
                "        <StatusCd>BV</StatusCd>" +
                "       <TransactionDt>2013-03-07T16:41:22</TransactionDt>" +
                "        <SourceOfSupplyRIC></SourceOfSupplyRIC>" +
                "      </MilstripRecord>" +
                "    </MilstripRecords>" +
                "  </DocumentContent>" +
                "</XmlInterfaceDocument>";

        xmlValidatorSpy.parseSchema(E_COMMERCE_MILSTRIP_XSD);

        try {
            result = xmlValidatorSpy.validate(inXml);
        } catch (IOException | SAXException e) {
            result = false;
        }

        assertFalse(result);
    }

    @Test
    public void validateEcatTrueTest() throws IOException, SAXException {
        boolean result;

        xmlValidatorSpy.parseSchema(E_COMMERCE_MILSTRIP_XSD);
        result = xmlValidatorSpy.validate("<XmlInterfaceDocument xmlns=\"JMLFDC\">" +
                "  <DocumentHeader interfaceVersionNumber=\"1.0\">" +
                "    <ContentVersion interfaceName=\"MILSTRIP\" interfaceVersionNumber=\"1.0\" />" +
                "  </DocumentHeader>" +
                "  <DocumentContent>" +
                "    <MilstripRecords>" +
                "      <MilstripRecord>" +
                "        <DIC>AE1</DIC>" +
                "        <RIC>ECA</RIC>" +
                "        <MediaStatusCd>S</MediaStatusCd>" +
                "        <Quantity>10</Quantity>" +
                "        <NSN></NSN>" +
                "        <PackCd>BX</PackCd>" +
                "        <DocumentNum>W808LN30664200</DocumentNum>" +
                "        <SupplementalAddress>YMEEG5</SupplementalAddress>" +
                "        <SignalCd>A</SignalCd>" +
                "        <FundCd>WZ</FundCd>" +
                "        <ProjectCd></ProjectCd>" +
                "        <DistributionCd></DistributionCd>" +
                "        <EstimatedShipDt>2013-03-09T16:41:22</EstimatedShipDt>" +
                "        <PriorityCd>13</PriorityCd>" +
                "        <StatusCd>BV</StatusCd>" +
                "       <TransactionDt>2013-03-07T16:41:22</TransactionDt>" +
                "        <SourceOfSupplyRIC></SourceOfSupplyRIC>" +
                "      </MilstripRecord>" +
                "    </MilstripRecords>" +
                "  </DocumentContent>" +
                "</XmlInterfaceDocument>");

        assertTrue(result);
    }

    @Test
    public void parseAndValidateEcatStringTrueTest() throws IOException, SAXException {
        boolean result;
        final String inXml = "<XmlInterfaceDocument xmlns=\"JMLFDC\">" +
                "  <DocumentHeader interfaceVersionNumber=\"1.0\">" +
                "    <ContentVersion interfaceName=\"MILSTRIP\" interfaceVersionNumber=\"1.0\" />" +
                "  </DocumentHeader>" +
                "  <DocumentContent>" +
                "    <MilstripRecords>" +
                "      <MilstripRecord>" +
                "        <DIC>AE1</DIC>" +
                "        <RIC>ECA</RIC>" +
                "        <MediaStatusCd>S</MediaStatusCd>" +
                "        <Quantity>10</Quantity>" +
                "        <NSN></NSN>" +
                "        <PackCd>BX</PackCd>" +
                "        <DocumentNum>W808LN30664200</DocumentNum>" +
                "        <SupplementalAddress>YMEEG5</SupplementalAddress>" +
                "        <SignalCd>A</SignalCd>" +
                "        <FundCd>WZ</FundCd>" +
                "        <ProjectCd></ProjectCd>" +
                "        <DistributionCd></DistributionCd>" +
                "        <EstimatedShipDt>2013-03-09T16:41:22</EstimatedShipDt>" +
                "        <PriorityCd>13</PriorityCd>" +
                "        <StatusCd>BV</StatusCd>" +
                "       <TransactionDt>2013-03-07T16:41:22</TransactionDt>" +
                "        <SourceOfSupplyRIC></SourceOfSupplyRIC>" +
                "      </MilstripRecord>" +
                "    </MilstripRecords>" +
                "  </DocumentContent>" +
                "</XmlInterfaceDocument>";

        result = xmlValidatorSpy.validate(
            E_COMMERCE_MILSTRIP_XSD,
                inXml);

        assertTrue(result);
    }

    @Test
    public void parseAndValidateEcatStreamTrueTest() throws IOException, SAXException {
        boolean result;
        final String inXml = "<XmlInterfaceDocument xmlns=\"JMLFDC\">" +
                "  <DocumentHeader interfaceVersionNumber=\"1.0\">" +
                "    <ContentVersion interfaceName=\"MILSTRIP\" interfaceVersionNumber=\"1.0\" />" +
                "  </DocumentHeader>" +
                "  <DocumentContent>" +
                "    <MilstripRecords>" +
                "      <MilstripRecord>" +
                "        <DIC>AE1</DIC>" +
                "        <RIC>ECA</RIC>" +
                "        <MediaStatusCd>S</MediaStatusCd>" +
                "        <Quantity>10</Quantity>" +
                "        <NSN></NSN>" +
                "        <PackCd>BX</PackCd>" +
                "        <DocumentNum>W808LN30664200</DocumentNum>" +
                "        <SupplementalAddress>YMEEG5</SupplementalAddress>" +
                "        <SignalCd>A</SignalCd>" +
                "        <FundCd>WZ</FundCd>" +
                "        <ProjectCd></ProjectCd>" +
                "        <DistributionCd>&#8211;</DistributionCd>" +
                "        <EstimatedShipDt>2013-03-09T16:41:22</EstimatedShipDt>" +
                "        <PriorityCd>13</PriorityCd>" +
                "        <StatusCd>BV</StatusCd>" +
                "       <TransactionDt>2013-03-07T16:41:22</TransactionDt>" +
                "        <SourceOfSupplyRIC></SourceOfSupplyRIC>" +
                "      </MilstripRecord>" +
                "    </MilstripRecords>" +
                "  </DocumentContent>" +
                "</XmlInterfaceDocument>";

        try (InputStream inStream = new ByteArrayInputStream(inXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                E_COMMERCE_MILSTRIP_XSD,
                    inStream);
        }

        assertTrue(result);
    }

    @Test
    public void parseAndValidate2128StreamTrueTest() throws IOException, SAXException {
        boolean result;
        final String inXml = "<ns1:Obligations xmlns:ns1=\"urn:gfebs.army.mil:SC-INT-2128_Obligations\"><ObligationDocument><ObligationHeader><PIIN>W91YTZ18P0260</PIIN><ContractingDodaac>YTZ</ContractingDodaac><CAGE>77HM9</CAGE><BPN></BPN><FederalIndicator>N</FederalIndicator><Organization>MEDTRONIC USA, INC.</Organization><SystemId>W36N0P</SystemId><PayOffice>HQ0490</PayOffice></ObligationHeader><ObligationDetails><DocumentNumber>W36XTM72975057</DocumentNumber><LineItemNumber>0001</LineItemNumber><Quantity>1</Quantity><UnitCost>32950.00</UnitCost><ACRN>AA</ACRN><DeliveryDate>2018-06-30</DeliveryDate><UnitOfMeasure>EA</UnitOfMeasure><VendorPartNumber>                             PSPINALCORD</VendorPartNumber><ChangeTypeIndicator>N</ChangeTypeIndicator></ObligationDetails></ObligationDocument></ns1:Obligations>";

        try (InputStream inStream = new ByteArrayInputStream(inXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                "XmlSchemas/GFEBS/2128_OBLIGATION.xsd",
                    inStream);
        }

        assertTrue(result);
    }

    @Test
    public void parseAndValidate2128StringTrueTest() throws IOException, SAXException {
        boolean result;
        final String inXml = "<ns1:Obligations xmlns:ns1=\"urn:gfebs.army.mil:SC-INT-2128_Obligations\"><ObligationDocument><ObligationHeader><PIIN>W91YTZ18P0260</PIIN><ContractingDodaac>YTZ</ContractingDodaac><CAGE>77HM9</CAGE><BPN></BPN><FederalIndicator>N</FederalIndicator><Organization>MEDTRONIC USA, INC.</Organization><SystemId>W36N0P</SystemId><PayOffice>HQ0490</PayOffice></ObligationHeader><ObligationDetails><DocumentNumber>W36XTM72975057</DocumentNumber><LineItemNumber>0001</LineItemNumber><Quantity>1</Quantity><UnitCost>32950.00</UnitCost><ACRN>AA</ACRN><DeliveryDate>2018-06-30</DeliveryDate><UnitOfMeasure>EA</UnitOfMeasure><VendorPartNumber>                             PSPINALCORD</VendorPartNumber><ChangeTypeIndicator>N</ChangeTypeIndicator></ObligationDetails></ObligationDocument></ns1:Obligations>";

        result = xmlValidatorSpy.validate(
            GFEBS_2128_OBLIGATION_XSD,
                inXml);

        assertTrue(result);
    }

    @Test
    public void parseAndValidate4008StringTrueTest() throws IOException, SAXException {
        boolean result;
        final String inXml = "<AcknowledgementDocument><AcknowledgementHeader><SUID>W36N0P</SUID><BlockNumber>C139</BlockNumber></AcknowledgementHeader><AcknowledgementDetail><ErrorTypeCode>Successful</ErrorTypeCode><StandardReferenceNumber>W36QX981864295</StandardReferenceNumber><ErrorDetail>Purchase requisition number 11208868 created</ErrorDetail></AcknowledgementDetail></AcknowledgementDocument>";

        result = xmlValidatorSpy.validate(
            GFEBS_4008_4011_ACKNOWLEDGEMENT_XSD,
                inXml);

        assertTrue(result);
    }

    @Test
    public void parseAndValidate2090StreamTrueTest() throws IOException, SAXException {
        boolean result;
        final String inXml = "<?xml version=\"1.0\"?>" +
                "<PurchaseRequisitionDocument>" +
                "  <PurchaseRequisitionHeader>" +
                "    <SUID>W36N0P</SUID>" +
                "    <BlockNumber>C139</BlockNumber>" +
                "    <DocumentType>P2</DocumentType>" +
                "  </PurchaseRequisitionHeader>" +
                "  <PurchaseRequisitionDetail>" +
                "    <DocumentNumber>W36QX981864295</DocumentNumber>" +
                "    <ContractingDODAAC>W91YTZ</ContractingDODAAC>" +
                "    <RequesterDODAAC>W36QX9</RequesterDODAAC>" +
                "    <ChangeIndicator>A</ChangeIndicator>" +
                "    <Plant>BRAG</Plant>" +
                "    <ProductCatalogNumber>731001Q420664</ProductCatalogNumber>" +
                "    <Description>OVEN, COMBINATION</Description>" +
                "    <Quantity>2</Quantity>" +
                "    <UnitOfMeasure>EA</UnitOfMeasure>" +
                "    <UnitPrice>12656.82</UnitPrice>" +
                "    <RequestedDeliveryDate>2018-07-19T07:40:36</RequestedDeliveryDate>" +
                "    <PeriodOfAvailability>20182018</PeriodOfAvailability>" +
                "    <WBSElement> </WBSElement>" +
                "    <CostCenterIdentifier>74KL0146</CostCenterIdentifier>" +
                "    <Fund>01302J1D18</Fund>" +
                "    <FunctionalArea>101000847700</FunctionalArea>" +
                "    <Manufacturer>US FOODS</Manufacturer>" +
                "    <ManufacturerPartNumber>731001Q420664</ManufacturerPartNumber>" +
                "    <VendorPartNumber>731001Q420664</VendorPartNumber>" +
                "    <PointOfContact>BEARD,  BARBARA A.</PointOfContact>" +
                "    <PointOfContactPhone>910-907-8098</PointOfContactPhone>" +
                "    <PrimarySupplySource>US FOODS</PrimarySupplySource>" +
                "    <OUID>W2L6AA</OUID>" +
                "    <RequesterUnitIdentityCode>W2L6AA</RequesterUnitIdentityCode>" +
                "    <ExtendedDescription>OVEN, COMBINATION</ExtendedDescription>" +
                "    <LineItemNumber>1</LineItemNumber>" +
                "    <NAICSCode>423450</NAICSCode>" +
                "    <PriorityCode>13</PriorityCode>" +
                "    <FederalSupplyClass>7310</FederalSupplyClass>" +
                "    <ItemIdentificationNumber>731001Q420664</ItemIdentificationNumber>" +
                "    <AgencyAccountingIdentifierCode>21001</AgencyAccountingIdentifierCode>" +
                "    <FederalIndicator>N</FederalIndicator>" +
                "    <DepartmentRegularCode>097</DepartmentRegularCode>" +
                "    <MainAccountCode>0130</MainAccountCode>" +
                "    <AgencyDisbursingIdentifier>8522</AgencyDisbursingIdentifier>" +
                "    <CostElementCode>6100.310A</CostElementCode>" +
                "    <TransactionAmount>25313.64</TransactionAmount>" +
                "  </PurchaseRequisitionDetail>" +
                "</PurchaseRequisitionDocument>";

        try (InputStream inStream = new ByteArrayInputStream(inXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                GFEBS_2090_PURCHASE_REQUISITION,
                    inStream);
        }

        assertTrue(result);
    }

    @Test
    public void parseAndValidate2091StreamTrueTest() throws IOException, SAXException {
        boolean result;
        final String inXml = "<?xml version=\"1.0\"?>\n" +
                "<PurchaseOrderDocument>\n" +
                "  <PurchaseOrderHeader>\n" +
                "    <SUID>W36N0P</SUID>\n" +
                "    <BlockNumber>A2576</BlockNumber>\n" +
                "  </PurchaseOrderHeader>\n" +
                "  <PurchaseOrderDetail>\n" +
                "    <DocumentNumber>W36HUG81945005</DocumentNumber>\n" +
                "    <CategoryCode>B</CategoryCode>\n" +
                "    <DocumentType>P4</DocumentType>\n" +
                "    <ChangeIndicator>A</ChangeIndicator>\n" +
                "    <Plant>BRAG</Plant>\n" +
                "    <Vendor>DODSC0200</Vendor>\n" +
                "    <ProductCatalogNumber>6515014941951</ProductCatalogNumber>\n" +
                "    <Description>SPLINT SAM ALUMINUM 4 1/4INW 36INL FOAM</Description>\n" +
                "    <Quantity>1</Quantity>\n" +
                "    <UnitOfMeasure>AU</UnitOfMeasure>\n" +
                "    <UnitPrice>495.36</UnitPrice>\n" +
                "    <RequestedDeliveryDate>2018-07-27T10:52:05</RequestedDeliveryDate>\n" +
                "    <CostElementCode>6100.260R</CostElementCode>\n" +
                "    <PeriodOfAvailability>20182018</PeriodOfAvailability>\n" +
                "    <WBSElement>S.0006347.0.1.1</WBSElement>\n" +
                "    <CostCenterIdentifier>40140172</CostCenterIdentifier>\n" +
                "    <Fund>206510D18</Fund>\n" +
                "    <FunctionalArea>112G37NGP2</FunctionalArea>\n" +
                "    <Manufacturer>NORTH AMERICAN RESCUE LLC</Manufacturer>\n" +
                "    <ManufacturerCatalogNumber>50-1005</ManufacturerCatalogNumber>\n" +
                "    <TradingPartnerIndicatorCode>098</TradingPartnerIndicatorCode>\n" +
                "    <FederalIndicator>F</FederalIndicator>\n" +
                "    <DepartmentRegularCode>021</DepartmentRegularCode>\n" +
                "    <MainAccountCode>2065</MainAccountCode>\n" +
                "    <OUID>W2L6AA</OUID>\n" +
                "    <EntityIndicator>E</EntityIndicator>\n" +
                "    <FundingCenterIdentifier>A18N1</FundingCenterIdentifier>\n" +
                "    <DebitCreditIndicator>C</DebitCreditIndicator>\n" +
                "  </PurchaseOrderDetail>\n" +
                "  <PurchaseOrderDetail>\n" +
                "    <DocumentNumber>W36XTM81945412</DocumentNumber>\n" +
                "    <CategoryCode>B</CategoryCode>\n" +
                "    <DocumentType>P4</DocumentType>\n" +
                "    <ChangeIndicator>C</ChangeIndicator>\n" +
                "    <Plant>BRAG</Plant>\n" +
                "    <Vendor>DODSC0200</Vendor>\n" +
                "    <ProductCatalogNumber>536713001</ProductCatalogNumber>\n" +
                "    <Description>FILTER F/ PREVENT FLOW SENSOR 100&apos;S</Description>\n" +
                "    <Quantity>1</Quantity>\n" +
                "    <UnitOfMeasure>AU</UnitOfMeasure>\n" +
                "    <UnitPrice>210</UnitPrice>\n" +
                "    <RequestedDeliveryDate>2018-07-27T10:52:05</RequestedDeliveryDate>\n" +
                "    <CostElementCode>6100.260R</CostElementCode>\n" +
                "    <PeriodOfAvailability>20182018</PeriodOfAvailability>\n" +
                "    <WBSElement> </WBSElement>\n" +
                "    <CostCenterIdentifier>74KL0026</CostCenterIdentifier>\n" +
                "    <Fund>01302J1D18</Fund>\n" +
                "    <FunctionalArea>101000847700</FunctionalArea>\n" +
                "    <Manufacturer>MGC DIANOSTICS CORPORATION</Manufacturer>\n" +
                "    <ManufacturerCatalogNumber>536713-001</ManufacturerCatalogNumber>\n" +
                "    <TradingPartnerIndicatorCode>098</TradingPartnerIndicatorCode>\n" +
                "    <FederalIndicator>F</FederalIndicator>\n" +
                "    <DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "    <MainAccountCode>0130</MainAccountCode>\n" +
                "    <EntityIndicator>E</EntityIndicator>\n" +
                "    <FundingCenterIdentifier>A74KL</FundingCenterIdentifier>\n" +
                "    <DebitCreditIndicator>C</DebitCreditIndicator>\n" +
                "  </PurchaseOrderDetail>\n" +
                "  <PurchaseOrderDetail>\n" +
                "    <DocumentNumber>W36HUG81945011</DocumentNumber>\n" +
                "    <CategoryCode>B</CategoryCode>\n" +
                "    <DocumentType>P4</DocumentType>\n" +
                "    <ChangeIndicator>A</ChangeIndicator>\n" +
                "    <Plant>BRAG</Plant>\n" +
                "    <Vendor>DODSC0200</Vendor>\n" +
                "    <ProductCatalogNumber>8884414600</ProductCatalogNumber>\n" +
                "    <Description>*UM*EA  GAUZE PETROLATUM 18X3IN</Description>\n" +
                "    <Quantity>1</Quantity>\n" +
                "    <UnitOfMeasure>AU</UnitOfMeasure>\n" +
                "    <UnitPrice>3.01</UnitPrice>\n" +
                "    <RequestedDeliveryDate>2018-07-27T10:52:05</RequestedDeliveryDate>\n" +
                "    <CostElementCode>6100.260R</CostElementCode>\n" +
                "    <PeriodOfAvailability>20182018</PeriodOfAvailability>\n" +
                "    <WBSElement>S.0006347.0.1.1</WBSElement>\n" +
                "    <CostCenterIdentifier>40140172</CostCenterIdentifier>\n" +
                "    <Fund>206510D18</Fund>\n" +
                "    <FunctionalArea>112G37NGP2</FunctionalArea>\n" +
                "    <Manufacturer>COVIDIEN</Manufacturer>\n" +
                "    <ManufacturerCatalogNumber>8884414600</ManufacturerCatalogNumber>\n" +
                "    <TradingPartnerIndicatorCode>098</TradingPartnerIndicatorCode>\n" +
                "    <FederalIndicator>F</FederalIndicator>\n" +
                "    <DepartmentRegularCode>021</DepartmentRegularCode>\n" +
                "    <MainAccountCode>2065</MainAccountCode>\n" +
                "    <OUID>W2L6AA</OUID>\n" +
                "    <EntityIndicator>E</EntityIndicator>\n" +
                "    <FundingCenterIdentifier>A18N1</FundingCenterIdentifier>\n" +
                "    <DebitCreditIndicator>C</DebitCreditIndicator>\n" +
                "  </PurchaseOrderDetail>\n" +
                "</PurchaseOrderDocument>\n";

        try (InputStream inStream = new ByteArrayInputStream(inXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                "XmlSchemas/GFEBS/2091_PURCHASE_ORDER.xsd",
                    inStream);
        }

        assertTrue(result);
    }

    @Test
    public void validateMaximoInboundXmlTest() throws IOException, SAXException {
        boolean result;
        final String inXml = "<ROOT>\n" +
            "\t<DOCINFO>\n" +
            "\t\t<ACTION>UPDATE</ACTION>\n" +
            "\t\t<VERSION>V1.0</VERSION>\n" +
            "\t\t<TIMESTAMP>2018-AUG-03 10:38</TIMESTAMP>\n" +
            "\t\t<SOURCE>N2473</SOURCE>\n" +
            "\t\t<SENDERNAME></SENDERNAME>\n" +
            "\t\t<FEEDBACKEMAIL></FEEDBACKEMAIL>\n" +
            "\t\t<CHANGEBY>RESOLMEA</CHANGEBY>\n" +
            "\t</DOCINFO>\n" +
            "\t<WORKREQUEST>\n" +
            "\t\t<WORKREQNUM>1843653</WORKREQNUM>\n" +
            "\t\t<WORKORDER>DZG469</WORKORDER>\n" +
            "\t\t<SUBJECT>1843653|DRY-3300 REPAIR LIGHT SWITCH TIMER  RM 248</SUBJECT>\n" +
            "\t\t<WORKREQDESC>1843653|DRY-3300 REPAIR LIGHT SWITCH TIMER  RM 248</WORKREQDESC>\n" +
            "\t\t<FACILITYNUM>3300</FACILITYNUM>\n" +
            "\t\t<RPUID>12345</RPUID>" +
            "\t\t<INSTALLNAME>NBSDDRY</INSTALLNAME>\n" +
            "\t\t<RPIEINDEXNUM></RPIEINDEXNUM>\n" +
            "\t\t<LOCALROOMNUM>248</LOCALROOMNUM>\n" +
            "\t\t<OTHERWORKLOC>248</OTHERWORKLOC>\n" +
            "\t\t<EORCODE>105170602018</EORCODE>\n" +
            "\t\t<ESTEQCOST>0.0</ESTEQCOST>\n" +
            "\t\t<ESTLABCOST>0.0</ESTLABCOST>\n" +
            "\t\t<ESTMATCOST>0.0</ESTMATCOST>\n" +
            "\t\t<WORKTYPE>ROUTINE</WORKTYPE>\n" +
            "\t\t<WOPRIORITY>2</WOPRIORITY>\n" +
            "\t\t<LEADCRAFT>RESOLMEA</LEADCRAFT>\n" +
            "\t\t<FAILURECODE>DMLSS</FAILURECODE>\n" +
            "\t\t<WORKREQSTAT>MAX_COMP</WORKREQSTAT>\n" +
            "\t\t<STATUSCHANGEDATE>2018-AUG-03</STATUSCHANGEDATE>\n" +
            "\t\t<ACTIONTEXT>MAX_COMP//</ACTIONTEXT>\n" +
            "\t\t<ESTCOMPLETE>2018-AUG-01</ESTCOMPLETE>\n" +
            "\t\t<ESTSTARTDATE>2018-AUG-01</ESTSTARTDATE>\n" +
            "\t\t<REQUESTDATE>2018-AUG-01 08:17</REQUESTDATE>\n" +
            "\t\t<REQUESTERNAME>PAOLA ALARO</REQUESTERNAME>\n" +
            "\t\t<REQUESTERPHONE>556-7254</REQUESTERPHONE>\n" +
            "\t\t<COMPLETIONDATE>2018-AUG-03</COMPLETIONDATE>\n" +
            "\t\t<COMPLETIONTIME>09:37</COMPLETIONTIME>\n" +
            "\t\t<CLOSEOUTREASON></CLOSEOUTREASON>\n" +
            "\t\t<WORKPERFORMED>\n" +
            "\t\t\t<ACTEQCOST>0.0</ACTEQCOST>\n" +
            "\t\t\t<ACTLABCOST>0.0</ACTLABCOST>\n" +
            "\t\t\t<ACTMATCOST>0.0</ACTMATCOST>\n" +
            "\t\t\t<EORCODE>105170602018</EORCODE>\n" +
            "\t\t\t<HOURSSPENT>0.0</HOURSSPENT>\n" +
            "\t\t\t<LEADCRAFT>RESOLMEA</LEADCRAFT>\n" +
            "\t\t\t<PERFORMEDSERVICE>DZG469//RESOLMEA//MAX_COMP</PERFORMEDSERVICE>\n" +
            "\t\t\t<PERFSRVDATE>2018-AUG-03</PERFSRVDATE>\n" +
            "\t\t\t<RPIEINDEXNUM></RPIEINDEXNUM>\n" +
            "\t\t</WORKPERFORMED>\n" +
            "\t</WORKREQUEST>\n" +
            "</ROOT>";

        try (InputStream inStream = new ByteArrayInputStream(inXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                "XmlSchemas/MAXIMO/Maximo.xsd",
                inStream);
        }

        assertTrue(result);
    }

    @Test
    public void validateMaximoInboundXmlWithNullNumericValuesTest() throws IOException, SAXException {
        boolean result;
        final String inXml = "<ROOT>\n" +
            "\t<DOCINFO>\n" +
            "\t\t<ACTION>UPDATE</ACTION>\n" +
            "\t\t<VERSION>V1.0</VERSION>\n" +
            "\t\t<TIMESTAMP>2018-AUG-03 10:38</TIMESTAMP>\n" +
            "\t\t<SOURCE>N2473</SOURCE>\n" +
            "\t\t<SENDERNAME></SENDERNAME>\n" +
            "\t\t<FEEDBACKEMAIL></FEEDBACKEMAIL>\n" +
            "\t\t<CHANGEBY>RESOLMEA</CHANGEBY>\n" +
            "\t</DOCINFO>\n" +
            "\t<WORKREQUEST>\n" +
            "\t\t<WORKREQNUM>1843653</WORKREQNUM>\n" +
            "\t\t<WORKORDER>DZG469</WORKORDER>\n" +
            "\t\t<SUBJECT>1843653|DRY-3300 REPAIR LIGHT SWITCH TIMER  RM 248</SUBJECT>\n" +
            "\t\t<WORKREQDESC>1843653|DRY-3300 REPAIR LIGHT SWITCH TIMER  RM 248</WORKREQDESC>\n" +
            "\t\t<FACILITYNUM>3300</FACILITYNUM>\n" +
            "\t\t<RPUID>12345</RPUID>" +
            "\t\t<INSTALLNAME>NBSDDRY</INSTALLNAME>\n" +
            "\t\t<RPIEINDEXNUM></RPIEINDEXNUM>\n" +
            "\t\t<LOCALROOMNUM>248</LOCALROOMNUM>\n" +
            "\t\t<OTHERWORKLOC>248</OTHERWORKLOC>\n" +
            "\t\t<EORCODE>105170602018</EORCODE>\n" +
            "\t\t<ESTEQCOST></ESTEQCOST>\n" +
            "\t\t<ESTMATCOST></ESTMATCOST>\n" +
            "\t\t<WORKTYPE>ROUTINE</WORKTYPE>\n" +
            "\t\t<WOPRIORITY></WOPRIORITY>\n" +
            "\t\t<LEADCRAFT>RESOLMEA</LEADCRAFT>\n" +
            "\t\t<FAILURECODE>DMLSS</FAILURECODE>\n" +
            "\t\t<WORKREQSTAT>MAX_COMP</WORKREQSTAT>\n" +
            "\t\t<STATUSCHANGEDATE>2018-AUG-03</STATUSCHANGEDATE>\n" +
            "\t\t<ACTIONTEXT>MAX_COMP//</ACTIONTEXT>\n" +
            "\t\t<ESTCOMPLETE>2018-AUG-01</ESTCOMPLETE>\n" +
            "\t\t<ESTSTARTDATE>2018-AUG-01</ESTSTARTDATE>\n" +
            "\t\t<REQUESTDATE>2018-AUG-01 08:17</REQUESTDATE>\n" +
            "\t\t<REQUESTERNAME>PAOLA ALARO</REQUESTERNAME>\n" +
            "\t\t<REQUESTERPHONE>556-7254</REQUESTERPHONE>\n" +
            "\t\t<COMPLETIONDATE>2018-AUG-03</COMPLETIONDATE>\n" +
            "\t\t<COMPLETIONTIME>09:37</COMPLETIONTIME>\n" +
            "\t\t<CLOSEOUTREASON></CLOSEOUTREASON>\n" +
            "\t\t<WORKPERFORMED>\n" +
            "\t\t\t<ACTEQCOST></ACTEQCOST>\n" +
            "\t\t\t<ACTMATCOST></ACTMATCOST>\n" +
            "\t\t\t<EORCODE>105170602018</EORCODE>\n" +
            "\t\t\t<HOURSSPENT></HOURSSPENT>\n" +
            "\t\t\t<LEADCRAFT>RESOLMEA</LEADCRAFT>\n" +
            "\t\t\t<PERFORMEDSERVICE>DZG469//RESOLMEA//MAX_COMP</PERFORMEDSERVICE>\n" +
            "\t\t\t<PERFSRVDATE>2018-AUG-03</PERFSRVDATE>\n" +
            "\t\t\t<RPIEINDEXNUM></RPIEINDEXNUM>\n" +
            "\t\t</WORKPERFORMED>\n" +
            "\t</WORKREQUEST>\n" +
            "</ROOT>";

        try (InputStream inStream = new ByteArrayInputStream(inXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                "XmlSchemas/MAXIMO/Maximo.xsd",
                inStream);
        }

        assertTrue(result);
    }

    @Test
    public void validateMaximoInboundInvalidXmlTest() throws IOException {
        boolean result;
        final String inXml = "<ROOT>\n" +
            "\t<DOCINFO>\n" +
            "\t\t<ACTION>UPDATE</ACTION>\n" +
            "\t\t<VERSION>V1.0</VERSION>\n" +
            "\t\t<TIMESTAMP>2018-AUG-03 10:38</TIMESTAMP>\n" +
            "\t\t<SOURCE>N2473</SOURCE>\n" +
            "\t\t<SENDERNAME></SENDERNAME>\n" +
            "\t\t<FEEDBACKEMAIL></FEEDBACKEMAIL>\n" +
            "\t\t<CHANGEBY>RESOLMEA</CHANGEBY>\n" +
            "\t</DOCINFO>\n" +
            "\t<WORKREQUEST>\n" +
            "\t\t<WORKREQNUM>1843653</WORKREQNUM>\n" +
            "\t\t<WORKORDER>DZG469</WORKORDER>\n" +
            "\t\t<SUBJECT>1843653|DRY-3300 REPAIR LIGHT SWITCH & TIMER  RM 248</SUBJECT>\n" +       // The & makes this invalid
            "\t\t<WORKREQDESC>1843653|DRY-3300 REPAIR LIGHT SWITCH &amp; TIMER  RM 248</WORKREQDESC>\n" +
            "\t\t<FACILITYNUM>3300</FACILITYNUM>\n" +
            "\t\t<INSTALLNAME>NBSDDRY</INSTALLNAME>\n" +
            "\t\t<RPIEINDEXNUM></RPIEINDEXNUM>\n" +
            "\t\t<LOCALROOMNUM>248</LOCALROOMNUM>\n" +
            "\t\t<OTHERWORKLOC>248</OTHERWORKLOC>\n" +
            "\t\t<EORCODE>105170602018</EORCODE>\n" +
            "\t\t<ESTEQCOST>0.0</ESTEQCOST>\n" +
            "\t\t<ESTLABCOST>0.0</ESTLABCOST>\n" +
            "\t\t<ESTMATCOST>0.0</ESTMATCOST>\n" +
            "\t\t<WORKTYPE>ROUTINE</WORKTYPE>\n" +
            "\t\t<WOPRIORITY>2</WOPRIORITY>\n" +
            "\t\t<LEADCRAFT>RESOLMEA</LEADCRAFT>\n" +
            "\t\t<FAILURECODE>DMLSS</FAILURECODE>\n" +
            "\t\t<WORKREQSTAT>MAX_COMP</WORKREQSTAT>\n" +
            "\t\t<STATUSCHANGEDATE>2018-AUG-03</STATUSCHANGEDATE>\n" +
            "\t\t<ACTIONTEXT>MAX_COMP//</ACTIONTEXT>\n" +
            "\t\t<ESTCOMPLETE>2018-AUG-01</ESTCOMPLETE>\n" +
            "\t\t<ESTSTARTDATE>2018-AUG-01</ESTSTARTDATE>\n" +
            "\t\t<REQUESTDATE>2018-AUG-01 08:17</REQUESTDATE>\n" +
            "\t\t<REQUESTERNAME>PAOLA ALARO</REQUESTERNAME>\n" +
            "\t\t<REQUESTERPHONE>556-7254</REQUESTERPHONE>\n" +
            "\t\t<COMPLETIONDATE>2018-AUG-03</COMPLETIONDATE>\n" +
            "\t\t<COMPLETIONTIME>09:37</COMPLETIONTIME>\n" +
            "\t\t<CLOSEOUTREASON></CLOSEOUTREASON>\n" +
            "\t\t<WORKPERFORMED>\n" +
            "\t\t\t<ACTEQCOST>0.0</ACTEQCOST>\n" +
            "\t\t\t<ACTLABCOST>0.0</ACTLABCOST>\n" +
            "\t\t\t<ACTMATCOST>0.0</ACTMATCOST>\n" +
            "\t\t\t<EORCODE>105170602018</EORCODE>\n" +
            "\t\t\t<HOURSSPENT>0.0</HOURSSPENT>\n" +
            "\t\t\t<LEADCRAFT>RESOLMEA</LEADCRAFT>\n" +
            "\t\t\t<PERFORMEDSERVICE>DZG469//RESOLMEA//MAX_COMP</PERFORMEDSERVICE>\n" +
            "\t\t\t<PERFSRVDATE>2018-AUG-03</PERFSRVDATE>\n" +
            "\t\t\t<RPIEINDEXNUM></RPIEINDEXNUM>\n" +
            "\t\t</WORKPERFORMED>\n" +
            "\t</WORKREQUEST>\n" +
            "</ROOT>";

        try (InputStream inStream = new ByteArrayInputStream(inXml.getBytes())) {
            result = xmlValidatorSpy.validate(
                "XmlSchemas/MAXIMO/Maximo.xsd",
                inStream);
        } catch (SAXException x) {
            result = false;
        }

        assertFalse(result);
    }
}
