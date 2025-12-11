import {Injectable} from '@angular/core';

@Injectable()
export class ManufacturerPaginationService {

  private manufacturerParams: Array<any> = [];

  constructor() {
  }

  public setManufacturerParams(recordParams: Array<any>) {
    this.manufacturerParams = recordParams;
  }

  public getRecordParams(): Array<any> {
    return this.manufacturerParams;
  }

}
