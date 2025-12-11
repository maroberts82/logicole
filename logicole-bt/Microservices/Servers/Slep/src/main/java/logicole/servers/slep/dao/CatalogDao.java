package logicole.servers.slep.dao;

import java.util.ArrayList;
import java.util.List;

import javax.enterprise.context.Dependent;

import logicole.common.datamodels.slep.APIFetchListFilter;
import logicole.common.datamodels.slep.SlepCatalog;
import logicole.common.datamodels.slep.SlepCatalogRef;
import logicole.common.datamodels.slep.SlepNsnStatus;
import logicole.common.servers.persistence.query.Query;

@Dependent
public class CatalogDao extends BaseSlepDao<SlepCatalog, String> {

	private static final String COLLECTION_NAME = "SlepCatalog";
	private static final String NSN_PATH = "nsn";
	
    public CatalogDao() {
        super(SlepCatalog.class, COLLECTION_NAME, SlepCatalogRef.class, true);
    }
    
    public List<SlepCatalog> getCatalogs(APIFetchListFilter filter) {
		Query<SlepCatalog> query = getQuery();
		
		if (filter==null) {
			return findAll();
		}
		
		return DaoUtil.getEntityListWithFilter(filter, query);
	}

	public SlepCatalog getCatalogByNsn(String nsn) {
		Query<SlepCatalog> query = getQuery();
		query.filter(NSN_PATH, nsn);

		return query.get();
	}
	
	public List<SlepCatalog> getCatalogsByNsns(List<String> nsns) {
		Query<SlepCatalog> query = getQuery();
		query.field(NSN_PATH).in(nsns);
		
		query.project("_id", false);
		
		query.project(NSN_PATH, true);
		query.project("unitOfIssueCode", true);
		query.project("unitOfIssueQty", true);
		
		return query.asList();
	}

	public List<SlepCatalogRef> getSlepNsns() {
		Query<SlepCatalog> query = getQuery();
		query.field("nsnStatus").notEqual(SlepNsnStatus.INACTIVE);

		query.project("_id", true);
		query.project(NSN_PATH, true);
		query.project("nomenclature", true);

		query.order(NSN_PATH);

		List<SlepCatalog> catalogList = query.asList();
		List<SlepCatalogRef> refList = null;
		if ( catalogList!= null ) {
			refList = new ArrayList<>();
			for(SlepCatalog item : catalogList)
				refList.add((SlepCatalogRef)item.getRef());
		}
		return refList;

	}
	public List<SlepCatalogRef> getAddableSlepNsns() {
		Query<SlepCatalog> query = getQuery();
		query.field("nsnStatus").equal(SlepNsnStatus.ACTIVE);

		query.project("_id", true);
		query.project(NSN_PATH, true);
		query.project("nomenclature", true);

		query.order(NSN_PATH);

		List<SlepCatalog> catalogList = query.asList();
		List<SlepCatalogRef> refList = null;
		if ( catalogList!= null ) {
			refList = new ArrayList<>();
			for(SlepCatalog item : catalogList)
				refList.add((SlepCatalogRef)item.getRef());
		}
		return refList;

	}

	public SlepCatalogRef getCatalogRefByNsn(String nsn) {
		SlepCatalog slepCatalog = getCatalogByNsn(nsn);
		if ( slepCatalog != null ) {
			return (SlepCatalogRef)slepCatalog.getRef();
		}
		else
			return null;
	}
}

