package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.EquipmentReportingCode;
import logicole.common.datamodels.assemblage.EquipmentReportingCodeRef;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class EquipmentReportingCodeDao extends BaseAssemblageDao<EquipmentReportingCode> {

    private static final String COLLECTION_NAME = "EquipmentReportingCode";

    private static final String CODE = "code";
    private static final String EQUIPMENT_REPORTING_CODE_ID = "_id";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String TEXT = "text";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";


    public EquipmentReportingCodeDao() {
        super(EquipmentReportingCode.class, COLLECTION_NAME, EquipmentReportingCodeRef.class);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public List<EquipmentReportingCode> getEquipmentReportingCodes() {
        Query<EquipmentReportingCode> query = getQuery();
        query.order(Sort.ascending(CODE));
        return query.asList();
    }

    public List<EquipmentReportingCode> getAllEquipmentReportingCodesInScope(OrganizationRef currentNodeRef) {
        Query<EquipmentReportingCode> query = getQuery();
        List<String> currentNodeAncestorIds = StringUtil.convertCsvToList(currentNodeRef.ancestry, StringUtil.EIncludeEmpty.No);
        if (!currentNodeRef.id.equals(OrganizationConstants.DEV_ORG_ID)
                && !currentNodeRef.id.equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.criteria(MANAGED_BY_NODE_REF_ID).hasAnyOf(currentNodeAncestorIds);
        }
        return query.asList();
    }

    public EquipmentReportingCode getEquipmentReportingCodeByCode(String equipmentReportingCode) {
        Query<EquipmentReportingCode> query = getQuery();
        query.field(CODE).equal(equipmentReportingCode);
        return query.get();
    }
}
