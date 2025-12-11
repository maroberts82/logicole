import {DmlssServerFunctionConfiguration} from '../../../abi-search/models/dmlss-server-function-configuration.model';
import {DmlssFunctionRef} from './dmlss-function-ref';
import {DmlssServerFunctionTransactionRef} from './dmlss-server-function-transaction-ref.model';

export class DmlssServerFunction {
  public dmlssFunctionRef: DmlssFunctionRef;
  public serverConfiguration: DmlssServerFunctionConfiguration;
  public lastTransaction: DmlssServerFunctionTransactionRef;
  public lastSuccessfullTransaction: DmlssServerFunctionTransactionRef;

  constructor(obj?: DmlssServerFunction) {
    this.dmlssFunctionRef = obj && obj.dmlssFunctionRef || new DmlssFunctionRef();
    this.serverConfiguration = obj && obj.serverConfiguration || new DmlssServerFunctionConfiguration();
    this.lastTransaction = obj && obj.lastTransaction || new DmlssServerFunctionTransactionRef();
    this.lastSuccessfullTransaction = obj && obj.lastSuccessfullTransaction || new DmlssServerFunctionTransactionRef();
  }
}
