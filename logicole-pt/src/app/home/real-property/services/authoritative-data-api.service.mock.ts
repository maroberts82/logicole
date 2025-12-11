import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {RpimAsset} from '../models/rpim-asset.model';
import {RpimInstallation} from '../models/rpim-installation.model';
import {RpimSite} from '../models/rpim-site.model';
import {RpimAssetReview} from '../models/rpim-asset-review.model';
import {RpimAcquisition} from '../models/rpim-acquisition.model';
import {RpimAllocation} from '../models/rpim-allocation.model';
import {RpimConfiguration} from '../models/rpim-configuration.model';


@Injectable()
export class AuthoritativeDataApiServiceMock {

  constructor() {
  }

  public getRpimAllocation(rpuId: string): Observable<RpimAllocation[]> {
    return of([new RpimAllocation()]);
  }

  public getRpimAsset(installationCode: string): Observable<RpimAsset> {
    return of(new RpimAsset());
  }

  public getRpimAcquisition(rpuId: string): Observable<RpimAcquisition> {
    return of(new RpimAcquisition());
  }

  public getRpimAssetReview(rpuId: string): Observable<RpimAssetReview[]> {
    return of([new RpimAssetReview()]);
  }

  public getRpimConfigurations(rpuId: string): Observable<RpimConfiguration[]> {
    return of([new RpimConfiguration()]);
  }

  public getRpimInstallation(installationCode: string): Observable<RpimInstallation> {
    return of(new RpimInstallation());
  }

  public getRpimSite(siteId: string): Observable<RpimSite> {
    return of(new RpimSite());
  }

  public getMaxPostSize(): Observable<boolean> {
    return of(true);
  }

  public removeAttachment(fileId: string): Observable<boolean> {
    return of(true);
  }

}
