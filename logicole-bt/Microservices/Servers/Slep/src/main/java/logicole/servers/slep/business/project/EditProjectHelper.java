package logicole.servers.slep.business.project;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import logicole.common.datamodels.slep.SlepLotNumber;
import logicole.common.datamodels.slep.LotNumberIdentifier;
import logicole.common.datamodels.slep.LotStatus;
import logicole.common.datamodels.slep.SlepLotStatus;
import logicole.common.datamodels.slep.SlepProject;
import logicole.common.datamodels.slep.ProjectLotNumber;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.servers.slep.business.LotNumberManager;
import logicole.servers.slep.utils.ErrMsgStr;

class EditProjectHelper {
	private LotNumberManager lotManager;
	
	private SlepProject project;
	private Map<String, ProjectLotNumber> idProjLotMap;
	private Map<String, SlepLotNumber> idLotNumMap;
	private boolean areLotNumbersValid;
	List<LotNumberIdentifier> addableLotIdentifiers;
	List<SlepLotNumber> matchingLots;
	
	List<String> addedLotIds = new ArrayList<>();
	List<String> removedLotIds = new ArrayList<>();
	List<SlepLotNumber> invalidatedLots = new ArrayList<>();
	
	EditProjectHelper(LotNumberManager lotManager, List<ProjectLotNumber> newProjectLotList) {
		this.lotManager = lotManager;
		
		Map<LotNumberIdentifier, ProjectLotNumber> identifierLotMap = new HashMap<>( newProjectLotList.size() );
		for (ProjectLotNumber projectLot : newProjectLotList) {
			LotNumberIdentifier identifier =  new LotNumberIdentifier(projectLot.lotNumberInfo);
			identifierLotMap.put(identifier, projectLot);
		}
		
		matchingLots = lotManager.getLotNumberListByLotNumberIdentifiers(
				new ArrayList<>(identifierLotMap.keySet()) );
		
		//if less matches are returned than what were supplied, then some lot identifiers must be invalid
		areLotNumbersValid = matchingLots.size()==newProjectLotList.size();
		
		idProjLotMap = new HashMap<>( matchingLots.size() );
		idLotNumMap = new HashMap<>( matchingLots.size() );
		for (SlepLotNumber lot : matchingLots) {
			LotNumberIdentifier identifier = new LotNumberIdentifier(lot.slepCatalogRef.nsn, lot.lotNum);
			ProjectLotNumber projectLot = identifierLotMap.get(identifier);
			idProjLotMap.put(lot.getId(), projectLot);
			idLotNumMap.put(lot.getId(), lot);
		}
	}
	
	void updateLotNumbersOfProject(SlepProject existingProject) throws ValidationException {
		if (!areLotNumbersValid) {
			throw new ValidationException(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
		}
		
		project = existingProject;
		
		List<String> alreadyMatchedLots = deleteOrUpdateLotNumbersOfProject();
		
		//remove already matched lots so that only lots that need added remain
		alreadyMatchedLots.stream().forEach(idProjLotMap::remove);
		
		List<SlepLotNumber> addableLots = lotManager.getLotNumbersNotInProject( Arrays.asList(ProjectManager.ADDABLE_LOT_STATUS_CD_LIST) );
		 
		addableLotIdentifiers = addableLots.stream()
		 	.map(LotNumberIdentifier::new)
			.collect(Collectors.toList());
		 
		addLotNumbersToProject();
	}
	
	public List<String> getAddedLotIds() {
		return addedLotIds;
	}
	
	public List<String> getRemovedLotIds() {
		return removedLotIds;
	}
	
	public List<SlepLotNumber> getInvalidatedLots() {
		return invalidatedLots;
	}
	
	/**
	 * Delete or Update existing lot numbers
	 * 
	 * @return List of ids that were checked for updating/deleting
	 * @throws ValidationException 
	 */
	private List<String> deleteOrUpdateLotNumbersOfProject() throws ValidationException {
		if ( ListUtil.isEmpty(project.slepLotNumbers) ) {
			return new ArrayList<>(0);
		}
		
		List<String> matchedLots = new ArrayList<>( project.slepLotNumbers.size() );
		List<ProjectLotNumber> removeList = new ArrayList<>();
		List<ProjectLotNumber> addList = new ArrayList<>();
		
		for ( ProjectLotNumber projectLot : project.slepLotNumbers ) {
			ProjectLotNumber inputLot = idProjLotMap.get( projectLot.id );
			matchedLots.add( projectLot.id );
			
			if (inputLot==null) {
				markLotForRemoval(removeList, projectLot);
				continue;
			}
			
			if ( !isLotNumInfoEqualProjectLotNumberDO(projectLot, inputLot) ) {
			    LotStatus status = getLotStatus(inputLot.fdaLotStatusRef.statusDescription);
			    ProjectLotNumber newLot = new ProjectLotNumber(projectLot.id, inputLot, status);
			    
			    if ( !isProjectLotNumberValid(newLot) ) {
			        throw new ValidationException(ErrMsgStr.STR_ERR_INVALID_INPUT);
			    }
			    
			    markLotForUpdate(removeList, addList, projectLot, newLot);
			}
		}
		
		if ( !removeList.isEmpty() ) {
			project.removeLotNumbers(removeList);
		}
		
		if ( !addList.isEmpty() ) {
			project.addLotNumbers(addList);
		}
		
		return matchedLots;
	}
	
	private void addLotNumbersToProject() throws ValidationException {
		for ( Map.Entry<String,ProjectLotNumber> entry : idProjLotMap.entrySet() ) {
			String id = entry.getKey();
			ProjectLotNumber lotInfo = entry.getValue();
			
			if ( !addableLotIdentifiers.contains( new LotNumberIdentifier(lotInfo.lotNumberInfo) ) ) {
				throw new ValidationException(ErrMsgStr.ERR_PROJECT_LOTNUMBER_NOT_ADDABLE);
			}
			
			LotStatus status = getLotStatus(lotInfo.fdaLotStatusRef.statusDescription);
			
			ProjectLotNumber newLot = new ProjectLotNumber(id, lotInfo, status);
			
			if ( !isProjectLotNumberValid(newLot) ) {
				throw new ValidationException(ErrMsgStr.STR_ERR_INVALID_INPUT);
			}
			
			project.addLotNumber(newLot);
			addedLotIds.add(id);
		}
	}
	
	private void markLotForUpdate(
			List<ProjectLotNumber> removeList,
			List<ProjectLotNumber> addList,
			ProjectLotNumber projectLot,
			ProjectLotNumber newLot
	) throws ValidationException
	{
		removeList.add(projectLot);
		addList.add(newLot);
		
		checkForUnverifying(projectLot);
	}
	
	private void markLotForRemoval(List<ProjectLotNumber> removeList, ProjectLotNumber projectLot) {
		removeList.add(projectLot);
		removedLotIds.add( projectLot.id );
		
		checkForUnverifying(projectLot);
	}
	
	private void checkForUnverifying(ProjectLotNumber projectLot) {
		if (projectLot.verifiedDate==null) {
			return;
		}
		
		SlepLotNumber lotDO = idLotNumMap.get( projectLot.id );
		
		if (lotDO==null) {
			lotDO = lotManager.getLotNumberById( projectLot.id );
		}
		
		invalidatedLots.add(lotDO);
	}
	
	private boolean isLotNumInfoEqualProjectLotNumberDO(ProjectLotNumber lotDO, ProjectLotNumber info) {
		Boolean isLotNumInfoEqualProjectLotNumberDO = true;
		String doFdaDecision = lotDO.fdaDecision;
		if (doFdaDecision==null && info.fdaDecision!=null ) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		} 
		
		if ( doFdaDecision != null && !doFdaDecision.equals(info.fdaDecision) ) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		}
		
		Date doFdaDecisionDate = lotDO.fdaDecisionDate;
		if (doFdaDecisionDate==null && info.fdaDecisionDate!=null) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		}
		
		if (doFdaDecisionDate !=null && !doFdaDecisionDate.equals(info.fdaDecisionDate) ) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		}
		
		Date doNewExpirationDate = lotDO.newExpirationDate;
		if (doNewExpirationDate==null && info.newExpirationDate!=null ) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		} 
		
		if (doNewExpirationDate != null && !doNewExpirationDate.equals(info.newExpirationDate) ) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		}
		
		String doComment = lotDO.comment;
		if (doComment==null && info.comment!=null ) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		} 
		if ( doComment !=null && !doComment.equals(info.comment) ) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		}
		
		LotStatus lotStatus = lotDO.fdaLotStatusRef;
		boolean isFdaStatusNull = lotStatus==null || lotStatus.statusDescription==null;
		
		if (isFdaStatusNull && info.fdaLotStatusRef.statusDescription!=null) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		} 
		
		if ( !isFdaStatusNull &&
				!lotStatus.statusDescription.equalsIgnoreCase(info.fdaLotStatusRef.statusDescription) ) {
			isLotNumInfoEqualProjectLotNumberDO = false;
		}
		
		return isLotNumInfoEqualProjectLotNumberDO;
	}
	
	private boolean isProjectLotNumberValid(ProjectLotNumber projectLot) throws ValidationException {
        boolean isValid = true;
        
	    if ( !projectLot.fdaLotStatusRef.statusDescription.equals(projectLot.fdaDecision) ) {
            //validate fdaDecision is valid
            getLotStatus(projectLot.fdaDecision);
        }
	    
	    if ( !isNewExpirationDateValid(projectLot.id, projectLot.fdaLotStatusRef.statusCode, projectLot.newExpirationDate) ) {
	        isValid = false;
        }
        
        return isValid;
	}
	
	private boolean isNewExpirationDateValid(String id, Integer lotStatusCode, Date newExpirationDate) {
		Optional<SlepLotNumber> lotNum = matchingLots.stream()
		                                    .filter( lot->id.equals(lot.getId()) )
		                                    .findAny();
	    
		if ( !lotNum.isPresent() ) {
		    return true;
		}
		
		if ( ProjectManager.LOT_STATUS_CD_FAILED_TESTING.equals(lotStatusCode) ) {
		    Date currentExpirationDate = lotNum.get().currentExpDate;
		    
		    if ( currentExpirationDate!=null &&
		            currentExpirationDate.compareTo(newExpirationDate) < 0 ) {
		        return false;
		    }
		} else if (newExpirationDate!=null) {
		    
		    Date originalExpirationDate = lotNum.get().originalExpDate;
			
		    if ( originalExpirationDate!=null &&
		            newExpirationDate.compareTo(originalExpirationDate) <= 0 ) {
				return false;
			}
		}
		
		return true;
	}
	
	private LotStatus getLotStatus(String statusDescription) throws ValidationException {
		
		SlepLotStatus status = lotManager.getStatusFromTx(statusDescription);
		
		if ( status==null || !status.isFdaStatus ) {
			throw new ValidationException(ErrMsgStr.ERR_PROJECT_NOT_FDA_STATUS);
		}
		
		return new LotStatus(status);
	}
}
