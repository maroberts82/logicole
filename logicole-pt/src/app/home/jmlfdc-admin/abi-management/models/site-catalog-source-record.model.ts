import {Package} from './site-catalog-package-record.model';

export class Source {

  public id: string;
  public sosTypeCd: string;
  public ipPackSerial: number;
  public packaging: Package[] = [];


  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.sosTypeCd = obj && obj.sosTypeCd;
    this.ipPackSerial = obj && obj.ipPackSerial;
    this.packaging = obj && obj.packageModel || [];

  }
}
