package logicole.servers.communications.business;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.datamodels.communications.realpropertywrapper.FacilityTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.InstallationTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.InstallationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.ERealPropertyAction;
import logicole.common.datamodels.communications.realpropertywrapper.SiteTranslationWrapper;
import logicole.common.datamodels.communications.realpropertywrapper.SiteWrapper;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementTypeRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.JSONUtil;
import logicole.servers.communications.jsontransformation.JsonTransformationUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.IOException;

@RunWith(MockitoJUnitRunner.class)
public class CommunicationsDataSyncTranslationManagerTest {
    @Mock
    private JsonTransformationUtil jsonTransformationUtil;
    @Mock
    private JSONUtil jsonUtil;

    @Spy
    @InjectMocks
    private CommunicationsDataSyncTranslationManager spy;

    @Before
    public void setup() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void translateFacilityForDataSyncTest() throws IOException, ApplicationException {
        String facilityJson = "{\"id\":\"5c4f5447bedf3801521668b9\",\"refHash\":0,\"siteDodaac\":\"N66097\",\"number\":\"H200\",\"name\":\"HOSPITAL-CAMP PENDLETON\",\"facilityTypeRef\":{\"id\":\"5c4093bc14e1729a8efe2298\",\"hashValue\":-2118440231,\"name\":\"HOSTPITAL\"},\"yearBuilt\":\"2013-10-17T00:00:00.000Z\",\"conditionCodeRef\":{\"id\":\"5c40928d14e1729a8efe2059\",\"hashValue\":-391171654,\"code\":null,\"name\":\"ADEQUATE\"},\"categoryCodeId\":\"5c40920214e1729a8efe11ca\",\"constructionTypeRef\":{\"id\":\"5c4092b514e1729a8efe20a8\",\"hashValue\":729472264,\"code\":\"PERM\"},\"facilityRpuid\":\"1200448\",\"propertyRecord\":\"240434\",\"originalCost\":398036203,\"plantReplacementValue\":315824203,\"rpaTypeRef\":{\"id\":\"5c4095c514e1729a8efe281c\",\"hashValue\":1294015339,\"code\":\"B\",\"title\":null},\"rpaInterestTypeRef\":{\"id\":\"5c40958614e1729a8efe2787\",\"hashValue\":850510463,\"code\":\"FEE\",\"definition\":null},\"rpaOperationalStatusRef\":{\"id\":\"5883e914280a79fbb2df47a1\",\"hashValue\":-968241984,\"code\":\"ACT \",\"definition\":null},\"rpaUtilizationRate\":100,\"rpaCommandClaimantRef\":{\"id\":\"589a3511f4913afe1ec06b86\",\"hashValue\":491231617,\"code\":\"N00018\",\"description\":null},\"rpaCurrentUseFunctionRef\":{\"id\":\"5c4093f014e1729a8efe22fb\",\"hashValue\":-431663524,\"code\":\"F1\",\"definition\":null},\"rpaPlacedInServiceDate\":\"2013-10-17T00:00:00.000Z\",\"floorsAboveGround\":5,\"floorsBelowGround\":0,\"rpaNeigborhoodName\":\"AREA 20 - MAIN GATE\",\"rpaDescription\":\"HOSPITAL\",\"rpaDesignCategoryId\":\"5c40920214e1729a8efe11ca\",\"rpaHistoricStatusRef\":{\"id\":\"5c40946714e1729a8efe24b4\",\"hashValue\":611052760,\"code\":\"NEV\",\"definition\":null},\"rpaHistoricStatusDate\":\"2013-10-17T00:00:00.000Z\",\"rpaConstructMaterialRef\":{\"id\":\"5c4f59d4bedf380152166bf1\",\"hashValue\":964396452,\"code\":\"NA\",\"description\":null},\"estimatedUsefulQty\":0,\"acquisitionDate\":\"2013-10-17T00:00:00.000Z\",\"rpaSustainabilityRef\":{\"id\":\"5c4095e814e1729a8efe285b\",\"hashValue\":-2056930986,\"code\":\"3\",\"definition\":null},\"adaComplianceRef\":{\"id\":\"5c4091a914e1729a8efe0407\",\"hashValue\":-2105399757,\"code\":\"FULL\",\"description\":null},\"isHandicappedAccessible\":true,\"hasCipPhase\":false,\"financialReportingOrgRef\":{\"id\":\"5c40942414e1729a8efe23ba\",\"hashValue\":481577604,\"name\":null,\"code\":\"55\"},\"acquisitionFundingOrgRef\":{\"id\":\"5c40942414e1729a8efe23b6\",\"hashValue\":481536219,\"name\":null,\"code\":\"53\"},\"replacementFundingOrgRef\":{\"id\":\"5c40942414e1729a8efe23ba\",\"hashValue\":481577604,\"name\":null,\"code\":\"55\"},\"modernFundingOrgRef\":{\"id\":\"5c40942414e1729a8efe23ba\",\"hashValue\":481577604,\"name\":null,\"code\":\"55\"},\"annualOperatingCost\":0,\"acquisitionFundRef\":{\"id\":\"5c40944514e1729a8efe241a\",\"hashValue\":-1135292265,\"name\":null,\"code\":\"0130\"},\"replacementFundRef\":{\"id\":\"5c40944514e1729a8efe241a\",\"hashValue\":-1135292265,\"name\":null,\"code\":\"0130\"},\"modernizationFundRef\":{\"id\":\"5c40944514e1729a8efe241a\",\"hashValue\":-1135292265,\"name\":null,\"code\":\"0130\"},\"isRecordActive\":true,\"facilityAddress\":{\"streetName\":\"\",\"streetNumber\":\"\",\"directionCode\":\"\",\"streetTypeCode\":\"\",\"typeCode\":\"\",\"unitNumber\":\"\",\"addresseeTitleName\":null,\"city\":{\"code\":\"\",\"name\":\"\"},\"state\":{\"code\":\"\",\"name\":\"\"},\"country\":{\"code\":\"\",\"name\":\"\"},\"county\":{\"code\":\"\",\"name\":\"\"},\"locationDirections\":\"\",\"postalCode\":\"\",\"primarySubdivisionCode\":null},\"currentDepreciation\":0,\"totalDepreciation\":0,\"isIncludedInMajorRangeTest\":false,\"acquisitionBasicCost\":0,\"acquisitionCost\":0,\"acquisitionRecordedCost\":0,\"recordTypeRef\":{\"id\":\"5c4095a314e1729a8efe27c8\",\"hashValue\":-493835090,\"code\":\"A\",\"name\":null},\"isEquivalencyReq\":true,\"equivalencyDate\":\"2014-03-17T00:00:00.000Z\",\"isStatementConditionReq\":false,\"statementConditionReqDate\":\"2014-03-17T00:00:00.000Z\",\"latitudeCoordinate\":\"\",\"longitudeCoordinate\":\"\",\"attachments\":[{\"description\":\"30.1MB\",\"fileRef\":null,\"section\":\"Request Information\"},{\"description\":\"91.6MB\",\"fileRef\":null,\"section\":\"Request Information\"},{\"description\":\"0bytes\",\"fileRef\":null,\"section\":\"Equipment Information\"}],\"notes\":[{\"noteId\":\"3333\",\"noteText\":\"note text\",\"section\":\"this is the section\",\"firstName\":\"Steve\",\"lastName\":\"Byers\",\"userId\":\"sByers\",\"dateCreated\":\"2014-03-17T00:00:00.000Z\",\"dateModified\":\"2014-03-17T00:00:00.000Z\"}]}";
        Facility facility = new Facility();
        CategoryCode categoryCode = new CategoryCode();
        CategoryCode rpaCategoryCode = new CategoryCode();
        ImageData imageData = new ImageData();
        ERealPropertyAction action = ERealPropertyAction.CREATE;
        FacilityTranslationWrapper facilityTranslationWrapper = new FacilityTranslationWrapper();

        facilityTranslationWrapper.facility = facility;
        facilityTranslationWrapper.action = action;
        facilityTranslationWrapper.imageData = imageData;
        facilityTranslationWrapper.categoryCode = categoryCode;
        facilityTranslationWrapper.rpaCategoryCode = rpaCategoryCode;

        when(jsonUtil.serialize(facility)).thenReturn(facilityJson);

        spy.translateFacilityForDataSync(facilityTranslationWrapper);

        verify(jsonUtil, times(1)).serialize(facility);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(facilityJson), anyString(), anyMap());
    }

    @Test
    public void translateFacilityAllocationForDataSyncTest()  throws IOException, ApplicationException {
        String facilityAllocationJson = "";
        FacilityAllocation facilityAllocation = new FacilityAllocation();
        CategoryCode categoryCode = new CategoryCode();
        Facility relatedFacility = new Facility();
        relatedFacility.dmlssFacilitySerial = 1;
        ImageData imageData = new ImageData();
        ERealPropertyAction action = ERealPropertyAction.CREATE;

        when(jsonUtil.serialize(facilityAllocation)).thenReturn(facilityAllocationJson);

        spy.translateFacilityAllocationForDataSync(facilityAllocation, categoryCode, relatedFacility, imageData, action);

        verify(jsonUtil, times(1)).serialize(facilityAllocation);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(facilityAllocationJson), anyString(), anyMap());
    }

    @Test
    public void translateFacilityConfigurationForDataSyncTest() throws IOException, ApplicationException {
        String facilityConfigurationJson = "";
        FacilityConfiguration facilityConfiguration = new FacilityConfiguration();
        CategoryCode categoryCode = new CategoryCode();
        Facility relatedFacility = new Facility();
        relatedFacility.dmlssFacilitySerial = 1;
        ImageData imageData = new ImageData();
        ERealPropertyAction action = ERealPropertyAction.CREATE;

        when(jsonUtil.serialize(facilityConfiguration)).thenReturn(facilityConfigurationJson);

        spy.translateFacilityConfigurationForDataSync(facilityConfiguration, categoryCode, relatedFacility, imageData, action);

        verify(jsonUtil, times(1)).serialize(facilityConfiguration);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(facilityConfigurationJson), anyString(), anyMap());
    }

    @Test
    public void translateFacilityOccupancyForDataSyncTest() throws IOException, ApplicationException {
        String facilityOccupancyJson = "";
        FacilityOccupancy facilityOccupancy = new FacilityOccupancy();
        Facility relatedFacility = new Facility();
        relatedFacility.dmlssFacilitySerial = 1;
        ImageData imageData = new ImageData();
        ERealPropertyAction action = ERealPropertyAction.CREATE;

        when(jsonUtil.serialize(facilityOccupancy)).thenReturn(facilityOccupancyJson);

        spy.translateFacilityOccupancyForDataSync(facilityOccupancy, relatedFacility, imageData, action);

        verify(jsonUtil, times(1)).serialize(facilityOccupancy);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(facilityOccupancyJson), anyString(), anyMap());
    }

    @Test
    public void translateFacilityReviewForDataSyncTest() throws IOException, ApplicationException {
        String facilityReviewJson = "";
        FacilityReview facilityReview = new FacilityReview();
        Facility relatedFacility = new Facility();
        relatedFacility.dmlssFacilitySerial = 1;
        ImageData imageData = new ImageData();
        ERealPropertyAction action = ERealPropertyAction.CREATE;

        when(jsonUtil.serialize(facilityReview)).thenReturn(facilityReviewJson);

        spy.translateFacilityReviewForDataSync(facilityReview, relatedFacility, imageData, action);

        verify(jsonUtil, times(1)).serialize(facilityReview);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(facilityReviewJson), anyString(), anyMap());
    }

    @Test
    public void translateFacilityFunctionForDataSyncTest() throws IOException, ApplicationException {
        String facilityFunctionJson = "";
        FacilityFunction facilityFunction = new FacilityFunction();
        CategoryCode categoryCode = new CategoryCode();
        Facility relatedFacility = new Facility();
        relatedFacility.dmlssFacilitySerial = 1;
        ImageData imageData = new ImageData();
        ERealPropertyAction action = ERealPropertyAction.CREATE;

        when(jsonUtil.serialize(facilityFunction)).thenReturn(facilityFunctionJson);

        spy.translateFacilityFunctionForDataSync(facilityFunction, categoryCode, relatedFacility, imageData, action);

        verify(jsonUtil, times(1)).serialize(facilityFunction);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(facilityFunctionJson), anyString(), anyMap());
    }

    @Test
    public void translateFacilityPermitForDataSyncTest() throws IOException, ApplicationException {
        String facilityPermitJson = "";
        FacilityPermit facilityPermit = new FacilityPermit();
        Facility relatedFacility = new Facility();
        relatedFacility.dmlssFacilitySerial = 1;
        ImageData imageData = new ImageData();
        ERealPropertyAction action = ERealPropertyAction.CREATE;

        when(jsonUtil.serialize(facilityPermit)).thenReturn(facilityPermitJson);

        spy.translateFacilityPermitForDataSync(facilityPermit, relatedFacility, imageData, action);

        verify(jsonUtil, times(1)).serialize(facilityPermit);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(facilityPermitJson), anyString(), anyMap());
    }

    @Test
    public void translateFacilityMeasurementForDataSyncTest() throws IOException, ApplicationException {
        String facilityMeasurementJson = "";
        FacilityMeasurement facilityMeasurement = new FacilityMeasurement();
        CategoryCode categoryCode = new CategoryCode();
        facilityMeasurement.measurementTypeRef = new MeasurementTypeRef();
        facilityMeasurement.measurementTypeRef.name = "Primary Area";
        Facility relatedFacility = new Facility();
        relatedFacility.dmlssFacilitySerial = 1;
        ImageData imageData = new ImageData();
        ERealPropertyAction action = ERealPropertyAction.CREATE;

        when(jsonUtil.serialize(facilityMeasurement)).thenReturn(facilityMeasurementJson);

        spy.translateFacilityMeasurementForDataSync(facilityMeasurement, categoryCode, relatedFacility, imageData, action);

        verify(jsonUtil, times(1)).serialize(facilityMeasurement);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(facilityMeasurementJson), anyString(), anyMap());
    }

    @Test
    public void translateInstallationForDataSyncTest() throws IOException, ApplicationException {
        String installationJson = "";
        InstallationTranslationWrapper installationTranslationWrapper = new InstallationTranslationWrapper();
        Installation installation = new Installation();
        ImageData imageData = new ImageData();

        installationTranslationWrapper.imageData = imageData;
        installationTranslationWrapper.installationWrapper = new InstallationWrapper();
        installationTranslationWrapper.installationWrapper.installation = installation;

        when(jsonUtil.serialize(installation)).thenReturn(installationJson);

        spy.translateInstallationForDataSync(installationTranslationWrapper);

        verify(jsonUtil, times(1)).serialize(installation);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(installationJson), anyString(), anyMap());
    }

    @Test
    public void translateSiteForDataSyncTest() throws IOException, ApplicationException {
        String siteJson = "";
        SiteTranslationWrapper siteTranslationWrapper = new SiteTranslationWrapper();
        Site site = new Site();
        ImageData imageData = new ImageData();

        siteTranslationWrapper.imageData = imageData;
        siteTranslationWrapper.siteWrapper = new SiteWrapper();
        siteTranslationWrapper.siteWrapper.site = site;

        when(jsonUtil.serialize(site)).thenReturn(siteJson);

        spy.translateSiteForDataSync(siteTranslationWrapper);

        verify(jsonUtil, times(1)).serialize(site);

        verify(jsonTransformationUtil, times(1))
            .transformWithSubstituteDefaultValues(eq(siteJson), anyString(), anyMap());
    }
}
