import {Observable, of, Subject} from 'rxjs';
import {LcNodeTree, Organization, Role} from '@lc-app-models';
import {AssetManager} from '../models/asset-manager';
import {Release} from '../models/release.model';

export class HelpCenterInitServiceMock {

  private serviceReadySource: Subject<boolean> = new Subject<boolean>();
  private tocMgrReadySource: Subject<AssetManager> = new Subject<AssetManager>();

  public serviceReady$ = this.serviceReadySource.asObservable();
  public tocMgrReady$ = this.tocMgrReadySource.asObservable();


  constructor() {
  }

  public notifyReady(): Observable<boolean> {
    return of(true);
  }

  public notifyTocReady(): Observable<AssetManager> {
    return of(null);
  }

  public getAllRoles(): Observable<Array<Role>> {
    return of();
  }

  public getEligibleOrganizations(): Observable<Array<LcNodeTree<Organization>>> {
    return of();
  }

  public getReleaseList(): Observable<Release[]> {
    return of();
  }

}
