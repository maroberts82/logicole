package logicole.servers.user;

import logicole.apis.user.IPermissionMicroserviceApi;
import logicole.common.datamodels.featureflag.FeatureFlagRef;
import logicole.common.datamodels.user.Element;
import logicole.common.datamodels.user.Endpoint;
import logicole.common.datamodels.user.Permission;
import logicole.common.datamodels.user.BiReport;

import logicole.common.datamodels.user.State;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.user.business.EndpointManager;
import logicole.servers.user.business.PermissionManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class PermissionMicroservice extends Microservice implements IPermissionMicroserviceApi {

    @Inject
    private PermissionManager permissionManager;
    @Inject
    private EndpointManager endpointManager;

    public PermissionMicroservice() {
        super("User Permission");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = permissionManager;
    }


    // Permissions
    public List<Permission> getFullPermissions() {
        return permissionManager.getFullPermissions();
    }

    public Permission getPermissionById(@QueryParam("id") String id) {
        return permissionManager.getPermissionById(id);
    }

    public Permission createPermission(Permission permission) {
        return permissionManager.createPermission(permission);
    }

    public Permission savePermissionEndpoints(Permission permission) throws ObjectNotFoundException {
        return permissionManager.savePermissionEndpoints(permission);
    }

    public Permission savePermissionStates(Permission permission) throws ObjectNotFoundException {
        return permissionManager.savePermissionStates(permission);
    }

    public Permission savePermissionElements(Permission permission) throws ObjectNotFoundException {
        return permissionManager.savePermissionElements(permission);
    }

    public Permission savePermissionReports(Permission permission) throws ObjectNotFoundException {
        return permissionManager.savePermissionReports(permission);
    }

    public Permission savePermission(Permission permission) throws ObjectNotFoundException {
        return permissionManager.savePermission(permission);
    }

    public List<String> getPermissionNamesByElement(String elementName) {
        return permissionManager.getPermissionNamesByElement(elementName);
    }

    public List<String> getPermissionNamesByEndpoint(String endpointName) {
        return permissionManager.getPermissionNamesByEndpoint(endpointName);
    }

    public List<String> getPermissionNamesByState(@QueryParam("stateName") String stateName) {
        return permissionManager.getPermissionNamesByState(stateName);
    }

    public List<String> getPermissionNamesByReport(@QueryParam("reportName") String reportName) {
        return permissionManager.getPermissionNamesByReport(reportName);
    }

    // Elements
    public List<Element> getAllElements() {
        return permissionManager.getAllElements();
    }

    public Boolean doesElementExistByName(String elementName) {
        return permissionManager.doesElementExistByName(elementName);
    }

    public Element saveElement(Element element) {
        return permissionManager.saveElement(element);
    }

    public Element createElement(Element element) {
        return permissionManager.createElement(element);
    }

    public Boolean deleteElement(@NotNull @QueryParam("id") String id) {
        return permissionManager.deleteElement(id);
    }

 
    // Endpoints
    public List<Endpoint> getAllEndpoints() {
        return endpointManager.getAllEndpoints();
    }

    public List<Endpoint> getAllEndpointsNotCached() {
        return endpointManager.getAllEndpointsNotCached();
    }

    public Boolean doesEndpointExistByBusinessMethod(String businessMethod) {
        return endpointManager.doesEndpointExistByBusinessMethod(businessMethod);
    }

    public Endpoint createEndpoint(Endpoint endpoint) {
        return endpointManager.createEndpoint(endpoint);
    }

    public Endpoint saveEndpoint(Endpoint endpoint) {
        return endpointManager.saveEndpoint(endpoint);
    }

    public Boolean deleteEndpoint(@NotNull @QueryParam("id") String id) {
        return endpointManager.deleteEndpoint(id);
    }

    // States
    public List<State> getAllStates() {
        return permissionManager.getAllStates();
    }

    public Boolean doesStateExistByName(@QueryParam("stateName") String stateName) {
        return permissionManager.doesStateExistByName(stateName);
    }

    public State saveState(State state) {
        return permissionManager.saveState(state);
    }

    public Boolean deleteState(@NotNull @QueryParam("id") String id) {
        return permissionManager.deleteState(id);
    }

    public State createState(State state) {
        return permissionManager.createState(state);
    }

    // Reports
    @Override
    public List<BiReport> getAllReports() {
        return permissionManager.getAllReports();
    }

    @Override
    public Boolean doesReportExistByName(String reportName) {
        return permissionManager.doesReportExistByName(reportName);
    }

    @Override
    public BiReport saveReport(BiReport report) {
        return permissionManager.saveReport(report);
    }

    @Override
    public BiReport createReport(BiReport report) {
        return permissionManager.createReport(report);
    }

    @Override
    public Boolean deleteReport(@NotNull @QueryParam("id") String id) {
        return permissionManager.deleteReport(id);
    }

    @Override
    public List<BiReport> getReportsForFeatureFlag(String featureFlagId) {
        return permissionManager.getReportsForFeatureFlag(featureFlagId);
    }

    @Override
    public List<BiReport> getReportsByReportId(String reportId) {
        return permissionManager.getReportsByReportId(reportId);
    }

    /**/

    public Permission getPermission(String permissionId) {
        return permissionManager.getPermission(permissionId);
    }

    @Override
    public List<Permission> getPermissionsForState(String id) {
        return permissionManager.getPermissionsForState(id);
    }

    @Override
    public List<Permission> getPermissionsForElement(String id) {
        return permissionManager.getPermissionsForElement(id);
    }

    @Override
    public List<Permission> getPermissionsForEndpoint(String id) {
        return permissionManager.getPermissionsForEndpoint(id);
    }

    @Override
    public List<Permission> getPermissionsForReport(String id) {
        return permissionManager.getPermissionsForReport(id);
    }

    @Override
    public Boolean deletePermission(@NotNull @QueryParam("id") String id) {
        return permissionManager.deletePermission(id);
    }

    @Override
    public BiReport addReportFeatureFlag(BiReport report) {
        return permissionManager.addReportFeatureFlag(report);
    }

    @Override
    public BiReport removeReportFeatureFlag(BiReport report) {
        return permissionManager.removeReportFeatureFlag(report);
    }

    @Override
    public void removeReportFeatureFlags(FeatureFlagRef featureFlagRef) {
        permissionManager.removeReportFeatureFlags(featureFlagRef);
    }

    @Override
    public void updateReportFeatureFlags(FeatureFlagRef featureFlagRef) {
        permissionManager.updateReportFeatureFlags(featureFlagRef);
    }
}

