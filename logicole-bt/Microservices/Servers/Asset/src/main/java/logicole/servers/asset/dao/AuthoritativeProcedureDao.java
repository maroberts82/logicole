package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.maintenance.procedure.AuthoritativeProcedure;

import javax.enterprise.context.Dependent;

@Dependent
public class AuthoritativeProcedureDao extends BaseAssetDao<AuthoritativeProcedure> {

    private static final String COLLECTION_NAME = "AuthoritativeProcedure";
    private static final boolean ALLOW_DELETE = false;

    public AuthoritativeProcedureDao() {
        super(AuthoritativeProcedure.class, COLLECTION_NAME, ALLOW_DELETE);
    }
    
}
