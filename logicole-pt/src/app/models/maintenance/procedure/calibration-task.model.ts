import {Task} from './task.model';

export class CalibrationTask extends Task {
  public acceptableValuesText: string;
  public testPoint: number;

  constructor(obj?: CalibrationTask) {
    super(obj);
    this.acceptableValuesText = obj && obj.acceptableValuesText;
    this.testPoint = obj && obj.testPoint;
  }
}
