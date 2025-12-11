package logicole.servers.filemanager.dao;

import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.servers.persistence.query.Query;
import org.apache.commons.collections.CollectionUtils;


import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;

@Dependent
public class FileManagerFileDao extends BaseFileManagerDao<FileManager> {

    private static final String COLLECTION_NAME = "FileManager";

    public FileManagerFileDao() {
        super(FileManager.class, COLLECTION_NAME);
    }

    public List<FileManager> getFileManagerData() {
        return super.findAll();
    }

    public List<FileManager> findByHash(Integer hash) {
        Query<FileManager> query = getQuery();
        query.field("fileHash").equal(hash);

        return query.asList();
    }

    public List<FileManager> findByUploadedFileName(String filePath) {
        Query<FileManager> query = getQuery();
        query.field("filePath").equal(filePath);

        return query.asList();
    }

    public List<FileManager> findByUploadedFilePath(String filePath) {
        Query<FileManager> query = getQuery();
        query.field("filePath").regexMatch(filePath);
        return query.asList();
    }

    public List<FileManager> findFilesByNodeDateUser(String nodeId, Date startDate, Date endDate, List<String> userProfileIds) {
        Query<FileManager> query = getQuery();
        query.field("nodeId").equalIgnoreCase(nodeId);
        query.field("uploadDateTime").greaterThanOrEq(startDate);
        if (endDate != null) {
            query.field("uploadDateTime").lessThanOrEqual(endDate);
        } else {
            query.field("uploadDateTime").lessThanOrEqual(new Date());
        }
        if (CollectionUtils.isNotEmpty(userProfileIds)) {
            query.field("uploadedBy").in(userProfileIds);
        }
        return query.asList();
    }
}
