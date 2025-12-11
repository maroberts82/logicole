package logicole.servers.realproperty.dao;

import logicole.common.datamodels.realproperty.RealPropertyConfig;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;

@Dependent
public class RealPropertyConfigDao extends BaseRealPropertyDao<RealPropertyConfig> {
    private static final String COLLECTION_NAME = "RealPropertyConfig";

    public RealPropertyConfigDao() {
        super(RealPropertyConfig.class, COLLECTION_NAME);
    }

    public RealPropertyConfig getMaxUploadSize() {
        Query<RealPropertyConfig> query = this.getQuery();
        query.field("property").equal("maxFileUploadSizeInBytes");
        return query.get();
    }

    public RealPropertyConfig getMaxFacilityAttachmentSize() {
        Query<RealPropertyConfig> query = this.getQuery();
        query.field("property").equal("maxFacilityAttachmentSizeInBytes");
        return query.get();
    }

    public RealPropertyConfig getDocumentTypes() {
        Query<RealPropertyConfig> query = this.getQuery();
        query.field("property").equal("documentType");
        return query.get();
     }

}
