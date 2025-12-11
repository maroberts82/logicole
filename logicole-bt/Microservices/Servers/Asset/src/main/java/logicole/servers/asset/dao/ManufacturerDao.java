package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.classification.Manufacturer;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;

@Dependent
public class ManufacturerDao extends BaseAssetDao<Manufacturer> {

    private static final String COLLECTION_NAME = "Manufacturer";
    private static final boolean ALLOW_DELETE = false;

    private static final String ACTIVE = "isActive";
    private static final String CAGE_CODE = "cageCode";
    private static final String CURRENT_MANUFACTURER_ID = "currentManufacturerRef.id";
    private static final String CURRENT_MANUFACTURER_REF = "currentManufacturerRef";
    private static final String DUNS_CODE = "dunsCode";
    private static final String DUNS_PLUS_4 = "dunsPlus4";
    private static final String MANUFACTURER_CODE = "manufacturerCode";
    private static final String ID = "_id";
    private static final String NAME = "manufacturerName";
    private static final String PREVIOUS_MANUFACTURER_ID = "previousManufacturerRef.id";
    private static final String PREVIOUS_MANUFACTURER_REF = "previousManufacturerRef";
    private static final String MANAGED_BY_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_ID = MANAGED_BY_REF + ".id";
    private static final String UPDATED_DATE_TIME = "updatedDateTime";
    private static final String UPDATED_BY = "updatedBy";

    public ManufacturerDao() {  super(Manufacturer.class, COLLECTION_NAME, ManufacturerRef.class, ALLOW_DELETE); }

    public Manufacturer getManufacturerByManufacturerCode(String manufacturerCode) {
        Query<Manufacturer> query = getQuery();
        query.field(MANUFACTURER_CODE).equal(manufacturerCode);
        return query.get();
    }

    public long getManufacturerCountByManufacturerCode(String manufacturerCode) {
        Query<Manufacturer> query = getQuery();
        query.field(MANUFACTURER_CODE).equal(manufacturerCode);
        return query.count();
    }

    public Manufacturer getManufacturerByCageCode(String cageCode) {
        Query<Manufacturer> query = getQuery();
        query.field(CAGE_CODE).equal(cageCode);
        return query.get();
    }

    public long getManufacturerCountByCageCode(String cageCode) {
        Query<Manufacturer> query = getQuery();
        query.field(CAGE_CODE).equal(cageCode);
        return query.count();
    }

    public Manufacturer getManufacturerByDunsCode(String dunsCode) {
        Query<Manufacturer> query = getQuery();
        if (dunsCode.length() == 9)
        {
            query.field(DUNS_CODE).equal(dunsCode);
        } else {
            query.field(DUNS_CODE).equal(dunsCode.substring(0, 9));
            query.field(DUNS_PLUS_4).equal(dunsCode.substring(9, 13));
        }
        return query.get();
    }

    public long getManufacturerCountByDunsCode(String dunsCode) {
        Query<Manufacturer> query = getQuery();
        if (dunsCode.length() == 9)
        {
            query.field(DUNS_CODE).equal(dunsCode);
        } else {
            query.field(DUNS_CODE).equal(dunsCode.substring(0, 9));
            query.field(DUNS_PLUS_4).equal(dunsCode.substring(9, 13));
        }
        return query.count();
    }

    public Manufacturer getManufacturerByNames(String manufacturerName, String id) {
        Query<Manufacturer> query = getQuery();
        query.field(NAME).equalIgnoreCase(manufacturerName);
        if (!StringUtil.isEmptyOrNull(id)) {
            query.field(ID).equal(new ObjectId(id));
        }
        query.field(ACTIVE).equal(true);
        return query.get();
    }

    public Manufacturer getManufacturerByNameCodeAndOrg(String name, String code, String organizationId) {
        Query<Manufacturer> query = getQuery();
        query.field(NAME).equalIgnoreCase(name);
        query.field(MANUFACTURER_CODE).equalIgnoreCase(code);
        query.field(MANAGED_BY_NODE_ID).equalIgnoreCase(organizationId);
        query.field(ACTIVE).equal(true);
        return query.get();
    }

    public Manufacturer getManufacturerByCageCodeAndOrg(String cageCode, String organizationId) {
        Query<Manufacturer> query = getQuery();
        query.field(CAGE_CODE).equalIgnoreCase(cageCode);
        query.field(MANAGED_BY_NODE_ID).equalIgnoreCase(organizationId);
        query.field(ACTIVE).equal(true);
        return query.get();
    }

    public Manufacturer getManufacturerByDunsCodeAndOrg(String dunsCode, String organizationId) {
        Query<Manufacturer> query = getQuery();
        query.field(DUNS_CODE).equalIgnoreCase(dunsCode);
        query.field(MANAGED_BY_NODE_ID).equalIgnoreCase(organizationId);
        query.field(ACTIVE).equal(true);
        return query.get();
    }

    public long getManufacturerCountByNames(String manufacturerName, String id) {
        Query<Manufacturer> query = getQuery();
        query.field(NAME).equal(manufacturerName);
        if (!StringUtil.isEmptyOrNull(id)) {
            query.field(ID).equal(new ObjectId(id));
        }
        query.field(ACTIVE).equal(true);
        return query.count();
    }

    public List<Manufacturer> getManufacturersByOrgIds(List<String> organizationIds) {
        Query<Manufacturer> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).hasAnyOf(organizationIds);
        query.field(ACTIVE).equal(true);
        query.order(Sort.ascending(NAME));
        return query.asList();
    }

    public List<Manufacturer> getAllManufacturersByPreviousMfr(String id) {
        Query<Manufacturer> query = getQuery();
        query.field(PREVIOUS_MANUFACTURER_ID).equal(id);
        return query.asList();
    }

    public List<Manufacturer> getAllManufacturersByCurrentMfr(String id) {
        Query<Manufacturer> query = getQuery();
        query.field(CURRENT_MANUFACTURER_ID).equal(id);
        return query.asList();
    }

    public List<Manufacturer> getManufacturersBySiteId(String organizationId) {
        Query<Manufacturer> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).equal(organizationId);
        return query.asList();
    }

    public List<Manufacturer> getManufacturersExcludingCurrentRecord(String manufacturerId, String organizationId) {
        Query<Manufacturer> query = getQuery();
        query.field(ID).notEqual(new ObjectId(manufacturerId));
        query.and(
                query.field(ID).notEqual(new ObjectId(manufacturerId)),
                query.field(MANAGED_BY_NODE_ID).equal(organizationId)
        );
        query.order(Sort.ascending(NAME));
        return query.asList();
    }

    public List<Manufacturer> getAllManufacturersAtAgency(String organizationId) {
        Query<Manufacturer> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).equal(organizationId);
        query.order(Sort.ascending(NAME));
        return query.asList();
    }

    public Integer updatePreviousManufacturerRef(ManufacturerRef manufacturerRef) {
        Query<Manufacturer> query = getQuery();
        query.field(PREVIOUS_MANUFACTURER_ID).equal(manufacturerRef.getId());
        UpdateOperations<Manufacturer> op = getDatabaseOperation();
        op.set(PREVIOUS_MANUFACTURER_REF, manufacturerRef);
        return this.update(query, op);

    }

    public Integer updateCurrentManufacturerRef(ManufacturerRef manufacturerRef) {
        Query<Manufacturer> query = getQuery();
        query.field(CURRENT_MANUFACTURER_ID).equal(manufacturerRef.getId());
        UpdateOperations<Manufacturer> op = getDatabaseOperation();
        op.set(CURRENT_MANUFACTURER_REF, manufacturerRef);
        return this.update(query, op);
    }

    public Manufacturer updateManagedByNodeRefInManufacturer(String manufacturerId, OrganizationRef organizationRef) {
        Query<Manufacturer> query = getQuery();
        query.field(ID).equal(new ObjectId(manufacturerId));

        UpdateOperations<Manufacturer> op = getDatabaseOperation();
        op.set(MANAGED_BY_NODE_ID, organizationRef);

        this.update(query, op);
        return this.findById(manufacturerId);
    }

    public Manufacturer setManufacturerIsActive(String id, boolean isActive, String name) {
        UpdateOperations<Manufacturer> op = getDatabaseOperation();
        op.set(ACTIVE, isActive);
        op.set(UPDATED_DATE_TIME, new Date());
        op.set(UPDATED_BY, name);
        return findOneAndUpdate(id, op);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_REF, organizationRef);
    }
}
