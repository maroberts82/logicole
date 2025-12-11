package logicole.servers.abi.business;

import logicole.common.datamodels.abi.Business;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.BusinessDao;
import logicole.servers.abi.dao.item.ItemDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;
import org.apache.commons.lang3.RandomStringUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Objects;

@ApplicationScoped
public class EnterpriseCatalogLookupDataManager extends BaseManager {

    @Inject
    private BusinessDao businessDao;
    @Inject
    private PostProcessManager postProcessManager;
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;

    @Inject
    ItemDao itemDao;

    private static int MAX_FIND_UNIQUE_ATTEMPTS = 100;

    public Business getBusinessByName(String manufacturerName) {
        return businessDao.getBusinessByName(manufacturerName);
    }

    public String getProvisionalEPI(String manufacturerName, String manufacturerCatalogNumber) {

        String prefix;
        if (manufacturerName != null) {
            Business business = businessDao.getBusinessByName(manufacturerName.trim());
            if (Objects.nonNull(business)) {
                prefix = business.prefix; // found it
            } else {
                prefix = manufacturerName.replaceAll("[^a-zA-Z]", "").toUpperCase(); // letters only
                if (prefix.length() == 0) {
                    prefix = "NONE";
                }
                if (prefix.length() > 4) {
                    prefix = prefix.substring(0, 4);
                }
                business = new Business();
                business.businessName = postProcessManager.applyFormatting(manufacturerName);
                business.prefix = prefix;
                business.isVerified = false;
                businessDao.insert(business); // add it
                logger.info("Added " + prefix + " prefix for '" + business.businessName + "' to the Business collection");
            }
        } else {
            prefix = "NONE";
        }

        if (!StringUtil.isEmptyOrNull(manufacturerCatalogNumber)) {
            manufacturerCatalogNumber = manufacturerCatalogNumber.replaceFirst("^0+(?!$)", "");   // remove any leading zeroes
            manufacturerCatalogNumber = manufacturerCatalogNumber.replaceAll("[^a-zA-Z0-9]", ""); // remove anything not alphanumeric
        }

        if (StringUtil.isEmptyOrNull(manufacturerCatalogNumber)) {
            manufacturerCatalogNumber = "NONE";
        }
        String provisionalEpi = (prefix + manufacturerCatalogNumber).toUpperCase();

        int attempts = 0;
        String uniqueProvisionalEpi = provisionalEpi;
        while ((abiCatalogStagingDao.getEnterpriseProductIdentifierCount(uniqueProvisionalEpi) > 0) ||
                (itemDao.findByEnterpriseProductIdentifierCount(uniqueProvisionalEpi) > 0)) {
            if (attempts > MAX_FIND_UNIQUE_ATTEMPTS) {
                uniqueProvisionalEpi = provisionalEpi + "-DUPLICATE";
                break;
            }
            String generatedString = RandomStringUtils.randomAlphanumeric(3).toUpperCase();
            uniqueProvisionalEpi = provisionalEpi + "-" + generatedString;
            attempts++;
        }
        return uniqueProvisionalEpi;
    }
}
