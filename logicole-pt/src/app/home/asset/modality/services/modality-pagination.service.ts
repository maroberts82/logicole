import {Injectable} from '@angular/core';

@Injectable()
export class ModalityPaginationService {

  private modalityParams: Array<any> = [];

  constructor() {
  }

  public setModalityParams(recordParams: Array<any>) {
    this.modalityParams = recordParams;
  }

  public getRecordParams(): Array<any> {
    return this.modalityParams;
  }

}
