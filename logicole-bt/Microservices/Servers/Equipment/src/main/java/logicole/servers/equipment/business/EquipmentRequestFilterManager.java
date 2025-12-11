package logicole.servers.equipment.business;


import logicole.common.datamodels.equipment.request.*;
import logicole.common.datamodels.equipment.workflow.process.*;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.equipment.dao.EquipmentRequestDao;
import org.apache.commons.lang3.BooleanUtils;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EquipmentRequestFilterManager extends BaseManager {

    protected static final String REQUESTOR_ROLE_REF = "57800ed6768bbb531eecd248";
    protected static final String REQUEST_COORDINATOR_ROLE_REF = "59c9118d9a50fa259270f63a";
    @Inject
    private EquipmentRequestDao equipmentRequestDao;
    @Inject
    private WorkflowProcessingManager workflowProcessingManager;

    protected void addRequestTableData(RequestTable requestTable, EquipmentRequest equipmentRequest, WorkflowProcessing workflowProcessing) {
        if (null != equipmentRequest) {
            requestTable.id = equipmentRequest.getId();
            RequestInformation reqInfo = equipmentRequest.requestInformation;

            requestTable.title = reqInfo.requestTitle;
            requestTable.reqNumber = reqInfo.requestNumber;
            requestTable.quantity = reqInfo.quantityRequested;
            requestTable.total = equipmentRequest.totalRequisitionCost;
            requestTable.submittedBy = getRequestSubmitterName(equipmentRequest);
            requestTable.submittedByOrg = reqInfo.submitter.nodeRef.name;
            requestTable.nomenclature = equipmentRequest.requestInformation.equipment.nomenclature;
            requestTable.deviceCode = equipmentRequest.requestInformation.equipment.deviceCode;

            Customer customer = reqInfo.customer;
            if (null != customer && null != customer.customerName) {
                requestTable.customer = customer.customerName;
            }
        }

        if (null != workflowProcessing) {
            requestTable.id = workflowProcessing.requestId;
            WorkflowLevelProcessing currentLevel = getCurrentLevel(workflowProcessing);
            requestTable.reviewerOrg = currentLevel.nodeRef.name;
            requestTable.reviewerOrgType = currentLevel.nodeTypeRef.name;

            if (!StringUtil.isEmptyOrNull(requestTable.reviewerOrg)) {
                requestTable.reviewerOrg = requestTable.reviewerOrgType + " - " + requestTable.reviewerOrg;
            }
    
            requestTable.reviewStatus = getRequestReviewStatus(currentLevel);
            requestTable.status = workflowProcessing.currentStatus;
            requestTable.submissionDate = workflowProcessing.submissionDate;
            requestTable.updatedDate = workflowProcessing.updatedDate;

            if (!StringUtil.isEmptyOrNull(workflowProcessing.dmlssStatus)) {
                requestTable.dmlssStatus = workflowProcessing.dmlssStatus;
            }
        }

    }

    protected WorkflowLevelProcessing getCurrentLevel(WorkflowProcessing workflowProcessing) {
        List<WorkflowLevelProcessing> levels = workflowProcessing.levels;
        WorkflowLevelProcessing levelFound = null;
        for (WorkflowLevelProcessing level : levels) {
            if (level.levelId.equals(workflowProcessing.currentLevelId)) {
                levelFound = level;
                break;
            }
        }
        return levelFound;
    }

    protected List<RequestTable> buildRequestTableFromRequestData(List<EquipmentRequest> requestList, boolean isCompleted, boolean isAgencyRequestsFilter) {
        List<String> requestIdsFound = getIdsFromRequestList(requestList);
        List<WorkflowProcessing> workflowProcessingFound = workflowProcessingManager.getByRequestIds(requestIdsFound);

        if (null != workflowProcessingFound && isCompleted) {
            List<String> requestIds = getIdsFromWProcessingList(workflowProcessingFound);
            requestList = equipmentRequestDao.findByIds(requestIds);
        }

        Map<String, RequestTable> requestTableMap = new HashMap<>();
        mapRequestData(requestTableMap, requestList);
        mapWFProcessingData(requestTableMap, workflowProcessingFound);

        // If not completed, filter out completed, seems like this should have been done above though....
        if (!isCompleted) {
            Iterator it = requestTableMap.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry item = (Map.Entry) it.next();
                RequestTable requestTable = (RequestTable) item.getValue();
                if (!StringUtil.isEmptyOrNull(requestTable.status) && (requestTable.status.equals(EWorkflowLevelStatus.APPROVED.toString()) ||
                        requestTable.status.equals(EWorkflowLevelStatus.REJECTED.toString()) ||
                        requestTable.status.equals(EWorkflowLevelStatus.CANCELLED.toString()))) {
                    it.remove();
                }
            }
        } else {
            Iterator it = requestTableMap.entrySet().iterator();
            while (it.hasNext()) {
                Map.Entry item = (Map.Entry) it.next();
                RequestTable requestTable = (RequestTable) item.getValue();
                if (isAgencyRequestsFilter) {
                    if (!StringUtil.isEmptyOrNull(requestTable.status) && !requestTable.status.equals(EWorkflowLevelStatus.APPROVED.toString())) {
                        it.remove();
                    }
                } else {
                    if (!StringUtil.isEmptyOrNull(requestTable.status) && (!requestTable.status.equals(EWorkflowLevelStatus.APPROVED.toString()) &&
                            !requestTable.status.equals(EWorkflowLevelStatus.REJECTED.toString()) &&
                            !requestTable.status.equals(EWorkflowLevelStatus.CANCELLED.toString()))) {
                        it.remove();
                    }
                }

            }
        }

        List<RequestTable> requestTableList = new ArrayList<>();
        if (!requestTableMap.isEmpty()) {
            requestTableList = requestTableMap.values().stream().collect(Collectors.toList());
        }

        return requestTableList;
    }

    protected List<RequestTable> buildRequestTableFromWfpData(List<WorkflowProcessing> workflowProcessingList) {
        List<String> requestIds = getIdsFromWProcessingList(workflowProcessingList);
        List<EquipmentRequest> requestList = equipmentRequestDao.findByIds(requestIds);

        Map<String, RequestTable> requestTableMap = new HashMap<>();

        mapWFProcessingData(requestTableMap, workflowProcessingList);
        mapRequestData(requestTableMap, requestList);

        List<RequestTable> requestTableList = new ArrayList<>();
        if (!requestTableMap.isEmpty()) {
            requestTableList = requestTableMap.values().stream().collect(Collectors.toList());
        }

        return requestTableList;
    }

    protected List<String> getIdsFromRequestList(List<EquipmentRequest> requestListIn) {
        return requestListIn.stream().map(EquipmentRequest::getId).collect(Collectors.toList());
    }

    protected List<String> getIdsFromWProcessingList(List<WorkflowProcessing> workflowProcessingList) {
        List<String> returnList = new ArrayList<>();
        if (!workflowProcessingList.isEmpty()) {
            returnList = workflowProcessingList.stream().map(wfp -> wfp.requestId).collect(Collectors.toList());
        }
        return returnList;
    }


    protected List<RequestTable> getRequestsSubmittedByMe(boolean isCompleted) {
        List<RequestTable> returnList = new ArrayList<>();
        List<EquipmentRequest> requestsFound = equipmentRequestDao.findBySubmitterNodeAndProfile(getCurrentUser().currentOrgId, getCurrentUser().id);
        if (null != requestsFound) {
            returnList = buildRequestTableFromRequestData(requestsFound, isCompleted, false);
        }
        return returnList;
    }

    protected List<RequestTable> getRequestsRequiringMyAction(List<RoleRef> userRoles){

        List<WorkflowProcessing> workflowProcessingFound = workflowProcessingManager.getWfpByCurrentNodeIdAndCompletion(getCurrentUser().currentOrgId, false);

        List<RequestTable> returnList = new ArrayList<>();
        List<EquipmentRequest> requestDOsFound = new ArrayList<>();
        //Go through each Request Workflow
        for(WorkflowProcessing wfProcessing: workflowProcessingFound) {
            //Go through each level
            for (WorkflowLevelProcessing wfLevel : wfProcessing.levels){
                //If its the current level check if the currentUser has the role of the level owner and the level is active
                if(wfLevel.levelId.equals(wfProcessing.currentLevelId)){
                    for(RoleRef role : userRoles){
                        //Struggling with how to determine if the user has the Requestor role for this statement without hard coding it
                        if(wfProcessing.currentStatus.equals(EWorkflowLevelStatus.REWORK.toString()) &&
                                role.id.equals(REQUESTOR_ROLE_REF)){
                            EquipmentRequest requestFound = equipmentRequestDao.findById(wfProcessing.requestId);
                            requestDOsFound.add(requestFound);
                            break;
                        }
                        if ((wfProcessing.currentOwnerRole.equals(role.id) ||
                                (REQUEST_COORDINATOR_ROLE_REF.equals(role.id) && wfProcessing.currentLevelId.equals(0))) &&
                                wfLevel.status.equals(EWorkflowLevelStatus.ACTIVE.toString())) {
                            EquipmentRequest requestFound = equipmentRequestDao.findById(wfProcessing.requestId);
                            requestDOsFound.add(requestFound);
                            break;
                        } else if (wfLevel.status.equals(EWorkflowLevelStatus.HOLD.toString())) {
                            EquipmentRequest requestFound = equipmentRequestDao.findById(wfProcessing.requestId);
                            requestDOsFound.add(requestFound);
                            break;
                        }
                    }
                    //Go through each review on the level
                    for (Review review : wfLevel.reviews){
                        //if the review is assigned to the user and it is pending review
                        if(!StringUtil.isEmptyOrNull(review.selectedUserId)) {
                            String requestorId = getCurrentUser().id;
                            if (review.selectedUserId.equals(requestorId) &&
                                    (review.reviewStatus.equals(EReviewStatus.PENDING.toString()) ||
                                            review.reviewStatus.equals(EReviewStatus.REWORK.toString()) ||
                                            review.reviewStatus.equals(EReviewStatus.HOLD.toString()))) {
                                EquipmentRequest requestFound = equipmentRequestDao.findById(wfProcessing.requestId);
                                requestDOsFound.add(requestFound);
                            }
                        }
                        //If the review is not assigned to a specific user but is pending review and the user has the role to complete the review
                        else if(review.reviewStatus.equals(EReviewStatus.PENDING.toString()) ||
                                review.reviewStatus.equals(EReviewStatus.REWORK.toString())||
                                review.reviewStatus.equals(EReviewStatus.HOLD.toString())){
                            for(RoleRef role : userRoles){
                                if(review.roleId.equals(role.id)){
                                    EquipmentRequest requestFound = equipmentRequestDao.findById(wfProcessing.requestId);
                                    requestDOsFound.add(requestFound);
                                    break;
                                }
                            }
                        }
                    }
                }
            }
        }
        // isCompleted is always false for this filter
        returnList = buildRequestTableFromRequestData(requestDOsFound, false, false);
        return returnList;
    }


    protected List<RequestTable> getRequestsSubmittedByMyOrg(boolean isCompleted) {
        List<RequestTable> returnList = new ArrayList<>();
        List<EquipmentRequest> requestsFound = equipmentRequestDao.findBySubmitterNode(getCurrentUser().currentOrgId);
        if (null != requestsFound) {
            returnList = buildRequestTableFromRequestData(requestsFound, isCompleted, false);
        }
        return returnList;
    }

    protected List<RequestTable> getRequestsSubmittedByMyAgency(boolean isCompleted, String agencyId) {
        List<RequestTable> returnList = new ArrayList<>();
        List<EquipmentRequest> requestsFound = equipmentRequestDao.findByAgency(getCurrentUser().currentOrgId, agencyId);
        if (null != requestsFound) {
            returnList = buildRequestTableFromRequestData(requestsFound, isCompleted, true);
        }
        return returnList;
    }

    public List<RequestTable> getRequestsReviewedBelow(List<String> organizationIdList, boolean isCompleted) {
        List<WorkflowProcessing> workflowProcessingFound = workflowProcessingManager.
                getWfpByCurrentNodeIdAndCompletion(organizationIdList, isCompleted);
        return buildRequestTableFromWfpData(workflowProcessingFound);
    }

    protected List<RequestTable> getRequestsReviewedHere(boolean isCompleted) {
        List<WorkflowProcessing> workflowProcessingFound = workflowProcessingManager.getWfpByCurrentNodeIdAndCompletion(getCurrentUser().currentOrgId, isCompleted);
        return buildRequestTableFromWfpData(workflowProcessingFound);
    }

    protected List<RequestTable> getRequestsReviewedAbove(boolean isCompleted) {
        List<WorkflowProcessing> workflowProcessingFound = new ArrayList<>();

        // Get active work flows for each, add to list
        List<WorkflowProcessing> workflowProcessingList = workflowProcessingManager.findForcedUpByNodeId(getCurrentUser().currentOrgId, isCompleted);

        for (WorkflowProcessing WorkflowProcessing : workflowProcessingList) {
            for (WorkflowLevelProcessing wfLevel : WorkflowProcessing.levels) {
                if (!StringUtil.isEmptyOrNull(wfLevel.status) && null != wfLevel.nodeRef) {
                    if (wfLevel.status.equals(EWorkflowLevelStatus.FORCEDUP.toString()) &&
                            wfLevel.nodeRef.id.equals(getCurrentUser().currentOrgId)) {
                        workflowProcessingFound.add(WorkflowProcessing);
                    }
                }
            }
        }
        return buildRequestTableFromWfpData(workflowProcessingFound);
    }
    
    String getRequestReviewStatus(WorkflowLevelProcessing currentLevel) {
        int unassignedReviews = 0;
        int pendingReviews = 0;
        int holdReviews = 0;
        int completedReviews = 0;
        
        int totalReviews = currentLevel.reviews.size();
        
        String status = "";
        
        for (Review review : currentLevel.reviews) {
            if (review.reviewStatus.equals(EReviewStatus.NEW.toString()) ||
                    review.reviewStatus.equals(EReviewStatus.RECALLED.toString())) {
                unassignedReviews++;
            }
            else if (review.reviewStatus.equals(EReviewStatus.PENDING.toString()) ||
                    review.reviewStatus.equals(EReviewStatus.REWORK.toString())) {
                pendingReviews++;
            } else if (review.reviewStatus.equals(EReviewStatus.HOLD.toString())) {
                holdReviews++;
            } else if (review.reviewStatus.equals(EReviewStatus.SUBMITTED.toString()) ||
                    review.reviewStatus.equals(EReviewStatus.SKIPPED.toString())) {
                completedReviews++;
            }
        }
        
        if (completedReviews == totalReviews){
            status = "Completed";
        }
        else if(holdReviews > 0){
            status = "Hold";
        }
        else if(unassignedReviews > 0){
            status = "Unassigned";
        }
        else if(pendingReviews > 0 && holdReviews == 0){
            status = "Pending";
        }
        
        return status;
    }
    
    String getRequestSubmitterName(EquipmentRequest equipmentRequest) {
        String firstName = equipmentRequest.requestInformation.submitter.firstName;
        String lastName = equipmentRequest.requestInformation.submitter.lastName;
        return firstName + " " + lastName;
    }

    protected void mapRequestData(Map<String, RequestTable> requestTableMap, List<EquipmentRequest> equipmentRequestList) {
        for (EquipmentRequest request : equipmentRequestList) {
            RequestTable requestTable = new RequestTable();

            if (requestTableMap.containsKey(request.getId())) {
                requestTable = requestTableMap.get(request.getId());
            }

            addRequestTableData(requestTable, request, null);
            requestTableMap.put(requestTable.id, requestTable);
        }
    }

    protected void mapWFProcessingData(Map<String, RequestTable> requestTableMap, List<WorkflowProcessing> workflowProcessingList) {
        for (WorkflowProcessing workflowProcessing : workflowProcessingList) {
            RequestTable requestTable = new RequestTable();

            if (requestTableMap.containsKey(workflowProcessing.requestId)) {
                requestTable = requestTableMap.get(workflowProcessing.requestId);
            }

            addRequestTableData(requestTable, null, workflowProcessing);
            requestTableMap.put(requestTable.id, requestTable);
        }
    }

    public List<RequestTable> getEquipmentRequests(String filterId, Boolean isCompleted, List<RoleRef> userRoles, List<String> organizationIds, String agencyId) {
        List<RequestTable> requestTableList = new ArrayList<>();

        if (RequestParameter.MY_REQUESTS.equals(filterId)) {
            requestTableList = getRequestsSubmittedByMe(isCompleted);
        }else if(RequestParameter.MY_ACTION_REQUIRED.equals(filterId) && BooleanUtils.isNotTrue(isCompleted)){
            requestTableList = getRequestsRequiringMyAction(userRoles);
        } else if (RequestParameter.MY_ORGS_REQUESTS.equals(filterId)) {
            requestTableList = getRequestsSubmittedByMyOrg(isCompleted);
        } else if (RequestParameter.AGENCY_REQUESTS.equals(filterId) && BooleanUtils.isTrue(isCompleted)) {
            requestTableList = getRequestsSubmittedByMyAgency(isCompleted, agencyId);
        } else if (RequestParameter.REVIEW_MY_ORG.equals(filterId)) {
            requestTableList = getRequestsReviewedHere(isCompleted);
        } else if (RequestParameter.REVIEW_ABOVE_ORGS.equals(filterId)) {
            requestTableList = getRequestsReviewedAbove(isCompleted);
        } else if (RequestParameter.REVIEW_BELOW_ORGS.equals(filterId)) {
            requestTableList = getRequestsReviewedBelow(organizationIds, isCompleted);
        } else if (RequestParameter.REVIEW_ALL.equals(filterId)) {

            List<RequestTable> requestTableListHere = getRequestsReviewedHere(isCompleted);
            List<RequestTable> requestTableListAbove = getRequestsReviewedAbove(isCompleted);
            List<RequestTable> requestTableListBelow = getRequestsReviewedBelow(organizationIds, isCompleted);

            List<RequestTable> tempList = Stream.of(requestTableListHere, requestTableListAbove, requestTableListBelow)
                    .flatMap(Collection::stream).collect(Collectors.toList());
            requestTableList = addReviewAllTables(tempList);


        }
        return requestTableList;
    }

    private List<RequestTable> addReviewAllTables(List<RequestTable> all) {
        Map<String, RequestTable> returnMap = new HashMap<>();
        for (RequestTable table: all) {
          returnMap.put(table.id, table);
        }
        return new ArrayList<>(returnMap.values());
    }

}
