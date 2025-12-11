import {Injectable} from '@angular/core';

@Injectable()
export class ConsultantPaginationService {

  private consultantParams: Array<any> = [];

  constructor() {
  }

  public setConsultantParams(recordParams: Array<any>) {
    this.consultantParams = recordParams;
  }

  public getRecordParams(): Array<any> {
    return this.consultantParams;
  }

}
