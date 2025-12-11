package logicole.servers.system.business;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.system.AuthoritativeSource;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.system.dao.AuthoritativeSourceDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class AuthoritativeSourceManager extends BaseManager {

    @Inject
    private AuthoritativeSourceDao authoritativeSourceDao;

    public List<AuthoritativeSource> getAllAuthoritativeSources() {
        return authoritativeSourceDao.findAll();
    }

    public List<AuthoritativeSourceRef> getAllAuthoritativeSourceRefs() {
        return authoritativeSourceDao.findAll().stream().map(AuthoritativeSource::getRef).collect(Collectors.toList());
    }

    public AuthoritativeSource getAuthoritativeSourceById(String id) {
        return authoritativeSourceDao.findById(id);
    }

    public AuthoritativeSourceRef getAuthoritativeSourceRefById(String id) {
        AuthoritativeSource authoritativeSource = getAuthoritativeSourceById(id);
        return (authoritativeSource != null ? authoritativeSource.getRef() : null);
    }

    public AuthoritativeSource getAuthoritativeSourceByCode(String code) {
        return authoritativeSourceDao.findByCode(code);
    }

    public AuthoritativeSourceRef getAuthoritativeSourceRefByCode(String code) {
        AuthoritativeSource authoritativeSource = getAuthoritativeSourceByCode(code);
        return (authoritativeSource != null ? authoritativeSource.getRef() : null);
    }

    public AuthoritativeSource updateAuthoritativeSourceName(String id, String name) {
        AuthoritativeSource authoritativeSource = authoritativeSourceDao.findById(id);
        if (authoritativeSource != null) {
            authoritativeSource.name = name;
            authoritativeSourceDao.update(authoritativeSource);
        }
        return authoritativeSource;
    }

    public AuthoritativeSource addDataCategoryToAuthoritativeSource(String id, String dataCategory) {
        AuthoritativeSource authoritativeSource = authoritativeSourceDao.findById(id);
        if (authoritativeSource != null) {
            boolean categoryAlreadyExists = false;
            for (String dataCat : authoritativeSource.dataCategories) {
                if (dataCat.trim().equalsIgnoreCase(dataCategory.trim())) {
                    categoryAlreadyExists = true;
                    break;
                }
            }
            if (!categoryAlreadyExists) {
                authoritativeSource.dataCategories.add(dataCategory);
                authoritativeSourceDao.update(authoritativeSource);
            }
        }
        return authoritativeSource;
    }

    public AuthoritativeSource removeDataCategoryFromAuthoritativeSource(String id, String dataCategory) {
        AuthoritativeSource authoritativeSource = authoritativeSourceDao.findById(id);
        if (authoritativeSource != null) {
            String categoryToRemove = null;
            for (String dataCat : authoritativeSource.dataCategories) {
                if (dataCat.trim().equalsIgnoreCase(dataCategory.trim())) {
                    categoryToRemove = dataCat;
                    break;
                }
            }
            if (categoryToRemove != null) {
                authoritativeSource.dataCategories.remove(categoryToRemove);
                authoritativeSourceDao.update(authoritativeSource);
            }
        }
        return authoritativeSource;
    }

    public AuthoritativeSource updateAuthoritativeSourceScopeNodeRefs(String id, List<OrganizationRef> scopeNodeRefs) {
        // Does a full update/replacement of scopeNodeRefs
        AuthoritativeSource authoritativeSource = authoritativeSourceDao.findById(id);
        if (authoritativeSource != null) {
            authoritativeSource.scopeNodeRefs = scopeNodeRefs;
            authoritativeSourceDao.update(authoritativeSource);
        }
        return authoritativeSource;
    }

    public void deleteAuthoritativeSource(String id) {
        AuthoritativeSource authoritativeSource = authoritativeSourceDao.findById(id);
        if (authoritativeSource != null) {
            authoritativeSourceDao.delete(authoritativeSource);
        }
    }

    public AuthoritativeSource updateAuthoritativeSource(AuthoritativeSource authoritativeSource) {
        return authoritativeSourceDao.update(authoritativeSource);
    }

    public void loadAuthoritativeSource(AuthoritativeSource authoritativeSource) {
        AuthoritativeSource persistedAuthSource = authoritativeSourceDao.findById(authoritativeSource.getId());
        if (persistedAuthSource == null) {
            authoritativeSourceDao.insert(authoritativeSource, false);
        } else {
            updateAuthoritativeSource(authoritativeSource);
        }
    }

}
