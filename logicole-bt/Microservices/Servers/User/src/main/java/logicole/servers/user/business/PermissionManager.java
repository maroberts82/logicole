package logicole.servers.user.business;

import logicole.common.cache.EndpointCache;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.user.Element;
import logicole.common.datamodels.user.Endpoint;
import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.State;
import logicole.common.datamodels.user.BiReport;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.user.dao.ElementDao;
import logicole.servers.user.dao.EndpointDao;
import logicole.servers.user.dao.PermissionDao;
import logicole.servers.user.dao.StateDao;
import logicole.servers.user.dao.BiReportDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class PermissionManager extends BaseManager {

    @Inject
    private PermissionDao permissionDao;
    @Inject
    private ElementDao elementDao;
    @Inject
    private StateDao stateDao;
    @Inject
    private EndpointDao endpointDao;
    @Inject
    private BiReportDao biReportDao;
    @Inject
    private EndpointCache endpointCache;

    private static final String PERMISSION_ID_NOT_FOUND = "Permission id %s not found";

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  permissionDao;
    }

    // Permissions
    public List<Permission> getFullPermissions() {
        return permissionDao.findAll();
    }

    public Permission getPermissionById(@NotNull String id) {
        return permissionDao.findById(id);
    }

    public Permission createPermission(Permission permission) {
        permission.updatedDate = (new Date());
        permission.updatedBy = getFullName();
        return permissionDao.insert(permission);
    }

    public Permission savePermissionEndpoints(Permission permission) throws ObjectNotFoundException {
        Permission persistedPermission = permissionDao.findById(permission.getId());

        if (persistedPermission == null) {
            throw new ObjectNotFoundException(String.format(PERMISSION_ID_NOT_FOUND, permission.getId()));
        }

        persistedPermission.endpointRefs = permission.endpointRefs;
        persistedPermission.updatedDate = new Date();
        persistedPermission.updatedBy = getFullName();
        permissionDao.update(persistedPermission);

        return persistedPermission;
    }

    public Permission savePermissionStates(Permission permission) throws ObjectNotFoundException {
        Permission persistedPermission = permissionDao.findById(permission.getId());

        if (persistedPermission == null) {
            throw new ObjectNotFoundException(String.format(PERMISSION_ID_NOT_FOUND, permission.getId()));
        }

        persistedPermission.stateRefs = permission.stateRefs;
        persistedPermission.updatedDate = new Date();
        persistedPermission.updatedBy = getFullName();

        permissionDao.update(persistedPermission);

        return persistedPermission;
    }

    public Permission savePermissionElements(Permission permission) throws ObjectNotFoundException {
        Permission persistedPermission = permissionDao.findById(permission.getId());

        if (persistedPermission == null) {
            throw new ObjectNotFoundException(String.format(PERMISSION_ID_NOT_FOUND, permission.getId()));
        }

        persistedPermission.elementRefs = permission.elementRefs;
        persistedPermission.updatedDate = new Date();
        persistedPermission.updatedBy = getFullName();

        permissionDao.update(persistedPermission);

        return persistedPermission;
    }

    public Permission savePermissionReports(Permission permission) throws ObjectNotFoundException {
        Permission persistedPermission = permissionDao.findById(permission.getId());

        if (persistedPermission == null) {
            throw new ObjectNotFoundException(String.format(PERMISSION_ID_NOT_FOUND, permission.getId()));
        }

        persistedPermission.reportRefs = permission.reportRefs;
        persistedPermission.updatedDate = new Date();
        persistedPermission.updatedBy = getFullName();
        permissionDao.update(persistedPermission);

        return persistedPermission;
    }

    public Permission savePermission(Permission permission) throws ObjectNotFoundException {
        Permission persistedPermission = permissionDao.findById(permission.getId());
        if (persistedPermission == null) {
            throw new ObjectNotFoundException(String.format(PERMISSION_ID_NOT_FOUND, permission.getId()));
        }
        persistedPermission.description = permission.description;
        persistedPermission.name = permission.name;
        persistedPermission.functionalArea = permission.functionalArea;
        persistedPermission.updatedDate = new Date();
        persistedPermission.updatedBy = getFullName();

        return permissionDao.update(persistedPermission);
    }

    public Boolean deletePermission(String id) {
        Permission permission = permissionDao.findById(id);
        if (permission != null) {
            permissionDao.delete(permission);
        }
        return true;
    }

    public List<String> getPermissionNamesByElement(@NotNull String elementName) {
        List<Element> elements = elementDao.findByName(elementName);
        List<String> permissionNames = new ArrayList<>();

        if (elements != null && !elements.isEmpty()) {
            Element element = elements.get(0);
            List<Permission> permissions = permissionDao.findByElementId(element.getId());
            for (Permission permission : permissions) {
                permissionNames.add(permission.name);
            }
        }

        return permissionNames;
    }

    public List<String> getPermissionNamesByEndpoint(@NotNull String endpointName) {
        List<Endpoint> endpoints = endpointDao.findByName(endpointName);
        List<String> permNames = new ArrayList<>();

        if (endpoints != null && !endpoints.isEmpty()) {
            Endpoint endpoint = endpoints.get(0);
            List<Permission> permissions = permissionDao.findByEndpointId(endpoint.getId());
            for (Permission permission : permissions) {
                permNames.add(permission.name);
            }
        }

        return permNames;
    }

    public List<String> getPermissionNamesByState(@NotNull String stateName) {
        List<State> states = stateDao.findByName(stateName);
        List<String> permNames = new ArrayList<>();

        if (states != null && !states.isEmpty()) {
            State state = states.get(0);
            List<Permission> permissions = permissionDao.findByStateId(state.getId());
            for (Permission permission : permissions) {
                permNames.add(permission.name);
            }
        }

        return permNames;
    }

    public List<String> getPermissionNamesByReport(@NotNull String reportName) {
        List<BiReport> reports = biReportDao.findByName(reportName);
        List<String> permNames = new ArrayList<>();

        if (reports != null && !reports.isEmpty()) {
            BiReport report = reports.get(0);
            List<Permission> permissions = permissionDao.findByReportId(report.getId());
            for (Permission permission : permissions) {
                permNames.add(permission.name);
            }
        }

        return permNames;
    }

    // Elements
    public List<Element> getAllElements() {
        return elementDao.findAll();
    }

    public Boolean doesElementExistByName(@NotNull String elementName) {
        List<Element> elements = elementDao.findByName(elementName);
        return !(elements == null || elements.isEmpty());
    }

    public Element saveElement(Element element) {
        Element updatedElementDo = null;
        Element persistedElement = elementDao.findById(element.getId());

        if (persistedElement != null) {
            persistedElement.name = element.name;
            persistedElement.functionalArea = element.functionalArea;
            updatedElementDo = elementDao.update(persistedElement);
        }
        return updatedElementDo;
    }

    public Element createElement(Element element) {
        return elementDao.insert(element);
    }

    public Boolean deleteElement(String id) {

        Element element = elementDao.findById(id);
        if (element != null) {
            elementDao.delete(element);
        }
        return true;
    }

    // Endpoints
    public List<Endpoint> getAllEndpoints() {
        return endpointDao.findAll();
    }

    public List<Endpoint> getAllEndpointsNotCached() {
        return endpointDao.findAll();
    }

    public Boolean doesEndpointExistByBusinessMethod(@NotNull String businessMethod) {
        List<Endpoint> endpoints = endpointDao.findByName(businessMethod);

        return !(endpoints == null || endpoints.isEmpty());
    }

    public Endpoint createEndpoint(Endpoint endpoint) {
        endpointDao.insert(endpoint);

        List<? extends Endpoint> persistedEndpoints = endpointDao.findByName(endpoint.businessMethod);
        Endpoint persistedEndpoint = persistedEndpoints.get(0);
        return persistedEndpoint;
    }

    public Endpoint saveEndpoint(Endpoint endpoint) {
        Endpoint updatedEndpoint = null;
        Endpoint persistedEndpoint = endpointDao.findById(endpoint.getId());

        if (persistedEndpoint != null) {
            persistedEndpoint.businessMethod = endpoint.businessMethod;
            persistedEndpoint.logMessage = endpoint.logMessage;
            persistedEndpoint.userMessage = endpoint.userMessage;
            updatedEndpoint = endpointDao.update(persistedEndpoint);
        }

        return updatedEndpoint;
    }

    public Boolean deleteEndpoint(String id) {

        Endpoint endpoint = endpointDao.findById(id);
        if (endpoint != null) {
            endpointDao.delete(endpoint);
        }
        return true;
    }


    // States
    public List<State> getAllStates() {
        return stateDao.findAll();
    }

    public Boolean doesStateExistByName(@NotNull String stateName) {
        List<State> states = stateDao.findByName(stateName);

        return !(states == null || states.isEmpty());
    }


    public State saveState(State state) {
        State updatedState = null;
        State persistedState = stateDao.findById(state.getId());

        if (persistedState != null) {
            persistedState.name = state.name;
            persistedState.functionalArea = state.functionalArea;
            updatedState = stateDao.update(persistedState);
        }

        return updatedState;
    }

    public Boolean deleteState(String id) {
        stateDao.deleteById(id);
        return true;
    }

    public State createState(State state) {
        return stateDao.insert(state);
    }

    // Reports
    public List<BiReport> getAllReports() {
        return biReportDao.findAll();
    }

    public Boolean doesReportExistByName(@NotNull String reportName) {
        List<BiReport> reports = biReportDao.findByName(reportName);
        return !(reports == null || reports.isEmpty());
    }

    public BiReport saveReport(BiReport report) {
        BiReport updatedReportDo = null;
        BiReport persistedReport = biReportDao.findById(report.getId());

        if (persistedReport != null) {
            persistedReport.name = report.name;
            persistedReport.cuid = report.cuid;
            persistedReport.functionalArea = report.functionalArea;
            persistedReport.featureFlagRef = report.featureFlagRef;
            updatedReportDo = biReportDao.update(persistedReport);
        }
        return updatedReportDo;
    }

    public BiReport createReport(BiReport report) {
        return biReportDao.insert(report);
    }

    public Boolean deleteReport(String id) {
        BiReport report = biReportDao.findById(id);
        if (report != null) {
            biReportDao.delete(report);
        }
        return true;
    }

    public List<BiReport> getReportsForFeatureFlag(String featureFlagId) {
        return biReportDao.getFeatureFlaggedReports(featureFlagId);
    }

    public List<BiReport> getReportsByReportId(String reportId){
        List<BiReport> reportList = new ArrayList<>();

        BiReport report = biReportDao.findById(reportId);
        reportList.add(report);

        return reportList;
    }

    /**/

    public Permission getPermission(String permissionId) {
        return permissionDao.findById(permissionId);
    }

    public List<Permission> getPermissionsForState(String id) {
        return permissionDao.findByStateId(id);
    }

    public List<Permission> getPermissionsForElement(String id) {
        return permissionDao.findByElementId(id);
    }

    public List<Permission> getPermissionsForEndpoint(String id) {
        return permissionDao.findByEndpointId(id);
    }

    public List<Permission> getPermissionsForReport(String id) {
        return permissionDao.findByReportId(id);
    }

    public String getFullName() {
        return getCurrentUser().fullName;
    }

    public BiReport addReportFeatureFlag(BiReport report) {
        return this.biReportDao.update(report);
    }

    public BiReport removeReportFeatureFlag(BiReport report) {
        biReportDao.removeReportFeatureFlag(report.getId());
        return biReportDao.findById(report.getId());
    }

    public void removeReportFeatureFlags(FeatureFlagRef featureFlagRef) {
        this.biReportDao.removeReportFeatureFlags(featureFlagRef.id);
    }

    public void updateReportFeatureFlags(FeatureFlagRef featureFlagRef) {
        this.biReportDao.updateReportFeatureFlag(featureFlagRef);
    }
}
