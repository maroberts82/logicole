import {Component, Input, OnDestroy, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {ContentConstants, ElementConstants} from '../../../../../constants';
import {NotificationService} from '../../../../../services/core';
import {MaintenanceScheduleService} from '../../services/maintenance-schedule.service';
import {takeUntil} from 'rxjs/operators';
import {Review} from '../../models/review.model';

@Component({
  selector: 'lc-schedule-review',
  templateUrl: './schedule-review.component.html'
})
export class ScheduleReviewComponent implements OnDestroy {
  // TODO create common component (this is duplicative of ReviewComponent under MaintenanceProcedure)

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public scheduleIndex: number;
  @Input()
  public review: Review = new Review();

  @ViewChild('reviewForm')
  public reviewForm: NgForm;

  public editMode: boolean = false;
  public dateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  private reviewCopy: Review = new Review();
  public editScheduleElement: string = ElementConstants.ASSET_MAINTENANCE_SCHEDULE_EDIT;


  constructor(private notificationService: NotificationService,
              public maintenanceScheduleService: MaintenanceScheduleService) {
  }

  public cancel(): void {
    this.editMode = false;
    this.review = this.reviewCopy;
    this.reviewCopy = new Review();
  }

  public edit(): void {
    this.editMode = true;
    this.reviewCopy = new Review(this.review);
  }

  public save(): void {
    this.maintenanceScheduleService.saveReview(
      this.maintenanceScheduleService.schedules[this.scheduleIndex].id,
      this.review).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.review = response.review;
      this.reviewCopy = new Review();
      this.editMode = false;
      this.notificationService.successMsg('Review saved successfully');
    });
  }

  public isEditMode(): boolean {
    return this.editMode;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
