import {DmlssServerConnectivityResult} from './dmlss-server-connectivity-result.model';
import {CriticalItemInventoryPull} from './critical-Item-Inventory-Pull-Status.model';
import {CriticalItemInventoryPullConfiguration} from './critical-item-inventory-pull-configuration.model';
import {DmlssFunctionConfiguration} from '../../../abi-search/models/dmlss-function-configuration.model';
import {DmlssServerFunctionConfiguration} from '../../../abi-search/models/dmlss-server-function-configuration.model';
import {DmlssFunctionRef} from './dmlss-function-ref';
import {DmlssServerRef} from './dmlss-server-ref.model';
import {DmlssFunctionTransactionRef} from './dmlss-function-transaction-ref.model';

export class DmlssServerFunctionTransactionRef {
  public dmlssServerRef: DmlssServerRef;
  public dmlssFunctionTransactionRef: DmlssFunctionTransactionRef;

  public requestDate: Date;
  public completionDate: Date;
  public status: string;
  public errorMessage: string;

  constructor() {
  }
}
