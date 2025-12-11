import {Observable, of} from 'rxjs';
import {MinimumEssentialCharacteristics} from '../models/minimum-essential-characteristics.model';
import {Device} from '../../../equipment/equipment-requests/models/device.model';
import {MilitaryStandard1691Summary} from '../../asset-management-lookup/models/military-standard-1691-summary';

export class MinimumEssentialCharacteristicsApiServiceMock {

  constructor() {
  }

  public getAllMinimumEssentialCharacteristics(): Observable<MinimumEssentialCharacteristics[]> {
    return of([]);
  }

  public addMinimumEssentialCharacteristic(mec: MinimumEssentialCharacteristics): Observable<MinimumEssentialCharacteristics> {
    return of();
  }

  public updateMinimumEssentialCharacteristic(mec: MinimumEssentialCharacteristics): Observable<MinimumEssentialCharacteristics> {
    return of();
  }

  public deleteMinimumEssentialCharacteristic(mecId: string): Observable<void> {
    return of();
  }

  public getAllDeviceCodes(): Observable<Device[]> {
    return of([]);
  }

  public getAllMilitaryStandard1691(): Observable<MilitaryStandard1691Summary[]> {
    return of([]);
  }
}
