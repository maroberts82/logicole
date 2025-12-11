import {Injectable} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {AuthoritativeDataApiService} from './authoritative-data-api.service';
import {Observable} from 'rxjs';
import {RpimInstallation} from '../models/rpim-installation.model';
import {RpimSite} from '../models/rpim-site.model';
import {RpimAsset} from '../models/rpim-asset.model';
import {RpimFacility} from '../models/rpim-facility.model';
import {RpimAcquisition} from '../models/rpim-acquisition.model';
import {RpimAllocation} from '../models/rpim-allocation.model';
import {RpimAssetReview} from '../models/rpim-asset-review.model';
import {RpimConfiguration} from '../models/rpim-configuration.model';
import {RpimGrant} from '../models/rpim-grant.model';

@Injectable({
  providedIn: 'root'
})
export class AuthoritativeDataService {

  private serviceName: string = 'Authoritative Data Service';

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private authoritativeDataApiService: AuthoritativeDataApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getRpimAssetReview(rpuId: String): Observable<RpimAssetReview[]> {
    return this.authoritativeDataApiService.getRpimAssetReview(rpuId);
  }

  public getRpimAcquisition(rpuId: String): Observable<RpimAcquisition> {
    return this.authoritativeDataApiService.getRpimAcquisition(rpuId);
  }

  public getRpimAllocations(rpuId: String): Observable<RpimAllocation[]> {
    return this.authoritativeDataApiService.getRpimAllocation(rpuId);
  }

  public getRpimAsset(assetCode: String): Observable<RpimAsset> {
    return this.authoritativeDataApiService.getRpimAsset(assetCode);
  }

  public getRpimConfigurations(rpuId: String): Observable<RpimConfiguration[]> {
    return this.authoritativeDataApiService.getRpimConfigurations(rpuId);
  }

  public getRpimFacility(facilityCode: String): Observable<RpimFacility> {
    return this.authoritativeDataApiService.getRpimFacility(facilityCode);
  }

  public getRpimGrant(facilityCode: String): Observable<RpimGrant> {
    return this.authoritativeDataApiService.getRpimGrant(facilityCode);
  }

  public getRpimInstallation(installationCode: String): Observable<RpimInstallation> {
    return this.authoritativeDataApiService.getRpimInstallation(installationCode);
  }

  public getRpimSite(siteCode: String): Observable<RpimSite> {
    return this.authoritativeDataApiService.getRpimSite(siteCode);
  }

  public getMaxPostSize() {
    return this.authoritativeDataApiService.getMaxPostSize();
  }

  public removeAttachment(fileId: String) {
    return this.authoritativeDataApiService.removeAttachment(fileId).subscribe((result) => {
      this.notificationService.successMsg('Attachment was successfully deleted');
      return true;
    });
  }
}
