package logicole.servers.communications.business;

import logicole.common.datamodels.communications.ProcessCode;
import logicole.common.datamodels.communications.TransmitConstants;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyType;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertySyncWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.RealPropertyWrapper;
import logicole.common.datamodels.communications.transmitproperty.BaseDmlssRestResponse;
import logicole.common.datamodels.communications.transmitproperty.DaasProperties;
import logicole.common.datamodels.communications.transmitproperty.TransmitHeaderField;
import logicole.common.datamodels.communications.transmitproperty.TransmitPropertyRecord;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.dao.TransmitPropertyCommunicationsDao;
import logicole.servers.communications.jsontransformation.JsonTransformationUtil;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.anyMap;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class CommunicationsDataSyncTransmitManagerTest {
    @Mock
    private TransmitPropertyCommunicationsDao transmitPropertyCommunicationsDao;
    @Mock
    private TransmitPropertyRecord transmitPropertyRecord;
    @Mock
    private DmlssHost dmlssHost;
    @Mock
    private JsonTransformationUtil jsonTransformationUtil;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private DateUtil dateUtil;
    @Mock
    private ILogger logger;
    @Mock
    private CommunicationsQueueManager communicationsQueueManager;
    @Mock
    private CommunicationsAdminManager communicationsAdminManager;

    @Spy
    @InjectMocks
    private CommunicationsDataSyncTransmitManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.openMocks(this);

        dmlssHost = new DmlssHost();
        dmlssHost.dodaac = "N68094";
        dmlssHost.ip = "jw8dev285.ad.dmlss.detrick.army.mil";
        dmlssHost.hostname = "jw8dev285";
        dmlssHost.nodeRef = new OrganizationRef();
        dmlssHost.siteCatalogLastSyncTime = DateUtil.getMinValue();
        dmlssHost.set_isDeleted(false);

    }

    @Test
    public void saveTransmitPropertyRecordUpdateTest() {
        TransmitHeaderField dmlssAuthTokenHeaders = new TransmitHeaderField();
        dmlssAuthTokenHeaders.name = "Accept";
        dmlssAuthTokenHeaders.value = "application/json";

        TransmitPropertyRecord transmitPropertyRecord = new TransmitPropertyRecord();
        transmitPropertyRecord.setId("5c3c9655fb3cafbb637acfad");
        transmitPropertyRecord.callMaximumTimeoutSeconds = 900;
        transmitPropertyRecord.connectionTimeoutSeconds = 300;
        transmitPropertyRecord.daasProperties = new DaasProperties();
        transmitPropertyRecord.daasProperties.urlPattern = "https://<ip>/msg_data/certsubmit?channel=<account>";
        transmitPropertyRecord.daasProperties.primaryIp = "000.000.000.000";
        transmitPropertyRecord.daasProperties.secondaryIp = "000.000.000.000";
        transmitPropertyRecord.daasProperties.interfaceEnabled = true;
        transmitPropertyRecord.daasProperties.x12TestIndicator = true;
        transmitPropertyRecord.dmlssAuthTokenHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssAuthTokenHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.dmlssAuthTokenRequestBody = "username=use-dn&password=use-dn&grant_type=password&client_id=DMLES";
        transmitPropertyRecord.dmlssAuthTokenUrlPattern = "https://<ip>/Auth/GetAuthToken";
        transmitPropertyRecord.dmlssRestApiHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssRestApiHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.httpRetries = 3;
        transmitPropertyRecord.maximoUrl = "https://maximo.navfac.navy.mil/meaweb/esqueue/inCustomer/IntCustomerInboundIface";
        transmitPropertyRecord.transportLayerSecurityProtocol = "TLSv1.2";
        transmitPropertyRecord._id = ObjectId.get();
        when(transmitPropertyCommunicationsDao.update(transmitPropertyRecord)).thenReturn(transmitPropertyRecord);

        transmitPropertyRecord = spy.saveTransmitPropertyRecord(transmitPropertyRecord);
        Assert.assertTrue(transmitPropertyRecord != null);

        verify(transmitPropertyCommunicationsDao).update(transmitPropertyRecord);
    }

    @Test
    public void saveTransmitPropertyRecordInsertTest() {
        TransmitHeaderField dmlssAuthTokenHeaders = new TransmitHeaderField();
        dmlssAuthTokenHeaders.name = "Accept";
        dmlssAuthTokenHeaders.value = "application/json";

        transmitPropertyRecord.callMaximumTimeoutSeconds = 900;
        transmitPropertyRecord.connectionTimeoutSeconds = 300;
        transmitPropertyRecord.daasProperties = new DaasProperties();
        transmitPropertyRecord.daasProperties.urlPattern = "https://<ip>/msg_data/certsubmit?channel=<account>";
        transmitPropertyRecord.daasProperties.primaryIp = "000.000.000.000";
        transmitPropertyRecord.daasProperties.secondaryIp = "000.000.000.000";
        transmitPropertyRecord.daasProperties.interfaceEnabled = true;
        transmitPropertyRecord.daasProperties.x12TestIndicator = true;
        transmitPropertyRecord.dmlssAuthTokenHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssAuthTokenHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.dmlssAuthTokenRequestBody = "username=use-dn&password=use-dn&grant_type=password&client_id=DMLES";
        transmitPropertyRecord.dmlssAuthTokenUrlPattern = "https://<ip>/Auth/GetAuthToken";
        transmitPropertyRecord.dmlssRestApiHeaders = new ArrayList<>();
        transmitPropertyRecord.dmlssRestApiHeaders.add(dmlssAuthTokenHeaders);
        transmitPropertyRecord.httpRetries = 3;
        transmitPropertyRecord.maximoUrl = "https://maximo.navfac.navy.mil/meaweb/esqueue/inCustomer/IntCustomerInboundIface";
        transmitPropertyRecord.transportLayerSecurityProtocol = "TLSv1.2";

        when(transmitPropertyCommunicationsDao.insert(transmitPropertyRecord)).thenReturn(transmitPropertyRecord);
        transmitPropertyRecord = spy.saveTransmitPropertyRecord(transmitPropertyRecord);
        Assert.assertTrue(transmitPropertyRecord != null);

        verify(transmitPropertyCommunicationsDao).insert(transmitPropertyRecord);
    }

    @Test
    public void syncRealPropertyDataTest() throws IOException, ApplicationException {
        logicole.common.datamodels.communications.realpropertywrapper.RealPropertySyncWrapper realPropertySyncWrapper = new RealPropertySyncWrapper();
        realPropertySyncWrapper.dmlssHost = dmlssHost;
        realPropertySyncWrapper.realPropertyWrapper = new RealPropertyWrapper();

        String id = "1";
        realPropertySyncWrapper.realPropertyWrapper.requestId = id;
        realPropertySyncWrapper.realPropertyWrapper.dodaac = "N68094";
        realPropertySyncWrapper.realPropertyWrapper.type = ERealPropertyType.FACILITY;
        realPropertySyncWrapper.realPropertyWrapper.action = ERealPropertyAction.UPDATE;

        realPropertySyncWrapper.realPropertyWrapper.imageDataId = "5aeb07254a15c268cd14a883";
        realPropertySyncWrapper.realPropertyWrapper.translationProcessCodeId = "5aeb07254a15c268cd14a883";
        realPropertySyncWrapper.realPropertyWrapper.payload = "{\"id\":\"5c4f5447bedf3801521668b9\",\"refHash\":0,\"siteDodaac\":\"N66097\",\"number\":\"H200\",\"name\":\"HOSPITAL-CAMP PENDLETON\",\"facilityTypeRef\":{\"id\":\"5c4093bc14e1729a8efe2298\",\"hashValue\":-2118440231,\"name\":\"HOSTPITAL\"},\"yearBuilt\":\"2013-10-17T00:00:00.000Z\",\"conditionCodeRef\":{\"id\":\"5c40928d14e1729a8efe2059\",\"hashValue\":-391171654,\"code\":null,\"name\":\"ADEQUATE\"},\"categoryCodeId\":\"5c40920214e1729a8efe11ca\",\"constructionTypeRef\":{\"id\":\"5c4092b514e1729a8efe20a8\",\"hashValue\":729472264,\"type\":\"PERM\"},\"facilityRpuid\":\"1200448\",\"propertyRecord\":\"240434\",\"originalCost\":398036203,\"plantReplacementValue\":315824203,\"rpaTypeRef\":{\"id\":\"5c4095c514e1729a8efe281c\",\"hashValue\":1294015339,\"code\":\"B\",\"title\":null},\"rpaInterestTypeRef\":{\"id\":\"5c40958614e1729a8efe2787\",\"hashValue\":850510463,\"code\":\"FEE\",\"definition\":null},\"rpaOperationalStatusRef\":{\"id\":\"5883e914280a79fbb2df47a1\",\"hashValue\":-968241984,\"code\":\"ACT \",\"definition\":null},\"rpaUtilizationRate\":100,\"rpaCommandClaimantRef\":{\"id\":\"589a3511f4913afe1ec06b86\",\"hashValue\":491231617,\"code\":\"N00018\",\"description\":null},\"rpaCurrentUseFunctionRef\":{\"id\":\"5c4093f014e1729a8efe22fb\",\"hashValue\":-431663524,\"code\":\"F1\",\"definition\":null},\"rpaPlacedInServiceDate\":\"2013-10-17T00:00:00.000Z\",\"floorsAboveGround\":5,\"floorsBelowGround\":0,\"rpaNeigborhoodName\":\"AREA 20 - MAIN GATE\",\"rpaDescription\":\"HOSPITAL\",\"rpaDesignCategoryId\":\"5c40920214e1729a8efe11ca\",\"rpaHistoricStatusRef\":{\"id\":\"5c40946714e1729a8efe24b4\",\"hashValue\":611052760,\"code\":\"NEV\",\"definition\":null},\"rpaHistoricStatusDate\":\"2013-10-17T00:00:00.000Z\",\"rpaConstructMaterialRef\":{\"id\":\"5c4f59d4bedf380152166bf1\",\"hashValue\":964396452,\"code\":\"NA\",\"description\":null},\"estimatedUsefulQty\":0,\"acquisitionDate\":\"2013-10-17T00:00:00.000Z\",\"rpaSustainabilityRef\":{\"id\":\"5c4095e814e1729a8efe285b\",\"hashValue\":-2056930986,\"code\":\"3\",\"definition\":null},\"adaComplianceRef\":{\"id\":\"5c4091a914e1729a8efe0407\",\"hashValue\":-2105399757,\"code\":\"FULL\",\"description\":null},\"isHandicappedAccessible\":true,\"hasCipPhase\":false,\"financialReportingOrgRef\":{\"id\":\"5c40942414e1729a8efe23ba\",\"hashValue\":481577604,\"name\":null,\"code\":\"55\"},\"acquisitionFundingOrgRef\":{\"id\":\"5c40942414e1729a8efe23b6\",\"hashValue\":481536219,\"name\":null,\"code\":\"53\"},\"replacementFundingOrgRef\":{\"id\":\"5c40942414e1729a8efe23ba\",\"hashValue\":481577604,\"name\":null,\"code\":\"55\"},\"modernFundingOrgRef\":{\"id\":\"5c40942414e1729a8efe23ba\",\"hashValue\":481577604,\"name\":null,\"code\":\"55\"},\"annualOperatingCost\":0,\"acquisitionFundRef\":{\"id\":\"5c40944514e1729a8efe241a\",\"hashValue\":-1135292265,\"name\":null,\"code\":\"0130\"},\"replacementFundRef\":{\"id\":\"5c40944514e1729a8efe241a\",\"hashValue\":-1135292265,\"name\":null,\"code\":\"0130\"},\"modernizationFundRef\":{\"id\":\"5c40944514e1729a8efe241a\",\"hashValue\":-1135292265,\"name\":null,\"code\":\"0130\"},\"isRecordActive\":true,\"facilityAddress\":{\"streetName\":\"\",\"streetNumber\":\"\",\"directionCode\":\"\",\"streetTypeCode\":\"\",\"typeCode\":\"\",\"unitNumber\":\"\",\"addresseeTitleName\":null,\"city\":{\"code\":\"\",\"name\":\"\"},\"state\":{\"code\":\"\",\"name\":\"\"},\"country\":{\"code\":\"\",\"name\":\"\"},\"county\":{\"code\":\"\",\"name\":\"\"},\"locationDirections\":\"\",\"postalCode\":\"\",\"primarySubdivisionCode\":null},\"currentDepreciation\":0,\"totalDepreciation\":0,\"isIncludedInMajorRangeTest\":false,\"acquisitionBasicCost\":0,\"acquisitionCost\":0,\"acquisitionRecordedCost\":0,\"recordTypeRef\":{\"id\":\"5c4095a314e1729a8efe27c8\",\"hashValue\":-493835090,\"code\":\"A\",\"name\":null},\"isEquivalencyReq\":true,\"equivalencyDate\":\"2014-03-17T00:00:00.000Z\",\"isStatementConditionReq\":false,\"statementConditionReqDate\":\"2014-03-17T00:00:00.000Z\",\"latitudeCoordinate\":\"\",\"longitudeCoordinate\":\"\",\"attachments\":[{\"description\":\"30.1MB\",\"fileRef\":null,\"section\":\"Request Information\"},{\"description\":\"91.6MB\",\"fileRef\":null,\"section\":\"Request Information\"},{\"description\":\"0bytes\",\"fileRef\":null,\"section\":\"Equipment Information\"}],\"notes\":[{\"noteId\":\"3333\",\"noteText\":\"note text\",\"section\":\"this is the section\",\"firstName\":\"Steve\",\"lastName\":\"Byers\",\"userId\":\"sByers\",\"dateCreated\":\"2014-03-17T00:00:00.000Z\",\"dateModified\":\"2014-03-17T00:00:00.000Z\"}]}";
        String facilityJson = realPropertySyncWrapper.realPropertyWrapper.payload;
        BaseDmlssRestResponse baseDmlssRestResponse = new BaseDmlssRestResponse();
        baseDmlssRestResponse.message = "something";
        baseDmlssRestResponse.dodaac = "N68094";
        baseDmlssRestResponse.receivedDate = "2019/01/01";
        baseDmlssRestResponse.responseStatus = "ACCEPTED";

        when(dateUtil.getCurrentUTCDate()).thenReturn(new Date());
        doReturn(baseDmlssRestResponse).when(spy).callDmlssRestApi(eq(dmlssHost),
            anyString(),
            eq(facilityJson),
            eq(id),
            anyString(),
            eq(realPropertySyncWrapper.realPropertyWrapper.imageDataId),
            eq(realPropertySyncWrapper.realPropertyWrapper.translationProcessCodeId));

        spy.syncRealPropertyData(realPropertySyncWrapper.realPropertyWrapper, dmlssHost);

        verify(spy)
            .callDmlssRestApi(
                eq(dmlssHost),
                anyString(),
                eq(facilityJson),
                eq(id),
                anyString(),
                eq(realPropertySyncWrapper.realPropertyWrapper.imageDataId),
                eq(realPropertySyncWrapper.realPropertyWrapper.translationProcessCodeId));

        verify(jsonTransformationUtil)
            .transformWithSubstituteDefaultValues(eq(null), anyString(), anyMap());

    }

    @Test
    public void syncRealPropertyDataNoGenerateFailedBaseResponseTest() throws IOException, ApplicationException {
        logicole.common.datamodels.communications.realpropertywrapper.RealPropertySyncWrapper realPropertySyncWrapper = new RealPropertySyncWrapper();
        realPropertySyncWrapper.dmlssHost = dmlssHost;
        realPropertySyncWrapper.realPropertyWrapper = new RealPropertyWrapper();

        String id = "1";
        realPropertySyncWrapper.realPropertyWrapper.requestId = id;
        realPropertySyncWrapper.realPropertyWrapper.dodaac = "N68094";
        realPropertySyncWrapper.realPropertyWrapper.type = ERealPropertyType.FACILITY;
        realPropertySyncWrapper.realPropertyWrapper.action = ERealPropertyAction.UPDATE;
        realPropertySyncWrapper.realPropertyWrapper.payload = "{\"id\":\"5c4f5447bedf3801521668b9\",\"refHash\":0,\"siteDodaac\":\"N66097\",\"number\":\"H200\",\"name\":\"HOSPITAL-CAMP PENDLETON\",\"facilityTypeRef\":{\"id\":\"5c4093bc14e1729a8efe2298\",\"hashValue\":-2118440231,\"name\":\"HOSTPITAL\"},\"yearBuilt\":\"2013-10-17T00:00:00.000Z\",\"conditionCodeRef\":{\"id\":\"5c40928d14e1729a8efe2059\",\"hashValue\":-391171654,\"code\":null,\"name\":\"ADEQUATE\"},\"categoryCodeId\":\"5c40920214e1729a8efe11ca\",\"constructionTypeRef\":{\"id\":\"5c4092b514e1729a8efe20a8\",\"hashValue\":729472264,\"type\":\"PERM\"},\"facilityRpuid\":\"1200448\",\"propertyRecord\":\"240434\",\"originalCost\":398036203,\"plantReplacementValue\":315824203,\"rpaTypeRef\":{\"id\":\"5c4095c514e1729a8efe281c\",\"hashValue\":1294015339,\"code\":\"B\",\"title\":null},\"rpaInterestTypeRef\":{\"id\":\"5c40958614e1729a8efe2787\",\"hashValue\":850510463,\"code\":\"FEE\",\"definition\":null},\"rpaOperationalStatusRef\":{\"id\":\"5883e914280a79fbb2df47a1\",\"hashValue\":-968241984,\"code\":\"ACT \",\"definition\":null},\"rpaUtilizationRate\":100,\"rpaCommandClaimantRef\":{\"id\":\"589a3511f4913afe1ec06b86\",\"hashValue\":491231617,\"code\":\"N00018\",\"description\":null},\"rpaCurrentUseFunctionRef\":{\"id\":\"5c4093f014e1729a8efe22fb\",\"hashValue\":-431663524,\"code\":\"F1\",\"definition\":null},\"rpaPlacedInServiceDate\":\"2013-10-17T00:00:00.000Z\",\"floorsAboveGround\":5,\"floorsBelowGround\":0,\"rpaNeigborhoodName\":\"AREA 20 - MAIN GATE\",\"rpaDescription\":\"HOSPITAL\",\"rpaDesignCategoryId\":\"5c40920214e1729a8efe11ca\",\"rpaHistoricStatusRef\":{\"id\":\"5c40946714e1729a8efe24b4\",\"hashValue\":611052760,\"code\":\"NEV\",\"definition\":null},\"rpaHistoricStatusDate\":\"2013-10-17T00:00:00.000Z\",\"rpaConstructMaterialRef\":{\"id\":\"5c4f59d4bedf380152166bf1\",\"hashValue\":964396452,\"code\":\"NA\",\"description\":null},\"estimatedUsefulQty\":0,\"acquisitionDate\":\"2013-10-17T00:00:00.000Z\",\"rpaSustainabilityRef\":{\"id\":\"5c4095e814e1729a8efe285b\",\"hashValue\":-2056930986,\"code\":\"3\",\"definition\":null},\"adaComplianceRef\":{\"id\":\"5c4091a914e1729a8efe0407\",\"hashValue\":-2105399757,\"code\":\"FULL\",\"description\":null},\"isHandicappedAccessible\":true,\"hasCipPhase\":false,\"financialReportingOrgRef\":{\"id\":\"5c40942414e1729a8efe23ba\",\"hashValue\":481577604,\"name\":null,\"code\":\"55\"},\"acquisitionFundingOrgRef\":{\"id\":\"5c40942414e1729a8efe23b6\",\"hashValue\":481536219,\"name\":null,\"code\":\"53\"},\"replacementFundingOrgRef\":{\"id\":\"5c40942414e1729a8efe23ba\",\"hashValue\":481577604,\"name\":null,\"code\":\"55\"},\"modernFundingOrgRef\":{\"id\":\"5c40942414e1729a8efe23ba\",\"hashValue\":481577604,\"name\":null,\"code\":\"55\"},\"annualOperatingCost\":0,\"acquisitionFundRef\":{\"id\":\"5c40944514e1729a8efe241a\",\"hashValue\":-1135292265,\"name\":null,\"code\":\"0130\"},\"replacementFundRef\":{\"id\":\"5c40944514e1729a8efe241a\",\"hashValue\":-1135292265,\"name\":null,\"code\":\"0130\"},\"modernizationFundRef\":{\"id\":\"5c40944514e1729a8efe241a\",\"hashValue\":-1135292265,\"name\":null,\"code\":\"0130\"},\"isRecordActive\":true,\"facilityAddress\":{\"streetName\":\"\",\"streetNumber\":\"\",\"directionCode\":\"\",\"streetTypeCode\":\"\",\"typeCode\":\"\",\"unitNumber\":\"\",\"addresseeTitleName\":null,\"city\":{\"code\":\"\",\"name\":\"\"},\"state\":{\"code\":\"\",\"name\":\"\"},\"country\":{\"code\":\"\",\"name\":\"\"},\"county\":{\"code\":\"\",\"name\":\"\"},\"locationDirections\":\"\",\"postalCode\":\"\",\"primarySubdivisionCode\":null},\"currentDepreciation\":0,\"totalDepreciation\":0,\"isIncludedInMajorRangeTest\":false,\"acquisitionBasicCost\":0,\"acquisitionCost\":0,\"acquisitionRecordedCost\":0,\"recordTypeRef\":{\"id\":\"5c4095a314e1729a8efe27c8\",\"hashValue\":-493835090,\"code\":\"A\",\"name\":null},\"isEquivalencyReq\":true,\"equivalencyDate\":\"2014-03-17T00:00:00.000Z\",\"isStatementConditionReq\":false,\"statementConditionReqDate\":\"2014-03-17T00:00:00.000Z\",\"latitudeCoordinate\":\"\",\"longitudeCoordinate\":\"\",\"attachments\":[{\"description\":\"30.1MB\",\"fileRef\":null,\"section\":\"Request Information\"},{\"description\":\"91.6MB\",\"fileRef\":null,\"section\":\"Request Information\"},{\"description\":\"0bytes\",\"fileRef\":null,\"section\":\"Equipment Information\"}],\"notes\":[{\"noteId\":\"3333\",\"noteText\":\"note text\",\"section\":\"this is the section\",\"firstName\":\"Steve\",\"lastName\":\"Byers\",\"userId\":\"sByers\",\"dateCreated\":\"2014-03-17T00:00:00.000Z\",\"dateModified\":\"2014-03-17T00:00:00.000Z\"}]}";
        String facilityJson = realPropertySyncWrapper.realPropertyWrapper.payload;
        BaseDmlssRestResponse baseDmlssRestResponse = new BaseDmlssRestResponse();
        BaseDmlssRestResponse baseDmlssRestResponse1 = new BaseDmlssRestResponse();
        baseDmlssRestResponse1.message = "something";
        baseDmlssRestResponse1.dodaac = "N68094";
        baseDmlssRestResponse1.receivedDate = "2019/01/01";
        baseDmlssRestResponse1.responseStatus = "ACCEPTED";
        String baseDmlssRestResponseJson = jsonUtil.serialize(baseDmlssRestResponse);

        when(jsonUtil.serialize(baseDmlssRestResponse1)).thenReturn(baseDmlssRestResponseJson);
        when(dateUtil.getCurrentUTCDate()).thenReturn(new Date());
        doReturn(baseDmlssRestResponse1).when(spy).callDmlssRestApi(
            eq(dmlssHost),
            anyString(),
            eq(facilityJson),
            eq(id),
            anyString(),
            eq(realPropertySyncWrapper.realPropertyWrapper.imageDataId),
            eq(realPropertySyncWrapper.realPropertyWrapper.translationProcessCodeId));

        spy.syncRealPropertyData(realPropertySyncWrapper.realPropertyWrapper, dmlssHost);

        verify(jsonUtil, times(1)).serialize(baseDmlssRestResponse);

        verify(spy)
            .callDmlssRestApi(
                eq(dmlssHost),
                anyString(),
                eq(facilityJson),
                eq(id),
                anyString(),
                eq(realPropertySyncWrapper.realPropertyWrapper.imageDataId),
                eq(realPropertySyncWrapper.realPropertyWrapper.translationProcessCodeId));

        verify(jsonTransformationUtil)
            .transformWithSubstituteDefaultValues(eq(null), anyString(), anyMap());
    }

    @Test
    public void validateDmlssHostInvalidTest() {
        DmlssHost dmlssHost = null;
        BaseDmlssRestResponse baseDmlssRestResponse = null;
        ProcessCode processCode = new ProcessCode();
        processCode.setId("5c4f5447bedf3801521668b9");

        when(dateUtil.getCurrentUTCDate()).thenReturn(new Date());
        when(communicationsAdminManager.getProcessCodeByProcessCode(TransmitConstants.TRANSMIT_FAILED)).thenReturn(processCode);

        baseDmlssRestResponse = spy.validateDmlssHost(dmlssHost, "W33DME", "1", "1");

        Assert.assertTrue(baseDmlssRestResponse != null);
        Assert.assertTrue(baseDmlssRestResponse.transmitProcessCodeId.equalsIgnoreCase(processCode.getId()));
    }

    @Test
    public void validateDmlssHostValidTest() {
        DmlssHost dmlssHost = new DmlssHost();
        dmlssHost.ip = "0.0.0.0";
        BaseDmlssRestResponse baseDmlssRestResponse = null;

        baseDmlssRestResponse = spy.validateDmlssHost(dmlssHost, "W33DME", "1", "1");

        Assert.assertTrue(baseDmlssRestResponse == null);
    }
}
