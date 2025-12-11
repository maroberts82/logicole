import {ApiService} from '../../../services/api.service';
import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService, NotificationService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {Attachment, LcNodeTree, Organization, OrganizationRef, ScopeQuery, StandardStructureCodeRef} from '@lc-app-models';
import {LoaderService} from '../../../services/loader.service';
import {Observable} from 'rxjs';
import {OrganizationTypeReference} from '@lc-app-models';
import {ServiceProviderRef} from '../../../models/service-provider-ref.model';
import {ArchiveOrganization} from '../../utilities/transaction-history/models/archive-models/archive-organization.model';
import {Consumer} from '../../../models/consumer.model';
import {MarketInfo} from '../../../models/marketinfo.model';
import {NodeImportStatus} from '../../../models/node-import-status.model';

@Injectable()
export class OrganizationApiService extends ApiService {

  private serviceName: String = 'Organization API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              private notificationService: NotificationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ORG_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getStandardStructureTypes(): Observable<Array<string>> {
    return this.get('getStandardStructureTypes');
  }

  public getStandardStructureCodeNode(type: string, code: string): Observable<StandardStructureCodeRef> {
    return this.get('getStandardStructureCodeNode?type=' + type + '&code=' + code);
  }

  public findOrg(orgToFind: string): Observable<Array<Organization>> {
      return this.get(`findOrganizationsByIdentifier?searchString=${orgToFind}`);
  }

  public getOrganizationAncestryTreeById(organizationId: string, includeSiblings: boolean): Observable<LcNodeTree<Organization>> {
    return this.get(`getOrganizationAncestryTreeById?organizationId=${organizationId}&includeSiblings=${includeSiblings}`);
  }


  public getOrganizationTreeById(organizationId: string): Observable<LcNodeTree<Organization>> {
    return this.get(`getOrganizationTreeById?organizationId=${organizationId}`);
  }

  public getOrganizationDetails(organizationId: string): Observable<LcNodeTree<Organization>> {
    return this.get('getOrganization?organizationId=' + organizationId);
  }

  public getOrganization(organizationId: string): Observable<Organization> {
    return this.get('getOrganization?organizationId=' + organizationId);
  }


  public getOrganizationTypes(): Observable<OrganizationTypeReference[]> {
    return this.get('getOrganizationTypes');
  }

  public getServiceProviders(): Observable<ServiceProviderRef[]> {
    return this.get('getServiceProvidersAsRef');
  }

  public saveOrgServiceProviders(org: Organization): Observable<Organization> {
    return this.post('saveOrgServiceProviders', org);
  }

  public saveOrganization(org: Organization): Observable<Organization> {
    return this.post('saveOrganization', org);
  }

  public removeOrganization(org: Organization): Observable<void> {
    return this.get(`deleteOrganization?organizationId=${org.id}`);
  }

  public refreshOrganizationTree(): Observable<boolean> {
    return this.get('refreshOrganizationTree');
  }

  public reSyncOrganizationAncestry() {
    this.get('reSyncOrganizationAncestry').subscribe((response: any) => {
    });
  }

  public reSyncOrganizationChildren() {
    this.get('reSyncOrganizationChildren').subscribe((response: any) => {
    });
  }


  public createNewOrganization(org: Organization): Observable<Organization> {
    return this.post(`createOrganization`, org);
  }

  public getOrganizationTypesBelow(organizationId: string, realPropertyOrganization: boolean): Observable<Array<OrganizationTypeReference>> {
    return this.get(`getOrganizationTypesBelow?organizationId=${organizationId}&realPropertyTypes=${realPropertyOrganization}`);
  }

  public getAllNonRootOrganizationTypes(): Observable<Array<OrganizationTypeReference>> {
    return this.get(`getAllNonRootOrganizationTypes`);
  }

  public getOrganizationTypesReduced(): Observable<Array<OrganizationTypeReference>> {
    return this.get(`getOrganizationTypesReduced`);
  }

  public getScopedOrganizationTree(startingOrgId: String): Observable<LcNodeTree<Organization>> {
    return this.get('getScopedOrganizationTree?startingOrgId=' + startingOrgId);
  }

  public getOrganizationsInScope(scopeQuery: ScopeQuery): Observable<Array<Organization>> {
    return this.post('getOrganizationsInScope', scopeQuery);
  }

  public getOrganizationTreeChildren(parentId: string): Observable<Array<LcNodeTree<Organization>>> {
    return this.get(`getOrganizationTreeChildren?parentId=${parentId}`);
  }

  public getAllowedChildOrgTypes(organizationId: String): Observable<OrganizationTypeReference[]> {
    return this.get('getAllowedChildOrgTypes?organizationId=' + organizationId);
  }

  public getOrganizationRefsByIdList(idList: Array<string>): Observable<Array<OrganizationRef>> {
    return this.post('getOrganizationRefsByIdList', idList);
  }

  public getDescendantOrganizationRefs(organizationId: string): Observable<Array<OrganizationRef>> {
    return this.get(`getDescendantOrganizationRefs?organizationId=${organizationId}`);
}
  public isDoDOrganization(organizationId: string): Observable<boolean> {
    return this.get(`isDoDOrganization?organizationId=${organizationId}`);
  }

  public getArchiveOrganizations(): Observable<Array<ArchiveOrganization>> {
    return this.get(`getArchiveOrganizations`);
  }

  public getCurrentUserScopedOrganizationRefs(): Observable<Array<OrganizationRef>> {
    return this.get(`getCurrentUserScopedOrganizationRefs`);
  }

  public addOrganizationConsumer(organizationId: string, consumer: Consumer): Observable<Organization> {
    return this.post(`addOrganizationConsumer?organizationId=${organizationId}`, consumer);
  }

  public addUpdateOrganizationMarketInfo(organizationId: string, marketInfo: MarketInfo): Observable<Organization> {
    return this.post(`addUpdateOrganizationMarketInfo?organizationId=${organizationId}`, marketInfo);
  }

  public importNodeFile(importFile: Attachment): Observable<NodeImportStatus> {
    return this.post('importNodeFile', importFile);
  }

  public saveOrganizationMiscDetails(id: string, newStationId: string): Observable<Organization> {
    return this.get(`saveOrganizationMiscDetails?id=${id}&newStationId=${newStationId}`);
  }
}
