package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.maintenance.procedure.ItemRecipient;
import logicole.common.servers.persistence.query.Query;
import java.util.List;
import javax.enterprise.context.Dependent;


@Dependent
public class ItemRecipientDao extends BaseAssetDao<ItemRecipient> {

    private static final String COLLECTION_NAME = "ItemRecipient";
    private static final boolean ALLOW_DELETE = false;
    
    public ItemRecipientDao() {  super(ItemRecipient.class, COLLECTION_NAME, ALLOW_DELETE); }

    public List<ItemRecipient> findAll() {
        Query<ItemRecipient> query = getQuery();
        return query.asList();
    }
}
