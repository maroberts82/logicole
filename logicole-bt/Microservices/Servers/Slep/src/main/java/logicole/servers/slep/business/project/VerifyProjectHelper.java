package logicole.servers.slep.business.project;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import logicole.common.datamodels.slep.SlepLotNumber;
import logicole.common.datamodels.slep.LotNumberIdentifier;
import logicole.common.datamodels.slep.SlepProject;
import logicole.common.datamodels.slep.ProjectLotNumber;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.slep.utils.ErrMsgStr;

public class VerifyProjectHelper {
	
	private SlepProject modifiedProject;
	private List<ProjectLotNumber> lotsToVerify;
	private String usersName;
	private Date updateDate;
	
	private Map<String, ProjectLotNumber> idProjectLotMap;
	private Map<LotNumberIdentifier, ProjectLotNumber> identifierLotNumMap;
	
	VerifyProjectHelper(SlepProject project, List<ProjectLotNumber> lotsToVerify, String usersName) {
		this.usersName = usersName;
		
		modifiedProject = SlepProject.getSlepProjectDO(project, usersName);
		this.lotsToVerify = lotsToVerify;
		
		identifierLotNumMap = new HashMap<>( modifiedProject.slepLotNumbers.size() );
		idProjectLotMap = new HashMap<>( modifiedProject.slepLotNumbers.size() );
		
		for (ProjectLotNumber lot : modifiedProject.slepLotNumbers) {
			LotNumberIdentifier identifier = new LotNumberIdentifier(lot.nsn, lot.lotNum );
			idProjectLotMap.put(lot.id, lot);
			identifierLotNumMap.put(identifier, lot);
		}
		
		updateDate = new Date();
		modifiedProject.updatedDate = updateDate;
	}
	
	void verifyProjectLotNumbers() throws ValidationException {
		if ( !areLotNumbersVerifiable() ) {
			throw new ValidationException(ErrMsgStr.ERR_PROJECT_NOT_VERIFIABLE);
		}
		
		for (ProjectLotNumber lot : lotsToVerify) {
			LotNumberIdentifier identifier = new LotNumberIdentifier(lot.lotNumberInfo);
			ProjectLotNumber entityLot = identifierLotNumMap.get(identifier);
			
			if (entityLot==null) {
				throw new ValidationException(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
			}
			
			entityLot.verifiedBy = usersName;
			entityLot.verifiedDate = updateDate;
		}
	}
	
	SlepLotNumber getLotNumberWithUpdatedValues(SlepLotNumber unmodifiedLot) {
		ProjectLotNumber projectLot = idProjectLotMap.get( unmodifiedLot.getId() );
		
		SlepLotNumber lot = SlepLotNumber.getSlepLotNumber(unmodifiedLot);
		
		lot.updateLotStatus(projectLot.fdaLotStatusRef.statusCode, projectLot.fdaLotStatusRef.statusDescription, updateDate);
		
		if (projectLot.newExpirationDate!=null) {
			lot.currentExpDate = projectLot.newExpirationDate;
		}
		
		return lot;
	}
	
	static boolean isExpirationDateValid(int lotStatusCd, Date newExpirationDate) {
		List<Integer> requiringStatuses =  Arrays.asList(ProjectManager.REQUIRES_NEW_EXP_DATE_STATUS_CD_LIST);
		
		boolean isExpDateRequired = requiringStatuses.contains(lotStatusCd);
		
		return
			(newExpirationDate==null && !isExpDateRequired) ||
			(newExpirationDate!=null && isExpDateRequired);
	}

	private boolean areLotNumbersVerifiable() {
		
		for (ProjectLotNumber lot : lotsToVerify) {
			LotNumberIdentifier identifier = new LotNumberIdentifier(lot.lotNumberInfo);
			
			if (!isLotNumberVerifiable( identifierLotNumMap.get(identifier) )) {
				return false;
			}
		}
		
		return true;
	}
	
	private boolean isLotNumberVerifiable(ProjectLotNumber lot) {
		Boolean isLotNumberVerifiable = true;

		if (lot.fdaLotStatusRef==null) {
			isLotNumberVerifiable = false;
		}
		
		if ( StringUtil.isBlankOrNull(lot.fdaDecision) ) {
			isLotNumberVerifiable = false;
		}
		
		Integer lotStatus = lot.fdaLotStatusRef.statusCode;
		
		if ( ProjectManager.LOT_STATUS_CD_WHEN_ADDED_TO_PROJECT.equals(lotStatus) ) {
			isLotNumberVerifiable = false;
		}
		
		if (lot.fdaDecisionDate==null &&
				!Arrays.asList(ProjectManager.FDA_DECISION_DATE_NOT_REQUIRED).contains(lotStatus) ) {
			isLotNumberVerifiable = false;
		}
		
		if ( !isExpirationDateValid(lotStatus, lot.newExpirationDate) ) {
			isLotNumberVerifiable = false;
		}
		
		return isLotNumberVerifiable;
	}
	
	List<String> getVerifiedLotNumberIds() {
		List<String> ids = new ArrayList<>( lotsToVerify.size() );
		
		for (ProjectLotNumber lot: lotsToVerify) {
			LotNumberIdentifier identifier = new LotNumberIdentifier(lot.lotNumberInfo);
			String lotId = identifierLotNumMap.get(identifier).id;
			ids.add(lotId);
		}
		
		return ids;
	}
	
	SlepProject getModifiedProject() {
		return modifiedProject;
	}
}
