package logicole.servers.asset.dao;

import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.management.CustodianRef;
import logicole.common.datamodels.asset.management.EAssetType;
import logicole.common.datamodels.asset.management.MedicalEquipmentAssetLoanRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MedicalEquipmentDao extends BaseAssetDao<Asset> {

    private static final String COLLECTION_NAME = "Asset";
    private static final String ACTIVE = "isActive";
    private static final boolean ALLOW_DELETE = false;
    private static final String ID_FIELD = "_id";
    private static final String ASSET_TYPE = "assetType";
    private static final String ITEM_REF = "itemRef";
    private static final String COMMON_MODEL = ITEM_REF + ".commonModel";
    private static final String ECN = "identifier";
    private static final String MANUFACTURER = ITEM_REF + ".manufacturer";
    private static final String ME_ASSET = "medicalEquipmentAsset";
    private static final String ME_ASSET_CUSTOMER_REF = ME_ASSET + ".customerRef";
    private static final String ME_ASSET_CUSTOMER_REF_ID = ME_ASSET_CUSTOMER_REF + ".id";
    private static final String ME_ASSET_LOAN_REF = ME_ASSET + ".equipmentLoanRef";
    private static final String ME_ASSET_LOAN_REF_ID = ME_ASSET_LOAN_REF + ".id";
    private static final String GENERAL_PATH = ME_ASSET + ".generalInformation";
    private static final String CONDITION = GENERAL_PATH + ".condition";
    private static final String MANUFACTURER_SERIAL = GENERAL_PATH + ".manufacturerSerial";
    private static final String ORGANIZATION_REF = "managedByNodeRef";
    private static final String ORGANIZATION_REF_ID = ORGANIZATION_REF + ".id";
    private static final String CUSTODIAN_REF = ME_ASSET + ".custodianRef";
    private static final String SUB_CUSTODIAN_REF = ME_ASSET + ".subCustodianRef";
    private static final String SUB_CUSTODIAN_REF_ID = SUB_CUSTODIAN_REF + ".id";
    private static final String IS_ACCOUNTABLE = GENERAL_PATH + ".isAccountable";
    private static final String SYSTEM = "System";
    private static final String SYSTEM_PATH = ME_ASSET + ".system";
    private static final String SYSTEM_TYPE = SYSTEM_PATH + ".systemType";
    private static final String NAMEPLATE_MODEL = GENERAL_PATH + ".nameplateModelNumber";
    private static final String MANUFACTURER_REF_ID = GENERAL_PATH + ".manufacturerRef.id";

    public MedicalEquipmentDao() {
        super(Asset.class, COLLECTION_NAME, AssetRef.class, ALLOW_DELETE);
    }

    public Asset deleteMedicalEquipmentAssetLoanRef(String equipmentItemId) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(equipmentItemId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.unset(ME_ASSET_LOAN_REF);

        return findOneAndUpdate(query, op);
    }

    public boolean doesCustomerHaveAccountableEquipment(String customerId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ME_ASSET_CUSTOMER_REF_ID).equal(customerId);
        query.field(IS_ACCOUNTABLE).equal(true);

        return query.count() > 0;
    }

    //TODO - Remove if not needed
    public List<Asset> getEquipmentItemsByLoanId(String loanId) {
        Query<Asset> query = getQuery();
        query.field(ME_ASSET_LOAN_REF_ID).equal(loanId);
        return query.asList();
    }

    public List<Asset> getEquipmentItemsWithNoLoanId(String customerId) {
        Query<Asset> query = getQuery();
        query.field(ME_ASSET_CUSTOMER_REF_ID).equal(customerId);
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(CONDITION).regexMatch("[ABCD]");
        query.field(COMMON_MODEL).exists();
        query.field(COMMON_MODEL).notEqual("");
        query.field(MANUFACTURER).exists();
        query.field(MANUFACTURER).notEqual("");
        query.field(MANUFACTURER_SERIAL).exists();
        query.field(MANUFACTURER_SERIAL).notEqual("");
        query.and(query.or(query.field(ME_ASSET_LOAN_REF_ID).equal(""),
                query.field(ME_ASSET_LOAN_REF_ID).doesNotExist()));

        return query.asList();
    }

    public Asset getMEByECNAndSite(String identifier, String siteOrg) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ECN).equal(identifier);
        query.field(ORGANIZATION_REF_ID).equal(siteOrg);
        return query.get();
    }

    public Asset getMedicalEquipmentBySerial(String serialNumber, String siteOrgId, String nameplateModel, String manufactureId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(NAMEPLATE_MODEL).equal(nameplateModel);
        query.field(MANUFACTURER_REF_ID).equal(manufactureId);
        query.field(ORGANIZATION_REF_ID).equal(siteOrgId);
        query.field(MANUFACTURER_SERIAL).equal(serialNumber);
        return query.get();
    }

    public List<Asset> getMedicalEquipmentByCustomerId(String customerId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ME_ASSET_CUSTOMER_REF_ID).equal(customerId);
        query.field(ACTIVE).equal(true);
        return query.asList();
    }

    public List<Asset> getMEWithHighestEcnBySite(String siteOrg) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ORGANIZATION_REF_ID).equal(siteOrg);
        query.order(Sort.descending(ECN));
        query.limit(1);
        return query.asList();
    }

    public List<AssetRef> getSystemECNList(String siteOrgId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ORGANIZATION_REF_ID).equal(siteOrgId);
        query.field(SYSTEM_TYPE).equal(SYSTEM);

        return query.asList();
    }

    public List<Asset> saveTransfer(List<String> medicalEquipmentIds, OrganizationRef organizationRef, OrganizationRef customerRef) {
        Query<Asset> query = getQueryByIds(medicalEquipmentIds);
        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ORGANIZATION_REF, organizationRef);
        op.set(ME_ASSET_CUSTOMER_REF, customerRef);
        this.update(query, op);
        return query.asList();
    }

    public List<Asset> saveActiveStatus(List<String> ids, boolean isActive) {
        Query<Asset> query = getQueryByIds(ids);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ACTIVE, isActive);
        this.update(query, op);
        return query.asList();
    }

    public boolean subCustodianHasEquipmentAssigned(String subCustodianId, String customerId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ME_ASSET_CUSTOMER_REF_ID).equal(customerId);
        query.field(IS_ACCOUNTABLE).equal(true);
        query.field(ACTIVE).equal(true);
        query.field(SUB_CUSTODIAN_REF_ID).equal(subCustodianId);

        return query.count() > 0;
    }

    public void updateMedicalEquipmentAssetLoanRef(String equipmentItemId, MedicalEquipmentAssetLoanRef loanRef) {
        Query<Asset> query = getQuery();
        query.field(ID_FIELD).equal(new ObjectId(equipmentItemId));

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(ME_ASSET_LOAN_REF, loanRef);

        findOneAndUpdate(query, op);
    }

    public void updateCustodianRefs(CustodianRef custodianRef) {
        updateRefs(CUSTODIAN_REF, custodianRef);
        updateRefs(SUB_CUSTODIAN_REF, custodianRef);
    }

    public void removeCustodianRefs(CustodianRef custodianRef) {
        deleteRefs(CUSTODIAN_REF, custodianRef);
        deleteRefs(SUB_CUSTODIAN_REF, custodianRef);
    }

    public int updateItemRefs(ItemRef itemRef) {
        return updateRefs(ITEM_REF, itemRef);
    }

    public void setCustodianForMedicalEquipmentByCustomerId(String customerId, CustodianRef custodianRef) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ME_ASSET_CUSTOMER_REF_ID).equal(customerId);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(CUSTODIAN_REF, custodianRef);
        update(query, op);
    }

    public List<Asset> getAssignableEquipmentByCustomerId(String customerId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ME_ASSET_CUSTOMER_REF_ID).equal(customerId);
        query.or(query.field(SUB_CUSTODIAN_REF_ID).doesNotExist(), query.field(SUB_CUSTODIAN_REF_ID).equal(""));
        query.field(ACTIVE).equal(true);
        query.field(IS_ACCOUNTABLE).equal(true);
        return query.asList();
    }

    public List<Asset> getAssignedEquipmentForSubCustodian(String subCustodianId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(SUB_CUSTODIAN_REF_ID).equal(subCustodianId);
        query.field(ACTIVE).equal(true);
        query.field(IS_ACCOUNTABLE).equal(true);
        return query.asList();
    }

    public void unassignedEquipmentForSubCustodian(String subCustodianId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(SUB_CUSTODIAN_REF_ID).equal(subCustodianId);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.unset(SUB_CUSTODIAN_REF);
        update(query, op);
    }

    public void assignEquipmentForSubCustodian(List<String> ids, String customerId, CustodianRef subCustodianRef) {
        Query<Asset> query = getQueryByIds(ids);
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ME_ASSET_CUSTOMER_REF_ID).equal(customerId);
        query.field(ACTIVE).equal(true);
        query.field(IS_ACCOUNTABLE).equal(true);

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(SUB_CUSTODIAN_REF, subCustodianRef);
        update(query, op);
    }

    public List<Asset> getAvailableEquipment(String managedByOrgId, String customerId) {
        Query<Asset> query = getQuery();
        query.field(ASSET_TYPE).equal(EAssetType.MEDICAL_EQUIPMENT.toString());
        query.field(ORGANIZATION_REF_ID).equal(managedByOrgId);
        if (!StringUtil.isBlankOrNull(customerId)) {
            query.field(ME_ASSET_CUSTOMER_REF_ID).equal(customerId);
        }
        return query.asList();
    }

    public Asset saveGeneralInformation(Asset asset) {
        Query<Asset> query = getQueryForId(asset.getId());

        UpdateOperations<Asset> op = getDatabaseOperation();
        op.set(GENERAL_PATH, asset.medicalEquipmentAsset.generalInformation);

        return findOneAndUpdate(query, op);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(ORGANIZATION_REF, organizationRef);
    }
}
