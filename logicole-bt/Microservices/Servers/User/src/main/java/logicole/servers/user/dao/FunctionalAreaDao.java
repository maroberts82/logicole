package logicole.servers.user.dao;


import logicole.common.datamodels.user.FunctionalArea;
import logicole.common.datamodels.user.FunctionalAreaRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class FunctionalAreaDao extends BaseUserDao<FunctionalArea> {

    private static final String COLLECTION_NAME = "FunctionalArea";

    public FunctionalAreaDao() {
        super(FunctionalArea.class, COLLECTION_NAME, FunctionalAreaRef.class);
    }

    @Override
    public List<FunctionalArea> findAll() {
        Query<FunctionalArea> query = getQuery();
        query.field("isActive").equal(true);
        query.or(
                query.field("parentRef").doesNotExist(),
                query.field("parentRef.id").doesNotExist()
        );
        query.order("displayName");
        return query.asList();
    }

    public List<FunctionalArea> getFunctionalAreasByNames(List<String> names) {
        Query<FunctionalArea> query = getQuery();
        query.field("displayName").in(names);
        return query.asList();
    }
}
