package logicole.servers.system.dao;

import logicole.common.datamodels.general.customizabletype.CustomizableType;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CustomizableTypeDao extends BaseSystemDao<CustomizableType> {

    private static final String COLLECTION_NAME = "CustomizableType";
    private static final boolean ALLOW_DELETE = true;

    public CustomizableTypeDao() {
        super(CustomizableType.class, COLLECTION_NAME, ALLOW_DELETE);
    }

    @Override
    public List<CustomizableType> findAll() {
        Query<CustomizableType> query = getQuery();
        query.order(Sort.ascending("displayName"));
        return query.asList();
    }

}
