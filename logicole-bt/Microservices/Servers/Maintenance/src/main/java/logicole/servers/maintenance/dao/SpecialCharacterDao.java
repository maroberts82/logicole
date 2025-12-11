package logicole.servers.maintenance.dao;

import logicole.common.datamodels.maintenance.procedure.SpecialCharacter;

import javax.enterprise.context.Dependent;

@Dependent
public class SpecialCharacterDao extends BaseMaintenanceDao<SpecialCharacter> {

    private static final String COLLECTION_NAME = "SpecialCharacter";
    private static final boolean ALLOW_DELETE = true;


    public SpecialCharacterDao() {
        super(SpecialCharacter.class, COLLECTION_NAME, ALLOW_DELETE);
    }

}
