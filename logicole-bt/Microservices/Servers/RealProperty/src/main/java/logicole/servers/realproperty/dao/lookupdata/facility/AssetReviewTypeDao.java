package logicole.servers.realproperty.dao.lookupdata.facility;

import logicole.common.datamodels.realproperty.lookupdata.facility.AssetReviewType;
import logicole.common.servers.persistence.query.Query;
import logicole.servers.realproperty.dao.BaseRealPropertyDao;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AssetReviewTypeDao extends BaseRealPropertyDao<AssetReviewType> {

    private static final String COLLECTION_NAME = "AssetReviewType";
    private static final String IS_DELETED = "_isDeleted";

    public AssetReviewTypeDao() {
        super(AssetReviewType.class, COLLECTION_NAME);
    }

    @Override
    public List<AssetReviewType> findAll() {
        Query<AssetReviewType> query = getQuery();
        query.or(
                query.field(IS_DELETED).doesNotExist(),
                query.field(IS_DELETED).equal(false));
        return query.asList();
    }

    @Override
    public AssetReviewType findById(String id) {
        Query<AssetReviewType> query = getQuery();
        query.field("_id").equal(id);
        query.or(
                query.field(IS_DELETED).doesNotExist(),
                query.field(IS_DELETED).equal(false));
        return query.get();
    }

    public AssetReviewType findByCode(String code) {
        Query<AssetReviewType> query = getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public AssetReviewType findByCodeIgnoreCase(String code) {
        Query<AssetReviewType> query = getQuery();
        query.field("code").equalIgnoreCase(code);
        return query.get();
    }

    public AssetReviewType findByDescription(String description) {
        Query<AssetReviewType> query = getQuery();
        query.field("title").equalIgnoreCase(description);
        return query.get();
    }
}