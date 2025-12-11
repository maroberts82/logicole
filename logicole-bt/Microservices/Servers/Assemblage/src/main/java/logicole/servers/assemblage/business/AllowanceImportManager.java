package logicole.servers.assemblage.business;

import logicole.common.datamodels.assemblage.AllowanceImport;
import logicole.common.datamodels.assemblage.AllowanceItemImport;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.general.Configuration;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.assemblage.dao.AssemblageItemDao;
import logicole.servers.assemblage.dao.AllowanceImportDao;
import logicole.servers.assemblage.dao.AllowanceItemImportDao;
import logicole.servers.assemblage.dao.ConfigurationDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AllowanceImportManager extends BaseManager {

    @Inject
    private ConfigurationDao configDao;

    @Inject
    private AssemblageItemDao assemblageItemDao;

    @Inject
    private AllowanceImportDao allowanceImportDao;

    @Inject
    private AllowanceItemImportDao allowanceItemImportDao;

    public Integer getMaxFileSize() {
        String rawValue = getConfigValue("getMaxFileSize");
        if (!StringUtil.isEmptyOrNull(rawValue)) {
            return Integer.valueOf(rawValue);
        }

        return 104857600;
    }

    public boolean fileNameExists(String fileName) {

        boolean fileNameExists = allowanceImportDao.fileNameExists(fileName);

        if (!fileNameExists) {
            fileNameExists = allowanceItemImportDao.fileNameExists(fileName);
        }

        return fileNameExists;
    }

    public List<AllowanceImport> getAllowanceImports() {
        return allowanceImportDao.findAll();
    }

    public void deleteAllowanceImportById(String allowanceImportId) {

        allowanceImportDao.deleteById(allowanceImportId);

        AllowanceImport allowanceImport = allowanceImportDao.findById(allowanceImportId);

        List<AllowanceItemImport> allowanceItemImports = getRelatedAllowanceItemImports(allowanceImport);
        for(AllowanceItemImport allowanceItemImport : allowanceItemImports) {
            allowanceItemImportDao.delete(allowanceItemImport);
        }
    }

    public void deleteAllowanceItemImportById(String allowanceItemImportId) {

        allowanceItemImportDao.deleteById(allowanceItemImportId);
    }

    public List<AllowanceItemImport> getRelatedAllowanceItemImports(String allowanceImportId) {

        AllowanceImport allowanceImport = allowanceImportDao.findById(allowanceImportId);
        return getRelatedAllowanceItemImports(allowanceImport);
    }

    private List<AllowanceItemImport> getRelatedAllowanceItemImports(AllowanceImport allowanceImport) {

        String importItemFileName = getItemImportFileName(allowanceImport.fileName);
        return allowanceItemImportDao.getRelatedAllowanceItemImports(importItemFileName, allowanceImport.serialReference);
    }

    public AssemblageItem insertAssemblageItem(AssemblageItem assemblageItem) {
        return assemblageItemDao.insert(assemblageItem);
    }

    public AssemblageItem updateAssemblageItem(AssemblageItem assemblageItem) {
        return assemblageItemDao.update(assemblageItem);
    }

    public void deleteAssemblageItem(AssemblageItem assemblageItem) {
        assemblageItemDao.delete(assemblageItem);
    }

    public AllowanceImport insertAllowanceImport(AllowanceImport allowanceImport) {
        return allowanceImportDao.insert(allowanceImport);
    }

    public AllowanceImport updateAllowanceImport(AllowanceImport allowanceImport) {
        return allowanceImportDao.update(allowanceImport);
    }

    public AllowanceItemImport insertAllowanceItemImport(AllowanceItemImport allowanceItemImport) {
        return allowanceItemImportDao.insert(allowanceItemImport);
    }

    public AllowanceItemImport updateAllowanceItemImport(AllowanceItemImport allowanceItemImport) {
        return allowanceItemImportDao.update(allowanceItemImport);
    }

    public void updateAllowanceItemImports(List<AllowanceItemImport> allowanceItemImports) {
        allowanceItemImportDao.updateAllowanceItemImports(allowanceItemImports);
    }

    public void deleteAllowanceItemImport(AllowanceItemImport allowanceItemImport) {
        allowanceItemImportDao.delete(allowanceItemImport);
    }

    public List<AssemblageItem> getItemsByAssemblageId(String assemblageId) {
        return assemblageItemDao.getItemsByAssemblageId(assemblageId);
    }

    private String getItemImportFileName(String fileName) {

        if (fileName.endsWith(".del") || fileName.endsWith(".txt")) {
            fileName = fileName.substring(0,2) + "I" + fileName.substring(2);
        }

        return fileName;
    }

    private String getConfigValue(String name) {
        Configuration config = configDao.getConfigProperty(name);
        return (config != null ? config.value : null);
    }
}
