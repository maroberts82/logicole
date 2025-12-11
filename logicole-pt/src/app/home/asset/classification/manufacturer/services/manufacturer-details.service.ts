import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {ManufacturerDetail} from '../models/manufacturer-detail.model';
import {UtilService} from '../../../../../services/util.service';

@Injectable()
export class ManufacturerDetailsService {
  private serviceName = 'ManufacturerDetailsService';
  public currentManufacturerRecord: ManufacturerDetail = new ManufacturerDetail();

  constructor(private logger: LoggerService,
              private utilService: UtilService) {
    this.logger.debug(`${this.serviceName} - Start`);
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
    let str = '';

    if (!this.utilService.isStringNullOrEmpty(manufacturerName) && !this.utilService.isStringNullOrEmpty(manufacturerCode)) {
      str = manufacturerName + ' - ' + manufacturerCode;
    } else if (!this.utilService.isStringNullOrEmpty(manufacturerName) && this.utilService.isStringNullOrEmpty(manufacturerCode)) {
      str = manufacturerName;
    } else if (this.utilService.isStringNullOrEmpty(manufacturerName) && !this.utilService.isStringNullOrEmpty(manufacturerCode)) {
      str = manufacturerCode;
    }

    return str;
  }
}
