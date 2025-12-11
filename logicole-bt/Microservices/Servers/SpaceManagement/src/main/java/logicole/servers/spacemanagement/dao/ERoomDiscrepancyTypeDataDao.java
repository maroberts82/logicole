package logicole.servers.spacemanagement.dao;

import logicole.common.datamodels.space.ERoomDiscrepancyTypeData;

import javax.enterprise.context.Dependent;

@Dependent
public class ERoomDiscrepancyTypeDataDao extends BaseSpaceDao<ERoomDiscrepancyTypeData> {

    private static final String COLLECTION_NAME = "ERoomDiscrepancyTypeRefData";

    public ERoomDiscrepancyTypeDataDao() {
        super(ERoomDiscrepancyTypeData.class, COLLECTION_NAME);
    }

}
