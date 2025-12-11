package logicole.servers.realproperty.dao.lookupdata;

import logicole.common.datamodels.realproperty.lookupdata.facility.MainAccountCode;

import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseLookUpDataDao;

import javax.enterprise.context.Dependent;

@Dependent
public class MainAccountCodeDao extends BaseLookUpDataDao<MainAccountCode> {

    private static final String COLLECTION_NAME = "MainAccountCode";
    private static final boolean ALLOW_DELETE = true;

    public MainAccountCodeDao() {
        super(MainAccountCode.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    public MainAccountCode findByCodeAndName(String code, String name) {
        Query<MainAccountCode> query = this.getQuery();
        query.field("code").equal(code);

        if (StringUtil.safeEquals(code, "0130")) {
            query.field("description").equalIgnoreCase(name);
        }

        MainAccountCode mainAccountCode = query.get();
        return mainAccountCode;
    }

    public MainAccountCode findByCode(String code) {
        Query<MainAccountCode> query = this.getQuery();
        query.field("code").equal(code);

        if (StringUtil.safeEquals(code, "0130")) {
            query.field("description").equal("Defense Health Program");
        }

        return query.get();
    }

}
