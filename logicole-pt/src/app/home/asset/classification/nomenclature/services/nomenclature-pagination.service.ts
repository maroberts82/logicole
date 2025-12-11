import {Injectable} from '@angular/core';

@Injectable()
export class NomenclaturePaginationService {

  private nomenclatureParams: Array<any> = [];

  constructor() {
  }

  public setNomenclatureParams(recordParams: Array<any>) {
    this.nomenclatureParams = recordParams;
  }

  public getRecordParams(): Array<any> {
    return this.nomenclatureParams;
  }

}
