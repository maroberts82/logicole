package logicole.servers.communications.dao;

import logicole.common.datamodels.communications.ImageData.ImageData;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@Dependent
public class ImageDataCommunicationsDao extends BaseCommunicationsDao<ImageData> {
    private static final String COLLECTION_NAME = "ImageData";

    @Inject
    private DateUtil dateUtil;

    public ImageDataCommunicationsDao() {
        super(ImageData.class, COLLECTION_NAME);
    }

    public ImageData getImageDataById(String id) {
        return findById(id);
    }

    public ImageData getImageDataByResponseUuid(String responseUuid) {
        Query<ImageData> query = getQuery();
        query.field("responseUuid").equal(responseUuid);

        return query.get();
    }

    public List<ImageData> getImageDataList(Date startDate,
                                            Date endDate,
                                            String type,
                                            String subtype,
                                            List<String> nodes) {
        Query<ImageData> query = this.getQuery();

        query.and(
                query.field("type").exists(),
                query.field("subtype").exists()
        );

        if (Objects.nonNull(startDate) && Objects.nonNull(endDate)) {
            query.and(
                    query.field("_metadata.createdDate").greaterThanOrEq(startDate),
                    query.field("_metadata.createdDate").lessThan(endDate)
            );
        } else {
            if (startDate != null) {
                query.field("_metadata.createdDate").greaterThanOrEq(startDate);
            }
            if (endDate != null) {
                query.field("_metadata.createdDate").lessThan(endDate);
            }
        }
        if (!StringUtil.isEmptyOrNull(type)) {
            query.field("type").equal(type);
        }
        if (!StringUtil.isEmptyOrNull(subtype)) {
            query.field("subtype").equal(subtype);
        }
        if (Objects.nonNull(nodes) && !nodes.isEmpty()) {
            query.field("nodeId").hasAnyOf(nodes);
        }

        return query.asList();
    }
}
