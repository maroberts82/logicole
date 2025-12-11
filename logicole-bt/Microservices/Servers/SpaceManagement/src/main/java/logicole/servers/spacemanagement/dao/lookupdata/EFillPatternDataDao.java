package logicole.servers.spacemanagement.dao.lookupdata;

import logicole.common.datamodels.space.lookupdata.EFillPatternData;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;

import javax.enterprise.context.Dependent;

@Dependent
public class EFillPatternDataDao extends BaseSpaceDao<EFillPatternData> {

    private static final String COLLECTION_NAME = "EFillPatternData";

    public EFillPatternDataDao() {
        super(EFillPatternData.class, COLLECTION_NAME);
    }

}
