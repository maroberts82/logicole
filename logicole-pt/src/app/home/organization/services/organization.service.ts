import {Injectable} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {OrganizationApiService} from './organization-api.service';
import {Attachment, LcNodeTree, Organization, OrganizationRef, OrganizationTypeReference, ScopeQuery, StandardStructureCodeRef} from '@lc-app-models';
import {Observable} from 'rxjs';
import {TreeNode} from '@circlon/angular-tree-component';
import {OrganizationTreeStructure} from '../../../models/organization-tree-structure.model';
import {OrganizationTreeStructureApiService} from './organization-tree-structure-api.service';
import {LcSelectInputModel} from '../../../common-components/form-inputs/lc-select-input/lc-select-input.model';
import {Consumer} from '../../../models/consumer.model';
import {MarketInfo} from '../../../models/marketinfo.model';
import {NodeImportStatus} from '../../../models/node-import-status.model';

@Injectable()
export class OrganizationService {

  private _currentUserOrganizationId: string;
  public selectedOrganization: Organization;
  public isInfoSectionEditEnabled: boolean = true;
  public isInfoSectionEditable: boolean = false;
  public isStandardCodeSectionEditable: boolean = false;
  public isCreateOrgNodeAllowed: boolean = true;
  public orgToFind: string;
  public orgsFound: Array<Organization> = new Array<Organization>();
  public searchingOrgs: boolean = false;
  public orgToFindRequired: boolean;
  public findSubmitted: boolean;
  public orgTypeSelections: Array<LcSelectInputModel> = new Array<LcSelectInputModel>();

  public allowDevLogiColeEditing: boolean = true;

  public viewOnlyTree: boolean = true;

  public addingConsumer: boolean = false;

  public selectedConsumer: Consumer = null;

  public set currentUserOrganizationId(orgId: string) {
    this._currentUserOrganizationId = orgId;
  }

  public get currentUserOrganizationId() {
    return this._currentUserOrganizationId;
  }

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private organizationApiService: OrganizationApiService,
              private organizationTreeStructureApiService: OrganizationTreeStructureApiService) {
  }

  public getSelectedOrganization(): Organization {
    return this.selectedOrganization;
  }

  public setSelectedOrganization(value: Organization) {
    value.hasConsumers = this.selectedOrganizationHasConsumers(value);
    this.selectedOrganization = value;
  }

  private selectedOrganizationHasConsumers(value: Organization): boolean {
   return value && value.consumers && value.consumers.length > 0;
  }

  public removeConsumer(consumer: Consumer): Observable<Organization> {
    const index = this.selectedOrganization.consumers.findIndex(c => c.providerRef.name === consumer.providerRef.name);
    this.selectedOrganization.consumers.splice(index, 1);
    return this.saveOrganization(this.selectedOrganization);
  }


  public refreshSelectedOrganization() {
    this.organizationApiService.getOrganizationDetails(this.selectedOrganization.id).subscribe((org) => {
      this.selectedOrganization = org.data;
    });
  }

  public verifyInfoForm(org: Organization): boolean {
    let complete = true;

    if (complete && (org.name === null || org.name === undefined || org.name === '')) {
      this.notificationService.errorMsg('The organizational name is required.', 'Organization failed validation');
      complete = false;
    }
    if (complete && (org.organizationTypeRef.name === null || org.organizationTypeRef.name === undefined || org.organizationTypeRef.name === '')) {
      this.notificationService.errorMsg('The organizational type is required.', 'Organization failed validation');
      complete = false;
    }
    if (complete && (org.organizationTypeRef.name === 'Customer' || org.organizationTypeRef.name === 'Department' || org.organizationTypeRef.name === 'Site')) {
      if (org.organizationIdentifier === null || org.organizationIdentifier === undefined || org.organizationIdentifier === '') {
        this.notificationService.errorMsg('The organizational Label is required for Site, Department, and Customer nodes.', 'Organization failed validation');
        complete = false;
      }
    }

    return complete;
  }

  public verifyStandardStructureForm(org: Organization): boolean {
    let complete = true;
    let entry = false;

    if (org.standardStructureCode !== null && org.standardStructureCode !== undefined && org.standardStructureCode.trim().length > 0) {
      entry = true;
    }

    if (entry) {
      if (complete && (org.standardStructureCodeRef.type === null || org.standardStructureCodeRef.type === undefined)) {
        this.notificationService.errorMsg('Standard Type is required if a Standard Code is given.', 'Standard Code failed validation');
        complete = false;
      }
      if (complete && (org.standardStructureCodeRef.nomenclature === null || org.standardStructureCodeRef.nomenclature === undefined)) {
        this.notificationService.errorMsg('Standard Nomenclature is required if a Standard Code is given.', 'Standard Code failed validation');
        complete = false;
      }
    }

    return complete;
  }

  public saveOrganization(org: Organization): Observable<Organization> {
    if (!this.verifyInfoForm(org)) {
      return;
    }
    if (!this.verifyStandardStructureForm(org)) {
      return;
    }
    org.organizationIdentifier = org.organizationIdentifier.toUpperCase();

    return this.organizationApiService.saveOrganization(org);
  }

  public createNewOrganization(org: Organization): Observable<Organization> {
    org.organizationIdentifier = org.organizationIdentifier.toUpperCase();
    return this.organizationApiService.createNewOrganization(org);
  }

  public removeOrganization(organization: Organization) {
    if (!this.verifyOrganizationRemoval(organization)) {
      return null;
    }
    return this.organizationApiService.removeOrganization(organization);
  }

  public verifyOrganizationRemoval(organization: Organization): boolean {
    if (!organization) {
      this.notificationService.errorMsg('Organization not found', 'Organization cannot be removed');
      return false;
    } else if (organization.childIds && organization.childIds.length > 0) {
      this.notificationService.errorMsg('An organization with children cannot be removed.', 'Organization cannot be removed');
      return false;
    }
    return true;
  }

  public findOrg() {
    this.orgsFound = new Array<Organization>();
    this.orgToFindRequired = false;

    if (null == this.orgToFind || this.orgToFind.length < 3) {
      this.notificationService.errorMsg('At least 3 characters is needed to find an organization.', 'Find an organization error');
      this.orgToFindRequired = true;
    } else {
      this.searchingOrgs = true;
      this.organizationApiService.findOrg(this.orgToFind).subscribe((data) => {
        this.findSubmitted = true;
        this.searchingOrgs = false;
        this.orgsFound = data;
      }, error1 => {
        this.searchingOrgs = false;
        this.logger.error(`Error finding organizations: ${JSON.stringify(error1)}`);
      });
    }
  }

  public getStandardStructureCodeNode(type: string, code: string): Observable<StandardStructureCodeRef> {
    return this.organizationApiService.getStandardStructureCodeNode(type, code);
  }

  public getOrganizationTreeById(organizationId: string): Observable<LcNodeTree<Organization>> {
    return this.organizationApiService.getOrganizationTreeById(organizationId);
  }

  public getOrganizationDetails(organizationId: string): Observable<LcNodeTree<Organization>> {
    return this.organizationApiService.getOrganizationDetails(organizationId);
  }

  public reSyncOrganizationTree() {
    this.organizationApiService.reSyncOrganizationAncestry();
  }

  public reSyncOrganizationChildren() {
    this.organizationApiService.reSyncOrganizationChildren();
  }

  public getAllNonRootOrganizationTypes(): Observable<OrganizationTypeReference[]> {
    return this.organizationApiService.getAllNonRootOrganizationTypes();
  }

  public getOrganizationTypesReduced(): Observable<OrganizationTypeReference[]> {
    return this.organizationApiService.getOrganizationTypesReduced();
  }

  public getScopedOrganizationTree(startingOrgId: String): Observable<LcNodeTree<Organization>> {
    return this.organizationApiService.getScopedOrganizationTree(startingOrgId);
  }

  public getOrganizationsInScope(scopeQuery: ScopeQuery): Observable<Array<Organization>> {
    return this.organizationApiService.getOrganizationsInScope(scopeQuery);
  }

  public getOrganizationAncestryTreeById(id: string, includeSiblings: boolean): Observable<LcNodeTree<Organization>> {
    return this.organizationApiService.getOrganizationAncestryTreeById(id, includeSiblings);
  }

  public getOrganizationRefsByIdList(idList: Array<string>): Observable<Array<OrganizationRef>> {
    return this.organizationApiService.getOrganizationRefsByIdList(idList);
  }

  public getOrganizationTreeChildren(node: TreeNode): Observable<Array<LcNodeTree<Organization>>> {
    return this.organizationApiService.getOrganizationTreeChildren(node.id);
  }

  public getOrganization(organizationId: string): Observable<Organization> {
    return this.organizationApiService.getOrganization(organizationId);

  }

  public getDescendantOrganizationRefs(organizationId: string) {
    return this.organizationApiService.getDescendantOrganizationRefs(organizationId);
  }

  public isDoDOrganization(organizationId: string): Observable<boolean> {
    return this.organizationApiService.isDoDOrganization(organizationId);
  }

  public getOrganizationRefFromOrg(organization: Organization): OrganizationRef {
    const orgRef = new OrganizationRef();
    orgRef.name = organization.name;
    orgRef.ancestry = organization.ancestry;
    orgRef.id = organization.id;
    orgRef.organizationIdentifier = organization.organizationIdentifier;
    return orgRef;
  }

  public getOrganizationTreeStructures(orgId: string): Observable<Array<OrganizationTreeStructure>> {
    return this.organizationTreeStructureApiService.getOrganizationTreeStructures(orgId);
  }

  public getOrganizationTreeStructure(orgTreeStructureId: string): Observable<OrganizationTreeStructure> {
    return this.getOrganizationTreeStructure(orgTreeStructureId);
  }

  public createOrganizationTreeStructure(organizationTreeStructure: OrganizationTreeStructure): Observable<OrganizationTreeStructure> {
    return this.organizationTreeStructureApiService.createOrganizationTreeStructure(organizationTreeStructure);
  }

  public updateOrganizationTreeStructure(organizationTreeStructure: OrganizationTreeStructure): Observable<OrganizationTreeStructure> {
    return this.organizationTreeStructureApiService.updateOrganizationTreeStructure(organizationTreeStructure);
  }

  public deleteOrganizationTreeStructure(orgTreeStructureId: string) {
    return this.organizationTreeStructureApiService.deleteOrganizationTreeStructure(orgTreeStructureId);
  }

  public getArchiveOrganizations() {
    return this.organizationApiService.getArchiveOrganizations();
  }

  public getCurrentUserScopedOrganizationRefs() {
    return this.organizationApiService.getCurrentUserScopedOrganizationRefs();
  }

  public addOrganizationConsumer(organizationId: string, consumer: Consumer) {
    return this.organizationApiService.addOrganizationConsumer(organizationId, consumer);

  }

  public addUpdateOrganizationMarketInfo(organizationId: string, marketInfo: MarketInfo): Observable<Organization> {
    return this.organizationApiService.addUpdateOrganizationMarketInfo(organizationId, marketInfo);
  }

  public importNodeFile(importFile: Attachment): Observable<NodeImportStatus> {
    return this.organizationApiService.importNodeFile(importFile);
  }

}
