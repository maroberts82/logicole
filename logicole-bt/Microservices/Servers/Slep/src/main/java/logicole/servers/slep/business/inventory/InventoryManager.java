package logicole.servers.slep.business.inventory;

import logicole.common.datamodels.slep.*;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.slep.business.CatalogManager;
import logicole.servers.slep.business.DodaacManager;
import logicole.servers.slep.business.LotNumberManager;
import logicole.servers.slep.business.SlepUserManager;
import logicole.servers.slep.dao.InventoryDao;
import logicole.servers.slep.utils.ErrMsgStr;
import logicole.servers.slep.utils.FilterUtil;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class InventoryManager extends BaseManager {

    private static final int COMMENT_MAX_LENGTH = 1_000;
    private static final String DODAAC_ACCESS_ERR = "User does not have access to dodaac";

    @Inject
    private InventoryDao inventoryDao;
    @Inject
    private CatalogManager catalogManager;
    @Inject
    private LotNumberManager lotManager;
    @Inject
    private DodaacManager dodaacManager;
    @Inject
    private SlepUserManager userManager;

    private Map<String, String> filterMap = new HashMap<>();

    @PostConstruct
    public void start() {
        try {
            filterMap = FilterUtil.createFilterMap(SlepInventory.class);
        } catch (ApplicationException e) {
            throw new FatalProcessingException("Error during start", e);
        }
    }

    public List<SlepInventory> getInventoryList(APIFetchListFilter filter) throws ApplicationException {
        List<SlepInventory> inventoryItems = getInventoryList(filter, false);

        if (inventoryItems == null) {
            return new ArrayList<>(0);
        }
        return joinLotNumberDetails(inventoryItems);
    }

    public List<SlepInventory> getInventoryList(APIFetchListFilter filter, boolean includeAllFields) throws ApplicationException {
        List<String> userDodaacIdList = dodaacManager.getUserDodaacIdList();

        if (!doesUserHaveAccessAssigned(userDodaacIdList)) {
            throw new ApplicationException(ErrMsgStr.STR_ERR_NO_PRIVILEGE_4_ACTION);

        }

        List<SlepInventory> inventories;
        if (filter == null) {
            inventories = inventoryDao.getInventories(userDodaacIdList, includeAllFields);
        } else {
            inventories = inventoryDao.getInventoriesWithFilter(filter, userDodaacIdList, includeAllFields);
        }
        return inventories;
    }

    public List<InventoryLotNumber> getAddableLotNumbers(String dodaacId, String nsn, String lotNumber) throws ApplicationException {
        if (!doesUserHaveAccess(dodaacId)) {
            throw new ApplicationException(DODAAC_ACCESS_ERR);
        }

        List<String> existingLotIds;
        SlepInventory inventory = inventoryDao.getInventoryByDodaacId(dodaacId);
        if (inventory == null || inventory.slepLotNumbers == null) {
            existingLotIds = new ArrayList<>(0);
        } else {
            existingLotIds = inventory.slepLotNumbers.stream()
                    .map(lot -> lot.id)
                    .collect(Collectors.toList());
        }

        List<SlepLotNumber> lots = lotManager.getAddableInventoriedLotNumberListExcludeIds(existingLotIds, nsn, lotNumber);

        List<InventoryLotNumber> invLots = lots.stream().map(this::mapToInventoryLotNum).collect(Collectors.toList());
        joinCatalogDetails(invLots);

        return invLots;
    }

    public Long getAddableLotNumbersCount(String dodaacId, String nsn, String lotNumber) throws ApplicationException {
        if (!doesUserHaveAccess(dodaacId)) {
            throw new ApplicationException(DODAAC_ACCESS_ERR);
        }

        List<String> existingLotIds;
        SlepInventory inventory = inventoryDao.getInventoryByDodaacId(dodaacId);
        if (inventory == null || inventory.slepLotNumbers == null) {
            existingLotIds = new ArrayList<>(0);
        } else {
            existingLotIds = inventory.slepLotNumbers.stream()
                    .map(lot -> lot.id)
                    .collect(Collectors.toList());
        }

        return lotManager.getAddableInventoriedLotNumberListExcludeIdsCount(existingLotIds, nsn, lotNumber);
    }

    private InventoryLotNumber mapToInventoryLotNum(SlepLotNumber lot) {
        InventoryLotNumber info = new InventoryLotNumber();
        info.lotNumberInfo = lot;
        return info;
    }

    public void certifyInventory(String dodaacId) throws ApplicationException {
        if (StringUtil.isEmptyOrNull(dodaacId)) {
            throw new ValidationException(ErrMsgStr.STR_ERR_INVENTORY_DODAAC_REQUIRED);
        }

        if (!doesUserHaveAccess(dodaacId)) {
            throw new ApplicationException(DODAAC_ACCESS_ERR);
        }

        SlepDodaac dodaac = dodaacManager.getDodaacDOByDodaacId(dodaacId);

        if (dodaac == null) {
            logger.error(ErrMsgStr.STR_ERR_ENTITY_NOT_EXIST);
            throw new ApplicationException(ErrMsgStr.STR_ERR_INVENTORY_DODAAC_NOT_EXISTS);
        }

        int recCount = inventoryDao.certifyInventory(dodaacId);

        //if record was not found when update was attempted, create a new record with the certification
        if (recCount < 1) {
            SlepInventory inventory = new SlepInventory(dodaac);
            inventory.certifiedBy = getCurrentUserFullName();
            inventory.certifiedDate = new Date();
            inventoryDao.editInventory(inventory);
        }
    }

    public void editInventory(SlepInventory inventoryInfo) throws ApplicationException {
        if (!doesUserHaveAccess(inventoryInfo.slepDodaacRef.dodaacId)) {
            throw new ApplicationException(DODAAC_ACCESS_ERR);
        }

        SlepDodaac dodaacDO = dodaacManager.getDodaacDOByDodaacId(inventoryInfo.slepDodaacRef.dodaacId);

        if (dodaacDO == null) {
            logger.error(ErrMsgStr.STR_ERR_ENTITY_NOT_EXIST);
            throw new ApplicationException(ErrMsgStr.STR_ERR_INVENTORY_DODAAC_NOT_EXISTS);
        }

        validateInventoryList(inventoryInfo);

        SlepInventory inventory = inventoryDao.getInventoryByDodaacId(inventoryInfo.slepDodaacRef.dodaacId);

        if (inventory == null) {
            inventory = new SlepInventory(dodaacDO);
        }

        EditInventoryHelper helper = new EditInventoryHelper(
                lotManager,
                getCurrentUserFullName(),
                inventoryInfo.slepLotNumbers);

        helper.updateLotNumbersOfInventory(inventory);
        inventoryDao.editInventory(inventory);
    }

    public boolean validateFilter(APIFetchListFilter filter) throws ValidationException {
        if (filter == null) {
            return true;
        }
        return filter.validateInput(filterMap);
    }

    private boolean doesUserHaveAccess(String dodaacId) throws ApplicationException {
        List<String> userDodaacIdList = dodaacManager.getUserDodaacIdList();
        //PM
        if (userManager.isPMRole()) {
            return true;
        }
        return userDodaacIdList.contains(dodaacId);
    }

    private List<SlepInventory> joinLotNumberDetails(List<SlepInventory> inventoryList) {
        List<String> allLotIds = getAllDistinctLotIds(inventoryList);
        List<SlepLotNumber> lotNumList = lotManager.getLotNumbersForInventoryByIds(new ArrayList<>(allLotIds));

        if (lotNumList == null || lotNumList.isEmpty()) {
            for (SlepInventory invDO : inventoryList) {
                invDO.slepLotNumbers = null;
            }
            return inventoryList;
        }

        Map<String, SlepLotNumber> idLotMap = getIdToLotNumberMap(lotNumList);

        for (SlepInventory inv : inventoryList) {
            List<InventoryLotNumber> removalList = new ArrayList<>();

            if (inv.slepLotNumbers == null) {
                continue;
            }

            for (InventoryLotNumber lot : inv.slepLotNumbers) {
                SlepLotNumber lotInfo = idLotMap.get(lot.id);
                if (lotInfo == null) {
                    removalList.add(lot);
                } else {
                    lot.lotNumberInfo = lotInfo;
                }
            }

            inv.removeLotNumbers(removalList);
            inv.sortLotNumbers();
        }
        joinInventoryCatalogDetails(inventoryList);

        return inventoryList;
    }

    private void joinInventoryCatalogDetails(List<SlepInventory> inventoryList) {
        List<String> allNsns = getAllDistinctNsnsFromInventory(inventoryList);

        List<SlepCatalog> catalogs = catalogManager.getCatalogsByNsns(new ArrayList<>(allNsns));
        Map<String, SlepCatalog> nsnCatalogMap = catalogManager.getNsnCatalogMap(catalogs);

        for (SlepInventory inv : inventoryList) {
            if (inv.slepLotNumbers == null) {
                continue;
            }

            joinCatalogDetails(inv.slepLotNumbers, nsnCatalogMap);
        }
    }

    private void joinCatalogDetails(List<InventoryLotNumber> lotList) {
        List<String> allNsns = getAllDistinctNsns(lotList);

        List<SlepCatalog> catalogs = catalogManager.getCatalogsByNsns(new ArrayList<>(allNsns));
        Map<String, SlepCatalog> nsnCatalogMap = catalogManager.getNsnCatalogMap(catalogs);

        joinCatalogDetails(lotList, nsnCatalogMap);
    }

    private void joinCatalogDetails(List<InventoryLotNumber> lotList, Map<String, SlepCatalog> nsnCatalogMap) {
        for (InventoryLotNumber lot : lotList) {
            if (lot.lotNumberInfo != null && lot.lotNumberInfo.slepCatalogRef != null) {

                SlepCatalog cat = nsnCatalogMap.get(lot.lotNumberInfo.slepCatalogRef.nsn);

                if (cat != null) {
                    lot.unitOfIssueCode = cat.unitOfIssueCode;
                    lot.unitOfIssueQty = cat.unitOfIssueQty;
                }
            }
        }
    }

    private Map<String, SlepLotNumber> getIdToLotNumberMap(List<SlepLotNumber> lotNumList) {
        Map<String, SlepLotNumber> idLotNumMap = new HashMap<>(lotNumList.size());

        for (SlepLotNumber lot : lotNumList) {
            idLotNumMap.put(lot.getId(), lot);
        }
        return idLotNumMap;
    }

    private List<String> getAllDistinctLotIds(List<SlepInventory> inventoryList) {
        Set<String> allLotIds = new HashSet<>();
        for (SlepInventory inv : inventoryList) {
            if (inv.slepLotNumbers == null) {
                continue;
            }

            for (InventoryLotNumber lot : inv.slepLotNumbers) {
                if (lot != null) {
                    allLotIds.add(lot.id);
                }
            }
        }
        return new ArrayList<>(allLotIds);
    }

    private List<String> getAllDistinctNsnsFromInventory(List<SlepInventory> inventoryList) {
        Set<String> allNsns = new HashSet<>();
        for (SlepInventory inv : inventoryList) {
            if (inv.slepLotNumbers == null) {
                continue;
            }
            List<String> nsns = getAllDistinctNsns(inv.slepLotNumbers);
            allNsns.addAll(nsns);
        }
        return new ArrayList<>(allNsns);
    }

    private List<String> getAllDistinctNsns(List<InventoryLotNumber> lotList) {
        Set<String> allNsns = new HashSet<>();

        for (InventoryLotNumber lot : lotList) {
            if (lot != null && lot.lotNumberInfo != null && lot.lotNumberInfo.slepCatalogRef != null) {
                allNsns.add(lot.lotNumberInfo.slepCatalogRef.nsn);
            }
        }
        return new ArrayList<>(allNsns);
    }

    private boolean doesUserHaveAccessAssigned(List<String> userDodaacIdList) {
        if (userDodaacIdList == null) {
            return true;
        }
        return !userDodaacIdList.isEmpty();
    }

    String getCurrentUserFullName() {
        return getCurrentUser().fullName;
    }

    void validateInventoryList(SlepInventory inventory) throws ValidationException {
        if (inventory == null) {
            throw new ValidationException("Inventory record required");
        }

        if (StringUtil.isEmptyOrNull(inventory.slepDodaacRef.dodaacId)) {
            throw new ValidationException(ErrMsgStr.STR_ERR_INVENTORY_DODAAC_REQUIRED);
        }

        List<InventoryLotNumber> lotNumbers = inventory.slepLotNumbers;

        if (lotNumbers == null) {
            return;
        }

        if (containsDuplicateLotNumbers(lotNumbers)) {
            throw new ValidationException(ErrMsgStr.STR_ERR_INVENTORY_LOTNUMBER_DUPLICATE);
        }

        for (InventoryLotNumber lotNumber : lotNumbers) {
            validateInventoryRecord(lotNumber);
        }
    }

    private void validateInventoryRecord(InventoryLotNumber item) throws ValidationException {
        SlepLotNumber lotNumberInfo = item.lotNumberInfo;

        if (lotNumberInfo.slepCatalogRef == null || StringUtil.isEmptyOrNull(lotNumberInfo.slepCatalogRef.nsn)) {
            throw new ValidationException("InventoryItem.nsn required");
        }

        if (StringUtil.isEmptyOrNull(lotNumberInfo.lotNum)) {
            throw new ValidationException("InventoryItem.lotNum required");
        }

        if (item.ohQuantity == null || item.ohQuantity < 0) {
            throw new ValidationException("InventoryItem.quantity must be a positive integer");
        }

        if (item.comment != null && item.comment.length() > COMMENT_MAX_LENGTH) {
            throw new ValidationException("InventoryItem.comment must not be any longer than " + COMMENT_MAX_LENGTH + " characters");
        }
    }

    private boolean containsDuplicateLotNumbers(List<InventoryLotNumber> lotInfos) {
        Set<LotNumberIdentifier> lotNumIds = new HashSet<>();
        for (InventoryLotNumber each : lotInfos) {
            LotNumberIdentifier nsnLotNum = new LotNumberIdentifier(each.lotNumberInfo);
            if (!lotNumIds.add(nsnLotNum)) {
                return true;
            }
        }
        return false;
    }
}
