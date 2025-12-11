import {ApiService} from '../../../services/api.service';
import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../services/loader.service';
import {tap} from 'rxjs/operators';

@Injectable({
  providedIn: 'root'
})
export class AuthoritativeDataApiService extends ApiService {

  private serviceName: String = 'Authoritative Data API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.REALPROPERTY_AUTHORITATIVE_DATA_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getRpimAssetReview(rpuId) {
    return this.get('getRpimAssetReview?rpuId=' + rpuId);
  }

  public getRpimAcquisition(rpuId) {
    return this.get('getRpimAcquisition?rpuId=' + rpuId);
  }

  public getRpimAllocation(rpuId) {
    return this.get('getRpimAllocation?rpuId=' + rpuId);
  }

  public getRpimAsset(assetCode) {
    return this.get('getRpimAsset?rpuid=' + assetCode);
  }

  public getRpimConfigurations(rpuId) {
    return this.get('getRpimConfiguration?rpuId=' + rpuId);
  }

  public getRpimFacility(facilityCode) {
    return this.get('getRpimFacility?rpuId=' + facilityCode);
  }

  public getRpimGrant(facilityCode) {
    return this.get('getRpimGrant?rpuId=' + facilityCode);
  }

  public getRpimInstallation(installationCode) {
    return this.get('getRpimInstallation?installationCode=' + installationCode).pipe(
      tap(installation => {
        if (installation) {
          if (installation.installationVirtualIndicator === 'Y') {
            installation.installationVirtualIndicatorFormatted = true;
          } else {
            installation.installationVirtualIndicatorFormatted = false;
          }
        }
      })
    );
  }

  public getRpimSite(siteCode) {
    return this.get('getRpimSite?siteUid=' + siteCode);
  }

  public getMaxPostSize() {
    return this.get('getMaxUploadSize');
  }

  public removeAttachment(fileId) {
    return this.get('removeAttachment?fileId=' + fileId);
  }
}
