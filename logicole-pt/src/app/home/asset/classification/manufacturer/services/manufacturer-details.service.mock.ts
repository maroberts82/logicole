import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {ManufacturerDetail} from '../models/manufacturer-detail.model';
import {UtilService} from '../../../../../services/util.service';

@Injectable()
export class ManufacturerDetailsServiceMock {
  private serviceName = 'ManufacturerDetailsService';
  public currentManufacturerRecord: ManufacturerDetail = new ManufacturerDetail();

  constructor(private utilService: UtilService) {
  }

  public getNomenclatureForManufacturerCode(code): Observable<any> {
    return of([new Object()]);
  }

  public setCurrentPreviousMfrRef(): void {
    if (this.currentManufacturerRecord.previousManufacturerRef) {
      this.currentManufacturerRecord.previousManufacturerRef.manufacturerNameCode =
        this.formatManufacturerNameCode(this.currentManufacturerRecord.previousManufacturerRef.manufacturerName,
          this.currentManufacturerRecord.previousManufacturerRef.manufacturerCode);
    }

    if (this.currentManufacturerRecord.currentManufacturerRef) {
      this.currentManufacturerRecord.currentManufacturerRef.manufacturerNameCode =
        this.formatManufacturerNameCode(this.currentManufacturerRecord.currentManufacturerRef.manufacturerName,
          this.currentManufacturerRecord.currentManufacturerRef.manufacturerCode);
    }
  }

  public formatManufacturerNameCode(manufacturerName: string, manufacturerCode: any): string {
    const str = !this.utilService.isStringNullOrEmpty(manufacturerCode) ? ' - ' + manufacturerCode : '';
    return manufacturerName + str;
  }
}
