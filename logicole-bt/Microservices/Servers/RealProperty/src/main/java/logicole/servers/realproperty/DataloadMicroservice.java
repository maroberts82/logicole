package logicole.servers.realproperty;

import logicole.apis.realproperty.IDataloadMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.facility.*;
import logicole.common.datamodels.realproperty.staging.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.realproperty.business.DataloadManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class DataloadMicroservice extends Microservice implements IDataloadMicroserviceApi {

    @Inject
    private DataloadManager dataloadManager;

    public DataloadMicroservice() {
        super("Real Property Data Load");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = dataloadManager;
    }

    @Override
    public Installation createInstallationFromStagingRecord(@QueryParam("code") String code, Organization installationOrg) throws ApplicationException {
        return dataloadManager.createInstallationFromStagingRecord(code, installationOrg);
    }

    @Override
    public Site createSiteFromStagingRecord(@QueryParam("siteUid") String siteUid, Organization siteOrg) throws ApplicationException {
        return dataloadManager.createSiteFromStagingRecord(siteUid, siteOrg);
    }

    @Override
    public List<StagingInstallation> insertStagingInstallation(List<StagingInstallation> stagingInstallations) {
        return dataloadManager.insertStagingInstallations(stagingInstallations);
    }

    @Override
    public List<StagingSite> insertStagingSite(List<StagingSite> stagingSites) {
        return dataloadManager.insertStagingSite(stagingSites);
    }

    @Override
    public Facility createFacilityFromStagingById(@QueryParam("id") String id) throws ApplicationException {
        return dataloadManager.createFacilityFromStagingById(id);
    }

    @Override
    public List<FacilityMeasurement> createFacilityMeasurementFromStagingByRpsuid(@QueryParam("rpsuid") String rpsuid) throws ApplicationException {
        return dataloadManager.createFacilityMeasurementFromStagingByRpsuid(rpsuid);
    }

    @Override
    public Integer updateSiteLocation() throws ApplicationException {
        return dataloadManager.updateSiteLocation();
    }

    @Override
    public StagingInstallation createStagingInstallation(StagingInstallation stagingInstallation) {
        return dataloadManager.createStagingInstallation(stagingInstallation);
    }

    @Override
    public StagingSite createStagingSite(StagingSite stagingSite) {
        return dataloadManager.createStagingSite(stagingSite);
    }

    @Override
    public List<Facility> createFacilityFromStagingList(List<StagingFacility> stagingFacilities) throws ApplicationException {
        return dataloadManager.createFacilityFromStagingList(stagingFacilities);
    }

    @Override
    public List<Facility> createFacilityNoteFromStagingList(List<StagingFacilityNote> stagingFacilityNotes) {
        return dataloadManager.createFacilityNoteFromStagingList(stagingFacilityNotes);
    }

    @Override
    public   List<FacilityAllocation> createFacilityAllocationFromStagingList(List<StagingFacilityAllocation> stagingFacilityAllocations) throws ApplicationException {
        return dataloadManager.createFacilityAllocationFromStagingList(stagingFacilityAllocations);
    }

    @Override
    public List<FacilityFunction> createFacilityFunctionFromStagingList(List<StagingFacilityFunction> stagingFacilityFunctionList) throws ApplicationException {
        return dataloadManager.createFacilityFunctionFromStagingList(stagingFacilityFunctionList);
    }

    @Override
    public List<FacilityConfiguration> createFacilityConfigurationFromStagingList(List<StagingFacilityConfiguration> stagingFacilityConfigurations) throws ApplicationException {
        return dataloadManager.createFacilityConfigurationFromStagingList(stagingFacilityConfigurations);
    }

    @Override
    public List<FacilityOccupancy> createFacilityOccupancyFromStagingList(List<StagingFacilityOccupancy> stagingFacilityOccupancyList) throws ApplicationException {
        return dataloadManager.createFacilityOccupancyFromStagingList(stagingFacilityOccupancyList);
    }

    @Override
    public List<FacilityPermit> createFacilityPermitFromStagingList(List<StagingFacilityPermit> stagingFacilityPermitList) throws ApplicationException {
        return dataloadManager.createFacilityPermitFromStagingList(stagingFacilityPermitList);
    }

    @Override
    public List<FacilityReview> createFacilityReviewFromStagingList(List<StagingFacilityReview> stagingFacilityReviewList) throws ApplicationException {
        return dataloadManager.createFacilityReviewFromStagingList(stagingFacilityReviewList);
    }

    @Override
    public List<Attachment> createFacilityAttachmentsFromStagingList(List<StagingFacilityAttachment> stagingFacilityAttachmentList) throws ApplicationException {
        return dataloadManager.createFacilityAttachmentsFromStagingList(stagingFacilityAttachmentList);
    }

    @Override
    public List<StagingFacility> insertStagingFacilities(List<StagingFacility> stagingFacilities) {
        return dataloadManager.insertStagingFacilities(stagingFacilities);
    }

    @Override
    public List<StagingFacilityNote> insertStagingFacilityNotes(List<StagingFacilityNote> stagingFacilityNotes) {
        return  dataloadManager.insertStagingFacilityNotes(stagingFacilityNotes);
    }

    @Override
    public List<StagingFacilityAllocation> insertStagingFacilityAllocations(List<StagingFacilityAllocation> stagingFacilityAllocations) {
        return  dataloadManager.insertStagingFacilityAllocations(stagingFacilityAllocations);
    }

    @Override
    public List<StagingFacilityFunction> insertStagingFacilityFunctions(List<StagingFacilityFunction> stagingFacilityFunctionList) {
        return dataloadManager.insertStagingFacilityFunctions(stagingFacilityFunctionList);
    }

    @Override
    public List<StagingFacilityConfiguration> insertStagingFacilityConfigurations(List<StagingFacilityConfiguration> stagingFacilityConfigurationList) {
        return dataloadManager.insertStagingFacilityConfigurations(stagingFacilityConfigurationList);
    }

    @Override
    public List<StagingFacilityOccupancy> insertStagingFacilityOccupancies(List<StagingFacilityOccupancy> stagingFacilityOccupancyList) {
        return dataloadManager.insertStagingFacilityOccupancies(stagingFacilityOccupancyList);
    }

    @Override
    public List<StagingFacilityPermit> insertStagingFacilityPermits(List<StagingFacilityPermit> stagingFacilityPermitList) {
        return dataloadManager.insertStagingFacilityPermits(stagingFacilityPermitList);
    }

    @Override
    public List<StagingFacilityReview> insertStagingFacilityReviews(List<StagingFacilityReview> stagingFacilityReviewList) {
        return dataloadManager.insertStagingFacilityReviews(stagingFacilityReviewList);
    }
    @Override
    public List<StagingFacilityAttachment> insertStagingFacilityAttachments(List<StagingFacilityAttachment> stagingFacilityAttachmentList) {
        return dataloadManager.insertStagingFacilityAttachments(stagingFacilityAttachmentList);
    }

    @Override
    public List<StagingFacilityAttachment> getStagingFacilityAttachments(String siteDodaac, String dmlssFacilitySerial) {
        return dataloadManager.getStagingFacilityAttachments(siteDodaac, dmlssFacilitySerial);
    }

    @Override
    public void deleteDataBeforeload(String dodaac, String facilitySerial, EFacilityMigrationContent facilityMigrationContent) {
        dataloadManager.deleteDataBeforeload(dodaac, facilitySerial, facilityMigrationContent);
    }
}

