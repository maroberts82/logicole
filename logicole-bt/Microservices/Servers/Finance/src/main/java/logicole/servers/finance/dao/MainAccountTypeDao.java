package logicole.servers.finance.dao;

import logicole.common.datamodels.finance.referencedata.MainAccountType;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MainAccountTypeDao extends BaseFinanceDao<MainAccountType> {

    private static final String COLLECTION_NAME = "MainAccountType";

    public MainAccountTypeDao() {
        super(MainAccountType.class, COLLECTION_NAME);
    }

    public MainAccountType findByCode(String mainAccountTypeCode) {
        Query<MainAccountType> query = getQuery();

        query.field("code").equal(mainAccountTypeCode);

        List<MainAccountType> results = query.asList();

        MainAccountType retVal = null;
        if (!results.isEmpty()) {
            retVal = results.get(0);
        }
        return retVal;
    }

    public List<MainAccountType> findByDuration(List<Integer> durations) {
        Query<MainAccountType> query = getQuery();

        query.field("duration").hasAnyOf(durations);

        List<MainAccountType> list = query.asList();
        return list;
    }

    public MainAccountType getMainAccountTypeByCode(String code)throws ApplicationException {
        Query<MainAccountType> query = getQuery();
        query.field("code").equal(code);
        MainAccountType retVal = null;

        List<? extends MainAccountType> list = query.asList();

        if(list == null || list.size()> 1){
            throw  new ApplicationException("No rows or too many rows");
        }
        retVal = list.get(0);
        return retVal;

    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        updateRefs("managedByNodeRef", organizationRef);
    }
}
