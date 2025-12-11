package logicole.servers.slep.dao;

import java.util.Date;
import java.util.List;

import javax.enterprise.context.Dependent;

import org.bson.Document;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepUserProfile;
import logicole.common.servers.persistence.query.Query;

@Dependent
public class UserProfileDao  extends BaseSlepDao<SlepUserProfile, String> {

	private static final String COLLECTION_NAME = "SlepUserProfile";
	
	private static final String APP_USER_ID_PATH = "appUserProfileRef.id";
	

	public UserProfileDao() {
		super(SlepUserProfile.class, COLLECTION_NAME);
	}

	public SlepUserProfile getUserProfileByAppUserProfileId(String appUserProfileId) {
		Query<SlepUserProfile> query = getQuery();
		return query.get(new Document(APP_USER_ID_PATH, appUserProfileId));
	}

	public List<SlepUserProfile> getUsersWithFilter(APIFetchListFilter filter) {
		Query<SlepUserProfile> query = getQuery();
		return DaoUtil.getEntityListWithFilter(filter, query);
	}

	public List<SlepUserProfile> getUsersByAppUserProfileIds(List<String> appUserProfileIds) {
		Query<SlepUserProfile> query = getQuery();
		query.field(APP_USER_ID_PATH).in(appUserProfileIds);
		
		return query.asList();
	}

	public SlepUserProfile updateUser(SlepUserProfile user) {
		user.updatedDate = new Date();
		user.updatedBy = getCurrentUserFullName();
		
		return save(user);
	}
	
	public boolean isDodaacAssigned(String dodaacId) {
        Query<SlepUserProfile> query = getQuery();
        query.filter("slepDodaacRefs.dodaacId", dodaacId);
        
        return query.count() > 0;
    }
}
