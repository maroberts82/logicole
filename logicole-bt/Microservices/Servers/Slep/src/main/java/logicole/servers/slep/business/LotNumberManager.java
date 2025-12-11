package logicole.servers.slep.business;

import logicole.common.datamodels.slep.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.slep.business.project.ProjectManager;
import logicole.servers.slep.dao.LotNumberDao;
import logicole.servers.slep.utils.ErrMsgStr;
import logicole.servers.slep.utils.FilterUtil;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@ApplicationScoped
public class LotNumberManager extends BaseManager {

	private static final  String ACTION_VIEW_STR = "View";
	private static final  String ACTION_EDIT_STR = "Edit";
	private static final  String ACTION_APPROVE_STR = "Approve";
	
	protected static final int LOTNUM_MANUFACTURE_MAX_SIZE = 255;
	private static final int LOTNUM_MAX_SIZE = 25;
	private static final int LOTNUM_COMMENT_MAX_SIZE = 200;
	private static final int LOTNUM_NDC_LENGTH = 13;
	private static final String LOTNUM_NDC_FORMAT = ".{5}-.{4}-.{2}";
	private static final String LOTNUM_MANUFACTURE_NOT_AVAIL = "-- NOT AVAILABLE --";

    private static final int LOT_STATUS_PENDING_FOR_PHOTO = 0;   // "NEW - PENDING FOR PRODUCT PHOTO"
    private static final int LOT_STATUS_PENDING = 1;             // "NEW LOT NUMBER, PENDING APPROVAL"
    private static final int LOT_STATUS_NOT_ENOUGH_INV = 7;      // "NOT ENOUGH INV (LESS THAN $10K) TO TEST. BUDGET TO REPLACE"
    private static final int LOT_STATUS_REJECTED = 11;           // "REJECTED - ADDITIONAL PHOTO REQUIRED FOR VERIFICATION"
    private static final int LOT_STATUS_DISAPPROVED = 17;        //"NEW LOT NUMBER, DISAPPROVED"

    private static final int DEFAULT_NEW_LOT_NUM_STATUS = LOT_STATUS_PENDING_FOR_PHOTO;

    private static final Integer[] NONE_APPROVED_STATUS_CD_LIST = new Integer [] {
    		LOT_STATUS_PENDING_FOR_PHOTO,  
    		LOT_STATUS_PENDING,  
    		LOT_STATUS_REJECTED  
	};
    private static final  Integer[] VALID_APPROVAL_STATUS_CD_LIST = new Integer [] {
    		LOT_STATUS_NOT_ENOUGH_INV,   
			LOT_STATUS_REJECTED,  
			LOT_STATUS_DISAPPROVED   
	};

	
	private Map<String, String> filterMap = new HashMap<>();
	private List<SlepLotStatus> lotStatusList;
	
	@Inject
    private LotNumberDao lotNumDao;
    @Inject
	private CommonManager commonManager;
    @Inject
    private CatalogManager catalogManager;
    @Inject
	private SlepUserManager userManager;
	
	@PostConstruct
    public void start() {
        try {
		baseMongoDao =  lotNumDao;
	    filterMap = FilterUtil.createFilterMap(SlepLotNumber.class);
	    
	    lotStatusList = commonManager.getLotNumberStatusList();
	    
        } catch (ApplicationException e) {
            throw new FatalProcessingException("Error during start", e);
	}


    }

	public List<SlepLotNumber> getLotNumberList(APIFetchListFilter filter, boolean includeAction) {
		return getLotNumberList(filter, includeAction, false);
	}

	public List<SlepLotNumber> getLotNumberList(APIFetchListFilter filter, boolean includeAction, boolean includeAllFields) {
		List<SlepLotNumber> lotNumbers = null;
		if ( filter == null ) {
		    lotNumbers = lotNumDao.getLotNumbers(getTestableNsns(), includeAllFields);
        } else {
            lotNumbers = lotNumDao.getLotNumbersWithFilter(getTestableNsns(), filter, includeAllFields);
        }
		
		if ( lotNumbers == null ) {
			return new ArrayList<>(0);
		}
		
		if ( includeAction && !ListUtil.isEmpty(lotNumbers))
			getActionsForLotNumList(lotNumbers);
		return lotNumbers;
	}
	
	public List<SlepLotNumber> getInventoriedLotNumberListExcludeIds(List<String> idsToExclude) {
		List<Integer> eligibleStatusCodes = commonManager.getInventoryEligibleStatusList().stream()
				.map( lot -> lot.statusCode )
				.collect( Collectors.toList() );

		return lotNumDao.getLotNumbersByStatusCdsAndNsnsExcludeIds(
				eligibleStatusCodes,
				getTestableNsns(),
				idsToExclude);
	}
	public List<SlepLotNumber> getAddableInventoriedLotNumberListExcludeIds(List<String> idsToExclude, String nsn, String lotNumber) {
		List<Integer> eligibleStatusCodes = commonManager.getInventoryEligibleStatusList().stream()
				.map( lot -> lot.statusCode )
				.collect( Collectors.toList() );

		return lotNumDao.getLotNumbersByStatusCdsAndNsnsAndNsnAndLotNumberExcludeIds(
				eligibleStatusCodes,
				getAddableNsns(),
				idsToExclude,
                nsn,
                lotNumber);
	}
	public Long getAddableInventoriedLotNumberListExcludeIdsCount(List<String> idsToExclude, String nsn, String lotNumber) {
		List<Integer> eligibleStatusCodes = commonManager.getInventoryEligibleStatusList().stream()
				.map( lot -> lot.statusCode )
				.collect( Collectors.toList() );

		return lotNumDao.getLotNumbersByStatusCdsAndNsnsAndNsnAndLotNumberExcludeIdsCount(
				eligibleStatusCodes,
				idsToExclude,
				getAddableNsns(),
				nsn,
				lotNumber);
	}
	
	public List<SlepLotNumber> getLotNumbersNotInProject(List<Integer> statusCodes) {
		return lotNumDao.getLotNumbersNotInProject(
				statusCodes,
				getTestableNsns());
	}
	
	private List<String> getTestableNsns() {
		return catalogManager.getCatalogRefList().stream()
				.map(cat -> cat.nsn)
				.collect( Collectors.toList() );
	}
	private List<String> getAddableNsns() {
		return catalogManager.getAddableCatalogRefList().stream()
				.map(cat -> cat.nsn)
				.collect( Collectors.toList() );
	}
	
	public SlepLotNumber getLotNumberById(String id) {
		return lotNumDao.findById(id);
	}
	
	public List<SlepLotNumber> getLotNumberListByIds(List<String> ids) {
		return lotNumDao.findByIds(ids);
	}
	
	public List<SlepLotNumber> getLotNumbersForInventoryByIds(List<String> ids) {
		return lotNumDao.getLotNumbersForInventoryByIds(ids);
	}
	
	public List<SlepLotNumber> getLotNumberListByLotNumberIdentifiers(List<LotNumberIdentifier> ids) {
		return lotNumDao.getLotNumbersByLotNumberIdentifier(ids);
	}
	
    protected List<SlepLotNumber> getLotNumberList(APIFetchListFilter filter) {
		return getLotNumberList(filter, true);
	}
	
    protected SlepLotNumber getLotNumberDO(String nsn, String lotNum) {
		return lotNumDao.getLotNumberByNsnAndLotNum(nsn, lotNum);
	}
		
	public SlepLotNumber getLotNumberDetails(String nsn, String lotNum) throws ValidationException {
		
		SlepLotNumber entity = getLotNumberDO(nsn, lotNum);
		// check if the lot number exists
		if (entity == null) {
			logger.error(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
			throw new ValidationException(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
		}
		return entity;
	}
	
	public boolean validateFilter(APIFetchListFilter filter) throws ValidationException {
        if (filter==null) {
            return true;
        }
        return filter.validateInput(filterMap);
    }
	
	private void validateLotNumInfo(SlepLotNumber lotNum) throws ValidationException {
		if ( lotNum == null ) {
			throw new ValidationException("Lot Number required");
		}

    	if ( lotNum.slepCatalogRef==null || StringUtil.isEmptyOrNull(lotNum.slepCatalogRef.nsn) ){
    		throw new ValidationException("NSN required");
    	}
    	
    	if ( lotNum.lotNum == null || lotNum.lotNum.isEmpty() || lotNum.lotNum.length() > LOTNUM_MAX_SIZE) {
    		throw new ValidationException("LotNum - " + ErrMsgStr.STR_ERR_INVALID_ID);
    	}
    	
    	if ( !StringUtil.isEmptyOrNull(lotNum.manufacturerName) && lotNum.manufacturerName.length() > LOTNUM_MANUFACTURE_MAX_SIZE ) {
    		throw new ValidationException("ManufacturerName must not be longer than " + LOTNUM_MANUFACTURE_MAX_SIZE + " characters");
    	}
    	
    	if ( !StringUtil.isEmptyOrNull(lotNum.comment) && lotNum.comment.length() > LOTNUM_COMMENT_MAX_SIZE ) {
    		throw new ValidationException("Comment must not be longer than " + LOTNUM_COMMENT_MAX_SIZE + " characters");
    	}
    	
    	if ( !StringUtil.isEmptyOrNull(lotNum.ndc) &&  !isValidNDCFormat(lotNum.ndc)) {
    		throw new ValidationException("NDC is in an invalid format");
    	}
		
		List<String> manufacturerList = commonManager.getManufacturerList();
		
		// check if manufacturerName is in the proved manufacturer list
		if ( !StringUtil.isEmptyOrNull(lotNum.manufacturerName)  && !manufacturerList.contains(lotNum.manufacturerName) ) {
			throw new ValidationException(ErrMsgStr.STR_ERR_MANUFACTURER_NOT_AVAIL);
    	}
		
        if ( lotNum.originalExpDate==null && !userManager.isPMRole() ) {
            throw new ValidationException("Original Expiration Date required");
        }
        
        if ( StringUtil.isEmptyOrNull(lotNum.ndc) && !userManager.isPMRole() ) {
            throw new ValidationException("NDC required");
        }

	}
	
	public void addLotNumber(SlepLotNumber lotNumInfo) throws ValidationException {

		validateLotNumInfo(lotNumInfo);
		
		if ( StringUtil.isEmptyOrNull(lotNumInfo.manufacturerName)  ) {
			throw new ValidationException("ManufacturerName cannot be empty");
    	}
		
		if ( lotNumDao.getLotNumberByNsnAndLotNum(lotNumInfo.slepCatalogRef.nsn, lotNumInfo.lotNum) != null ) {
			throw new ValidationException("Lot number already exists.");
		}
		
		SlepLotNumber lotNum = convertToLotNumberEntity(lotNumInfo, null);
	
		
		if ( StringUtil.isEmptyOrNull(lotNumInfo.lotStatusRef.statusDescription) || !isNotApproved(lotNumInfo) ) {
			lotNum.updateLotStatus(DEFAULT_NEW_LOT_NUM_STATUS, getStatusTxFromCd(DEFAULT_NEW_LOT_NUM_STATUS));
		}
		lotNumDao.addLotNumber(lotNum);
	}
	
	public void editLotNumber(SlepLotNumber lotNumInfo) throws ValidationException {

		SlepLotNumber exisitingLotNum =  lotNumDao.getLotNumberByNsnAndLotNum(lotNumInfo.slepCatalogRef.nsn, lotNumInfo.lotNum); 
		
		// check if the lot number exists
		if ( exisitingLotNum == null ) {
			logger.error(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
			throw new ValidationException(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
		}
	
		// if the existing lot number is approved, skip this validation
		if ( isNotApproved(exisitingLotNum.lotStatusRef.statusCode) ) {
			validateLotNumInfo(lotNumInfo);
			
			//When a user edits a lot that has not been approved yet and changes the original expiration date, the current expiration date should also be updated
			lotNumInfo.currentExpDate = lotNumInfo.originalExpDate;
		}
		SlepLotNumber lotNum = convertToLotNumberEntity(lotNumInfo, exisitingLotNum);
	
		lotNumDao.editLotNumber(lotNum);
	}
	
	public void updateLotNumber(SlepLotNumber lotNumEntity) {
		lotNumDao.update(lotNumEntity);
	}
	
	private boolean checkManufacturerName(Integer statusCode, String manufacturerName) {
		boolean valid = true;	

		if ( VALID_APPROVAL_STATUS_CD_LIST[0] == statusCode && !StringUtil.isEmptyOrNull(manufacturerName) && 
				manufacturerName.equalsIgnoreCase(LotNumberManager.LOTNUM_MANUFACTURE_NOT_AVAIL)) {
			valid = false;
		}
		return valid;
	}
	
	public void approvalProcessLotNumber(SlepLotNumber lotNumInfo) throws ValidationException {
		String userName = getCurrentUser().fullName; 
		Integer statusCode =  getStatusCdFromTx(lotNumInfo.lotStatusRef.statusDescription);

		// check if qualified lot number status
		if ( !isValidApprovalStatus(statusCode) ) {
			logger.error(ErrMsgStr.STR_ERR_LOTNUMBER_APPROVAL_STATUS);
			throw new ValidationException(ErrMsgStr.STR_ERR_LOTNUMBER_APPROVAL_STATUS);
		}
		
		// check if manufacturer name is available when approving a lot number
		if ( !checkManufacturerName(statusCode, lotNumInfo.manufacturerName) ) {
			logger.error(ErrMsgStr.STR_ERR_MANUFACTURER_NOT_AVAIL);
	    	throw new ValidationException(ErrMsgStr.STR_ERR_MANUFACTURER_NOT_AVAIL);
		}
		
		if (statusCode == LOT_STATUS_NOT_ENOUGH_INV) {
		    if ( lotNumInfo.originalExpDate == null ) {
		        logger.error(ErrMsgStr.STR_ERR_LOTNUMBER_EMPTY_ORIG_EXP);
		        throw new ValidationException(ErrMsgStr.STR_ERR_LOTNUMBER_EMPTY_ORIG_EXP);
		    }
		    
		    if ( StringUtil.isEmptyOrNull(lotNumInfo.ndc)  ) {
		        logger.error(ErrMsgStr.STR_ERR_LOTNUMBER_EMPTY_NDC);
		        throw new ValidationException(ErrMsgStr.STR_ERR_LOTNUMBER_EMPTY_NDC);
		    }
		}
		
		SlepLotNumber exisitingLotNum =  lotNumDao.getLotNumberByNsnAndLotNum(lotNumInfo.slepCatalogRef.nsn, lotNumInfo.lotNum); 

		// check if the lot number exists
		if ( exisitingLotNum == null ) {
			logger.error(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
			throw new ValidationException(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
		}
		
		SlepLotNumber lotNum = convertToLotNumberEntity(lotNumInfo, exisitingLotNum);
	
		Date date = new Date();
		lotNum.approvedDate = date;
		lotNum.approvedByUserName = userName;
		lotNum.updatedDate = date;
		lotNum.updatedBy = userName;
				
		lotNumDao.editLotNumber(lotNum);
	}
	
	private SlepLotNumber convertToLotNumberEntity(SlepLotNumber lotNumInfo, SlepLotNumber lotNum) throws ValidationException {
		if ( lotNum == null ) {
			lotNum = new SlepLotNumber();
			lotNum.lotNum = lotNumInfo.lotNum;
			String nsn = lotNumInfo.slepCatalogRef.nsn;
			SlepCatalogRef catalogRefDO = catalogManager.getCatalogRefByNsn(nsn);
			if ( catalogRefDO == null ) {
				logger.error("cannot find catalogRefDO");
				throw new ValidationException(ErrMsgStr.STR_ERR_LOTNUMBER_CATALOG_NOT_EXIST);
			}
			lotNum.slepCatalogRef = catalogRefDO;
		}
		
		if ( !StringUtil.isEmptyOrNull(lotNumInfo.manufacturerName))
			lotNum.manufacturerName = lotNumInfo.manufacturerName;
		
		if ( StringUtil.isEmptyOrNull(lotNumInfo.addedDodaacId) ) {
		    lotNum.addedDodaacId = null;
        } else {
		    lotNum.addedDodaacId = lotNumInfo.addedDodaacId;
		}
		
		if ( StringUtil.isEmptyOrNull(lotNumInfo.ndc) ) {
			lotNum.ndc = null;
		} else {
		    lotNum.ndc = lotNumInfo.ndc;
		}
		
		if ( StringUtil.isEmptyOrNull(lotNumInfo.comment) ) {
			lotNum.comment = null;
		} else {
			lotNum.comment = lotNumInfo.comment;
		}
		
		lotNum.originalExpDate = lotNumInfo.originalExpDate;
		
		if ( lotNumInfo.currentExpDate != null ) {
			lotNum.currentExpDate = lotNumInfo.currentExpDate;
        } else {
			lotNum.currentExpDate = lotNum.originalExpDate;
		}
				
		String existingStatus = lotNum.lotStatusRef==null? null: lotNum.lotStatusRef.statusDescription;
		String newStatus = lotNumInfo.lotStatusRef.statusDescription;
		if (  !StringUtil.isEmptyOrNull(newStatus) && !newStatus.equals(existingStatus) )  {
			lotNum.updateLotStatus(getStatusCdFromTx(newStatus), newStatus);
		}
		return lotNum;
	}
	
	private boolean isValidApprovalStatus(Integer cd) {
		return Arrays.asList(VALID_APPROVAL_STATUS_CD_LIST).contains(cd);
	}
	
	private boolean isValidNDCFormat(String ndc) {
		if ( StringUtil.isEmptyOrNull(ndc) || ndc.length() != LOTNUM_NDC_LENGTH )
			return false;
		
		return ndc.matches(LOTNUM_NDC_FORMAT);
	}

	private void getActionsForLotNumList(List<SlepLotNumber> lotNumList) {
		List<String> actions = getAllowedActions();
		boolean canEditAfterApprove = actions.contains(ACTION_APPROVE_STR);
		List<String> actionsWithoutApprove = new ArrayList<>(actions);
		actionsWithoutApprove.remove(ACTION_APPROVE_STR);
		
		List<String> onlyViewAction = new ArrayList<>();
		onlyViewAction.add(ACTION_VIEW_STR);
		
		for ( SlepLotNumber lotNum : lotNumList) {
			if ( isNotApproved(lotNum)) {
				lotNum.action = actions;
            } else {
				if ( canEditAfterApprove )
					lotNum.action = actionsWithoutApprove;

				else
					lotNum.action = onlyViewAction;
			}
		}
		
	}
	
	private boolean isNotApproved(SlepLotNumber lotNum) {
		String status = lotNum.lotStatusRef.statusDescription; 
		if ( StringUtil.isEmptyOrNull(status)) {
			return true;
        } else {
			Integer cd =  getStatusCdFromTx(status);
			return Arrays.asList(NONE_APPROVED_STATUS_CD_LIST).contains(cd);
		}
	}
	
	private boolean isNotApproved(int statusCode) {
		return Arrays.asList(NONE_APPROVED_STATUS_CD_LIST).contains(statusCode);
	}
	
	private List<String> getAllowedActions() {
    	List<String> actionList = new ArrayList<>();
	    	
    	actionList.add(ACTION_VIEW_STR);
    	if (!userManager.isRORole()) {
			actionList.add(ACTION_EDIT_STR);
		}
		if ( hasApprovePrivilege() )
			actionList.add(ACTION_APPROVE_STR);

		return actionList;
    }
	
	private boolean hasApprovePrivilege() {
		return userManager.isPMRole();
	}
	
	public SlepLotStatus getStatusFromTx(String lotStatusTx) {
		Predicate<SlepLotStatus> textFilter = status -> status.statusDescription.equalsIgnoreCase(lotStatusTx);
		Optional<SlepLotStatus> statusInfo = lotStatusList.stream().filter(textFilter).findAny();
		
		return statusInfo.isPresent()? statusInfo.get() : null;
	}
	
	public SlepLotStatus getStatusFromCd(Integer lotStatusCd) {
		Predicate<SlepLotStatus> textFilter = status -> status.statusCode.equals(lotStatusCd);
		Optional<SlepLotStatus> statusInfo = lotStatusList.stream().filter(textFilter).findAny();
		
		return statusInfo.isPresent()? statusInfo.get() : null;
	}
	
    protected Integer getStatusCdFromTx(String lotStatusTx) {
	    SlepLotStatus statusInfo = getStatusFromTx(lotStatusTx);
		
		return statusInfo==null? null : statusInfo.statusCode;
	}
	
    protected String getStatusTxFromCd(Integer lotStatusCd) {
		Predicate<SlepLotStatus> codeFilter = status -> status.statusCode.equals(lotStatusCd) ;
		Optional<SlepLotStatus> statusInfo = lotStatusList.stream().filter(codeFilter).findAny();
		
		return statusInfo.isPresent()? statusInfo.get().statusDescription : null;
	}
	
	public int updateLotNumbersWithProject(List<String> ids, String projectId) {
	    SlepLotStatus newStatus = getStatusFromCd(ProjectManager.LOT_STATUS_CD_WHEN_ADDED_TO_PROJECT);
		
		return lotNumDao.updateLotNumbersWithProject(ids, projectId, new LotStatus(newStatus));
	}
	
	public int removeProjectFromLotNumbers(List<String> ids) {
		int lotsAffected = lotNumDao.removeProjectIdFromLotNumbers(ids);
		
		List<SlepLotNumber> lotDOs = lotNumDao.findByIds(ids);
		
		if (lotDOs!=null) {
			for (SlepLotNumber lot : lotDOs) {
				List<LotStatusHistory> statusHistory = lot.lotStatusHistory;
				
				LotStatusHistory prevStatus = getStatusBeforeTesting(statusHistory);
				
				if (prevStatus==null) {
					continue;
				}
				
				lot.updateLotStatus(prevStatus.statusCode,	prevStatus.statusDescription);
				lotNumDao.editLotNumber(lot);
			}
		}
		return lotsAffected;
	}
	
	public int moveProjectIdFromCurrentToPrevious(String projectId) {
		return lotNumDao.moveProjectIdFromCurrentToPrevious(projectId);
	}
	
	private LotStatusHistory getStatusBeforeTesting(List<LotStatusHistory> statusHistory) {
		if (statusHistory==null || statusHistory.size() < 2) {
			return null;
		}
		
		statusHistory.sort( new LotStatusComparator() );
		
		int idx = statusHistory.size() - 1;
        LotStatusHistory prevStatus;
		
		do {
			if (--idx<0) {
				return null;
			}
			
			prevStatus = statusHistory.get(idx);
		} while( isInitialStatusCd(prevStatus) );
		
		return prevStatus;
	}
	
	private boolean isInitialStatusCd(LotStatusHistory status) {
		return status!=null && status.statusCode!=null
				&& status.statusCode.equals(ProjectManager.LOT_STATUS_CD_WHEN_ADDED_TO_PROJECT);
	}
	
	private class LotStatusComparator implements Comparator<LotStatusHistory> {

		@Override
		public int compare(LotStatusHistory a, LotStatusHistory b) {
			return a.lotStatusDate
					.compareTo(
							b.lotStatusDate );
			
		}
	}
	
	public int updateLotNumbers(List<SlepLotNumber> lotNumbers) throws ApplicationException {
		List<LotNumberIdentifier> lotNumIdList = new ArrayList<>();
		String newStatusStr = "";
		for (SlepLotNumber lot : lotNumbers) {
			LotNumberIdentifier identifier = new LotNumberIdentifier(lot);
			lotNumIdList.add(identifier);
			if ( newStatusStr.isEmpty() && !lot.lotStatusRef.statusDescription.isEmpty() ) {
				newStatusStr = lot.lotStatusRef.statusDescription.trim().toUpperCase();
			}
		}
		
		
		SlepLotStatus newStatus = getStatusFromTx(newStatusStr);
		List<SlepLotNumber> matchingLots = getLotNumberListByLotNumberIdentifiers(lotNumIdList);
		matchingLots = filterOutInvalidUpdate(matchingLots);
		
		if (matchingLots == null || matchingLots.isEmpty()) {
			logger.error(ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
			throw new ValidationException( ErrMsgStr.STR_ERR_LOTNUMBER_NOT_EXISTS);
		}
		
		if (matchingLots.size() != lotNumbers.size()) {
			logger.warn("some lot numbers cannot be found in database");
		}
		List<String> lotIds = matchingLots.stream().map(SlepLotNumber::getId).collect(Collectors.toList());
		return lotNumDao.updateLotNumbers(lotIds, newStatus);
	}

	public List<SlepLotNumber> getLotNumbersWithCatalog(String catalogId) {
	    return lotNumDao.getLotNumbersWithCatalog(catalogId);
	}
	
	public void updateLotNumberCatalogRef(SlepLotNumber lot) {
	    SlepLotNumber lotNum = lotNumDao.findById(lot.getId());
	    lotNum.slepCatalogRef = lot.slepCatalogRef;
	    
	    lotNumDao.editLotNumber(lotNum);
	}

	private List<SlepLotNumber> filterOutInvalidUpdate(List<SlepLotNumber> matchingLots) {
		List<SlepLotNumber> validLots = null;

		if (matchingLots == null || matchingLots.isEmpty()) 
			return validLots;
		
		validLots = new ArrayList<>();
		String fromStatus;
		String nsnStatus;
		for ( SlepLotNumber lot : matchingLots ) {
			fromStatus = lot.lotStatusRef.statusDescription.trim().toUpperCase();

			nsnStatus = catalogManager.getCatalogById(lot.slepCatalogRef.id).nsnStatus;
			if ( nsnStatus.equals(SlepNsnStatus.ACTIVE)
						|| nsnStatus.equals(SlepNsnStatus.TESTABLE) //I think these nsn status checks are redundant
			) {
				validLots.add(lot);
			}
		}
		return validLots;
	}
}
