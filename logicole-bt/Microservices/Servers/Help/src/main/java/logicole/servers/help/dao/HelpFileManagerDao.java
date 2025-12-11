package logicole.servers.help.dao;

import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class HelpFileManagerDao extends BaseMongoDao<FileManager> {

    private static final String COLLECTION_NAME = "FileManager";
    private static final String DBNAME = "dmlesFilemanager";
    private static final String ALL_HELP_REGEX1 = "[\\\\|/]help[\\\\|/]";
    private static final String ALL_HELP_REGEX2 = "^help[\\\\|/]";

    public HelpFileManagerDao() {
        super(FileManager.class, DBNAME, COLLECTION_NAME, true);
    }

    public List<FileManager> findAllHelpFileManagers() {
        Query<FileManager> query = getQuery();
        query.field("filePath").regexMatch(ALL_HELP_REGEX1);
        return query.asList();
    }

    public void forceDeleteAllHelpFileManagers() {
        boolean temp = this.allowDelete;
        this.allowDelete = true;

        Query<FileManager> query1 = getQuery();
        query1.field("filePath").regexMatch(ALL_HELP_REGEX1);
        super.forceDeleteMany(query1.getFilter());

        Query<FileManager> query2 = getQuery();
        query2.field("filePath").regexMatch(ALL_HELP_REGEX2);
        super.forceDeleteMany(query2.getFilter());

        this.allowDelete = temp;
    }
}