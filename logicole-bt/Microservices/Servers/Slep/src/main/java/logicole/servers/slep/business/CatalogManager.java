package logicole.servers.slep.business;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepCatalog;
import logicole.common.datamodels.slep.SlepCatalogRef;
import logicole.common.datamodels.slep.SlepNsnStatus;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.ValidationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.slep.dao.CatalogDao;
import logicole.servers.slep.utils.FilterUtil;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@ApplicationScoped
public class CatalogManager extends BaseManager {

    @Inject
    private CatalogDao catalogDao;

    private static final int MAX_NOMENCLATURE_LENGTH = 80;
    private static final int MAX_COMMENT_LENGTH = 1_000;
    private static final int MAX_UNIT_CODE_LENGTH = 20;
    private static final double MAX_UNIT_PRICE = Math.pow(10, 17) - 1;
    private static final int UNIT_PRICE_DEC_PLACES = 2;
    private static final Pattern NSN_PATTERN = Pattern.compile("[0-9]{4}-[0-9]{2}-[0-9]{3}-[0-9]{4}");

    private Map<String, String> filterMap = new HashMap<>();

    @PostConstruct
    public void start() {
        try {
            filterMap = FilterUtil.createFilterMap(SlepCatalog.class);
            baseMongoDao = catalogDao;
        } catch (ApplicationException e) {
            throw new FatalProcessingException("Error during start", e);
        }
    }

    public List<SlepCatalog> getCatalogList(APIFetchListFilter filter) {
        List<SlepCatalog> cataLogList = catalogDao.getCatalogs(filter);
        if (cataLogList == null)
            return Collections.emptyList();

        return cataLogList;
    }

    public SlepCatalog getCatalogById(String id){
        return catalogDao.findById(id);
    }

    public List<SlepCatalog> getCatalogsByNsns(List<String> nsns) {
        return catalogDao.getCatalogsByNsns(nsns);
    }

    public SlepCatalogRef getCatalogRefByNsn(String nsn) {
        return catalogDao.getCatalogRefByNsn(nsn);
    }

    public List<SlepCatalogRef> getCatalogRefList() {
        return catalogDao.getSlepNsns();
    }
    public List<SlepCatalogRef> getAddableCatalogRefList() {
        return catalogDao.getAddableSlepNsns();
    }

    public List<String> getTestableNsns() {
        return getCatalogRefList().stream()
                .map(cat -> cat.nsn)
                .collect(Collectors.toList());
    }

    public void addCatalog(SlepCatalog catalogInfo) throws ValidationException {
        // new catalogs must be testable
        catalogInfo.nsnStatus = SlepNsnStatus.ACTIVE;

        validateCatalog(catalogInfo);

        if (catalogDao.getCatalogByNsn(catalogInfo.nsn) != null) {
            throw new ValidationException("Catalog already exists.");
        }

        SlepCatalog catalog = createSlepCatalog(catalogInfo);
        catalogDao.insert(catalog);
    }

    public void editCatalog(SlepCatalog catalogInfo) throws ValidationException {
        validateCatalog(catalogInfo);

        SlepCatalog catalog = catalogDao.getCatalogByNsn(catalogInfo.nsn);

        if (catalog == null) {
            throw new ValidationException("Catalog does not exist.");
        }

        SlepCatalog newCatalog = getNewCatalog(catalog);

        updateSlepCatalog(newCatalog, catalogInfo);
        catalogDao.update(newCatalog);
    }

    public Map<String, SlepCatalog> getNsnCatalogMap(List<SlepCatalog> catalogList) {
        Map<String, SlepCatalog> nsnCatalogMap = new HashMap<>(catalogList.size());

        for (SlepCatalog cat : catalogList) {
            nsnCatalogMap.put(cat.nsn, cat);
        }

        return nsnCatalogMap;
    }

    public boolean validateFilter(APIFetchListFilter filter) throws ValidationException {
        if (filter == null) {
            return true;
        }

        return filter.validateInput(filterMap);
    }

    private void validateCatalog(SlepCatalog catalog) throws ValidationException {
        if (catalog == null) {
            throw new ValidationException("Catalog is required");
        }


        if (StringUtil.isEmptyOrNull(catalog.nsn)) {
            throw new ValidationException("NSN is required");
        } else if (!NSN_PATTERN.matcher(catalog.nsn).matches()) {
            throw new ValidationException("NSN is not in the correct format");
        }

        if (StringUtil.isEmptyOrNull(catalog.nomenclature)) {
            throw new ValidationException("Nomenclature is required");
        } else if (catalog.nomenclature.length() > MAX_NOMENCLATURE_LENGTH) {
            throw new ValidationException("Nomenclature exceeds the maximum length of " + MAX_NOMENCLATURE_LENGTH);
        }

        if (catalog.nsnStatus == null) {
            throw new ValidationException("Catalog (NSN) Status is required");
        }

        validateOptionalFields(catalog);
    }

    private void validateOptionalFields(SlepCatalog catalog) throws ValidationException {

        if (!StringUtil.isEmptyOrNull(catalog.comment) && catalog.comment.length() > MAX_COMMENT_LENGTH) {
            throw new ValidationException("Comment exceeds the maximum length of " + MAX_COMMENT_LENGTH);
        }

        if (!StringUtil.isEmptyOrNull(catalog.unitOfIssueCode) &&
                catalog.unitOfIssueCode.length() > MAX_UNIT_CODE_LENGTH) {
            throw new ValidationException("Unit of Issue Code exceeds the maximum length of " + MAX_UNIT_CODE_LENGTH);
        }

        if (catalog.unitPrice != null && catalog.unitPrice > MAX_UNIT_PRICE) {
            throw new ValidationException("Unit Price exceeds the maximum value");
        }

        if (SlepNsnStatus.INACTIVE.equals(catalog.nsnStatus)) {
            //Inactive status means the unitOfIssueCode, unitOfIssueQty, and unitPrice are not required, skipping
            return;
        }

        if (StringUtil.isEmptyOrNull(catalog.unitOfIssueCode)) {
            throw new ValidationException("Unit of Issue Code is required");
        }

        if (catalog.unitOfIssueQty == null) {
            throw new ValidationException("Unit of Issue Quantity is required");
        }

        if (catalog.unitPrice == null) {
            throw new ValidationException("Unit Price is required");
        }
    }

    SlepCatalog createSlepCatalog(SlepCatalog catalogInfo) {
        SlepCatalog catalog = new SlepCatalog();
        updateSlepCatalog(catalog, catalogInfo);

        return catalog;
    }

    private void updateSlepCatalog(SlepCatalog catalog, SlepCatalog catalogInfo) {
        catalog.nsn = StringUtil.safeToUppercase(catalogInfo.nsn);
        catalog.searchNsn = StringUtil.safeToUppercase(catalogInfo.nsn.replaceAll("-", ""));
        catalog.nomenclature = StringUtil.safeToUppercase(catalogInfo.nomenclature);

        if (StringUtil.isEmptyOrNull(catalogInfo.unitOfIssueCode)) {
            catalog.unitOfIssueCode = null;
        } else {
            catalog.unitOfIssueCode = StringUtil.safeToUppercase(catalogInfo.unitOfIssueCode);
        }

        catalog.unitOfIssueQty = catalogInfo.unitOfIssueQty;
        catalog.unitPrice = catalogInfo.unitPrice;

        catalog.nsnStatus = catalogInfo.nsnStatus;
        catalog.comment = StringUtil.isEmptyOrNull(catalogInfo.comment) ? null : catalogInfo.comment;

        catalog.updatedBy = getCurrentUser().fullName;
        catalog.updatedDate = new Date();
    }

    SlepCatalog getNewCatalog(SlepCatalog originalCatalog) {
        SlepCatalog newCatalog = new SlepCatalog();

        newCatalog.setId(originalCatalog.getId());

        return newCatalog;
    }
}
