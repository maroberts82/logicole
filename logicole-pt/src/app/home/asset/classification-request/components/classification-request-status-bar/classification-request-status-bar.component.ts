import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {ClassificationRequestStatus} from '../../models/classification-request-status.enum';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-classification-request-status-bar',
  templateUrl: './classification-request-status-bar.component.html'
})
export class ClassificationRequestStatusBarComponent implements OnInit, OnDestroy, OnChanges {

  @Input() public currentStatus: string;
  @Input() public statusBarId: string;
  public readonly REVIEW_STATUSES = [ClassificationRequestStatus.SUBMITTED_FOR_REVIEW];
  public statuses: Array<string> = [];
  public activeIndex: number = 0;
  public progressBarStepStyle: any = null;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor() { }

  public ngOnInit() {
    this.statuses = this.REVIEW_STATUSES;
    if (this.currentStatus === ClassificationRequestStatus.CANCELLED) {
      this.statuses.push(ClassificationRequestStatus.CANCELLED);
    } else if (this.currentStatus === ClassificationRequestStatus.REJECTED) {
      this.statuses.push(ClassificationRequestStatus.REJECTED);
    } else {
      this.statuses.push(ClassificationRequestStatus.ACCEPTED);
    }

    if (this.currentStatus === ClassificationRequestStatus.REWORK) {
      this.statuses.unshift(ClassificationRequestStatus.REWORK);
    }
    this.activeIndex = this.findActiveIndex();
    if (this.activeIndex < 0) {
      this.activeIndex = 0;
    }
    this.progressBarStepStyle = {'width' : (100 / this.statuses.length) + '%'};
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges(changes: SimpleChanges) {
    const currentStatus = changes['currentStatus'];
    if ((currentStatus.currentValue !== currentStatus.previousValue)) {
      this.currentStatus = currentStatus.currentValue;
      this.activeIndex = this.findActiveIndex();
    }
  }

  public findActiveIndex(): number {
    return this.statuses.findIndex(value => value === this.currentStatus);
  }

  public getIconClass(statusName: string): string {
    const currentIndex = this.statuses.findIndex(value => value === statusName);
    const isActive: boolean = (currentIndex === this.activeIndex);
    if (isActive) {
      return 'active fas fa-map-marker';
    } else if (this.activeIndex > currentIndex) {
      return 'active fas fa-dot-circle';
    } else {
      return 'fas fa-dot-circle';
    }
  }

  public getProgressClass(statusName: string): string {
    const currentIndex = this.statuses.findIndex(value => value === statusName);
    const isActive:  boolean = (currentIndex === this.activeIndex);
    return isActive || this.activeIndex > currentIndex ? 'active' : '';
  }
}
