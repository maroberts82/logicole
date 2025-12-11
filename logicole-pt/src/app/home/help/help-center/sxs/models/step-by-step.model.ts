import {Step} from './step.model';

export class StepByStep {

  public id: string;
  public title: string;
  public workflowID: string;
  public maxWFSize: number;
  public steps: Step[];

  constructor(obj?: any) {
    this.title = obj && obj.title || '';
    this.workflowID = obj && obj.workflow && obj.workflow.workflowID || '';
    this.maxWFSize = obj && obj.workflow && obj.workflow.maxSize || 100;
    this.steps = [];
    if (obj && obj.steps) {
      for (let i = 0; i < obj.steps.length; i++) {
        this.steps.push(new Step(obj.steps[i]));
        this.steps[i].idx = i;
      }
    }
  }

}
