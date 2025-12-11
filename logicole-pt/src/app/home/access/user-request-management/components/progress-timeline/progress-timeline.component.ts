import {Component, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {ProgressTimelineStep} from './progress-timeline-step.model';
import {UserRequestManagementService} from '../../services/user-request-management.service';

@Component({
  selector: 'progress-timeline',
  templateUrl: './progress-timeline.component.html'
})
export class ProgressTimelineComponent implements OnInit, OnChanges {

  @Input() public timelineId: string;
  @Input() public previousStatus: string;
  @Input() public status: string;
  @Input() public showAnimation: boolean = true;
  @Input() public steps: Array<ProgressTimelineStep> = [];
  public activeIndex: number = 0;
  public progressBarStepStyle: {width: string} = null;

  constructor(public userRequestManagementService: UserRequestManagementService) { }

  public ngOnInit() {
    this.activeIndex = this.findActiveIndex();
    this.progressBarStepStyle = {'width': (100 / this.steps.length) + '%'};
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes.status != null && changes.status.previousValue !== changes.status.currentValue) {
      this.activeIndex = this.findActiveIndex();
    }
    if (changes.previousStatus != null && changes.previousStatus.previousValue !== changes.previousStatus.currentValue) {
      this.previousStatus = changes.previousStatus.currentValue;
      this.activeIndex = this.findActiveIndex();
    }
  }

  public findActiveIndex(): number {
    if (this.previousStatus == null && (this.status === this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL
      || this.status === this.userRequestManagementService.CANCELLED_LABEL
      || this.status === this.userRequestManagementService.USER_DECLINED_LABEL)) {
      return 0;
    }

    const activeStepIndex = (this.status === this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL
      || this.status === this.userRequestManagementService.CANCELLED_LABEL
      || this.status === this.userRequestManagementService.USER_DECLINED_LABEL)
      ? this.steps.findIndex(value => value.title === this.previousStatus)
      : this.steps.findIndex(value => value.title === this.status);
    if (activeStepIndex < 0) {
      for (const step of this.steps) {
        const containsStatus = (this.status === this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL
          || this.status === this.userRequestManagementService.CANCELLED_LABEL
          || this.status === this.userRequestManagementService.USER_DECLINED_LABEL)
          ? step.subTitles.findIndex(value => value === this.previousStatus)
          : step.subTitles.findIndex(value => value === this.status);

        if ((this.status === this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL
            || this.status === this.userRequestManagementService.CANCELLED_LABEL
          || this.status === this.userRequestManagementService.USER_DECLINED_LABEL)
          && containsStatus >= 0) {
          return containsStatus;
        } else {
          if (containsStatus >= 0) {
            return this.steps.findIndex(value => value.name === step.name);
          }
        }
      }
    }

    return activeStepIndex;
  }

  public getIconClass(stepName: string): string {
    const currentStepIndex = this.steps.findIndex(value => value.name === stepName);
    const isActive: boolean = (currentStepIndex === this.activeIndex);
    if (isActive) {
      return 'active fas fa-map-marker';
    } else if (this.activeIndex > currentStepIndex) {
      return 'active fas fa-dot-circle';
    } else {
      return 'far fa-dot-circle';
    }
  }

  public getProgressClass(stepName: string): string {
    const currentStepIndex = this.steps.findIndex(value => value.name === stepName);
    const isActive: boolean = (currentStepIndex === this.activeIndex);
    return isActive || this.activeIndex > currentStepIndex ? 'active' : '';
  }

  public getStepClass(stepName: string): string {
    const currentStepIndex = this.steps.findIndex(value => value.name === stepName);
    const isActive: boolean = (currentStepIndex === this.activeIndex);
    return isActive || this.activeIndex > currentStepIndex ? 'text-dark' : '';
  }

  public isActiveTerminalStatusStep(stepName: string): boolean {
    return this.getStepClass(stepName) === 'text-dark'
      && this.getIconClass(stepName) === 'active fas fa-map-marker'
      && (this.status === this.userRequestManagementService.REJECTED_BY_ACCESS_MANAGER_LABEL
        || this.status === this.userRequestManagementService.CANCELLED_LABEL
        || this.status === this.userRequestManagementService.USER_DECLINED_LABEL);
  }
}
