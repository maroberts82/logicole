import {Observable, of} from 'rxjs';
import {LcNodeTree, Organization, OrganizationRef, OrganizationTypeReference, ScopeQuery, StandardStructureCodeRef} from '@lc-app-models';
import {Injectable} from '@angular/core';
import {TreeNode} from '@circlon/angular-tree-component';
import {Consumer} from '../../../models/consumer.model';
import {ConsumerScope} from '../../../models/consumer-scope.model';
import {ProviderRef} from '../../../models/provider-ref.model';

@Injectable()
export class OrganizationServiceMock {

  private selectedOrganization = new Organization();

  public selectedConsumer: Consumer = {scope: ConsumerScope.AT_NODE, providerRef: new ProviderRef(), pointerNodeRef: null};


  public getSelectedOrganization(): Organization {
    this.selectedOrganization.consumers = [];
    return this.selectedOrganization;
  }

  public setSelectedOrganization(value: Organization) {
    this.selectedOrganization = value;
  }


  public verifyInfoForm(org: Organization): boolean {

    return true;
  }

  public verifyStandardStructureForm(org: Organization): boolean {

    return true;
  }

  public saveOrganization(org: Organization): Observable<Organization> {

    return of(null);
  }

  public removeOrganization(organization: Organization) {
    return false;
  }

  public verifyOrganizationRemoval(organization: Organization) {
    return true;
  }

  public findOrg() {
  }

  public getStandardStructureCodeNode(type: string, code: string): Observable<StandardStructureCodeRef> {
    return of(null);
  }

  public getOrganizationTreeById(organizationId: string): Observable<LcNodeTree<Organization>> {
    return of(null);
  }

  public getOrganizationDetails(organizationId: string): Observable<LcNodeTree<Organization>> {
    return of(null);
  }

  public refreshOrganizationTree(): Observable<LcNodeTree<Organization>> {
    return of(null);
  }

  public reSyncOrganizationTree() {

  }

  public getAllOrganizationTypes(): Observable<OrganizationTypeReference[]> {
    return of(new Array<OrganizationTypeReference>());
  }

  public getAllNonRootOrganizationTypes(): Observable<OrganizationTypeReference[]> {
    return of([new OrganizationTypeReference]);
  }

  public getOrganizationTypesReduced(): Observable<OrganizationTypeReference[]> {
    return of(null);
  }

  public getScopedOrganizationTree(startingOrgId: String): Observable<LcNodeTree<Organization>> {
    return of(null);
  }

  public getOrganizationsInScope(scopeQuery: ScopeQuery): Observable<Array<Organization>> {
    return of([]);
  }

  public getOrganizationAncestryTreeById(id: string, includeSiblings: boolean) {
    return of(null);
  }

  public getOrganizationRefsByIdList(idList: Array<string>): Observable<Array<OrganizationRef>> {
    return of([]);
  }

  public getTreeById(id: string) {
    return of(null);
  }

  public getOrganizationChildren(node: TreeNode) {
    return of(null);
  }

  public getOrganizationTreeChildren(node: TreeNode) {
    return of(null);
  }

  public getDescendantOrganizationRefs(orgId: string) {
    return of();
  }

  public getArchiveOrganizations() {
    return of([]);
  }

  public getCurrentUserScopedOrganizationRefs() {
    return of([]);
  }

}


