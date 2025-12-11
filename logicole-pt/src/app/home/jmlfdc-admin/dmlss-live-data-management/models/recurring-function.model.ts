import {RecurringFunctionConfiguration} from './recurring-function-configuration.model';
import {RecurringFunctionStatus} from './recurring-function-status.model';
import {RecurringFunctionRecurrence} from './recurring-function-recurrence.model';

export class RecurringFunction {
  public id: string;
  public name: string;
  public configuration: RecurringFunctionConfiguration;
  public status: RecurringFunctionStatus;
  public recurrence: RecurringFunctionRecurrence;

  constructor(obj?: RecurringFunction) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.configuration = obj && obj.configuration || new RecurringFunctionConfiguration();
    this.status = obj && obj.status || new RecurringFunctionStatus();
    this.recurrence = obj && obj.recurrence || new RecurringFunctionRecurrence();

  }
}
