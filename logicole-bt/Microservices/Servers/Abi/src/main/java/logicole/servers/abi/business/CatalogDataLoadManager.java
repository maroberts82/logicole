package logicole.servers.abi.business;

import logicole.common.datamodels.abi.Business;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.business.item.ItemManager;
import logicole.servers.abi.business.production.ABiCatalogManager;
import logicole.servers.abi.business.staging.AbiStagingManager;
import logicole.servers.abi.business.referencedata.BusinessManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Objects;

@ApplicationScoped
public class CatalogDataLoadManager extends BaseManager {
    @Inject
    private BusinessManager businessManager;
    @Inject
    private ItemManager itemManager;
    @Inject
    private PostProcessManager postProcessManager;
    @Inject
    private ABiCatalogManager aBiCatalogManager;
    @Inject
    private AbiStagingManager abiStagingManager;
    @Inject
    private MmcManager mmcManager;

    public Item updateItem(Item item) {
        return itemManager.updateItem(item);
    }

    public void loadBusinesses() {
        List<String> businessNames = itemManager.getDistinctManufacturerNames();
        loadBusinesses(businessNames);
    }

    public void loadBusinesses(List<String> businessNames) {
        for (String businessName : businessNames) {
            if (!StringUtil.isEmptyOrNull(businessName)) {
                businessName = postProcessManager.applyFormatting(businessName);
                Business business = businessManager.getBusinessByName(businessName);
                if (business == null) {
                    business = new Business(businessName);
                    businessManager.insertBusiness(business);
                }
            }
        }
    }

    public void populateBusinessRefs() {
        // Item
        List<String> manufacturers = itemManager.getDistinctManufacturerNames();
        for (String manufacturer : manufacturers) {
            if (!StringUtil.isEmptyOrNull(manufacturer)) {
                Business business = getBusinessForManufacturer(manufacturer);
                itemManager.populateBusinessRefsForManufacturer(manufacturer, business.getRef());
            }
        }
        // abiCatalog
        manufacturers = aBiCatalogManager.getDistinctManufacturerNames();
        for (String manufacturer : manufacturers) {
            if (!StringUtil.isEmptyOrNull(manufacturer)) {
                Business business = getBusinessForManufacturer(manufacturer);
                aBiCatalogManager.populateBusinessRefsForManufacturer(manufacturer, business.getRef());
            }
        }
        // abiCatalogStaging
        manufacturers = abiStagingManager.getDistinctManufacturerNames();
        for (String manufacturer : manufacturers) {
            if (!StringUtil.isEmptyOrNull(manufacturer)) {
                Business business = getBusinessForManufacturer(manufacturer);
                abiStagingManager.populateBusinessRefsForManufacturer(manufacturer, business.getRef());
            }
        }
    }

    private Business getBusinessForManufacturer(String manufacturer) {
        String businessName = postProcessManager.applyFormatting(manufacturer);
        Business business = businessManager.getBusinessByName(businessName);
        if (Objects.isNull(business)) {
            business = new Business(businessName);
            business = businessManager.insertBusiness(business);
        }
        return business;
    }

    public void processUdrTransactions() {
        mmcManager.processUdrTransactions();
    }
}
