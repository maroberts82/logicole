package logicole.servers.assemblage.business;


import logicole.common.datamodels.assemblage.AssemblageConstants;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageRef;
import logicole.common.datamodels.assemblage.CriticalRef;
import logicole.common.datamodels.assemblage.FieldValue;
import logicole.common.datamodels.assemblage.UdrTransaction;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.NumberUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.assemblage.dao.AuthoritativeAssemblageDao;
import logicole.servers.assemblage.dao.AuthoritativeAssemblageProductDao;
import logicole.servers.assemblage.dao.ConfigurationDao;
import logicole.servers.assemblage.dao.IMasterAssemblageMapper;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.session.SqlSession;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;


@ApplicationScoped
public class AuthoritativeAssemblageSyncManager extends BaseManager {

    @Inject
    private PostGresManager postGresManager;

    @Inject
    private ConfigurationDao assemblageConfigurationDao;

    @Inject
    private AuthoritativeAssemblageDao authoritativeAssemblageDao;

    @Inject
    private AuthoritativeAssemblageProductDao authoritativeAssemblageProductDao;

    public void syncAuthoritativeAssemblages() {
        List<AuthoritativeAssemblage> authoritativeAssemblageUpdates = new ArrayList<>();
        List<AuthoritativeAssemblage> authoritativeAssemblageInserts = new ArrayList<>();
        List<AuthoritativeAssemblage> authoritativeAssemblageDeletes = new ArrayList<>();

        List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductUpdates = new ArrayList<>();
        List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductInserts = new ArrayList<>();
        List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductDeletes = new ArrayList<>();

        UdrTransaction udrTransaction;

        Integer lastUdrTransaction = NumberUtil.tryParseInteger(getConfigValue("lastUdrTransaction"), 0);
        logger.info("############ lastUdrTransaction = " + lastUdrTransaction);

        try (SqlSession session = postGresManager.getSession()) {
            IMasterAssemblageMapper mapper = session.getMapper(IMasterAssemblageMapper.class);
            List<String> transactions = mapper.getUdrTransactionsForMasterAssemblageAndItems(lastUdrTransaction);
            int count = 0;
            logger.info("############ transactions.size() = " + transactions.size());
            for (String transaction : transactions) {
                count++;
                logger.info("############ transaction = " + transaction);
                udrTransaction = jsonUtil.tryDeserialize(transaction, UdrTransaction.class);
                logger.info("############ udrTransaction.tableName = " + udrTransaction.tableName);

                if(udrTransaction.keyFields != null) {
                    if (StringUtil.safeEqualsIgnoreCase(udrTransaction.tableName, AssemblageConstants.POSTGRES_TABLE_ASSEMBLAGE_MASTER)) {
                        getAuthoritativeAssemblageTransactions(udrTransaction, authoritativeAssemblageInserts, authoritativeAssemblageUpdates, authoritativeAssemblageDeletes);
                    } else if (StringUtil.safeEqualsIgnoreCase(udrTransaction.tableName, AssemblageConstants.POSTGRES_TABLE_ASSEMBLAGE_MASTER_ITEM)) {
                        getAuthoritativeAssemblageProductTransactions(udrTransaction, authoritativeAssemblageProductInserts, authoritativeAssemblageProductUpdates, authoritativeAssemblageProductDeletes);
                    }
                }

                logger.info("############ count = " + count);
                if(count == transactions.size()) {
                    updateLastUdrTransaction(udrTransaction.transactionId);
                }
            }

            syncAuthoritativeAssemblagesAndProducts(authoritativeAssemblageInserts, authoritativeAssemblageUpdates, authoritativeAssemblageDeletes,
                    authoritativeAssemblageProductInserts, authoritativeAssemblageProductUpdates, authoritativeAssemblageProductDeletes);
        }
    }

    private void getAuthoritativeAssemblageTransactions(UdrTransaction udrTransaction,
                                                   List<AuthoritativeAssemblage> authoritativeAssemblageInserts,
                                                   List<AuthoritativeAssemblage> authoritativeAssemblageUpdates,
                                                   List<AuthoritativeAssemblage> authoritativeAssemblageDeletes) {
        logger.info("############ udrTransaction.keyFields size = " + udrTransaction.keyFields.size());

        if (!udrTransaction.keyFields.isEmpty()) {
            AuthoritativeAssemblage authoritativeAssemblage = new AuthoritativeAssemblage();

            for (FieldValue keyFieldValue : udrTransaction.keyFields) {
                if (StringUtil.safeEqualsIgnoreCase(keyFieldValue.name, AssemblageConstants.POSTGRES_FIELD_ASSM_NUM)) {
                    authoritativeAssemblage.externalReferenceNumber = NumberUtil.tryParseInteger(keyFieldValue.value, 0);
                }
            }

            if (udrTransaction.dataFields != null && !udrTransaction.dataFields.isEmpty()) {
                for (FieldValue dataFieldValue : udrTransaction.dataFields) {
                    try
                    {
                        switch (StringUtils.defaultString(dataFieldValue.name).toUpperCase()) {
                            case AssemblageConstants.POSTGRES_FIELD_ASSM_DESCR:
                                authoritativeAssemblage.authoritativeAssemblageDescription = StringUtils.defaultString(dataFieldValue.value);
                                break;
                            case AssemblageConstants.POSTGRES_FIELD_ASSM_ID:
                                authoritativeAssemblage.identifier = StringUtils.defaultString(dataFieldValue.value);
                                break;
                            case AssemblageConstants.POSTGRES_FIELD_ASSM_INCR:
                                authoritativeAssemblage.increment = StringUtils.defaultString(dataFieldValue.value);
                                break;
                            case AssemblageConstants.POSTGRES_FIELD_ASSM_TYPE_CD:
                                setAssemblageType(StringUtils.defaultString(dataFieldValue.value), authoritativeAssemblage);
                                break;
                            case AssemblageConstants.POSTGRES_FIELD_AS_OF_DT:
                                authoritativeAssemblage.publishedDate = DateUtil.convertStrToDateTimeWithMilliseconds(dataFieldValue.value);
                                break;
                            case AssemblageConstants.POSTGRES_FIELD_BCN:
                                authoritativeAssemblage.buildControlNumber = StringUtils.defaultString(dataFieldValue.value);
                                break;
                            case AssemblageConstants.POSTGRES_FIELD_MILITARY_SERVICE_CD:
                                authoritativeAssemblage.associatedOrganization = convertAssociatedOrganization(StringUtils.defaultString(dataFieldValue.value));
                                break;
                            case AssemblageConstants.POSTGRES_FIELD_STOCK_NBR:
                                authoritativeAssemblage.stockNumber = StringUtils.defaultString(dataFieldValue.value);
                                break;
                            case AssemblageConstants.POSTGRES_FIELD_SUB_ASSM:
                                authoritativeAssemblage.subAssemblage = StringUtils.defaultString(dataFieldValue.value);
                                break;
                            default:
                                break;
                        }
                    }
                    catch (ParseException e) {
                        logger.error(e.getMessage() + " Error parsing the publishedDate");
                        throw new ApplicationException("Error converting the Published Date from string to date.");
                    }
                }
                setAssemblageIdentifierAndIncrement(authoritativeAssemblage);

            }

            addToAuthoritativeAssemblageLists(udrTransaction.transactionType, authoritativeAssemblage, authoritativeAssemblageInserts, authoritativeAssemblageUpdates, authoritativeAssemblageDeletes);
        }
    }

    private void getAuthoritativeAssemblageProductTransactions(UdrTransaction udrTransaction,
                                                          List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductInserts,
                                                          List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductUpdates,
                                                          List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductDeletes) {
        logger.info("############ udrTransaction.keyFields size = " + udrTransaction.keyFields.size());

        if (!udrTransaction.keyFields.isEmpty()) {
            AuthoritativeAssemblageProduct authoritativeAssemblageProduct = new AuthoritativeAssemblageProduct();

            for (FieldValue keyFieldValue : udrTransaction.keyFields) {
                if (StringUtil.safeEqualsIgnoreCase(keyFieldValue.name, AssemblageConstants.POSTGRES_FIELD_ASSM_NUM)) {
                    authoritativeAssemblageProduct.externalReferenceNumber = NumberUtil.tryParseInteger(keyFieldValue.value, 0);
                } else if (StringUtil.safeEqualsIgnoreCase(keyFieldValue.name, AssemblageConstants.POSTGRES_FIELD_ITEM_ID)) {
                    authoritativeAssemblageProduct.productIdentifier = StringUtils.defaultString(keyFieldValue.value);
                }
            }

            if (udrTransaction.dataFields != null && !udrTransaction.dataFields.isEmpty()) {
                for (FieldValue dataFieldValue : udrTransaction.dataFields) {
                    switch (StringUtils.defaultString(dataFieldValue.name).toUpperCase()) {
                        case AssemblageConstants.POSTGRES_FIELD_ALLOW_QTY:
                            authoritativeAssemblageProduct.allowanceQuantity = NumberUtil.tryParseInteger(dataFieldValue.value, 0);
                            break;
                        case AssemblageConstants.POSTGRES_FIELD_ASIOE_TYPE:
                            authoritativeAssemblageProduct.associatedSupportItemsOfEquipmentType = StringUtils.defaultString(dataFieldValue.value);
                            break;
                        case AssemblageConstants.POSTGRES_FIELD_CRITICAL_CD:
                            buildCriticalRef(StringUtils.defaultString(dataFieldValue.value), authoritativeAssemblageProduct);
                            break;
                        case AssemblageConstants.POSTGRES_FIELD_CRITICAL_QTY:
                            authoritativeAssemblageProduct.criticalQuantity = NumberUtil.tryParseInteger(dataFieldValue.value, 0);
                            break;
                        case AssemblageConstants.POSTGRES_FIELD_MUAG_CD:
                            authoritativeAssemblageProduct.medicalUnitAssemblageGroupCode = StringUtils.defaultString(dataFieldValue.value);
                            break;
                        default:
                            break;
                    }
                }
            }

            addToAuthoritativeAssemblageProductLists(udrTransaction.transactionType, authoritativeAssemblageProduct, authoritativeAssemblageProductInserts, authoritativeAssemblageProductUpdates, authoritativeAssemblageProductDeletes);
        }
    }



    private String getConfigValue(String name) {
        logicole.common.datamodels.general.Configuration config = assemblageConfigurationDao.getConfigProperty(name);
        return (config != null ? config.value : null);
    }


    private void updateLastUdrTransaction(Integer transactionId) {
        logger.info("#### udrTransaction.transactionId = " + transactionId);
        assemblageConfigurationDao.updateLastUdrTransaction(String.valueOf(transactionId));
    }

    private void addToAuthoritativeAssemblageLists (String transactionType, AuthoritativeAssemblage authoritativeAssemblage,
                                                    List<AuthoritativeAssemblage> authoritativeAssemblageInserts,
                                                    List<AuthoritativeAssemblage> authoritativeAssemblageUpdates,
                                                    List<AuthoritativeAssemblage> authoritativeAssemblageDeletes) {

        if(StringUtil.safeEqualsIgnoreCase(transactionType, AssemblageConstants.POSTGRES_UDR_TXN_INSERT)) {
            buildAuthoritativeSourceRef(authoritativeAssemblage);
            buildManagedByNodeRef(authoritativeAssemblage);
        }

        if(StringUtil.safeEqualsIgnoreCase(transactionType, AssemblageConstants.POSTGRES_UDR_TXN_INSERT)) {
            authoritativeAssemblageInserts.add(authoritativeAssemblage);
        } else if (StringUtil.safeEqualsIgnoreCase(transactionType, AssemblageConstants.POSTGRES_UDR_TXN_UPDATE)) {
            authoritativeAssemblageUpdates.add(authoritativeAssemblage);
        } else {
            authoritativeAssemblageDeletes.add(authoritativeAssemblage);
        }

    }

    private void addToAuthoritativeAssemblageProductLists (String transactionType, AuthoritativeAssemblageProduct authoritativeAssemblageProduct,
                                                           List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductInserts,
                                                           List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductUpdates,
                                                           List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductDeletes) {
        if(StringUtil.safeEqualsIgnoreCase(transactionType, AssemblageConstants.POSTGRES_UDR_TXN_INSERT)) {
            authoritativeAssemblageProductInserts.add(authoritativeAssemblageProduct);
        } else if (StringUtil.safeEqualsIgnoreCase(transactionType, AssemblageConstants.POSTGRES_UDR_TXN_UPDATE)) {
            authoritativeAssemblageProductUpdates.add(authoritativeAssemblageProduct);
        } else {
            authoritativeAssemblageProductDeletes.add(authoritativeAssemblageProduct);
        }
    }

    private void syncAuthoritativeAssemblagesAndProducts(List<AuthoritativeAssemblage> authoritativeAssemblageInserts,
                                              List<AuthoritativeAssemblage> authoritativeAssemblageUpdates,
                                              List<AuthoritativeAssemblage> authoritativeAssemblageDeletes,
                                              List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductInserts,
                                              List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductUpdates,
                                              List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductDeletes) {
        // INSERT
        performInserts(authoritativeAssemblageInserts, authoritativeAssemblageProductInserts);

        // UPDATE
        performUpdates(authoritativeAssemblageUpdates, authoritativeAssemblageProductUpdates);

        // DELETE
        performDeletes(authoritativeAssemblageDeletes, authoritativeAssemblageProductDeletes);


    }

    private void performInserts(List<AuthoritativeAssemblage> authoritativeAssemblageInserts,
                                List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductInserts) {

        if(!authoritativeAssemblageInserts.isEmpty()) {
            authoritativeAssemblageDao.addAuthoritativeAssemblages(authoritativeAssemblageInserts);
        }

        if(!authoritativeAssemblageProductInserts.isEmpty()) {
            List<Integer> authoritativeAssemblageProductExternalReferenceNumbers = authoritativeAssemblageProductInserts.stream().map(authoritativeAssemblage -> authoritativeAssemblage.externalReferenceNumber).collect(Collectors.toList());

            if(!CollectionUtils.isEmpty(authoritativeAssemblageProductExternalReferenceNumbers)) {
                List<AuthoritativeAssemblage> authoritativeAssemblages = authoritativeAssemblageDao.getAuthoritativeAssemblagesByExternalReferenceNumber(authoritativeAssemblageProductExternalReferenceNumbers);

                for (AuthoritativeAssemblage authoritativeAssemblage : authoritativeAssemblages) {
                    for (AuthoritativeAssemblageProduct authoritativeAssemblageProduct: authoritativeAssemblageProductInserts) {
                        if (authoritativeAssemblageProduct.externalReferenceNumber.equals(authoritativeAssemblage.externalReferenceNumber)) {
                            AuthoritativeAssemblageRef authoritativeAssemblageRef = new AuthoritativeAssemblageRef();
                            authoritativeAssemblageRef.id = authoritativeAssemblage.getId();
                            authoritativeAssemblageProduct.authoritativeAssemblageRef = authoritativeAssemblageRef;
                        }
                    }
                }
                authoritativeAssemblageProductDao.addAuthoritativeAssemblageProducts(authoritativeAssemblageProductInserts);
            }
        }

    }

    private void performUpdates(List<AuthoritativeAssemblage> authoritativeAssemblageUpdates,
                                List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductUpdates) {

        if(!authoritativeAssemblageUpdates.isEmpty()) {
            authoritativeAssemblageDao.updateAuthoritativeAssemblages(authoritativeAssemblageUpdates);
        }

        if(!authoritativeAssemblageProductUpdates.isEmpty()) {
            List<AuthoritativeAssemblageProduct> listWithIds = authoritativeAssemblageProductDao.getAuthoritativeAssemblageProductsToUpdate(authoritativeAssemblageProductUpdates);
            if (!CollectionUtils.isEmpty(listWithIds)) {
                authoritativeAssemblageProductDao.updateAuthoritativeAssemblageProducts(authoritativeAssemblageProductUpdates, listWithIds);
            }
        }

    }

    private void performDeletes(List<AuthoritativeAssemblage> authoritativeAssemblageDeletes,
                                List<AuthoritativeAssemblageProduct> authoritativeAssemblageProductDeletes) {

        if(!authoritativeAssemblageProductDeletes.isEmpty()) {
            authoritativeAssemblageProductDao.deleteAuthoritativeAssemblageProducts(authoritativeAssemblageProductDeletes);
        }

        if(!authoritativeAssemblageDeletes.isEmpty()) {
            List<Integer> authoritativeAssemblageExternalReferenceNumbers = authoritativeAssemblageDeletes.stream().map(authoritativeAssemblage -> authoritativeAssemblage.externalReferenceNumber).collect(Collectors.toList());
            if(!CollectionUtils.isEmpty(authoritativeAssemblageExternalReferenceNumbers)) {
                authoritativeAssemblageDao.deleteByExternalReferenceNumber(authoritativeAssemblageExternalReferenceNumbers);
            }
        }

    }

    private String convertAssociatedOrganization(String militaryServiceCode) {
        return "AF".equals(militaryServiceCode) ? "DF" : militaryServiceCode;
    }

    private void buildAuthoritativeSourceRef(AuthoritativeAssemblage authoritativeAssemblage) {
        // TODO: Pull authoritative source from dmlesSystem.AuthoritativeSource collection
        AuthoritativeSourceRef authoritativeSourceRef = new AuthoritativeSourceRef();
        authoritativeSourceRef.code = "MMC";
        authoritativeSourceRef.id = "605d02528f1cd02de48ebc43";
        authoritativeSourceRef.name = "Master Medical Catalog";
        authoritativeAssemblage.authoritativeSourceRef = authoritativeSourceRef;
    }

    private void buildManagedByNodeRef(AuthoritativeAssemblage authoritativeAssemblage) {
        // TODO: Need to replace hardcoded values at some point
        OrganizationRef managedByNodeRef = new OrganizationRef();
        managedByNodeRef.id = "58d0581bdf121dce611b71c9";
        managedByNodeRef.ancestry = ",58d0581bdf121dce611b7170,58d0581bdf121dce611b71c9,";
        managedByNodeRef.name = "DOD";
        authoritativeAssemblage.managedByNodeRef = managedByNodeRef;
    }

    private void setAssemblageIdentifierAndIncrement(AuthoritativeAssemblage authoritativeAssemblage) {
        if (StringUtils.defaultString(authoritativeAssemblage.associatedOrganization).equalsIgnoreCase("DF")) {
            String identifier = StringUtils.defaultString(authoritativeAssemblage.identifier);
            String increment = StringUtils.defaultString(authoritativeAssemblage.increment);
            if(NumberUtil.canParseInteger(identifier) && identifier.length() >= 3) {
                authoritativeAssemblage.identifier = identifier.substring(0,3);
                authoritativeAssemblage.increment = identifier.substring(3)+increment;
            }
        }
    }

    private void setAssemblageType(String type, AuthoritativeAssemblage authoritativeAssemblage) {
        if(StringUtil.safeEqualsIgnoreCase(type,"S")) {
            authoritativeAssemblage.type = AssemblageConstants.ASSEMBLAGE_TYPE_STANDARD;
        } else {
            authoritativeAssemblage.type = AssemblageConstants.ASSEMBLAGE_TYPE_NON_STANDARD;
        }
    }

    private void buildCriticalRef(String criticalRefCode, AuthoritativeAssemblageProduct authoritativeAssemblageProduct) {
        // TODO: Map this to Mongo CriticalCode collection
        CriticalRef criticalRef = new CriticalRef();
        criticalRef.criticalCode = StringUtils.defaultString(criticalRefCode);
        criticalRef.id = "";
        authoritativeAssemblageProduct.criticalRef = criticalRef;
    }

}
