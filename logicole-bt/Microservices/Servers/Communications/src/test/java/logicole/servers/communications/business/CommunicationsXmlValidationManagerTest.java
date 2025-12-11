package logicole.servers.communications.business;

import logicole.common.datamodels.communications.EntityGlobalLocationNumber;
import logicole.common.datamodels.communications.gfebs.acknowledgement.AcknowledgementDetail;
import logicole.common.datamodels.communications.gfebs.acknowledgement.AcknowledgementDocument;
import logicole.common.datamodels.communications.gfebs.acknowledgement.AcknowledgementFactory;
import logicole.common.datamodels.communications.gfebs.assetmaster.AssetMasterDetailType;
import logicole.common.datamodels.communications.gfebs.assetmaster.AssetMasterDocument;
import logicole.common.datamodels.communications.gfebs.assetmaster.AssetMasterFactory;
import logicole.common.datamodels.communications.gfebs.costallocation.CostAllocationDetailType;
import logicole.common.datamodels.communications.gfebs.costallocation.CostAllocationDocument;
import logicole.common.datamodels.communications.gfebs.costallocation.CostAllocationFactory;
import logicole.common.datamodels.communications.gfebs.obligation.ObligationDetail;
import logicole.common.datamodels.communications.gfebs.obligation.ObligationDocument;
import logicole.common.datamodels.communications.gfebs.obligation.ObligationDocumentType;
import logicole.common.datamodels.communications.gfebs.obligation.ObligationFactory;
import logicole.common.datamodels.communications.gfebs.purchaseorder.PurchaseOrderDetailType;
import logicole.common.datamodels.communications.gfebs.purchaseorder.PurchaseOrderDocument;
import logicole.common.datamodels.communications.gfebs.purchaseorder.PurchaseOrderFactory;
import logicole.common.datamodels.communications.gfebs.purchaserequisition.PurchaseRequisitionDetailType;
import logicole.common.datamodels.communications.gfebs.purchaserequisition.PurchaseRequisitionDocument;
import logicole.common.datamodels.communications.gfebs.purchaserequisition.PurchaseRequisitionFactory;
import logicole.common.datamodels.communications.gfebs.wbsfundingsource.FundingSourceDocument;
import logicole.common.datamodels.communications.gfebs.wbsfundingsource.FundingSourceFactory;
import logicole.common.datamodels.communications.gfebs.wbsfundingsource.FundingSourceWbsElement;
import logicole.common.datamodels.communications.gfebs.wbsfundingsource.ResponsibleCostCenter;
import logicole.common.datamodels.communications.gfebs.wbsfundingsource.ResponsibleCostCenterDetail;
import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceSystemType;
import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceTransactionType;
import logicole.common.datamodels.communications.httpincomingwrapper.EInterfaceType;
import logicole.common.datamodels.communications.httpincomingwrapper.HttpIncomingWrapper;
import logicole.common.datamodels.communications.maximo.MaximoDocument;
import logicole.common.datamodels.communications.xmlorderrequest.OrderRequest;
import logicole.common.datamodels.communications.xmlorderrequest.OrderRequestFactory;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.XmlUtil;
import logicole.common.servers.business.RequestData;
import logicole.servers.communications.utils.XmlValidator;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;
import org.xml.sax.SAXException;

import java.io.IOException;
import java.util.ArrayList;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CommunicationsXmlValidationManagerTest {
    @Mock
    private XmlUtil xmlUtil;
    @Mock
    private XmlValidator xmlValidator;
    @Mock
    private CommunicationsQueueManager communicationsQueueManager;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private RequestData requestData;
    @Mock
    private OrderRequestFactory orderRequestFactory;
    @Mock
    private EntityGlobalLocationNumberManager entityGlobalLocationNumberManager;

    @Spy
    @InjectMocks
    private CommunicationsXmlValidationManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void validateMaximoWorkOrderInvalidTest() throws IOException, SAXException {
        String inXml = "<ROOT><DOCINFO><ACTION>UPDATE</ACTION><VERSION>V1.0</VERSION><TIMESTAMP>2019-MAY-14 09:38</TIMESTAMP><SOURCE>N0085</SOURCE><CHANGEBY>MXINTADM</CHANGEBY></DOCINFO><WORKREQUEST><WORKREQNUM>CS1906887</WORKREQNUM><WORKORDER>DSHZWR</WORKORDER><SUBJECT>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</SUBJECT><WORKREQDESC>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</WORKREQDESC><FACILITYNUM>3</FACILITYNUM><INSTALLNAME>PORTNMC</INSTALLNAME><LOCALROOMNUM>4.3-121</LOCALROOMNUM><OTHERWORKLOC>4.3-121</OTHERWORKLOC><EORCODE>1229185A2019</EORCODE><ESTEQCOST>0.0</ESTEQCOST><ESTLABCOST>0.0</ESTLABCOST><ESTMATCOST>0.0</ESTMATCOST><WORKTYPE>ROUTINE</WORKTYPE><WOPRIORITY>3</WOPRIORITY><LEADCRAFT>DMLSS_ML</LEADCRAFT><FAILURECODE>DMLSS</FAILURECODE><WORKREQSTAT>MAX_APPR</WORKREQSTAT><STATUSCHANGEDATE>2019-MAY-14</STATUSCHANGEDATE><ACTIONTEXT>MAX_APPR//</ACTIONTEXT><REQUESTDATE>2019-MAY-14 10:38</REQUESTDATE><REQUESTERNAME>TRACI SUMMERS</REQUESTERNAME><REQUESTERPHONE>3-28251705104</REQUESTERPHONE><WORKPERFORMED><ACTEQCOST>400.00</ACTEQCOST><ACTLABCOST>50.99</ACTLABCOST><ACTMATCOST>1005.98</ACTMATCOST><EORCODE>1229185A2019</EORCODE><HOURSSPENT>10.8</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE></WORKPERFORMED><WORKPERFORMED><ACTEQCOST>0.0</ACTEQCOST><ACTLABCOST>300.00</ACTLABCOST><ACTMATCOST>0.0</ACTMATCOST><EORCODE>1229185B2019</EORCODE><HOURSSPENT>5.0</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE><PERFSRVDATE></PERFSRVDATE><RPIEINDEXNUM></RPIEINDEXNUM></WORKPERFORMED></WORKREQUEST></ROOT>";
        MaximoDocument document = new MaximoDocument();
        MaximoDocument.DOCINFO docInfo = new MaximoDocument.DOCINFO();
        document.docInfo = docInfo;
        document.workRequest = new MaximoDocument.WORKREQUEST();
        document.workRequest.workReqNum = "123ABCXYZ";

        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";

//        when(xmlUtil.serialize(document, false)).thenReturn(inXml);
//        when(xmlValidator.validate(anyString(), anyString())).thenReturn(false);

        String result = spy.validateMaximoWorkOrder(document);

        Assert.assertTrue(result.toUpperCase().contains("INVALID"));
    }

    @Test
    public void validateMaximoWorkOrderValidTest() throws IOException, SAXException {
        String inXml = "<ROOT><DOCINFO><ACTION>UPDATE</ACTION><VERSION>V1.0</VERSION><TIMESTAMP>2019-MAY-14 09:38</TIMESTAMP><SOURCE>N0085</SOURCE><CHANGEBY>MXINTADM</CHANGEBY></DOCINFO><WORKREQUEST><WORKREQNUM>CS1906887</WORKREQNUM><WORKORDER>DSHZWR</WORKORDER><SUBJECT>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</SUBJECT><WORKREQDESC>CS1906887|PATCH AND PAINT WINDOW BOX 4.3-121</WORKREQDESC><FACILITYNUM>3</FACILITYNUM><RPUID>12345</RPUID><INSTALLNAME>PORTNMC</INSTALLNAME><LOCALROOMNUM>4.3-121</LOCALROOMNUM><OTHERWORKLOC>4.3-121</OTHERWORKLOC><EORCODE>1229185A2019</EORCODE><ESTEQCOST>0.0</ESTEQCOST><ESTLABCOST>0.0</ESTLABCOST><ESTMATCOST>0.0</ESTMATCOST><WORKTYPE>ROUTINE</WORKTYPE><WOPRIORITY>3</WOPRIORITY><LEADCRAFT>DMLSS_ML</LEADCRAFT><FAILURECODE>DMLSS</FAILURECODE><WORKREQSTAT>MAX_APPR</WORKREQSTAT><STATUSCHANGEDATE>2019-MAY-14</STATUSCHANGEDATE><ACTIONTEXT>MAX_APPR//</ACTIONTEXT><REQUESTDATE>2019-MAY-14 10:38</REQUESTDATE><REQUESTERNAME>TRACI SUMMERS</REQUESTERNAME><REQUESTERPHONE>3-28251705104</REQUESTERPHONE><WORKPERFORMED><ACTEQCOST>400.00</ACTEQCOST><ACTLABCOST>50.99</ACTLABCOST><ACTMATCOST>1005.98</ACTMATCOST><EORCODE>1229185A2019</EORCODE><HOURSSPENT>10.8</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE></WORKPERFORMED><WORKPERFORMED><ACTEQCOST>0.0</ACTEQCOST><ACTLABCOST>300.00</ACTLABCOST><ACTMATCOST>0.0</ACTMATCOST><EORCODE>1229185B2019</EORCODE><HOURSSPENT>5.0</HOURSSPENT><LEADCRAFT>DMLSS_ML</LEADCRAFT><PERFORMEDSERVICE>DSHZWR//DMLSS_ML//MAX_APPR</PERFORMEDSERVICE><PERFSRVDATE></PERFSRVDATE><RPIEINDEXNUM></RPIEINDEXNUM></WORKPERFORMED></WORKREQUEST></ROOT>";
        MaximoDocument document = new MaximoDocument();
        MaximoDocument.DOCINFO docInfo = new MaximoDocument.DOCINFO();
        document.docInfo = docInfo;
        document.workRequest = new MaximoDocument.WORKREQUEST();
        document.workRequest.workReqNum = "123ABCXYZ";
        document.workRequest.rpuid = "1234";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";

        when(xmlUtil.serialize(document, false)).thenReturn(inXml);
        when(xmlValidator.validate(anyString(), anyString())).thenReturn(true);
        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        String result = spy.validateMaximoWorkOrder(document);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    @Test
    public void validateEcatStatusTest() throws IOException{
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "W33DME";
        httpIncomingWrapper.trackingId = "daas-123";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.ECAT;
        httpIncomingWrapper.interfaceTransaction = EInterfaceTransactionType.ECAT_ORDER_RESPONSE.toString();
        httpIncomingWrapper.payload = "<?xml version=\"1.0\" encoding=\"utf-8\"?><DaascEnvelope RemoveEnvelope=\"false\"><DaascRoute><Sender>SC0209</Sender><SenderType>10</SenderType><Receiver>170217061</Receiver><ReceiverType>ZZ</ReceiverType><ApplicationSender>SC0209</ApplicationSender><Document>ECAT</Document></DaascRoute><Payload><XmlInterfaceDocument xmlns=\"JMLFDC\"><DocumentHeader interfaceVersionNumber=\"1.0\"><ContentVersion interfaceName=\"MILSTRIP\" interfaceVersionNumber=\"1.0\" /></DocumentHeader><DocumentContent><MilstripRecords><MilstripRecord><DIC>AE1</DIC><RIC>ECA</RIC><PackCd>EA</PackCd><Quantity>130</Quantity><DocumentNum>W81NWY10215333</DocumentNum><SupplementalAddress>YPF020</SupplementalAddress><SignalCd>A</SignalCd><FundCd>11</FundCd><PriorityCd>13</PriorityCd><StatusCd>BV</StatusCd><PackPriceAmt>16.95</PackPriceAmt><MediaStatusCd>S</MediaStatusCd><TransactionDt>2021-01-22T07:20:11</TransactionDt><EstimatedShipDt>2021-01-27T07:20:11</EstimatedShipDt></MilstripRecord><MilstripRecord><DIC>AE1</DIC><RIC>ECA</RIC><PackCd>EA</PackCd><Quantity>80</Quantity><DocumentNum>W81NWY10215340</DocumentNum><SupplementalAddress>YPF020</SupplementalAddress><SignalCd>A</SignalCd><FundCd>11</FundCd><PriorityCd>13</PriorityCd><StatusCd>BV</StatusCd><PackPriceAmt>9.48</PackPriceAmt><MediaStatusCd>S</MediaStatusCd><TransactionDt>2021-01-22T07:20:11</TransactionDt><EstimatedShipDt>2021-01-27T07:20:11</EstimatedShipDt></MilstripRecord><MilstripRecord><DIC>AE1</DIC><RIC>ECA</RIC><PackCd>EA</PackCd><Quantity>530</Quantity><DocumentNum>W81NWY10215341</DocumentNum><SupplementalAddress>YPF020</SupplementalAddress><SignalCd>A</SignalCd><FundCd>11</FundCd><PriorityCd>13</PriorityCd><StatusCd>BV</StatusCd><PackPriceAmt>9.48</PackPriceAmt><MediaStatusCd>S</MediaStatusCd><TransactionDt>2021-01-22T07:20:11</TransactionDt><EstimatedShipDt>2021-01-27T07:20:11</EstimatedShipDt></MilstripRecord><MilstripRecord><DIC>AE1</DIC><RIC>ECA</RIC><PackCd>EA</PackCd><Quantity>90</Quantity><DocumentNum>W81NWY10215342</DocumentNum><SupplementalAddress>YPF020</SupplementalAddress><SignalCd>A</SignalCd><FundCd>11</FundCd><PriorityCd>13</PriorityCd><StatusCd>BV</StatusCd><PackPriceAmt>8.65</PackPriceAmt><MediaStatusCd>S</MediaStatusCd><TransactionDt>2021-01-22T07:20:11</TransactionDt><EstimatedShipDt>2021-01-27T07:20:11</EstimatedShipDt></MilstripRecord><MilstripRecord><DIC>AE1</DIC><RIC>ECA</RIC><PackCd>EA</PackCd><Quantity>240</Quantity><DocumentNum>W81NWY10215696</DocumentNum><SupplementalAddress>YPF020</SupplementalAddress><SignalCd>A</SignalCd><FundCd>11</FundCd><PriorityCd>13</PriorityCd><StatusCd>BV</StatusCd><PackPriceAmt>9.48</PackPriceAmt><MediaStatusCd>S</MediaStatusCd><TransactionDt>2021-01-22T07:20:11</TransactionDt><EstimatedShipDt>2021-01-27T07:20:11</EstimatedShipDt></MilstripRecord></MilstripRecords></DocumentContent></XmlInterfaceDocument></Payload></DaascEnvelope>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        OrderRequest orderRequest = this.getOrderRequest(httpIncomingWrapper.payload);
        OrderRequest.Payload.XmlInterfaceDocument orderStatus = orderRequest.payload.xmlInterfaceDocument;
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();
        eGLN.entityIdentifier = "W36N0P";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";

        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(entityGlobalLocationNumberManager.getEntityGlobalLocationNumberByGln("170217061")).thenReturn(eGLN);
        when(xmlUtil.deserialize(httpIncomingWrapper.payload, OrderRequest.class, true)).thenReturn(orderRequest);
        when(xmlUtil.serialize(orderStatus, true)).thenReturn("");

        String result = spy.validateEcatStatus(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    private OrderRequest getOrderRequest(String xmlString) {
        OrderRequest.Payload.XmlInterfaceDocument orderStatus;
        OrderRequest orderRequest;
        XmlUtil xUtil = new XmlUtil();

        try {
            orderRequest = xUtil.deserialize(xmlString, OrderRequest.class, true);
            orderStatus = orderRequest.payload.xmlInterfaceDocument;
        } catch (IOException e) {
            orderRequest = orderRequestFactory.createOrderRequest();
            orderRequest.payload = orderRequestFactory.createPayload();
            orderRequest.payload.xmlInterfaceDocument = orderRequestFactory.createXmlInterfaceDocument();
        }

        String xml1 = "<PurchaseOrderDocument>\n   <PurchaseOrderHeader>\n" +
                "      <SUID/>\n" +
                "      <BlockNumber/>\n" +
                "   </PurchaseOrderHeader>\n" +
                "   <PurchaseOrderDetail>\n" +
                "      <DocumentNumber/>\n" +
                "      <DocumentType/>\n" +
                "      <ChangeIndicator/>\n" +
                "      <Plant/>\n" +
                "      <Vendor/>\n" +
                "      <PIIN/>\n" +
                "      <SPIIN/>\n" +
                "      <ProductCatalogNumber/>\n" +
                "      <Description/>\n" +
                "      <Quantity/>\n" +
                "      <UnitOfMeasure/>\n" +
                "      <UnitPrice/>\n" +
                "      <RequestedDeliveryDate/>\n" +
                "      <CostElementCode/>\n" +
                "      <PeriodOfAvailability/>\n" +
                "      <WBSElement/>\n" +
                "      <CostCenterIdentifier/>\n" +
                "      <Fund/>\n" +
                "      <FunctionalArea/>\n" +
                "      <FederalSupplyClass/>\n" +
                "      <Manufacturer/>\n" +
                "      <ManufacturerCatalogNumber/>\n" +
                "      <VendorItemNumber/>\n" +
                "      <TradingPartnerIndicatorCode/>\n" +
                "      <FederalIndicator/>\n" +
                "      <DepartmentRegularCode/>\n" +
                "      <MainAccountCode/>\n" +
                "      <BudgetActivityIdentifier/>\n" +
                "      <BudgetSubActivityIdentifier/>\n" +
                "      <BudgetLineItemIdentifier/>\n" +
                "      <MajorAcquisitionCode/>\n" +
                "      <AssetTypeCode/>\n" +
                "      <OUID/>\n" +
                "      <AssetUniqueIdentifier/>\n" +
                "      <ProgramCode/>\n" +
                "      <LineOfBusinessCode/>\n" +
                "      <ContingencyCode/>\n" +
                "      <CustodialIndicator/>\n" +
                "      <EntityIndicator/>\n" +
                "      <ForeignCurrencyCode/>\n" +
                "      <FundingCenterIdentifier/>\n" +
                "      <CountryCode/>\n" +
                "      <DebitCreditIndicator/>\n" +
                "   </PurchaseOrderDetail>\n" +
                "</PurchaseOrderDocument>";

        return orderRequest;
    }

    @Test
    public void validateDmlssStatusTest() throws IOException {
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "";
        httpIncomingWrapper.trackingId = "118440328-xml-status.xml";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.REACHBACK;
        httpIncomingWrapper.interfaceTransaction = "";
        httpIncomingWrapper.payload = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"no\"?><DaascEnvelope><DaascRoute><Sender>118440328</Sender><SenderType>01</SenderType><Receiver>RUQAAEC</Receiver><ReceiverType>ZZ</ReceiverType><ApplicationSender>118440328</ApplicationSender><Document>AFRB</Document></DaascRoute><Payload><XmlInterfaceDocument xmlns=\"JMLFDC\"><DocumentHeader interfaceVersionNumber=\"1.0\"><ContentVersion interfaceName=\"MILSTRIP\" interfaceVersionNumber=\"1.0\"/></DocumentHeader><DocumentContent><MilstripRecords><MilstripRecord><DIC>AE1</DIC><RIC>EA1</RIC><MediaStatusCd>S</MediaStatusCd><ProductItemNum>00555901858</ProductItemNum><PackCd>EA</PackCd><Quantity>2</Quantity><DocumentNum>36511520474247</DocumentNum><SupplementalAddress>YPH505</SupplementalAddress><SignalCd>A</SignalCd><FundCd>21</FundCd><PriorityCd>13</PriorityCd><TransactionDt>2022-02-16T16:44:49</TransactionDt><StatusCd>BD</StatusCd><EstimatedShipDt>2022-03-18T16:44:49</EstimatedShipDt></MilstripRecord></MilstripRecords></DocumentContent></XmlInterfaceDocument></Payload></DaascEnvelope>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        OrderRequest orderRequest = this.getOrderRequest(httpIncomingWrapper.payload);
        OrderRequest.Payload.XmlInterfaceDocument orderStatus = orderRequest.payload.xmlInterfaceDocument;
        EntityGlobalLocationNumber eGLN = new EntityGlobalLocationNumber();
        eGLN.entityIdentifier = "365115";
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";

        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        when(xmlUtil.deserialize(httpIncomingWrapper.payload, OrderRequest.class, true)).thenReturn(orderRequest);
        when(xmlUtil.serialize(orderStatus, true)).thenReturn("");

        String result = spy.validateDmlssStatus(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    @Test
    public void validateGfebs2064Test() {
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "W33DME";
        httpIncomingWrapper.trackingId = "daas-123";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.GFEBS;
        httpIncomingWrapper.interfaceTransaction = EInterfaceTransactionType.GFEBS_2064.toString();
        httpIncomingWrapper.payload = "<?xml version=\"1.0\"?>\n" +
                "<CostAllocationDocument>\n" +
                "\t<CostAllocationHeader>\n" +
                "\t\t<SUID>W45MXE</SUID>\n" +
                "\t\t<FileDate>2021-04-20T01:02:01</FileDate>\n" +
                "\t\t<DocumentCount>5</DocumentCount>\n" +
                "\t\t<BlockNumber>B370</BlockNumber>\n" +
                "\t\t<CorrectionCode>000</CorrectionCode>\n" +
                "\t</CostAllocationHeader>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP400411095492</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>2925</Amount>\n" +
                "\t\t<DebitCreditIndicator>C</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006465</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement>S.0077780.2.2.9999</WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP400411095492</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>2925</Amount>\n" +
                "\t\t<DebitCreditIndicator>D</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006434</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement></WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP203011025638</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>291.7</Amount>\n" +
                "\t\t<DebitCreditIndicator>C</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006465</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement>S.0077780.2.2.9999</WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP203011025638</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>291.7</Amount>\n" +
                "\t\t<DebitCreditIndicator>D</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006401</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement></WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<OUID>W2DNAA</OUID>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP105611034310</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>1340</Amount>\n" +
                "\t\t<DebitCreditIndicator>C</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006465</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement>S.0077780.2.2.9999</WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP105611034310</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>1340</Amount>\n" +
                "\t\t<DebitCreditIndicator>D</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006333</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement></WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<OUID>W2DNAA</OUID>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP700711034737</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>120.5</Amount>\n" +
                "\t\t<DebitCreditIndicator>C</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006465</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement>S.0077780.2.2.9999</WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP700711034737</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>120.5</Amount>\n" +
                "\t\t<DebitCreditIndicator>D</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006393</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement>S.0078532.11.1.1.4.1</WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP401811035070</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>919.16</Amount>\n" +
                "\t\t<DebitCreditIndicator>C</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006465</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement>S.0077780.2.2.9999</WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "\t<CostAllocationDetail>\n" +
                "\t\t<DocumentNumber>YP401811035070</DocumentNumber>\n" +
                "\t\t<SOSTypeCode>LOG</SOSTypeCode>\n" +
                "\t\t<Amount>919.16</Amount>\n" +
                "\t\t<DebitCreditIndicator>D</DebitCreditIndicator>\n" +
                "\t\t<CostCenterIdentifier>10006493</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<WBSElement>S.0077306.493.04</WBSElement>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<FundTypeCode>01</FundTypeCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t</CostAllocationDetail>\n" +
                "</CostAllocationDocument>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        CostAllocationFactory costAllocationFactory = new CostAllocationFactory();
        CostAllocationDocument costAllocationDocument = costAllocationFactory.createCostAllocationDocumentType();
        costAllocationDocument.costAllocationHeader = costAllocationFactory.createCostAllocationHeaderType();
        CostAllocationDetailType costAllocationDetailType = costAllocationFactory.createCostAllocationDetailType();
        costAllocationDocument.costAllocationDetail = new ArrayList<>();
        costAllocationDocument.costAllocationDetail.add(costAllocationDetailType);

        try {
            when(xmlUtil.deserialize(httpIncomingWrapper.payload, CostAllocationDocument.class, true)).thenReturn(costAllocationDocument);
        } catch (IOException ioe) {
            //
        }

        String result = spy.validateGFEBSDocument(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    @Test
    public void validateGfebs2090Test() {
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "W33DME";
        httpIncomingWrapper.trackingId = "daas-123";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.GFEBS;
        httpIncomingWrapper.interfaceTransaction = EInterfaceTransactionType.GFEBS_2090.toString();
        httpIncomingWrapper.payload = "<?xml version=\"1.0\"?>\n" +
                "<PurchaseRequisitionDocument>\n" +
                "  <PurchaseRequisitionHeader>\n" +
                "    <SUID>W45MXE</SUID>\n" +
                "    <BlockNumber>C11</BlockNumber>\n" +
                "    <DocumentType>P2</DocumentType>\n" +
                "  </PurchaseRequisitionHeader>\n" +
                "  <PurchaseRequisitionDetail>\n" +
                "    <DocumentNumber>W81NTE10835253</DocumentNumber>\n" +
                "    <ContractingDODAAC>W81K00</ContractingDODAAC>\n" +
                "    <RequesterDODAAC>W81NTE</RequesterDODAAC>\n" +
                "    <ChangeIndicator>D</ChangeIndicator>\n" +
                "    <Plant>SAMH</Plant>\n" +
                "    <ProductCatalogNumber>654001C721819</ProductCatalogNumber>\n" +
                "    <Description>3D OPTICAL COHERENCE TOMOGRAPHY-1 MAESTR</Description>\n" +
                "    <Quantity>0</Quantity>\n" +
                "    <UnitOfMeasure>EA</UnitOfMeasure>\n" +
                "    <UnitPrice>99588</UnitPrice>\n" +
                "    <RequestedDeliveryDate>2021-04-27T09:45:17</RequestedDeliveryDate>\n" +
                "    <PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "    <WBSElement>S.0077306.1.3100.6381</WBSElement>\n" +
                "    <CostCenterIdentifier>10006381</CostCenterIdentifier>\n" +
                "    <Fund>0130AS1D21</Fund>\n" +
                "    <FunctionalArea>101000807700</FunctionalArea>\n" +
                "    <Manufacturer>TOPCON</Manufacturer>\n" +
                "    <ManufacturerPartNumber>39042KD</ManufacturerPartNumber>\n" +
                "    <VendorPartNumber>39042KD</VendorPartNumber>\n" +
                "    <PointOfContact>BLAND, JAMES W.</PointOfContact>\n" +
                "    <PointOfContactPhone>210-916-0049/ssg</PointOfContactPhone>\n" +
                "    <PrimarySupplySource>LOMBART INSTRUMENT</PrimarySupplySource>\n" +
                "    <OUID>W2DNAA</OUID>\n" +
                "    <RequesterUnitIdentityCode>W2DNAA</RequesterUnitIdentityCode>\n" +
                "    <ExtendedDescription>3D OPTICAL COHERENCE TOMOGRAPHY-1 MAESTRO</ExtendedDescription>\n" +
                "    <LineItemNumber>1</LineItemNumber>\n" +
                "    <NAICSCode>423450</NAICSCode>\n" +
                "    <PriorityCode>13</PriorityCode>\n" +
                "    <FederalSupplyClass>6540</FederalSupplyClass>\n" +
                "    <ItemIdentificationNumber>654001C721819</ItemIdentificationNumber>\n" +
                "    <AgencyAccountingIdentifierCode>021001</AgencyAccountingIdentifierCode>\n" +
                "    <FederalIndicator>N</FederalIndicator>\n" +
                "    <DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "    <MainAccountCode>0130</MainAccountCode>\n" +
                "    <AgencyDisbursingIdentifier>8522</AgencyDisbursingIdentifier>\n" +
                "    <CostElementCode>6100.310J</CostElementCode>\n" +
                "    <TransactionAmount>0</TransactionAmount>\n" +
                "  </PurchaseRequisitionDetail>\n" +
                "</PurchaseRequisitionDocument>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        PurchaseRequisitionFactory purchaseRequisitionFactory = new PurchaseRequisitionFactory();
        PurchaseRequisitionDocument purchaseRequisitionDocument = purchaseRequisitionFactory.createPurchaseRequisitionDocument();
        purchaseRequisitionDocument.purchaseRequisitionHeader = purchaseRequisitionFactory.createPurchaseRequisitionHeaderType();
        PurchaseRequisitionDetailType purchaseRequisitionDetailType = purchaseRequisitionFactory.createPurchaseRequisitionDetailType();
        purchaseRequisitionDocument.purchaseRequisitionDetail = new ArrayList<>();
        purchaseRequisitionDocument.purchaseRequisitionDetail.add(purchaseRequisitionDetailType);

        try {
            when(xmlUtil.deserialize(httpIncomingWrapper.payload, PurchaseRequisitionDocument.class, true)).thenReturn(purchaseRequisitionDocument);
        } catch (IOException ioe) {
            //
        }

        String result = spy.validateGFEBSDocument(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    @Test
    public void validateGfebs2091Test() {
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "W45MXE";
        httpIncomingWrapper.trackingId = "daas-123";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.GFEBS;
        httpIncomingWrapper.interfaceTransaction = EInterfaceTransactionType.GFEBS_2091.toString();
        httpIncomingWrapper.payload = "<?xml version=\"1.0\"?>\n" +
                "<PurchaseOrderDocument>\n" +
                "\t<PurchaseOrderHeader>\n" +
                "\t\t<SUID>W45MXE</SUID>\n" +
                "\t\t<BlockNumber>A653</BlockNumber>\n" +
                "\t</PurchaseOrderHeader>\n" +
                "\t<PurchaseOrderDetail>\n" +
                "\t\t<DocumentNumber>W81NWY11105141</DocumentNumber>\n" +
                "\t\t<DocumentType>P4</DocumentType>\n" +
                "\t\t<CategoryCode>B</CategoryCode>\n" +
                "\t\t<ChangeIndicator>A</ChangeIndicator>\n" +
                "\t\t<Plant>SAMH</Plant>\n" +
                "\t\t<Vendor>DODSC0A12</Vendor>\n" +
                "\t\t<ProductCatalogNumber>410S</ProductCatalogNumber>\n" +
                "\t\t<Description>10ML PURPLE ORAL SYRINGE</Description>\n" +
                "\t\t<Quantity>1</Quantity>\n" +
                "\t\t<UnitOfMeasure>AU</UnitOfMeasure>\n" +
                "\t\t<UnitPrice>157.88</UnitPrice>\n" +
                "\t\t<RequestedDeliveryDate>2021-05-04T02:00:12</RequestedDeliveryDate>\n" +
                "\t\t<CostElementCode>6100.260R</CostElementCode>\n" +
                "\t\t<PeriodOfAvailability>20212021</PeriodOfAvailability>\n" +
                "\t\t<WBSElement></WBSElement>\n" +
                "\t\t<CostCenterIdentifier>10006383</CostCenterIdentifier>\n" +
                "\t\t<Fund>0130AS1D21</Fund>\n" +
                "\t\t<FunctionalArea>101000807700</FunctionalArea>\n" +
                "\t\t<Manufacturer>CARDINAL HEALTH</Manufacturer>\n" +
                "\t\t<ManufacturerCatalogNumber>410S</ManufacturerCatalogNumber>\n" +
                "\t\t<VendorItemNumber>071500410S</VendorItemNumber>\n" +
                "\t\t<TradingPartnerIndicatorCode>098</TradingPartnerIndicatorCode>\n" +
                "\t\t<FederalIndicator>F</FederalIndicator>\n" +
                "\t\t<DepartmentRegularCode>097</DepartmentRegularCode>\n" +
                "\t\t<MainAccountCode>0130</MainAccountCode>\n" +
                "\t\t<EntityIndicator>E</EntityIndicator>\n" +
                "\t\t<FundingCenterIdentifier>AHOD1</FundingCenterIdentifier>\n" +
                "\t\t<DebitCreditIndicator>C</DebitCreditIndicator>\n" +
                "\t</PurchaseOrderDetail>\n" +
                "</PurchaseOrderDocument>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        PurchaseOrderFactory purchaseOrderFactory = new PurchaseOrderFactory();
        PurchaseOrderDocument purchaseOrderDocument = purchaseOrderFactory.createPurchaseOrderDocumentType();
        purchaseOrderDocument.purchaseOrderHeader = purchaseOrderFactory.createPurchaseOrderHeaderType();
        PurchaseOrderDetailType purchaseOrderDetail = purchaseOrderFactory.createPurchaseOrderDetailType();
        purchaseOrderDocument.purchaseOrderDetail = new ArrayList<>();
        purchaseOrderDocument.purchaseOrderDetail.add(purchaseOrderDetail);

        try {
            when(xmlUtil.deserialize(httpIncomingWrapper.payload, PurchaseOrderDocument.class, true)).thenReturn(purchaseOrderDocument);
        } catch (IOException ioe) {
            //
        }

        String result = spy.validateGFEBSDocument(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    @Test
    public void validateGfebs2128Test() {
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "W33DME";
        httpIncomingWrapper.trackingId = "daas-123";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.GFEBS;
        httpIncomingWrapper.interfaceTransaction = EInterfaceTransactionType.GFEBS_2128.toString();
        httpIncomingWrapper.payload = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<ns1:Obligations xmlns:ns1=\"urn:gfebs.army.mil:SC-INT-2128_Obligations\"><ObligationDocument><ObligationHeader><PIIN>W81K0020P0216</PIIN><ContractingDodaac>K00</ContractingDodaac><CAGE>35KQ2</CAGE><DUNS>166569850</DUNS><DUNS4></DUNS4><BPN></BPN><FederalIndicator>N</FederalIndicator><Organization>GEO-MED, LLC</Organization><SystemId>W45MXE</SystemId><PayOffice>HQ0490</PayOffice></ObligationHeader><ObligationDetails><DocumentNumber>W81NTE01834269</DocumentNumber><LineItemNumber>0001</LineItemNumber><Quantity>2</Quantity><UnitCost>26250.00</UnitCost><ACRN>AA</ACRN><DeliveryDate>2020-10-20</DeliveryDate><UnitOfMeasure>EA</UnitOfMeasure><VendorPartNumber>                                 VSPEPU1</VendorPartNumber><ChangeTypeIndicator>N</ChangeTypeIndicator></ObligationDetails><ObligationDetails><DocumentNumber>W81NWY01834270</DocumentNumber><LineItemNumber>0002</LineItemNumber><Quantity>1</Quantity><UnitCost>8925.00</UnitCost><ACRN>AA</ACRN><DeliveryDate>2020-10-20</DeliveryDate><UnitOfMeasure>EA</UnitOfMeasure><VendorPartNumber>                               KT5400170</VendorPartNumber><ChangeTypeIndicator>N</ChangeTypeIndicator></ObligationDetails><ObligationDetails><DocumentNumber>W81NWY01834271</DocumentNumber><LineItemNumber>0003</LineItemNumber><Quantity>1</Quantity><UnitCost>23100.00</UnitCost><ACRN>AA</ACRN><DeliveryDate>2020-10-20</DeliveryDate><UnitOfMeasure>EA</UnitOfMeasure><VendorPartNumber>                                C3REPLAY</VendorPartNumber><ChangeTypeIndicator>N</ChangeTypeIndicator></ObligationDetails></ObligationDocument></ns1:Obligations>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        ObligationFactory obligationFactory = new ObligationFactory();
        ObligationDocumentType obligationDocumentType = obligationFactory.createObligationDocumentType();
        ObligationDocument obligationDocument = obligationFactory.createObligationDocument();
        obligationDocument.obligationHeader = obligationFactory.createObligationHeader();
        ObligationDetail obligationDetail = obligationFactory.createObligationDetail();
        obligationDocument.obligationDetails = new ArrayList<>();
        obligationDocument.obligationDetails.add(obligationDetail);
        obligationDocumentType.obligationDocument = obligationDocument;
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";

        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        try {
            when(xmlUtil.deserialize(httpIncomingWrapper.payload, ObligationDocumentType.class, true)).thenReturn(obligationDocumentType);
        } catch (IOException ioe) {
            //
        }

        String result = spy.validateGFEBSDocument(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    @Test
    public void validateGfebs2494Test() {
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "W33DME";
        httpIncomingWrapper.trackingId = "daas-123";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.GFEBS;
        httpIncomingWrapper.interfaceTransaction = EInterfaceTransactionType.GFEBS_2494.toString();
        httpIncomingWrapper.payload = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<ns0:DMLSSWBSElements xmlns:ns0=\"urn:gfebs.army.mil:PPE_PS-INT-2494_DMLSSWBSElements\"><WBSElements><Header><ns0:SourceSystemID>GFEBS</ns0:SourceSystemID><SystemDateTime>2021-04-20T21:40:53</SystemDateTime><ns0:RecordCount>1</ns0:RecordCount></Header><ResponsibleCostCenter><Header><ns0:SourceSystemID>GFEBS</ns0:SourceSystemID><SystemDateTime>2021-04-20T21:40:53</SystemDateTime><ns0:ResponsibleCostCenter>10006521</ns0:ResponsibleCostCenter><ns0:RecordCount>2</ns0:RecordCount></Header><Detail><ns0:WBSElement>S.0077306.1.3100.6521.1</ns0:WBSElement><ns0:ShortDescription>DENTAC IT (Y05HIT)</ns0:ShortDescription><ns0:Fund>0130AS1D21</ns0:Fund><ns0:FundsCenter>AHOD1</ns0:FundsCenter><ns0:FunctionalArea>101000807715</ns0:FunctionalArea><ns0:FundedProgram>ARMY</ns0:FundedProgram><ns0:SystemStatus>Released</ns0:SystemStatus><ns0:UserStatus>Funded</ns0:UserStatus><ns0:AvailableBudget>   616032469.83</ns0:AvailableBudget><ns0:ResponsibleCostCenter>10006521</ns0:ResponsibleCostCenter><ns0:FundedProgramType>GENR</ns0:FundedProgramType><ns0:RequestingCostCenterNonOUID>W3ZTAA</ns0:RequestingCostCenterNonOUID><ns0:RequestingCostCenter>10006521</ns0:RequestingCostCenter><ns0:ReqCostCenterDescription>DENTAC IT (Y05HIT)</ns0:ReqCostCenterDescription><ns0:ReqCostCenterName3>74II0340</ns0:ReqCostCenterName3><ns0:ReqCostCenterName4>74</ns0:ReqCostCenterName4><ns0:ReqCostCenterPostalCode>78234</ns0:ReqCostCenterPostalCode></Detail><Detail><ns0:WBSElement>S.0077306.1.3100.6521.2</ns0:WBSElement><ns0:ShortDescription>DENTAC HQ (YMEHSD)</ns0:ShortDescription><ns0:Fund>0130AS1D21</ns0:Fund><ns0:FundsCenter>AHOD1</ns0:FundsCenter><ns0:FunctionalArea>101000807715</ns0:FunctionalArea><ns0:FundedProgram>ARMY</ns0:FundedProgram><ns0:SystemStatus>Released</ns0:SystemStatus><ns0:UserStatus>Funded</ns0:UserStatus><ns0:AvailableBudget>   616032469.83</ns0:AvailableBudget><ns0:ResponsibleCostCenter>10006521</ns0:ResponsibleCostCenter><ns0:FundedProgramType>GENR</ns0:FundedProgramType><ns0:RequestingCostCenterNonOUID>W3ZTAA</ns0:RequestingCostCenterNonOUID><ns0:RequestingCostCenter>10006521</ns0:RequestingCostCenter><ns0:ReqCostCenterDescription>DENTAC HQ (YMEHSD)</ns0:ReqCostCenterDescription><ns0:ReqCostCenterName3>74II0340</ns0:ReqCostCenterName3><ns0:ReqCostCenterName4>74</ns0:ReqCostCenterName4><ns0:ReqCostCenterPostalCode>78234</ns0:ReqCostCenterPostalCode></Detail></ResponsibleCostCenter></WBSElements></ns0:DMLSSWBSElements>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        FundingSourceFactory fundingSourceFactory = new FundingSourceFactory();
        FundingSourceDocument fundingSourceDocument = fundingSourceFactory.createFundingSourceDocument();
        fundingSourceDocument.wbsElements = new ArrayList<>();
        FundingSourceWbsElement fundingSourceWbsElement = fundingSourceFactory.createFundingSourceWbsElement();
        fundingSourceWbsElement.header = fundingSourceFactory.createWbsElementHeader();
        fundingSourceWbsElement.responsibleCostCenter = new ArrayList<>();
        ResponsibleCostCenter responsibleCostCenter = fundingSourceFactory.createResponsibleCostCenter();
        responsibleCostCenter.header = fundingSourceFactory.createResponsibleCostCenterHeader();
        responsibleCostCenter.detail = new ArrayList<>();
        ResponsibleCostCenterDetail responsibleCostCenterDetail = fundingSourceFactory.createResponsibleCostCenterDetail();
        responsibleCostCenter.detail.add(responsibleCostCenterDetail);
        fundingSourceWbsElement.responsibleCostCenter.add(responsibleCostCenter);
        fundingSourceDocument.wbsElements.add(fundingSourceWbsElement);
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";

        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);
        try {
            when(xmlUtil.deserialize(httpIncomingWrapper.payload, FundingSourceDocument.class, true)).thenCallRealMethod();    //.thenReturn(fundingSourceDocument);
        } catch (IOException ioe) {
            //
        }

        String result = spy.validateGFEBSDocument(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    @Test
    public void validateGfebs2503Test() {
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "W33DME";
        httpIncomingWrapper.trackingId = "daas-123";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.GFEBS;
        httpIncomingWrapper.interfaceTransaction = EInterfaceTransactionType.GFEBS_2503.toString();
        httpIncomingWrapper.payload = "<?xml version=\"1.0\"?>\n" +
                "<AssetMasterDocument>\n" +
                "  <AssetMasterHeader>\n" +
                "    <SUID>W45MXE</SUID>\n" +
                "    <FileDateTime>2021-04-13T12:00:00</FileDateTime>\n" +
                "    <DocumentCount>1</DocumentCount>\n" +
                "  </AssetMasterHeader>\n" +
                "  <AssetMasterDetail>\n" +
                "    <TransactionCode>CTE</TransactionCode>\n" +
                "    <TransactionDate>2021-04-13</TransactionDate>\n" +
                "    <StandardReferenceNumber>W81NTE11039007</StandardReferenceNumber>\n" +
                "    <TransactionReasonTypeCode>CTX</TransactionReasonTypeCode>\n" +
                "    <ProcessIndicator>I</ProcessIndicator>\n" +
                "    <OrgIdEcn>052032W45MXE</OrgIdEcn>\n" +
                "    <SerialNumber>CART 5007</SerialNumber>\n" +
                "    <ItemID>691001C720011</ItemID>\n" +
                "    <UIC>W2DNAA</UIC>\n" +
                "    <OUID>W2DNAA</OUID>\n" +
                "    <IUID>LDW45MXEACCUTOUCHCART5007</IUID>\n" +
                "    <DODAAC>W81NTE</DODAAC>\n" +
                "    <CAGECode>1CBR7</CAGECode>\n" +
                "    <DeviceText>SIMULATOR ENDOSCOPE</DeviceText>\n" +
                "    <AcquisitionDate>2007-09-18</AcquisitionDate>\n" +
                "    <AcquisitionCost>116127</AcquisitionCost>\n" +
                "    <UsefulLife>5</UsefulLife>\n" +
                "    <CustodialIndicator>Y</CustodialIndicator>\n" +
                "    <EntityIndicator>N</EntityIndicator>\n" +
                "    <OldCostCenterIdentifier>10006532</OldCostCenterIdentifier>\n" +
                "    <CostCenterIdentifier>10006462</CostCenterIdentifier>\n" +
                "    <OwnershipCode>1</OwnershipCode>\n" +
                "    <FederalSupplyClass>FSC6910</FederalSupplyClass>\n" +
                "    <LongDescription>SIMULATOR, ENDOSCOPE</LongDescription>\n" +
                "  </AssetMasterDetail>\n" +
                "</AssetMasterDocument>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        AssetMasterFactory assetMasterFactory = new AssetMasterFactory();
        AssetMasterDocument assetMasterDocument = assetMasterFactory.createAssetMasterDocumentType();
        assetMasterDocument.assetMasterHeader = assetMasterFactory.createAssetMasterHeaderType();
        AssetMasterDetailType assetMasterDetail = assetMasterFactory.createAssetMasterDetailType();
        assetMasterDocument.assetMasterDetail = new ArrayList<>();
        assetMasterDocument.assetMasterDetail.add(assetMasterDetail);

        try {
            when(xmlUtil.deserialize(httpIncomingWrapper.payload, AssetMasterDocument.class, true)).thenReturn(assetMasterDocument);
        } catch (IOException ioe) {
            //
        }

        String result = spy.validateGFEBSDocument(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    @Test
    public void validateGfebs4008Test() {
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "W33DME";
        httpIncomingWrapper.trackingId = "daas-123";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.GFEBS;
        httpIncomingWrapper.interfaceTransaction = EInterfaceTransactionType.GFEBS_4008.toString();
        httpIncomingWrapper.payload = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<AcknowledgementDocument>\n" +
                "\t<AcknowledgementHeader>\n" +
                "\t\t<SUID>W45MXE</SUID>\n" +
                "\t\t<BlockNumber>A655</BlockNumber>\n" +
                "\t</AcknowledgementHeader>\n" +
                "\t<AcknowledgementDetail>\n" +
                "\t\t<ErrorTypeCode>Successful</ErrorTypeCode>\n" +
                "\t\t<StandardReferenceNumber>W81NWY11105963</StandardReferenceNumber>\n" +
                "\t\t<ErrorCondition>SUCCESS</ErrorCondition>\n" +
                "\t\t<ErrorDetail>DMLSS Prime PO created under the number 4594799605</ErrorDetail>\n" +
                "\t</AcknowledgementDetail>\n" +
                "\t<AcknowledgementDetail>\n" +
                "\t\t<ErrorTypeCode>Successful</ErrorTypeCode>\n" +
                "\t\t<StandardReferenceNumber>W81NWY11105963</StandardReferenceNumber>\n" +
                "\t\t<ErrorCondition>SUCCESS</ErrorCondition>\n" +
                "\t\t<ErrorDetail>Active availability control (Funds Management):</ErrorDetail>\n" +
                "\t</AcknowledgementDetail>\n" +
                "</AcknowledgementDocument>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        AcknowledgementFactory acknowledgementFactory = new AcknowledgementFactory();
        AcknowledgementDocument acknowledgementDocument = acknowledgementFactory.createAcknowledgementDocument();
        acknowledgementDocument.acknowledgementHeader = acknowledgementFactory.createAcknowledgementHeader();
        AcknowledgementDetail acknowledgementDetail = acknowledgementFactory.createAcknowledgementDetail();
        acknowledgementDocument.acknowledgementDetail = new ArrayList<>();
        acknowledgementDocument.acknowledgementDetail.add(acknowledgementDetail);
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";

        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        try {
            when(xmlUtil.deserialize(httpIncomingWrapper.payload, AcknowledgementDocument.class, true)).thenReturn(acknowledgementDocument);
        } catch (IOException ioe) {
            //
        }

        String result = spy.validateGFEBSDocument(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }

    @Test
    public void validateGfebs4011Test() {
        HttpIncomingWrapper httpIncomingWrapper = new HttpIncomingWrapper();
        httpIncomingWrapper.siteId = "W33DME";
        httpIncomingWrapper.trackingId = "daas-123";
        httpIncomingWrapper.interfaceType = EInterfaceType.XML;
        httpIncomingWrapper.interfaceSystem = EInterfaceSystemType.GFEBS;
        httpIncomingWrapper.interfaceTransaction = EInterfaceTransactionType.GFEBS_4011.toString();
        httpIncomingWrapper.payload = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n" +
                "<AcknowledgementDocument>\n" +
                "\t<AcknowledgementHeader>\n" +
                "\t\t<SUID>W45MXE</SUID>\n" +
                "\t\t<BlockNumber>A655</BlockNumber>\n" +
                "\t</AcknowledgementHeader>\n" +
                "\t<AcknowledgementDetail>\n" +
                "\t\t<ErrorTypeCode>Successful</ErrorTypeCode>\n" +
                "\t\t<StandardReferenceNumber>W81NWY11105963</StandardReferenceNumber>\n" +
                "\t\t<ErrorCondition>SUCCESS</ErrorCondition>\n" +
                "\t\t<ErrorDetail>DMLSS Prime PO created under the number 4594799605</ErrorDetail>\n" +
                "\t</AcknowledgementDetail>\n" +
                "\t<AcknowledgementDetail>\n" +
                "\t\t<ErrorTypeCode>Successful</ErrorTypeCode>\n" +
                "\t\t<StandardReferenceNumber>W81NWY11105963</StandardReferenceNumber>\n" +
                "\t\t<ErrorCondition>SUCCESS</ErrorCondition>\n" +
                "\t\t<ErrorDetail>Active availability control (Funds Management):</ErrorDetail>\n" +
                "\t</AcknowledgementDetail>\n" +
                "</AcknowledgementDocument>";
        httpIncomingWrapper.nodeId = "58d05815df121dce611af948";
        AcknowledgementFactory acknowledgementFactory = new AcknowledgementFactory();
        AcknowledgementDocument acknowledgementDocument = acknowledgementFactory.createAcknowledgementDocument();
        acknowledgementDocument.acknowledgementHeader = acknowledgementFactory.createAcknowledgementHeader();
        AcknowledgementDetail acknowledgementDetail = acknowledgementFactory.createAcknowledgementDetail();
        acknowledgementDocument.acknowledgementDetail = new ArrayList<>();
        acknowledgementDocument.acknowledgementDetail.add(acknowledgementDetail);
        CurrentUserBtRef currentUserBtRef = new CurrentUserBtRef();
        currentUserBtRef.pkiDn = "xxxxxxxxx";

        when(requestData.hasCurrentUserRef()).thenReturn(true);
        when(requestData.getCurrentUserRef()).thenReturn(currentUserBtRef);

        try {
            when(xmlUtil.deserialize(httpIncomingWrapper.payload, AcknowledgementDocument.class, true)).thenReturn(acknowledgementDocument);
        } catch (IOException ioe) {
            //
        }

        String result = spy.validateGFEBSDocument(httpIncomingWrapper);

        Assert.assertTrue(result.toUpperCase().contains("IS VALID"));
    }
}
