package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureSummary;

import javax.enterprise.context.Dependent;

@Dependent
public class MaintenanceProcedureSummaryDao extends BaseAssetDao<MaintenanceProcedureSummary> {

    private static final String COLLECTION_NAME = "MaintenanceProcedure";
    private static final boolean ALLOW_DELETE = false;


    public MaintenanceProcedureSummaryDao() {
        super(MaintenanceProcedureSummary.class, COLLECTION_NAME, ALLOW_DELETE);
    }
}
