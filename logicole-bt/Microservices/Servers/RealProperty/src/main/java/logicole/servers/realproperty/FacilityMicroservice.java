package logicole.servers.realproperty;

import logicole.apis.realproperty.IFacilityMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.*;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityAttributeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityDashboardInfo;
import logicole.common.datamodels.space.cobie.export.FacilityCOBieExportData;
import logicole.common.datamodels.system.InitializationRoutineResult;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.ValidationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.realproperty.business.FacilityManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class FacilityMicroservice extends Microservice<FacilityManager> implements IFacilityMicroserviceApi {

    @Inject
    private FacilityManager facilityManager;

    public FacilityMicroservice() {
        super("Real Property Facility");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = facilityManager;
    }

    @Override
    public Facility getFacilityById(@QueryParam("id") String id) {
        return facilityManager.getFacilityById(id);
    }

    @Override
    public List<FacilitySummary> getFacilitiesBySiteUid(@QueryParam("rpsuid") String rpsuid) {
        return facilityManager.getFacilitiesBySiteUid(rpsuid, null);
    }

    @Override
    public List<FacilitySummary> getActiveFacilitiesBySiteUid(@QueryParam("rpsuid") String rpsuid) {
        return facilityManager.getFacilitiesBySiteUid(rpsuid, Boolean.TRUE);
    }

    @Override
    public Facility getFacilityByRpuid(@QueryParam("rpuid") String rpuid) {
        return facilityManager.getFacilityByRpuid(rpuid);
    }

    @Override
    public Facility setFacilityActive(@QueryParam("id") String id) {
        return facilityManager.setFacilityActive(id);
    }

    @Override
    public Facility setFacilityInactive(@QueryParam("id") String id) {
        return facilityManager.setFacilityInactive(id);
    }

    @Override
    public Facility updateFacilityAddress(FacilityAddress facilityAddress) {
        return facilityManager.updateFacilityAddress(facilityAddress);
    }

    @Override
    public Facility updateFacilityGeoLocation(FacilityGeoLocation facilityGeoLocation) {
        return facilityManager.updateFacilityGeoLocation(facilityGeoLocation);
    }

    @Override
    public List<FacilityAllocation> getFacilityAllocationByFacilityId(@QueryParam("facilityId") String facilityId) {
        return facilityManager.getFacilityAllocationByFacilityId(facilityId);
    }

    @Override
    public FacilityAllocation addFacilityAllocation(FacilityAllocation allocation) throws ApplicationException {
        return facilityManager.addFacilityAllocation(allocation);
    }

    @Override
    public FacilityAllocation updateFacilityAllocation(FacilityAllocation allocation) throws ApplicationException {
        return facilityManager.updateFacilityAllocation(allocation);
    }

    @Override
    public FacilityAllocation deleteFacilityAllocation(@QueryParam("id") String id) throws ApplicationException {
        return facilityManager.deleteFacilityAllocation(id);
    }

    @Override
    public List<Facility> getFacilitiesBySearch(SearchInput searchInput) {
        return facilityManager.getFacilitiesBySearch(searchInput);
    }

    @Override
    public List<String> getFacilityIdListByUserOrgId(String userOrgId, String selectedStatus) {
        return facilityManager.getFacilityIdListByUserOrgId(userOrgId, selectedStatus);
    }

    @Override
    public List<FacilitySummary> getFacilitySummariesBySearch(FacilitySearchInput fcSearchInput) {
        return facilityManager.getFacilitySummariesBySearch(fcSearchInput.searchInput, fcSearchInput.markets);
    }

    @Override
    public List<Facility> getFacilitiesByIds(List<String> id) {
        return facilityManager.getFacilitiesByIds(id);
    }

    @Override
    public Facility createFacility(String siteUid, Facility facility) throws ApplicationException {
        return facilityManager.createFacility(siteUid, facility);
    }

    @Override
    public Facility updateFacility(Facility facility) {
        return facilityManager.updateFacility(facility);
    }

    @Override
    public List<FacilityFunction> getFacilityFunctionByFacilityId(String facilityId) {
        return facilityManager.getFacilityFunctionByFacilityId(facilityId);
    }

    @Override
    public FacilityFunction addFacilityFunction(FacilityFunction facilityFunction) throws ApplicationException {
        return facilityManager.addFacilityFunction(facilityFunction);
    }

    @Override
    public FacilityFunction updateFacilityFunction(FacilityFunction facilityFunction) throws ApplicationException {
        return facilityManager.updateFacilityFunction(facilityFunction);
    }

    @Override
    public FacilityFunction deleteFacilityFunction(@QueryParam("id") String id) throws ApplicationException {
        return facilityManager.deleteFacilityFunction(id);
    }

    @Override
    public List<FacilityConfiguration> getFacilityConfigurationByFacilityId(String facilityId) {
        return facilityManager.getFacilityConfigurationByFacilityId(facilityId);
    }

    @Override
    public FacilityConfiguration addFacilityConfiguration(FacilityConfiguration facilityConfiguration) throws ApplicationException {
        return facilityManager.addFacilityConfiguration(facilityConfiguration);
    }

    @Override
    public FacilityConfiguration updateFacilityConfiguration(FacilityConfiguration facilityConfiguration) throws ApplicationException {
        return facilityManager.updateFacilityConfiguration(facilityConfiguration);
    }

    @Override
    public FacilityConfiguration deleteFacilityConfiguration(@QueryParam("id") String id) throws ApplicationException {
        return facilityManager.deleteFacilityConfiguration(id);
    }

    @Override
    public List<FacilityMeasurement> getFacilityMeasurementByFacilityId(String facilityId) {
        return facilityManager.getFacilityMeasurementByFacilityId(facilityId);
    }

    @Override
    public FacilityMeasurement addFacilityMeasurement(FacilityMeasurement measurement) throws ApplicationException {
        return facilityManager.addFacilityMeasurement(measurement);
    }

    @Override
    public FacilityMeasurement updateFacilityMeasurement(FacilityMeasurement measurement) throws ApplicationException {
        return facilityManager.updateFacilityMeasurement(measurement);
    }

    @Override
    public FacilityMeasurement deleteFacilityMeasurement(String id) throws ApplicationException {
        return facilityManager.deleteFacilityMeasurement(id);
    }

    @Override
    public FacilityCondition getFacilityConditionByFacilityId(String facilityId) {
        return facilityManager.getFacilityConditionByFacilityId(facilityId);
    }

    @Override
    public Facility updateFacilityCondition(FacilityCondition condition) throws ApplicationException {
        return facilityManager.updateFacilityCondition(condition);
    }

    @Override
    public Facility updateFacilityContacts(String id, List<FacilityBusinessContact> contacts) {
        return facilityManager.updateFacilityContacts(id, contacts);
    }

    @Override
    public List<Note> getFacilityNotes(String facilityId) {
        return facilityManager.getFacilityNotes(facilityId);
    }

    @Override
    public Facility saveFacilityNote(String facilityId, Note note) {
        return facilityManager.saveFacilityNote(facilityId, note);
    }

    @Override
    public Facility saveFacilityNotes(String facilityId, List<Note> notes) {
        return facilityManager.saveFacilityNotes(facilityId, notes);
    }

    @Override
    public Facility deleteFacilityNote(String facilityId, String noteId) {
        return facilityManager.deleteFacilityNote(facilityId, noteId);
    }

    @Override
    public Facility deleteFacilityNotes(String facilityId, List<String> noteIds) {
        return facilityManager.deleteFacilityNotes(facilityId, noteIds);
    }

    @Override
    public List<FacilityOccupancy> getFacilityOccupancyByFacilityId(String facilityId) {
        return facilityManager.getFacilityOccupancyByFacilityId(facilityId);
    }

    @Override
    public FacilityOccupancy addFacilityOccupancy(FacilityOccupancy occupancy) throws ApplicationException {
        return facilityManager.addFacilityOccupancy(occupancy);
    }

    @Override
    public FacilityOccupancy updateFacilityOccupancy(FacilityOccupancy occupancy) throws ApplicationException {
        return facilityManager.updateFacilityOccupancy(occupancy);
    }

    @Override
    public FacilityOccupancy deleteFacilityOccupancy(String id) throws ApplicationException {
        return facilityManager.deleteFacilityOccupancy(id);
    }

    @Override
    public List<FacilityPermit> getFacilityPermitByFacilityId(String id) {
        return facilityManager.getFacilityPermitByFacilityId(id);
    }

    @Override
    public FacilityPermit addFacilityPermit(FacilityPermit facilityPermit) throws ApplicationException {
        return facilityManager.addFacilityPermit(facilityPermit);
    }

    @Override
    public FacilityPermit updateFacilityPermit(FacilityPermit facilityPermit) throws ApplicationException {
        return facilityManager.updateFacilityPermit(facilityPermit);
    }

    @Override
    public FacilityPermit deleteFacilityPermit(String id) throws ApplicationException {
        return facilityManager.deleteFacilityPermit(id);
    }

    @Override
    public List<FacilityReview> getFacilityReviewByFacilityId(String facilityId) {
        return facilityManager.getFacilityReviewByFacilityId(facilityId);
    }

    @Override
    public FacilityReview addFacilityReview(FacilityReview facilityReview) throws ApplicationException {
        return facilityManager.addFacilityReview(facilityReview);
    }

    @Override
    public FacilityReview updateFacilityReview(FacilityReview facilityReview) throws ApplicationException {
        return facilityManager.updateFacilityReview(facilityReview);
    }

    @Override
    public FacilityReview deleteFacilityReview(@QueryParam("id") String id) throws ApplicationException {
        return facilityManager.deleteFacilityReview(id);
    }

    @Override
    public List<SiteRef> getSiteRefsByFacilityIds(List<String> facilityIds, boolean isActive) {
        return facilityManager.getSiteRefsByFacilityIds(facilityIds, isActive);
    }

    @Override
    public Integer getMaxUploadSize() {
        return facilityManager.getMaxUploadSize();
    }

    @Override
    public Attachment saveAttachment(String facilityId, Attachment attachmentToSave) {
        return facilityManager.saveAttachment(facilityId, attachmentToSave);
    }

    @Override
    public boolean removeAttachment(String facilityId, String fileId) {
        return facilityManager.removeAttachment(facilityId, fileId);
    }

    @Override
    public List<FacilityReview> saveAssetReviews(List<FacilityReview> assetReviews) {
        return facilityManager.saveAssetReviews(assetReviews);
    }

    @Override
    public List<FacilityPermit> savePermits(List<FacilityPermit> permits) {
        return facilityManager.savePermits(permits);
    }

    @Override
    public FacilityDashboardInfo getFacilityDashboardCounts() {
        return facilityManager.getFacilityDashboardCounts();
    }

    @Override
    public Facility updateFacilityAcquisition(FacilityAcquisition facilityAcquisition) throws ApplicationException {
        return facilityManager.updateFacilityAcquisition(facilityAcquisition);
    }

    @Override
    public Facility updateFacilityFunding(FacilityFunding facilityFunding) throws ApplicationException {
        return facilityManager.updateFacilityFunding(facilityFunding);
    }

    @Override
    public FacilityClassification updateFacilityClassification(FacilityClassification facilityClassification) {
        return facilityManager.updateFacilityClassification(facilityClassification);
    }

    @Override
    public FacilityStructural updateFacilityStructural(FacilityStructural facilityStructural) throws ValidationException {
        return facilityManager.updateFacilityStructural(facilityStructural);
    }

    @Override
    public FacilityAdditional updateFacilityAdditional(FacilityAdditional facilityAdditional) {
        return facilityManager.updateFacilityAdditional(facilityAdditional);
    }

    @Override
    public EmailMessage getFacilityEmailNotification(@QueryParam("installName") String installName, FacilityEmailWrapper facilityEmailWrapper) throws ApplicationException {
        return facilityManager.getEmailNotification(installName, facilityEmailWrapper);
    }

    @Override
    public Facility updateFacilityHeader(FacilityHeader facilityHeader) throws ApplicationException {
        return facilityManager.updateFacilityHeader(facilityHeader);
    }

    @Override
    public boolean isFacilityRpuidUnique(@QueryParam("rpuid") String rpuid) {
        return facilityManager.isFacilityRpuidUnique(rpuid);
    }

    @Override
    public Integer getMaxFacilityAttachmentSize() {
        return facilityManager.getMaxFacilityAttachmentSize();
    }

    @Override
    public void processSyncResponse(RealPropertyDataSyncResponse response) {

    }

    @Override
    public void createFacilitySyncResponse(String facilityId, RealPropertyDataSyncResponse response) {
        facilityManager.createFacilitySyncResponse(facilityId, response);
    }

    @Override
    public List<Facility> findBySiteId(String siteId) {
        return facilityManager.findBySiteId(siteId);
    }

    @Override
    public void createFacilityAllocationSyncResponse(String facilityAllocationId, RealPropertyDataSyncResponse response) {
        facilityManager.createFacilityAllocationSyncResponse(facilityAllocationId, response);
    }

    @Override
    public void createFacilityFunctionSyncResponse(String facilityFunctionId, RealPropertyDataSyncResponse response) {
        facilityManager.createFacilityFunctionSyncResponse(facilityFunctionId, response);
    }

    @Override
    public void createFacilityConfigurationSyncResponse(String id, RealPropertyDataSyncResponse response) {
        facilityManager.createFacilityConfigurationSyncResponse(id, response);
    }

    @Override
    public void createFacilityMeasurementSyncResponse(String id, RealPropertyDataSyncResponse response) {
        facilityManager.createFacilityMeasurementSyncResponse(id, response);
    }

    @Override
    public void createFacilityOccupancySyncResponse(String id, RealPropertyDataSyncResponse response) {
        facilityManager.createFacilityOccupancySyncResponse(id, response);
    }

    @Override
    public void createFacilityPermitSyncResponse(String id, RealPropertyDataSyncResponse response) {
        facilityManager.createFacilityPermitSyncResponse(id, response);
    }

    @Override
    public void createFacilityReviewSyncResponse(String id, RealPropertyDataSyncResponse response) {
        facilityManager.createFacilityReviewSyncResponse(id, response);
    }

    @Override
    public void updateFacilitySyncResponse(RealPropertyDataSyncResponse response) {
        facilityManager.updateFacilitySyncResponse(response);
    }

    @Override
    public void updateFacilityAllocationSyncResponse(RealPropertyDataSyncResponse response) {
        facilityManager.updateFacilityAllocationSyncResponse(response);
    }

    @Override
    public void updateFacilityConfigurationSyncResponse(RealPropertyDataSyncResponse response) {
        facilityManager.updateFacilityConfigurationSyncResponse(response);

    }

    @Override
    public void updateFacilityFunctionSyncResponse(RealPropertyDataSyncResponse response) {
        facilityManager.updateFacilityFunctionSyncResponse(response);
    }

    @Override
    public void updateFacilityMeasurementSyncResponse(RealPropertyDataSyncResponse response) {
        facilityManager.updateFacilityMeasurementSyncResponse(response);
    }

    @Override
    public void updateFacilityOccupancySyncResponse(RealPropertyDataSyncResponse response) {
        facilityManager.updateFacilityOccupancySyncResponse(response);
    }

    @Override
    public void updateFacilityPermitSyncResponse(RealPropertyDataSyncResponse response) {
        facilityManager.updateFacilityPermitSyncResponse(response);
    }

    @Override
    public void updateFacilityReviewSyncResponse(RealPropertyDataSyncResponse response) {
        facilityManager.updateFacilityReviewSyncResponse(response);
    }

    @Override
    public Facility findFacilityByDataSyncRequestId(String requestId) {
        return facilityManager.findFacilityByDataSyncRequestId(requestId);
    }

    @Override
    public FacilityMeasurement getFacilityMeasurementByFacilityIdType(String id, String type) {
        return facilityManager.getFacilityMeasurementByFacilityIdType(id, type);
    }

    @Override
    public InitializationRoutineResult createCategoryCodeRefObjects() {
        return facilityManager.createCategoryCodeRefObjects();
    }

    @Override
    public List<FacilitySummary> getFacilitiesByNodeIdentifiers(List<String> nodeIdentifiers, String selectedStatus) {
        return facilityManager.getFacilitiesByNodeIdentifiers(nodeIdentifiers, selectedStatus);
    }

    @Override
    public List<Facility> getFailedFacilitiesToDmlssSync() {
        return facilityManager.getFailedFacilitiesToDmlssSync();
    }

    @Override
    public Facility getFacilityByImageDataId(String imageDataId) {
        return facilityManager.getFacilityByImageDataId(imageDataId);
    }

    @Override
    public FacilityAllocation getFacilityAllocationByImageDataId(String imageDataId) {
        return facilityManager.getFacilityAllocationByImageDataId(imageDataId);
    }

    @Override
    public FacilityConfiguration getFacilityConfigurationByImageDataId(String imageDataId) {
        return facilityManager.getFacilityConfigurationByImageDataId(imageDataId);
    }

    @Override
    public FacilityFunction getFacilityFunctionByImageDataId(String imageDataId) {
        return facilityManager.getFacilityFunctionByImageDataId(imageDataId);
    }

    @Override
    public FacilityMeasurement getFacilityMeasurementByImageDataId(String imageDataId) {
        return facilityManager.getFaciltiyMeasurementByImageDataId(imageDataId);
    }

    @Override
    public FacilityPermit getFacilityPermitByImageDataId(String imageDataId) {
        return facilityManager.getFacilityPermitByImageDataId(imageDataId);
    }

    @Override
    public FacilityReview getFacilityReviewByImageDataId(String imageDataId) {
        return facilityManager.getFacilityReviewByImageDataId(imageDataId);
    }

    @Override
    public FacilityOccupancy getFacilityOccupancyByImageDataId(String imageDataId) {
        return facilityManager.getFacilityOccupancyByImageDataId(imageDataId);
    }

    @Override
    public List<FacilitySummary> getActiveFacilities() {
        return facilityManager.getActiveFacilities();
    }

    @Override
    public List<FacilitySummary> getFacilitiesRequiringHistoricEvaluation() {
        return facilityManager.getFacilitiesRequiringHistoricEvaluation();
    }

    @Override
    public List<FacilitySummary> getFacilitiesWithExpiringPermits() {
        return facilityManager.getFacilitiesWithExpiringPermits();
    }

    @Override
    public List<FacilitySummary> getFacilitiesWithExpiredPermits() {
        return facilityManager.getFacilitiesWithExpiredPermits();
    }

    @Override
    public List<FacilityGrant> getFacilityGrantsByFacilityId(@QueryParam("facilityId") String facilityId) throws ApplicationException {
        return facilityManager.getFacilityGrantsByFacilityId(facilityId);
    }

    @Override
    public FacilityGrant getCurrentFacilityGrantById(@QueryParam("grantId") String grantId) throws ApplicationException {
        return facilityManager.getCurrentFacilityGrantById(grantId);
    }

    @Override
    public FacilityGrant addFacilityGrant(FacilityGrant grant) throws ApplicationException {
        return facilityManager.addFacilityGrant(grant);
    }

    @Override
    public FacilityGrant updateFacilityGrant(FacilityGrant grant) throws ApplicationException {
        return facilityManager.updateFacilityGrant(grant);
    }

    @Override
    public FacilityGrant updateFacilityGrantAmendments(FacilityGrant grant) throws ApplicationException {
        return facilityManager.updateFacilityGrantAmendments(grant);
    }

    @Override
    public List<FacilityGrant> deleteFacilityGrant(@QueryParam("grantId") String grantId) throws ApplicationException {
        return facilityManager.deleteFacilityGrant(grantId);
    }

    @Override
    public List<String> getDocumentTypes() {
        return facilityManager.getDocumentTypes();
    }

    @Override
    public BulkUpdateResult bulkUpdateFacilitiesActive(List<String> facilityIds) {
        return facilityManager.bulkUpdateFacilitiesActive(facilityIds);
    }

    @Override
    public BulkUpdateResult bulkUpdateFacilitiesInactive(List<String> facilityIds) {
        return facilityManager.bulkUpdateFacilitiesInactive(facilityIds);
    }

    @Override
    public FacilityCOBieExportData getCOBieExportDataByFacilityId(String facilityId) {
        return facilityManager.getCOBieExportDataByFacilityId(facilityId);
    }

	@Override
	public List<FacilitySummary> getFacilitiesBySiteId(String siteId) {
        return facilityManager.getFacilitiesBySiteId(siteId, null);
	}

	@Override
	public List<FacilitySummary> getActiveFacilitiesBySiteId(String siteId) {
        return facilityManager.getFacilitiesBySiteId(siteId, Boolean.TRUE);
	}

    @Override
    public List<Facility> getFacilitiesBySiteAndOrg(String siteId, String managedByNodeRefId, String selectedStatus) {
        return facilityManager.getFacilitiesBySiteAndOrg(siteId, managedByNodeRefId, selectedStatus);
    }

    @Override
    public boolean isContactInFacility(String contactId) {
        return facilityManager.isContactInFacility(contactId);
    }

    @Override
    public Facility updateFacilityAttributes(String id, List<FacilityAttributeRef> facilityAttribute) {
        return facilityManager.updateFacilityAttributes(id, facilityAttribute);
    }

}
