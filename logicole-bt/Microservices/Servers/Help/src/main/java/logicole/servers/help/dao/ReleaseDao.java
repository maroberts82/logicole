package logicole.servers.help.dao;

import logicole.common.datamodels.help.Release;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.common.servers.persistence.query.Query;
import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class ReleaseDao extends BaseMongoDao<Release> {

    private static final String DBNAME = "dmlesHelp";
    private static final String COLLECTION_NAME = "Release";

    public ReleaseDao() {
        super(Release.class, DBNAME, COLLECTION_NAME);
    }

    public List<Release> getReleaseList() {
        Query<Release> query = getQuery();
        return query.asList();
    }

    public List<Release> updateReleaseList(List<Release> releaseList) {
        for (Release release : releaseList) {
            if (release.index < 0) {
                this.delete(release, true);
            }
            else {
                save(release);
            }
        }
        return getReleaseList();
    }

    public void forceDeleteAllReleases() {
        boolean temp = this.allowDelete;
        this.allowDelete = true;
        Query<Release> query = getQuery();
        super.forceDeleteMany(query.getFilter());
        this.allowDelete = temp;
    }

}
