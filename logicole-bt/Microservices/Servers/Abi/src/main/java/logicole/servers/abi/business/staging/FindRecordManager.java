package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiCatalogRecordDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@ApplicationScoped
public class FindRecordManager extends BaseManager {

    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;

    @Inject
    private AbiCatalogRecordDao abiCatalogRecordDao;

    public AbiCatalogStaging findExistingStagingRecord(AbiCatalogBase deltaRecord) {
        AbiCatalogStaging stagingRecord = null;

        String catalogSource = deltaRecord.catalogSource;
        if (catalogSource != null) {
            catalogSource = StringUtil.safeToUppercase(catalogSource);
            switch (catalogSource) {
                case "GHX":
                    Integer ghxProdIdentifier = deltaRecord.ghxProductIdentifier;
                    if (ghxProdIdentifier != null) {
                        stagingRecord = abiCatalogStagingDao.getGhxStagingRecord(ghxProdIdentifier);

                        if (Objects.isNull(stagingRecord) &&
                                ( (!StringUtil.isEmptyOrNull(deltaRecord.manufacturer) && !StringUtil.isEmptyOrNull(deltaRecord.manufacturerCatalogNumber)) ||
                                        Objects.nonNull(deltaRecord.mmcProductIdentifiers))) {
                            stagingRecord = abiCatalogStagingDao.getResearchItemRecord(deltaRecord.manufacturer, deltaRecord.manufacturerCatalogNumber, deltaRecord.mmcProductIdentifiers);
                        }
                    }
                    break;
                case "SCRIPTPRO":
                    String ndc = deltaRecord.ndc;
                    if (ndc != null) {
                        stagingRecord = abiCatalogStagingDao.getScriptProStagingRecord(ndc);
                    }
                    break;
                default:
                    break;
            }
        }
        return stagingRecord;
    }

    public Set<AbiCatalogRecord> findExistingProductionRecords(AbiCatalogStaging stagingRecord) {
        this.logger.info("findExistingProductionRecords: looking for entProdId: {}, NDC: {}, catSource: {}",
                stagingRecord.enterpriseProductIdentifier, stagingRecord.ndc, stagingRecord.catalogSource);

        Set<AbiCatalogRecord> productionRecords = new HashSet<AbiCatalogRecord>();

        String catalogSource = stagingRecord.catalogSource;
        if (catalogSource == null) {
            //find by id and epi
        } else {
            catalogSource = StringUtil.safeToUppercase(catalogSource);
            switch (catalogSource) {
                case "GHX":
                    productionRecords.addAll(abiCatalogRecordDao.findByGHX(stagingRecord) );
                    break;
                case "SCRIPTPRO":
                   productionRecords.addAll(abiCatalogRecordDao.findBySCRIPTPRO(stagingRecord) );
                    break;
                case "RESEARCH":
                default:
                    productionRecords.addAll(abiCatalogRecordDao.findByDEFAULT(stagingRecord) );
            }
        }

        this.logger.info("findExistingProductionRecords: Found Production Records? " + (productionRecords.size()));
        return productionRecords;
    }
}
