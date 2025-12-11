package logicole.servers.assemblage.dao;
import com.mongodb.client.model.InsertOneModel;
import com.mongodb.client.model.WriteModel;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.List;

@Dependent
public class AuthoritativeAssemblageProductStagingDao extends BaseAssemblageDao<AuthoritativeAssemblageProduct>{

    private static final String COLLECTION_NAME = "AuthoritativeAssemblageProductStaging";

    public AuthoritativeAssemblageProductStagingDao() {  super(AuthoritativeAssemblageProduct.class, COLLECTION_NAME); }

    public int addAuthoritativeAssemblageProductsToStage(List<AuthoritativeAssemblageProduct> items) {
        List<WriteModel<AuthoritativeAssemblageProduct>> writes = new ArrayList<>();
        for (AuthoritativeAssemblageProduct item : items) {
            writes.add(new InsertOneModel<>(item));
        }
        return this.bulkUpdate(writes);
    }

    public void deleteByAuthoritativeAssemblageId(String authoritativeAssemblageId) {
        Query<AuthoritativeAssemblageProduct> query = getQuery();
        query.field("authoritativeAssemblageRef.id").equal(authoritativeAssemblageId);
        forceDeleteMany(query.getFilter());
    }

    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsInStageByIdIn(String authoritativeAssemblageId) {
        Query<AuthoritativeAssemblageProduct> query = this.getQuery();
        query.field("authoritativeAssemblageRef.id").equal(authoritativeAssemblageId);
        return query.asList();
    }

}
