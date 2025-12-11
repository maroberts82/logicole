import {DmlssFunctionConfiguration} from '../../../abi-search/models/dmlss-function-configuration.model';
import {DmlssFunctionRecurrenceStatus} from '../../../abi-search/models/dmlss-function-recurrence-status.model';

export class DmlssFunction {
  public id: string;
  public name: string;
  public configuration: DmlssFunctionConfiguration;
  public recurrenceStatus: DmlssFunctionRecurrenceStatus;

  constructor(obj?: DmlssFunction) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.configuration = obj && obj.configuration || new DmlssFunctionConfiguration();

  }
}
