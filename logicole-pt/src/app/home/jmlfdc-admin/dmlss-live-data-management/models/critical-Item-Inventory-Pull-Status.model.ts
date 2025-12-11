import {DmlssServerRef} from './dmlss-server-ref.model';

export class CriticalItemInventoryPull {
  public dmlssServerRef: DmlssServerRef;
  public requestDate: Date;
  public status: string;
  public errorMessage: string;
}
