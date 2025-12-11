package logicole.servers.slep.business;

import logicole.common.datamodels.slep.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.slep.dao.DodaacDao;
import logicole.servers.slep.dao.InventoryDao;
import logicole.servers.slep.utils.ErrMsgStr;
import logicole.servers.slep.utils.FilterUtil;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;

@ApplicationScoped
public class DodaacManager extends BaseManager {

    @Inject
    private DodaacDao dodaacDao;
    @Inject
    private InventoryDao inventoryDao;
    @Inject
    private SlepUserManager userManager;

    private static final int MAX_DODAAC_ID_LENGTH = 6;
    private static final int MAX_NAME_LENGTH = 80;
    private static final int MAX_CUSTOMER_LENGTH = 50;

    private static final int MAX_ATTN_NAME_LENGTH = 50;
    private static final int MAX_ATTN_PHONE_LENGTH = 30;
    private static final int MAX_ATTN_EMAIL_LENGTH = 50;
    private static final int MAX_ATTN_ADDRESS_LENGTH = 255;

    private Map<String, String> filterMap = new HashMap<>();

    @PostConstruct
    public void start() {
        try {
            filterMap = FilterUtil.createFilterMap(SlepDodaac.class);
        } catch (ApplicationException e) {
            throw new FatalProcessingException("Error during start", e);
        }
    }

    public List<SlepDodaac> getDodaacList(APIFetchListFilter filter) throws ApplicationException {
        UserProfileInfo profileInfo = userManager.getCurrentUserProfile();
        String roleId = userManager.getSlepRoleId(profileInfo);
        if (StringUtil.isEmptyOrNull(roleId))
            throw new ValidationException(ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);

        String service;
        List<SlepDodaac> doDAACList;

        if (!userManager.isPMRole(roleId) && !userManager.isRORole(roleId)) {
            service = userManager.getUserSlepService(profileInfo);
            if (service == null) {
                throw new ValidationException(ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
            }

            if (userManager.isSPMRole(roleId)) {
                doDAACList = dodaacDao.getDodaacsByCustomerId(service, filter);

            } else {
                List<String> doDaacIds = getUserDodaacIdList(profileInfo);
                doDAACList = dodaacDao.getDodaacs(filter, doDaacIds);
            }
        } else {
            doDAACList = dodaacDao.getDodaacs(filter, null);
        }

        if (doDAACList == null) {
            return Collections.emptyList();
        }
        return doDAACList;
    }

    protected List<SlepDodaac> getDoDAACListByService(String service) {
        List<SlepDodaac> doDAACList = dodaacDao.getDodaacsByCustomerId(service, null);
        if (doDAACList == null) {
            return Collections.emptyList();
        }
        return doDAACList;
    }

    private List<SlepDodaacRef> getDoDAACRefListByService(String service) {
        List<SlepDodaac> doDAACList = getDoDAACListByService(service);
        if (doDAACList == null) {
            return Collections.emptyList();
        }

        List<SlepDodaacRef> dodaacs = new ArrayList<>(doDAACList.size());
        for (SlepDodaac dodaac : doDAACList) {
            dodaacs.add((SlepDodaacRef) dodaac.getRef());
        }
        return dodaacs;
    }

    protected List<String> getFullServiceAgencyList(Boolean isLogicoleInventory) {
        return dodaacDao.getServices(isLogicoleInventory);
    }

    public List<String> getServiceAgencyList(Boolean isLogicoleInventory) throws ApplicationException {
        UserProfileInfo profileInfo = userManager.getCurrentUserProfile();

        if (profileInfo == null)
            throw new ValidationException(ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);

        String roleId = userManager.getSlepRoleId(profileInfo);

        List<String> serviceList = getFullServiceAgencyList(isLogicoleInventory);
        if (userManager.isPMRole(roleId) || userManager.isRORole(roleId)) {
            return serviceList;
        }

        String service = userManager.getUserSlepService(profileInfo);
        if (service == null) {
            throw new ValidationException(ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
        }

        List<String> customers = new ArrayList<>(1);
        if (serviceList.contains(service))
            customers.add(service);

        return customers;
    }

    public SlepDodaac getDodaacDOByDodaacId(String dodaacId) {
        return dodaacDao.getDodaacByDodaacId(dodaacId);
    }

    public boolean validateFilter(APIFetchListFilter filter) throws ValidationException {
        if (filter == null) {
            return true;
        }
        return filter.validateInput(filterMap);
    }

    public List<String> getUserDodaacIdList() throws ApplicationException {
        UserProfileInfo profileInfo = userManager.getCurrentUserProfile();
        return getUserDodaacIdList(profileInfo);
    }


    private List<String> getUserDodaacIdList(UserProfileInfo profileInfo) throws ApplicationException {
        String slepRole = userManager.getSlepRoleId(profileInfo);

        // no SLEP access allocated
        if (slepRole == null) {
            throw new ValidationException(ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
        }

        // PM and RO and JMAR System -- no dodaac restriction
        if (userManager.isPMRole(slepRole)
                || userManager.isRORole(slepRole)
                || userManager.isJSRole(slepRole)) {
            return null;
        }

        List<SlepDodaacRef> dodaacList = null;

        // SPM -- get dodaacs under customer
        if (userManager.isSPMRole(slepRole)) {

            String service = userManager.getUserSlepService(profileInfo);
            if (service != null) {
                dodaacList = getDoDAACRefListByService(service);
            }

        } else {
            // SR or UM -- get assigned dodaacs
            dodaacList = userManager.getUserSlepDodaacs(profileInfo);
        }

        // no dodaacs assigned
        if (dodaacList == null) {
            throw new ValidationException(ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);
        }
        return dodaacList.stream().map(dodaac -> dodaac.dodaacId).collect(Collectors.toList());
    }

    public void addDodaac(SlepDodaac dodaacInfo) throws ValidationException {
        validateAddDodaac(dodaacInfo);

        if (dodaacDao.getDodaacByDodaacId(dodaacInfo.dodaacId) != null) {
            throw new ValidationException("DoDAAC already exists");
        }

        // new dodaacs must be active
        dodaacInfo.isActive = true;

        SlepDodaac dodaac = createSlepDodaac(dodaacInfo);
        dodaacDao.insert(dodaac);
    }

    public void editDodaac(SlepDodaac dodaacInfo) throws ValidationException {
        validateEditDodaac(dodaacInfo);

        SlepDodaac dodaac = dodaacDao.getDodaacByDodaacId(dodaacInfo.dodaacId);
        if (dodaac == null) {
            throw new ValidationException("DoDAAC does not exist");
        }

        if (!dodaac.customerId.equalsIgnoreCase(dodaacInfo.customerId)
                && userManager.isDodaacAssigned(dodaac.dodaacId)) {

            throw new ValidationException("Service/Agency may not be changed.  DoDAAC is assigned to SLEP users.");
        }

        if (dodaac.isActive && !dodaacInfo.isActive && dodaacHasInventory(dodaac.dodaacId)) {
            throw new ValidationException("Inventory exists for the DoDAAC");
        }
        updateSlepDodaac(dodaac, dodaacInfo);
        dodaacDao.update(dodaac);
    }

    private void validateAddDodaac(SlepDodaac dodaac) throws ValidationException {
        if (dodaac == null) {
            throw new ValidationException("DoDAAC is required");
        }

        if (StringUtil.isEmptyOrNull(dodaac.dodaacId)) {
            throw new ValidationException("DoDAAC Id is required");
        } else if (dodaac.dodaacId.length() > MAX_DODAAC_ID_LENGTH) {
            throw new ValidationException("DoDAAC Id exceeds maximum length of " + MAX_DODAAC_ID_LENGTH);
        }

        if (StringUtil.isEmptyOrNull(dodaac.dodaacName)) {
            throw new ValidationException("DoDAAC Name is required");
        } else if (dodaac.dodaacName.length() > MAX_NAME_LENGTH) {
            throw new ValidationException("DoDAAC Name exceeds maximum length of " + MAX_NAME_LENGTH);
        }

        if (StringUtil.isEmptyOrNull(dodaac.customerId)) {
            throw new ValidationException("Service/Agency is required");
        } else if (dodaac.customerId.length() > MAX_CUSTOMER_LENGTH) {
            throw new ValidationException("Service/Agency exceeds maximum length of " + MAX_CUSTOMER_LENGTH);
        }

        if (dodaac.isLogicoleInventory == null) {
            throw new ValidationException("isLogicoleInventory is required");
        }

        if (isStringLonger(dodaac.attnToName, MAX_ATTN_NAME_LENGTH)) {
            throw new ValidationException("Attention to Name exceeds maximum length of " + MAX_ATTN_NAME_LENGTH);
        }
        if (isStringLonger(dodaac.attnToPhoneNum, MAX_ATTN_PHONE_LENGTH)) {
            throw new ValidationException("Attention to Phone Number exceeds maximum length of " + MAX_ATTN_PHONE_LENGTH);
        }
        if (isStringLonger(dodaac.attnToEmail, MAX_ATTN_EMAIL_LENGTH)) {
            throw new ValidationException("Attention to email exceeds maximum length of " + MAX_ATTN_EMAIL_LENGTH);
        }
        if (isStringLonger(dodaac.attnToAddress, MAX_ATTN_ADDRESS_LENGTH)) {
            throw new ValidationException("Attention to Address exceeds maximum length of " + MAX_ATTN_ADDRESS_LENGTH);
        }
    }

    private void validateEditDodaac(SlepDodaac dodaac) throws ValidationException {
        validateAddDodaac(dodaac);

        if (dodaac.isActive == null) {
            throw new ValidationException("isActive is required");
        }
    }

    private boolean isStringLonger(String str, int length) {
        return str != null && str.length() > length;
    }

    private SlepDodaac createSlepDodaac(SlepDodaac dodaacInfo) {
        SlepDodaac dodaac = new SlepDodaac();
        updateSlepDodaac(dodaac, dodaacInfo);

        return dodaac;
    }

    private void updateSlepDodaac(SlepDodaac dodaac, SlepDodaac dodaacInfo) {
        UnaryOperator<String> nullifyOrUpper = s -> StringUtil.isEmptyOrNull(s) ? null : StringUtil.safeToUppercase(s);

        dodaac.dodaacId = StringUtil.safeToUppercase(dodaacInfo.dodaacId);
        dodaac.dodaacName = StringUtil.safeToUppercase(dodaacInfo.dodaacName);
        dodaac.customerId = StringUtil.safeToUppercase(dodaacInfo.customerId);
        dodaac.isActive = dodaacInfo.isActive;

        dodaac.attnToName = nullifyOrUpper.apply(dodaacInfo.attnToName);
        dodaac.attnToPhoneNum = nullifyOrUpper.apply(dodaacInfo.attnToPhoneNum);
        dodaac.attnToEmail = nullifyOrUpper.apply(dodaacInfo.attnToEmail);
        dodaac.attnToAddress = nullifyOrUpper.apply(dodaacInfo.attnToAddress);

        dodaac.isLogicoleInventory = dodaacInfo.isLogicoleInventory;

        dodaac.updatedBy = getCurrentUser().fullName;
        dodaac.updatedDate = new Date();
    }

    private boolean dodaacHasInventory(String dodaacId) {
        SlepInventory inventory = inventoryDao.getInventoryByDodaacId(dodaacId);

        return inventory != null && !ListUtil.isEmpty(inventory.slepLotNumbers);
    }
}
