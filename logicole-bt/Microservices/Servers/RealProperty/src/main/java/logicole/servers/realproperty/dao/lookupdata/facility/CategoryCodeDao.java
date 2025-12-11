package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCodeRef;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class CategoryCodeDao extends BaseLookUpDataDao<CategoryCode> {

    private static final String COLLECTION_NAME = "CategoryCode";
    private static final boolean ALLOW_DELETE = true;

    public CategoryCodeDao() {
        super(CategoryCode.class, COLLECTION_NAME, CategoryCodeRef.class, ALLOW_DELETE);
    }

    public CategoryCode findByCodeAndAgency(String code, String serviceAgency) {

        Query<CategoryCode> query = getQuery();
        query.field("code").equal(code);
        query.field("serviceAgencyCode").equal(serviceAgency);

        return query.get();
    }

    public CategoryCode findByCodeAndAgencyIgnoreCase(String code, String serviceAgency) {

        Query<CategoryCode> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        query.field("serviceAgencyCode").equalIgnoreCase(serviceAgency);

        return query.get();
    }
}