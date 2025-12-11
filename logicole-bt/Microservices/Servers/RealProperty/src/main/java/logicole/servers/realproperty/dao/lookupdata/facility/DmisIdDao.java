package logicole.servers.realproperty.dao.lookupdata.facility;

import com.mongodb.client.result.DeleteResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisId;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisIdRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class DmisIdDao extends BaseLookUpDataDao<DmisId> {

    private static final String COLLECTION_NAME = "DmisId";
    private static final boolean ALLOW_DELETE = true;
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public DmisIdDao() {
        super(DmisId.class, COLLECTION_NAME, DmisIdRef.class, ALLOW_DELETE);
    }

    public DmisId findByCode(String code) {

        Query<DmisId> query = getQuery();
        query.field("dmisId").equal(code);
        return query.get();
    }

    public DeleteResult deleteDmisIdRecords(List<String> dmisIdList) {

            Query<DmisId> query = getQuery();
            query.field("dmisId").hasNoneOf(dmisIdList);
            return forceDeleteMany(query.getFilter());

    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
