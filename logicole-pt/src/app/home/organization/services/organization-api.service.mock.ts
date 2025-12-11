import {Injectable} from '@angular/core';
import {LcNodeTree, Organization, OrganizationTypeReference, ScopeQuery, ServiceProvider} from '@lc-app-models';
import {Observable, of} from 'rxjs';
import {ServiceProviderRef} from '../../../models/service-provider-ref.model';

@Injectable()
export class OrganizationApiServiceMock {

    private organization: Organization = new Organization();
    private provider: ServiceProvider = new ServiceProvider();

    constructor() {
        this.provider.id = 'id';
        this.provider.name = 'name';
        this.organization.serviceProviderRefs = [];
    }

    public getStandardStructureTypes(): Observable<Array<string>> {
        return of(['type']);
    }

    public getStandardStructureCodeNode(type: string, code: string) {
        return of([]);
    }

    public findOrg(orgToFind: string) {
        return of([this.organization]);
    }

    public getFullOrganizationTree() {
        return of([]);
    }

    public getOrganizationAncestryTreeById(organizationId: string) {
        return of([]);
    }

    public getPublicOrganizationTreeById(organizationId: string) {
        return of([]);
    }

  public getOrganizationTreeById(organizationId: string) {
        return of([]);
    }

    public getOrganizationDetails(organizationId: string) {
        return of(this.organization);
    }

    public getOrganizationTypes(): Observable<Organization[]> {
        return of([this.organization]);
    }

    public getServiceProviders(): Observable<ServiceProviderRef[]> {
        return of([]);
    }

    public saveOrgServiceProviders(org: Organization) {
        return of(this.organization);
    }

    public saveOrganization(org: Organization) {
        return of(this.organization);
    }

    public removeOrganization(org: Organization) {
        return of(this.organization);
    }

    public refreshOrganizationTree() {
        return of(true);
    }

    public insertOrganization(org: Organization) {
        return of(this.organization);
    }

    public getAllOrganizationTypes() {
        return of([new OrganizationTypeReference]);
    }

    public getAllNonRootOrganizationTypes(): Observable<Array<OrganizationTypeReference>> {
        return of([new OrganizationTypeReference]);
    }

    public getOrganizationTypesReduced() {
        return of([new OrganizationTypeReference]);
    }

    public getScopedOrganizationTree(startingOrgId: String): Observable<LcNodeTree<Organization>> {
      return of();
    }

    public getOrganizationsInScope(scopeQuery: ScopeQuery): Observable<Array<Organization>> {
        return of([this.organization]);
    }

  public saveOrganizationMiscDetails(id: string, newStationId: string): Observable<Organization> {
    return of(this.organization);
  }

}
