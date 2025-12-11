package logicole.servers.user.dao;

import logicole.common.datamodels.user.FMUserOrganizationConversionResponse;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class FMUserOrganizationConversionResponseDao extends BaseUserDao<FMUserOrganizationConversionResponse>{

    private static final String COLLECTION_NAME = "FMUserOrganizationConversionResponse";

    public FMUserOrganizationConversionResponseDao() {
        super(FMUserOrganizationConversionResponse.class, COLLECTION_NAME, true);
    }

    public boolean userResponseExists(String userId) {
        Query<FMUserOrganizationConversionResponse> query =getQuery();
        query.field("userId").equal(userId);
        return query.count() > 0;
    }



}
