import {Injectable} from '@angular/core';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {MinimumEssentialCharacteristics} from '../models/minimum-essential-characteristics.model';
import {Device} from '../../../equipment/equipment-requests/models/device.model';
import {MilitaryStandard1691Summary} from '../../asset-management-lookup/models/military-standard-1691-summary';

@Injectable()
export class MinimumEssentialCharacteristicsApiService extends ApiService {
  private serviceName: String = 'Minimum Essential Characteristics API Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ASSET_MEC_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getAllMinimumEssentialCharacteristics(): Observable<MinimumEssentialCharacteristics[]> {
    return this.get('getAllMinimumEssentialCharacteristics');
  }

  public addMinimumEssentialCharacteristic(mec: MinimumEssentialCharacteristics): Observable<MinimumEssentialCharacteristics> {
    return this.post(`addMinimumEssentialCharacteristic`, mec);
  }

  public updateMinimumEssentialCharacteristic(mec: MinimumEssentialCharacteristics): Observable<MinimumEssentialCharacteristics> {
    return this.post(`updateMinimumEssentialCharacteristic`, mec);
  }

  public deleteMinimumEssentialCharacteristic(mecId: string): Observable<void> {
    return this.post(`deleteMinimumEssentialCharacteristic`, mecId);
  }

  public checkIfMecRefExistsInActiveEquipmentRequests(mecId: string): Observable<boolean> {
    return this.get(`checkIfMecRefExistsInActiveEquipmentRequests?mecId=${mecId}`);
  }

  public getAllDeviceCodes(): Observable<Device[]> {
    return this.get('getAllDeviceCodes');
  }

  public getAllMilitaryStandard1691(): Observable<MilitaryStandard1691Summary[]> {
    return this.get('getAllMilitaryStandard1691');
  }
}
