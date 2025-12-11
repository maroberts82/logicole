package logicole.gateway.services.realpropertyproject.workflow;

import logicole.apis.realpropertyproject.IRealPropertyWorkflowMicroserviceApi;
import logicole.common.datamodels.CurrentUserBT;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.workflow.*;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.datamodels.user.UserProfile;
import logicole.common.datamodels.workflow.WorkflowAction;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.datamodels.workflow.WorkflowStep;
import logicole.common.general.constants.StringConstants;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.gateway.common.workflow.BaseWorkflowService;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.user.UserService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class RequirementWorkflowService extends BaseWorkflowService<Requirement, IRealPropertyWorkflowMicroserviceApi> {

    public static final String APPROVE_STR = ERequirementWorkflowActionName.APPROVE.displayText;
    public static final String CANCEL_STR = ERequirementWorkflowActionName.CANCEL.displayText;
    public static final String DENY_STR = ERequirementWorkflowActionName.DENY.displayText;
    public static final String HIGHER_APPROVAL_STR = ERequirementWorkflowActionName.HIGHER_APPROVAL.displayText;
    public static final String HOLD_STR = ERequirementWorkflowActionName.HOLD.displayText;
    public static final String RESUME_STR = ERequirementWorkflowActionName.RESUME.displayText;
    public static final String RETRACT_STR = ERequirementWorkflowActionName.RETRACT.displayText;
    public static final String REWORK_STR = ERequirementWorkflowActionName.REWORK.displayText;
    public static final String SUBMIT_STR = ERequirementWorkflowActionName.SUBMIT.displayText;
    public static final String ACCEPT_STR = ERequirementWorkflowActionName.ACCEPT.displayText;
    public static final String REJECT_STR = ERequirementWorkflowActionName.REJECT.displayText;
    public static final String CREATE_STR = ERequirementWorkflowActionName.CREATE.displayText;
    public static final String CLOSED_BY_PACKAGE_STR = ERequirementWorkflowActionName.CLOSED_BY_PACKAGE.displayText;
    
    public static final String CURRENT_NODE_TYPE_ATTR_FIELD = "currentNodeTypeId";
    public static final String PREV_NODE_TYPE_ATTR_FIELD = "previousNodeTypeId";
    public static final String NEXT_NODE_TYPE_ATTR_FIELD = "nextNodeTypeId";
    
    private static final String CLOSED_STR = ERequirementWorkflowStepName.CLOSED.displayText;
    private static final String CREATION_STR = ERequirementWorkflowStepName.CREATION.displayText;
    
    @Inject
    OrganizationService organizationService;
    @Inject
    UserService userService;
    @Inject
    StringUtil stringUtil;
    @Inject
    protected CurrentUserBT currentUserBT;

    public List<WorkflowAction> determineActions(Requirement requirement, UserProfile userProfile) {
    	WorkflowState workflowState = requirement.workflowState;
    	RequirementWorkflowProcess requirementWorkflowProcess = requirement.requirementWorkflowProcess;
    	
        List<WorkflowAction> actions = new ArrayList<>();

        if (null == workflowState || null == requirementWorkflowProcess || null == requirementWorkflowProcess.currentOrganizationRef) {
            return null;
        }

        ELevelLocation userOrgLevelVsReq = determineUserLevelLocation(workflowState, requirementWorkflowProcess, userProfile);

        if (ELevelLocation.BELOW.name().equals(userOrgLevelVsReq.name())) {

        	actions.add(getSpecificWorkflowStepAction(workflowState.currentStep, RETRACT_STR));

        } else if (ELevelLocation.AT.name().equals(userOrgLevelVsReq.name()) ||
        		(ELevelLocation.ABOVE.name().equals(userOrgLevelVsReq.name()) && ERequirementWorkflowStepName.APPROVED.displayText.equals(workflowState.currentStep.name))) {

        	boolean canCancel = isCancellable(requirement);
        	actions.addAll(filterForWorkflowStepActions(workflowState.currentStep, canCancel, userProfile));
        }

        // filter out "funds programmed" from workflow for individual requirement now. maybe need to put it back.
        if (Boolean.FALSE.equals(requirement.isPackageInd) ) {
        	actions = actions.stream().filter(action -> action != null && !ERequirementWorkflowActionName.FUNDS_PROGRAMMED.displayText.equals(action.name)).collect(Collectors.toList());
        }
        
        return actions;
    }

    private boolean isCancellable(Requirement requirement) {
    	if ( (requirement.projectRef != null && !StringUtil.isEmptyOrNull(requirement.projectRef.id)) ||
    		(requirement.workOrderRef != null && !StringUtil.isEmptyOrNull(requirement.workOrderRef.id)) ) {
    		return false;
    	} 
    	
    	return true;
    }
    
    private ELevelLocation determineUserLevelLocation(WorkflowState workflowState, RequirementWorkflowProcess requirementWorkflowProcess, UserProfile userProfile) {
        ELevelLocation userLevelLocation = null;

        if (null == workflowState || null == requirementWorkflowProcess || null == requirementWorkflowProcess.currentOrganizationRef) {
            return null;
        }

        String userNodeId = userProfile.currentNodeRef.id;
        String workflowStateNodeId = requirementWorkflowProcess.currentOrganizationRef.id;
        String workflowAncestry = requirementWorkflowProcess.currentOrganizationRef.ancestry;

        if (!StringUtil.isEmptyOrNull(workflowStateNodeId)) {

            if (userNodeId.equals(workflowStateNodeId)) {
                userLevelLocation = ELevelLocation.AT;
            } else if (workflowAncestry.contains(userNodeId)) {
                userLevelLocation = ELevelLocation.ABOVE;
            } else {
                userLevelLocation = ELevelLocation.BELOW;
            }

        }

        return userLevelLocation;
    }

    public WorkflowAction getSpecificWorkflowStepAction(WorkflowStep currentStep, String desiredAction) {
        List<WorkflowAction> workflowActions = currentStep.workflowStepDefinition.workflowActions;
        return workflowActions.stream()
                .filter(action -> desiredAction.equals(action.name))
                .findAny()
                .orElse(null);
    }

    private List<WorkflowAction> filterForWorkflowStepActions(WorkflowStep currentStep, boolean canCancel, UserProfile userProfile) {
		List<WorkflowAction> actionsFound = new ArrayList<>();
		List<WorkflowAction> workflowActions = currentStep.workflowStepDefinition.workflowActions;

		if (HOLD_STR.equals(currentStep.previousActionName)) {
			actionsFound.add(
					workflowActions.stream().filter(action -> RESUME_STR.equals(action.name) && hasPermission(action, userProfile)).findAny().orElse(null));
		} else {
			workflowActions.stream().forEach(action -> {
				if (action.isVisible && hasPermission(action, userProfile)) {
					if (CANCEL_STR.equals(action.name)) {
						if (canCancel) {
							actionsFound.add(action);
						}
					} else {
						actionsFound.add(action);
					}
				}
			});
		}

		return actionsFound;
    }

    private boolean hasPermission(WorkflowAction action, UserProfile userProfile) {
    	List<RoleRef> userRoles = userProfile.roleRefs;
    	List<RoleRef> actionRoles = action.roles;
    	if ( ListUtil.isEmpty(actionRoles)) {
    		return true;
    	}
    	else {
    		for(RoleRef role : actionRoles ) {
    			if ( userRoles.stream().anyMatch(r->r.id.equals(role.id))) {
    				return true;
    			}
    		}
    	}
    	
    	return false;
    }
  
    public OrganizationRef determineNextOrg(WorkflowState workflowState, String workflowDirection) {
        OrganizationRef nextOrgRef = null;

        List<Organization> orgsToFilter = organizationService.getOrganizationsByAncestry(workflowState.organizationRef.ancestry);

        String goToWorkflowNodeTypeId = null;
        if (NEXT_NODE_TYPE_ATTR_FIELD.equals(workflowDirection)) {
            goToWorkflowNodeTypeId = getAttributeValue(NEXT_NODE_TYPE_ATTR_FIELD, workflowState);
        } else if (CURRENT_NODE_TYPE_ATTR_FIELD.equals(workflowDirection)) {
            goToWorkflowNodeTypeId = getAttributeValue(CURRENT_NODE_TYPE_ATTR_FIELD, workflowState);
        } else if (PREV_NODE_TYPE_ATTR_FIELD.equals(workflowDirection)) {
            goToWorkflowNodeTypeId = getAttributeValue(PREV_NODE_TYPE_ATTR_FIELD, workflowState);
        }

        String finalNodeTypeId = goToWorkflowNodeTypeId;
        if (!StringUtil.isEmptyOrNull(finalNodeTypeId)) {
            Organization nextOrg = orgsToFilter.stream()
                    .filter(org -> finalNodeTypeId.equals(org.nodeTypeRef.id))
                    .findAny()
                    .orElse(null);

            if (null != nextOrg) {
                nextOrgRef = nextOrg.getRef();
            }
        }

        return nextOrgRef;
    }

    public List<RequirementReview> getReviews(WorkflowState workflowState, RequirementWorkflowProcess workflowProcess, UserProfile profile) {
        List<RequirementReview> reviews = new ArrayList<>();

        if (null == workflowState || null == workflowProcess) {
            return reviews;
        }

        List<String> stepNames = determineReviewProcessLevel(workflowState, profile, workflowProcess);
       
        if ( !ListUtil.isEmpty(stepNames)) {
        	for (String currentStepName : stepNames ) {
		        RequirementLevelProcess currentLevelToProcess = findProcessingLevel(workflowProcess, currentStepName);
		
		        if (null != currentLevelToProcess && null != currentLevelToProcess.reviews) {
		            reviews.addAll(currentLevelToProcess.reviews);
		        }
        	}
        }

        return reviews;
    }
    
    private List<String> determineReviewProcessLevel(WorkflowState workflowState, UserProfile userProfile, RequirementWorkflowProcess workflowProcess) {
    	List<String> stepNames = new ArrayList<>();
    	
    	if ( workflowProcess != null && !ListUtil.isEmpty(workflowProcess.levelProcessList) ) {
	    	 String userNodeId = userProfile.currentNodeRef.id;
	    	 for ( RequirementLevelProcess level : workflowProcess.levelProcessList ) {
	    		 if (!StringUtil.isEmptyOrNull(level.stepName) && !CLOSED_STR.equals(level.stepName)) {
		    		 String workflowStateNodeId = level.organizationRef.id;
		             String workflowAncestry = level.organizationRef.ancestry;
	
			         if ( (!StringUtil.isEmptyOrNull(workflowStateNodeId) && userNodeId.equals(workflowStateNodeId)) ||
			        	  (!StringUtil.isEmptyOrNull(workflowAncestry) &&  workflowAncestry.contains(userNodeId))) {
			            	 stepNames.add(level.stepName);
			         }
		    	 }
	    	 }
    	}
    	return stepNames;
    }
    
    public static RequirementLevelProcess findProcessingLevel(RequirementWorkflowProcess workflowProcess, String currentStepName) {
    	return RequirementWorkflowProcess.findProcessingLevel(workflowProcess, currentStepName);
    }
    
    public RequirementReview addNewReview(RequirementWorkflowProcess workflowProcess, WorkflowState workflowState, UserProfile userProfile) {
    	ELevelLocation userOrgLevelVsReq = determineUserLevelLocation(workflowState, workflowProcess, userProfile);

    	if (ELevelLocation.BELOW.name().equals(userOrgLevelVsReq.name())) {
            throw new ApplicationException("Unable to add a review at this level due to user permission.");
    	}
    	
        String currentStepName = workflowState.currentStep.name;
        RequirementReview requirementReview = null;
        if (!StringUtil.isEmptyOrNull(currentStepName) && !CLOSED_STR.equals(currentStepName)) {
            RequirementLevelProcess currentLevelToProcess = findProcessingLevel(workflowProcess, currentStepName);
            if (null != currentLevelToProcess) {
                requirementReview = buildNewReview(workflowState);
                if ( requirementReview ==  null ) {
                    throw new ApplicationException("Unable to add a review. No reviewer found.");
            	}
                currentLevelToProcess.reviews.add(requirementReview);
            } else {
                throw new ApplicationException(String.format("Reviews may not be added to requirements at the current workflow step: %s.", currentStepName));
            }
        } else {
            throw new ApplicationException("Unable to add a review at this time.");
        }
        return requirementReview;
    }

    public void removeReview(RequirementWorkflowProcess workflowProcess, WorkflowState workflowState, String reviewId) {
    	RequirementLevelProcess levelToProcess = RequirementWorkflowProcess.findProcessLevelByReviewId(workflowProcess, reviewId);

        if (null != levelToProcess) {
            RequirementReview requirementReview = levelToProcess.reviews.stream()
                    .filter(review -> reviewId.equals(review.reviewId))
                    .findAny()
                    .orElse(null);
            if (null != requirementReview) {
                if (StringUtil.isEmptyOrNull(requirementReview.reviewSelection)) {
                	levelToProcess.reviews.remove(requirementReview);
                } else {
                    // An override could be added here, in the future
                    throw new ApplicationException("Review submitted, unable to remove.");
                }
            }
        }
    }

    public RequirementReview skipReview(RequirementWorkflowProcess workflowProcess, WorkflowState workflowState, String reviewId, boolean isSkipped) {
        RequirementReview requirementReview = getReview(workflowProcess, workflowState, reviewId);

        if (null != requirementReview) {
            requirementReview.isSkipped = isSkipped;
            if (isSkipped) {
                requirementReview.reviewer = null;
                requirementReview.reviewStatus = EReviewStatus.SKIPPED;  
                requirementReview.candidateReviewers = null;
            } else {
                requirementReview.candidateReviewers = getCandidateReviewers(workflowState);
                requirementReview.reviewStatus = EReviewStatus.NEW;
            }
        } else {
            throw new ApplicationException("Review not found, try refreshing.");
        }

        return requirementReview;
    }
    
    public RequirementReview updateReviewStatus(RequirementWorkflowProcess workflowProcess, WorkflowState workflowState, RequirementReview updatedReview) {
        RequirementReview exsitingReview = getReview(workflowProcess, workflowState, updatedReview.reviewId);
        if ( exsitingReview == null )  {
        	throw new ApplicationException("Review not found, try refreshing.");
        }
        
        ReviewUser selectedUser = updatedReview.reviewer;
        if ( selectedUser != null ) {
        	String selectedUserId = selectedUser.id;
        	if ( selectedUserId.equalsIgnoreCase(StringConstants.ANY) || selectedUserId.equalsIgnoreCase(StringConstants.NULL)
        		|| selectedUserId.equalsIgnoreCase(StringConstants.UNDEFINED) || StringUtil.isEmptyOrNull(selectedUserId)) {
        		exsitingReview.reviewer = null;
        	} else {
        		exsitingReview.reviewer = selectedUser;
        	}
        }
        
        if ( EReviewStatus.PENDING.equals(updatedReview.reviewStatus) || EReviewStatus.REWORK.equals(updatedReview.reviewStatus) ) {
        	exsitingReview.issuer = getReviewUser(currentUserBT.getCurrentUser().profile);
        }
        exsitingReview.reviewStatus = updatedReview.reviewStatus;
        exsitingReview.dateUpdated = new Date();
    	return exsitingReview;
    }

    public RequirementReview updateReviewResult(RequirementWorkflowProcess workflowProcess, WorkflowState workflowState, RequirementReview updatedReview) {
        RequirementReview exsitingReview = getReview(workflowProcess, workflowState, updatedReview.reviewId);
        if ( exsitingReview == null )  {
        	throw new ApplicationException("Review not found, try refreshing.");
        }
        
        if ( !EReviewOptions.getDisplayTextList().contains(updatedReview.reviewSelection) ) {
        	throw new ApplicationException("invalid review result.");
        }
        
        exsitingReview.reviewSelection = updatedReview.reviewSelection;
        exsitingReview.reviewComment = updatedReview.reviewComment;
        exsitingReview.reviewStatus = EReviewStatus.SUBMITTED;
        exsitingReview.dateUpdated = new Date();
    	return exsitingReview;
    }

    private RequirementReview getReview(RequirementWorkflowProcess workflowProcess, WorkflowState workflowState, String reviewId){
    	List<RequirementReview> allReviews = new ArrayList<>();
    	if( workflowProcess != null && !ListUtil.isEmpty(workflowProcess.levelProcessList)) {
			for (RequirementLevelProcess level : workflowProcess.levelProcessList) {
				allReviews.addAll(level.reviews);
			}
    	}
    	
        RequirementReview foundReview = null;

        if ( !ListUtil.isEmpty(allReviews)) {
        	foundReview = allReviews.stream()
                    .filter(review -> reviewId.equals(review.reviewId))
                    .findAny()
                    .orElse(null);
        }
        
        if ( foundReview == null ) {
            throw new ApplicationException("Unable to find this review, try refreshing.");
        }

        return foundReview;
    }

    private RequirementReview buildNewReview(WorkflowState workflowState) {
    	List<ReviewUser> candidates = getCandidateReviewers(workflowState);
    	if (ListUtil.isEmpty(candidates)) {
    		return null;
    	}
    	
        RequirementReview requirementReview = new RequirementReview();
        requirementReview.reviewId = stringUtil.getUUID();
        requirementReview.reviewDisplayName = getRoleName(workflowState);
        requirementReview.candidateReviewers = candidates;
        requirementReview.reviewOptions.addAll(Arrays.asList(EReviewOptions.values()));
        requirementReview.reviewStatus = EReviewStatus.NEW;
        return requirementReview;
    }

    private List<ReviewUser> getCandidateReviewers(WorkflowState workflowState) {
        List<ReviewUser> returnProfiles = new ArrayList<>();
        List<String> roleIds = getRoleIds(workflowState);
        List<UserProfile> profiles = userService.getUsersWithRoleRefs(roleIds);
        if (!ListUtil.isEmpty(profiles)) {
        	Comparator<UserProfile> byLastName = Comparator.comparing(user->user.lastName);
			returnProfiles = profiles.stream().sorted(byLastName).map(this::getReviewUser).collect(Collectors.toList());
        }
        return returnProfiles;
    }

    private ReviewUser getReviewUser(UserProfile userProfile) {
    	ReviewUser reviewer = new ReviewUser();
    	reviewer.id = userProfile.getId();
    	reviewer.email = userProfile.email;
    	reviewer.firstName = userProfile.firstName;
    	reviewer.lastName = userProfile.lastName;
    	reviewer.fullName = userProfile.getFullName() + " - " + userProfile.nodeTypeRef.name + " level";
    	
    	return reviewer;
    }

    private String getAttributeValue(String attName, WorkflowState workflowState) {
        Map<String, String> attributes = workflowState.currentStep.workflowStepDefinition.attributes;
        return attributes.get(attName);
    }

    private String getRoleName(WorkflowState workflowState) {
        String roleName = null;
        List<RoleRef> roleRefs = workflowState.currentStep.workflowStepDefinition.roles;
        if (null != roleRefs && roleRefs.size() > 0) {
            roleName = roleRefs.get(0).name;
        }
        return roleName;
    }

    private List<String> getRoleIds(WorkflowState workflowState) {
        List<String> returnIds = new ArrayList<>();
        List<RoleRef> roleRefs = workflowState.currentStep.workflowStepDefinition.roles;
        if (null != roleRefs && roleRefs.size() > 0) {
            returnIds = roleRefs.stream().map(RoleRef::getId).collect(Collectors.toList());
        }
        return returnIds;
    }

    public void buildProcessingLevel(RequirementWorkflowProcess requirementWorkflowProcess, WorkflowState workflowState) {
        RequirementLevelProcess levelToProcess = findProcessingLevel(requirementWorkflowProcess, workflowState.currentStep.name);
        // Only build if its missing
        if (null == levelToProcess) {
            levelToProcess = new RequirementLevelProcess();
            levelToProcess.reviews = new ArrayList<>();
            levelToProcess.stepName = workflowState.currentStep.name;
            levelToProcess.organizationRef = requirementWorkflowProcess.currentOrganizationRef;
            // May need to add more...

            requirementWorkflowProcess.levelProcessList.add(levelToProcess);
        }
    }
    
    
    public List<RequirementReviewSummary> getReviewStatusList(WorkflowState workflowState, RequirementWorkflowProcess workflowProcess, UserProfile profile) {
    	List<RequirementReviewSummary> reviewSummaryList = new ArrayList<>();

        if (null == workflowState || null == workflowProcess) {
            return reviewSummaryList;
        }

        List<RequirementLevelProcess> levelProcessList = workflowProcess.levelProcessList;

        if ( !ListUtil.isEmpty(levelProcessList)) {
        	for(RequirementLevelProcess level : levelProcessList) {
        		if (null != level && !ListUtil.isEmpty(level.reviews)) {
        			String organizationName = "";
        			if ( level.organizationRef != null ) {
        				organizationName = level.organizationRef.name;
        			}
        			for(RequirementReview review : level.reviews) {
        				RequirementReviewSummary reviewSummary = new RequirementReviewSummary();
        		    	reviewSummary.organizationName = organizationName;
        		    	reviewSummary.level = level.stepName;
        		    	
        		    	convertReviewSummary(review, reviewSummary);
        				reviewSummaryList.add(reviewSummary);
        			}
        		}
        	}
        }
  
        return reviewSummaryList;
    }
    

    private List<RequirementLevelProcess> getAtBelowLevelProcessing(RequirementWorkflowProcess workflowProcess, String currentStepName) {
    	List<RequirementLevelProcess> levelProcessList = new ArrayList<>();
    	RequirementLevelProcess currentProcessingLevel = findProcessingLevel(workflowProcess, currentStepName);
    	if ( currentProcessingLevel != null ) {
    		levelProcessList.add(currentProcessingLevel);
    		int currentLevelIndex = workflowProcess.levelProcessList.indexOf(currentProcessingLevel );
    		if ( currentLevelIndex > 1 ) {
    			for( int i=(currentLevelIndex -1); i>0; i--) {
    				levelProcessList.add(workflowProcess.levelProcessList.get(i));
    			}
    		}
    	}
    	
    	return levelProcessList;
    }
    
    private RequirementReviewSummary convertReviewSummary(RequirementReview review, RequirementReviewSummary reviewSummary ) {
    	reviewSummary.reviewDisplayName = review.reviewDisplayName;
    	reviewSummary.reviewStatus = review.reviewStatus.displayText + (StringUtil.isBlankOrNull(review.reviewSelection) ? "" : String.format(" (%s) ", review.reviewSelection)) ;
    	reviewSummary.date = review.dateUpdated;
    	if ( review.reviewer != null )
    		reviewSummary.userName = review.reviewer.fullName;
    	else if ( review.issuer != null )
    		reviewSummary.userName = review.issuer.fullName;
    	else
    		reviewSummary.userName = "";
    	reviewSummary.comment =  review.reviewComment;
    	
    	return reviewSummary;
    	
    }
    
    public boolean isInAssignedStep(Requirement requirement) {
    	boolean isInAssigned = false;
    	if ( requirement.workflowState != null && requirement.workflowState.currentStep != null &&
        	 ERequirementWorkflowStepName.ASSIGNED.displayText.equalsIgnoreCase(requirement.workflowState.currentStep.name) ) {
    		isInAssigned = true;
}
    	
    	return isInAssigned;
    }
    
    public boolean isInAprovedStep(Requirement requirement) {
    	boolean isInApproved = false;
    	if ( requirement.workflowState != null && requirement.workflowState.currentStep != null &&
        	 ERequirementWorkflowStepName.APPROVED.displayText.equalsIgnoreCase(requirement.workflowState.currentStep.name) ) {
    		isInApproved = true;
        }
    	
    	return isInApproved;
    }

}
