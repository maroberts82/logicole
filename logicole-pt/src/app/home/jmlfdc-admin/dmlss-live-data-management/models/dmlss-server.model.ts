import {DmlssServerConnectivityResult} from './dmlss-server-connectivity-result.model';
import {DmlssServerFunction} from './dmlss-server-function.model';

export class DmlssServer {
  public id: string;
  public dodaac: string;
  public hostname: string;
  public ip: string;
  public lastConnectivityResult: DmlssServerConnectivityResult;
  public dmlssServerFunctions: DmlssServerFunction[] = [];

  constructor() {
    Object.defineProperty(this, 'collapsed', {value: 'collapsed', writable: true, enumerable: false});
  }
}
