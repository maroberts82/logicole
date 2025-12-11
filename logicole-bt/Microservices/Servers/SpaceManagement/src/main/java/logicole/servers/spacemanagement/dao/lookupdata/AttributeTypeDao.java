package logicole.servers.spacemanagement.dao.lookupdata;

import logicole.common.datamodels.space.lookupdata.*;
import logicole.servers.spacemanagement.dao.BaseSpaceDao;
import logicole.common.servers.persistence.query.*;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class AttributeTypeDao extends BaseSpaceDao<AttributeType> {

    private static final String COLLECTION_NAME = "AttributeType";

    public AttributeTypeDao() {
        super(AttributeType.class, COLLECTION_NAME, AttributeTypeRef.class, false);
    }

    public List<AttributeType> findByType(String type) {
        Query<AttributeType> query = getQuery();
        query.field("type").equalIgnoreCase(type);
        return query.asList();
    }

    public List<String> getAttributeTypeList() {
        List<String> attributeTypeList = new ArrayList<>();

        Query<AttributeType> query = getQuery();
        query.order(Sort.ascending("type"));
        List<AttributeType> attributeTypes = query.asList();
        for (AttributeType attributeType : attributeTypes) {
            if (!attributeTypeList.contains(attributeType.type)) {
                attributeTypeList.add(attributeType.type);
            }
        }
        return attributeTypeList;
    }

    public AttributeType findByTypeAndName(String type, String name) {
        Query<AttributeType> query = getQuery();
        query.field("type").equalIgnoreCase(type);
        query.field("name").equalIgnoreCase(name);
        return query.get();
    }
}
