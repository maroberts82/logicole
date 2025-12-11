import {Injectable} from '@angular/core';

@Injectable()
export class EquipmentRecordPaginationService {

  private recordParams: Array<any> = [];

  constructor() {
  }

  public setRecordParams(recordParams: Array<any>) {
    this.recordParams = recordParams;
  }

  public getRecordParams(): Array<any> {
    return this.recordParams;
  }

}
