import {WorkOrderForm} from './work-order-form.model';

export class Navfac9WorkRequestForm extends WorkOrderForm {
  public roomNumbers: string;
  public isDescriptionContinued: boolean;
  public descriptionAndJustification: string;
}
