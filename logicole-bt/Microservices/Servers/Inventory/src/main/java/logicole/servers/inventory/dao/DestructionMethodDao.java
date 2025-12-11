package logicole.servers.inventory.dao;

import logicole.common.datamodels.inventory.DestructionMethod;
import logicole.common.datamodels.inventory.DestructionMethodRef;

import javax.enterprise.context.Dependent;

@Dependent
public class DestructionMethodDao extends BaseInventoryDao<DestructionMethod> {
    
    private static final String COLLECTION_NAME = "DestructionMethod";
    private static final boolean ALLOW_DELETE = false;
    
    public DestructionMethodDao() {
        
        super(DestructionMethod.class, COLLECTION_NAME, DestructionMethodRef.class, ALLOW_DELETE);

    }

}
