package logicole.servers.abi.business;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.ProductNoun;
import logicole.common.datamodels.abi.ProductType;
import logicole.common.datamodels.abi.types.EnterpriseProductIdentifierTypeConstants;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.ProductNounDao;
import logicole.servers.abi.dao.ProductTypeDao;
import logicole.servers.abi.dao.staging.CommodityTypeDao;
import logicole.servers.abi.dao.staging.HcpcsImplantDao;
import org.apache.commons.text.WordUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import static com.mongodb.client.model.Filters.eq;

@ApplicationScoped
public class GhxDataManager extends BaseManager {
    @Inject
    private HcpcsImplantDao hcpcsImplantDao;
    @Inject
    private CommodityTypeDao commodityTypeDao;
    @Inject
    private ProductNounDao productNounDao;
    @Inject
    private ProductTypeDao productTypeDao;

    public AbiCatalogBase addDataToGhx(AbiCatalogBase recordToUpdate) {

        String enterpriseProductIdentifierType = recordToUpdate.enterpriseProductIdentifierType;
        if ((StringUtil.isEmptyOrNull(enterpriseProductIdentifierType)) || (enterpriseProductIdentifierType.equalsIgnoreCase("GHX"))) {
            recordToUpdate.enterpriseProductIdentifierType = EnterpriseProductIdentifierTypeConstants.Provisional;
        }

        buildManufacturerCatalogNumber(recordToUpdate);

        // Build packaging
        this.buildGhxPackaging(recordToUpdate);

        // Use HCPCS Code to see if implant
        String hcpcsCode = recordToUpdate.hcpcsCode;
        if (hcpcsCode != null) {
            if (hcpcsImplantDao.isImplant(hcpcsCode)) {
                recordToUpdate.implant = "Yes";
            } else {
                recordToUpdate.implant = "No";
            }
        }

        // Use UNSPSC Code to get commodity type
        Integer unspscCode = recordToUpdate.unspscCode;
        if (unspscCode != null) {
            recordToUpdate.commodityType = commodityTypeDao.getCommodityType(unspscCode);
        }

        // If GHX sends a Product Noun we don't have in our code table yet add it
        if (recordToUpdate.productNoun != null) {
            checkProductNoun(recordToUpdate.productNoun);
        }

        // If GHX sends a Product Type we don't have in our code table yet add it
        if (recordToUpdate.productType != null) {
            checkProductType(recordToUpdate.productType);
        }

        return recordToUpdate;
    }

    private void buildManufacturerCatalogNumber(AbiCatalogBase recordToUpdate) {
        String ghxStandardizedCatalogNumber = recordToUpdate.ghxStandardizedCatalogNumber;
        if (ghxStandardizedCatalogNumber != null) {
            recordToUpdate.manufacturerCatalogNumber = ghxStandardizedCatalogNumber;
        }
    }

    private AbiCatalogBase buildGhxPackaging(AbiCatalogBase recordToUpdate) {
        if ((Objects.nonNull(recordToUpdate.mmcProductIdentifiers)) && (!recordToUpdate.mmcProductIdentifiers.isEmpty())) {
            List<PackagingDetail> packaging = recordToUpdate.packaging;
            if (packaging == null) {
                packaging = new ArrayList<>();
            }

            // Product level packaging description comes from largest unit
            if (!packaging.isEmpty()) {
                String packagingDescription = packaging.get(packaging.size() - 1).packageUnitDescription;
                if (packagingDescription != null) {
                    recordToUpdate.packagingDescription = packagingDescription;
                }
            }
        }
        return recordToUpdate;
    }

    private void checkProductNoun(String ghxProductNoun) {
        ProductNoun productNoun = productNounDao.findFirst(eq("productNoun", WordUtils.capitalizeFully(ghxProductNoun)));
        if (Objects.isNull(productNoun)) {
            productNoun = new ProductNoun();
            productNoun.productNoun = WordUtils.capitalizeFully(ghxProductNoun);
            productNounDao.insert(productNoun);
            logger.info(WordUtils.capitalizeFully(ghxProductNoun) + " added to ProductNoun collection");
        }
    }

    private void checkProductType(String ghxProductType) {
        ProductType productType = productTypeDao.findFirst(eq("productType", WordUtils.capitalizeFully(ghxProductType)));
        if (Objects.isNull(productType)) {
            productType = new ProductType();
            productType.productType = WordUtils.capitalizeFully(ghxProductType);
            productTypeDao.insert(productType);
            logger.info(WordUtils.capitalizeFully(ghxProductType) + " added to ProductType collection");
        }
    }

}
