import { Injectable } from '@angular/core';
import {LcNodeTree, Organization, Role} from '@lc-app-models';
import {Constants} from '../models/constants.model';
import {DisplayMode} from '../models/display-mode.enum';
import {Release} from '../models/release.model';
import {HelpUtil} from '../models/help-util';
import {ApiConstants, RouteConstants} from '@lc-constants/*';
import {take} from 'rxjs/operators';
import {ApiService} from '../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService, LoginService, ProfileService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {Observable, of, Subject} from 'rxjs';
import {AssetManager} from '../models/asset-manager';

@Injectable({
  providedIn: 'root'
})
export class HelpCenterInitService extends ApiService {

  private static nextID = 1;
  private serviceName: string = 'HelpCenterInitService';

  public isReady: boolean            = false;
  public standAlone: boolean         = false;
  private roleDataReady: boolean     = false;
  private orgDataReady: boolean      = false;
  private releaseDataReady: boolean  = false;

  public tocMgr: AssetManager;
  public eligibleOrgs: Array<Organization> = [];
  public allRoles: Array<Role> = [];
  public reviewerOrgOptions: Array<Organization> = [];
  public reviewerRoleOptions: Array<Role> = [];
  public reviewerDevPubOptions: Array<any> = [];

  private serviceReadySource: Subject<boolean> = new Subject<boolean>();
  private tocMgrReadySource: Subject<AssetManager> = new Subject<AssetManager>();

  public serviceReady$ = this.serviceReadySource.asObservable();
  public tocMgrReady$ = this.tocMgrReadySource.asObservable();

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {

    super(ApiConstants.HELP_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);

    if (window.location.pathname === (RouteConstants.HOME_ROOT.url + RouteConstants.HELP.url)) {
      this.standAlone = true;
    }

    this.getAllRoles().pipe(take(1)).subscribe((data) => {
      this.setRoleData(data);
    });

    this.getEligibleOrganizations().pipe(take(1)).subscribe((data) => {
      this.setOrgData(data);
    });

    this.getReleaseList().pipe(take(1)).subscribe((releaseList) => {
      this.setReleaseList(releaseList);
    });

    this.setDevPubOptions();

  }

  public notifyReady(): Observable<boolean> {
    if (this.isReady) {
      return of(true);
    }
    return this.serviceReady$;
  }

  public notifyTocReady(): Observable<AssetManager> {
    if (this.tocMgr) {
      return of(this.tocMgr);
    }
    return this.tocMgrReady$;
  }

  public onTocManagerReady(tocAssetMgr: AssetManager) {
    this.tocMgrReadySource.next(tocAssetMgr);
  }

  public getAllRoles(): Observable<Array<Role>> {
    return this.get(`getAllRoles`);
  }

  public getEligibleOrganizations(): Observable<Array<LcNodeTree<Organization>>> {
    return this.get(`getEligibleOrganizations`);
  }

  public getReleaseList(): Observable<Release[]> {
    return this.get(`getReleaseList`);
  }


  private setRoleData(roles: Role[]) {
    const allRoles = (roles) ? roles : [];

    const anyRole = new Role();
    anyRole.id = Constants.ANY_ROLE;
    anyRole.name = Constants.ANY_ROLE_TXT;

    const reviewerRoleOptions = [anyRole];
    reviewerRoleOptions.push.apply(reviewerRoleOptions, allRoles);

    this.allRoles = allRoles;
    this.reviewerRoleOptions = reviewerRoleOptions;
    this.roleDataReady = true;
    this.checkReady();
  }

  private setOrgData(orgNodes: LcNodeTree<Organization>[]) {
    const list = [];
    if (orgNodes) {
      for (let i = 0; i < orgNodes.length; i++) {
        list.push(orgNodes[i].data);
      }
    }

    const anyOrg = new Organization();
    anyOrg.id = Constants.ANY_ORG;
    anyOrg.name = Constants.ANY_ORG_TXT;

    const reviewerOrgOptions = [anyOrg];
    reviewerOrgOptions.push.apply(reviewerOrgOptions, list);

    this.eligibleOrgs = list;
    this.reviewerOrgOptions = reviewerOrgOptions;
    this.orgDataReady = true;
    this.checkReady();
  }

  private setDevPubOptions() {
    const reviewerDevPubOptions = [];
    reviewerDevPubOptions.push({value: DisplayMode.BEST_PUB, text: 'Published View'});
    reviewerDevPubOptions.push({value: DisplayMode.BEST_DEV_OR_PUB, text: 'Development View'});
    this.reviewerDevPubOptions = reviewerDevPubOptions;
  }

  private setReleaseList(releaseList: Release[]) {
    HelpUtil.setReleaseData(releaseList);
    this.releaseDataReady = true;
    this.checkReady();
  }

  private checkReady() {
    if (this.roleDataReady &&
      this.orgDataReady &&
      this.releaseDataReady) {

      this.isReady = true;
      this.serviceReadySource.next(true);
    }
  }

}
