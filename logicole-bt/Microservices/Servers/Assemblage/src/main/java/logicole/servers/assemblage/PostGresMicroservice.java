package logicole.servers.assemblage;

import logicole.apis.assemblage.IPostGresMicroserviceApi;
import logicole.common.datamodels.assemblage.postgres.NsnProductDetail;
import logicole.common.datamodels.assemblage.postgres.PostGresProduct;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.assemblage.business.PostGresManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class PostGresMicroservice extends Microservice implements IPostGresMicroserviceApi {

    @Inject
    private PostGresManager postGresManager;

    public PostGresMicroservice() { super("PostGres"); }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = postGresManager;
    }

    @Override
    public PostGresProduct getProductData(String itemIdentifier) {
        return postGresManager.getProductData(itemIdentifier);
    }

    @Override
    public SearchResult<NsnProductDetail> getAssemblageProductData(String nsn) {
        return postGresManager.getAssemblageProductData(nsn);
    }
}