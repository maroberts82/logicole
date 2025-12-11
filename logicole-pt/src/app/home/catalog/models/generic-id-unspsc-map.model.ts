import {UnspscRef} from './unspsc-ref.model';

export class GenericIdUnspscMap {
  public id: string;
  public genericId: number;
  public unspscRef: UnspscRef;

  constructor(obj?: GenericIdUnspscMap) {
    this.id = obj && obj.id;
    this.genericId = obj && obj.genericId;
    this.unspscRef = obj && obj.unspscRef;
  }
}
