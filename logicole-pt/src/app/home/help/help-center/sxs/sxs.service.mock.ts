import {Step} from './models/step.model';
import {Subject} from 'rxjs';
import {StepByStep} from './models/step-by-step.model';

export class SxsServiceMock {

  private currentStepSource: Subject<Step> = new Subject<Step>();
  private setZoomSource: Subject<number> = new Subject<number>();

  public currentStep$ = this.currentStepSource.asObservable();
  public setZoom$ = this.setZoomSource.asObservable();

  public dummySXS = new StepByStep({
      title: 'Test Step-by-Step',
      workflow: {
        workflowID: '5d3219164cd74f33f013d12d',
        maxSize: 250
      },
      steps: [
        {
          text: '1. Logon to LogiCole.<br/>My Dashboard window opens',
          imageFilename: 'sxs2step1.png',
          bpmnIDs: []
        }
      ]
    }
  );

  constructor() {
  }

  public setCurrentStep(step: Step) {
    this.currentStepSource.next(step);
  }

  public setZoom(percentZoom: number) {
    this.setZoomSource.next(percentZoom);
  }

  public goToNextStep() {
  }

  public goToPrevStep() {
  }

  public setStepIdx(idx: number) {
  }


}
