package logicole.servers.spacemanagement.dao.lookupdata;

import logicole.common.datamodels.space.lookupdata.EPhoneClassData;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class EPhoneClassDataDao extends BaseSpaceDao<EPhoneClassData> {

    private static final String COLLECTION_NAME = "EPhoneClassData";

    public EPhoneClassDataDao() {
        super(EPhoneClassData.class, COLLECTION_NAME);
    }

}
