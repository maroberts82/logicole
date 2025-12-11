import {Component, Input, OnChanges, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Review} from '../../models/review.model';
import {Subject} from 'rxjs';
import {LoggerService, NotificationService} from '@lc-services/*';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {ContentConstants, ElementConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-review',
  templateUrl: './review.component.html'
})
export class ReviewComponent implements OnChanges, OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public review: Review = new Review();

  @ViewChild('reviewForm')
  public reviewForm: NgForm;

  public editMode: boolean;
  public canEdit: boolean;
  public dateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  public editElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_EDIT;
  public updateRpssElement: string = ElementConstants.ASSET_MAINTENANCE_RPSS_PROC_UPDATE;

  private reviewCopy: Review = new Review();
  private isProcAuthoritative: boolean;

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionService,
              private logger: LoggerService,
              private utilService: UtilService,
              public maintenanceProcedureService: MaintenanceProcedureService) {
  }

  public ngOnInit(): void {
    this.subscribeToRefreshComponents();
    this.load();
  }

  private load(): void {
    this.isProcAuthoritative = this.maintenanceProcedureService.isCurrentProcedureAuthoritative();
    if (this.isProcAuthoritative) {
      if (this.permissionService.checkElements(this.updateRpssElement)) {
        this.canEdit = true;
      }
    } else {
      if (this.permissionService.checkElements(this.editElement)) {
        this.canEdit = true;
      }
    }
  }

  private subscribeToRefreshComponents(): void {
    this.logger.info('subscribeTOReloadComponents()');
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshComponents$,
      this.load.bind(this));
  }

  public ngOnChanges(): void {
    if (this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.review = this.maintenanceProcedureService.editProcedure.review;
    }
  }

  public cancel() {
    this.editMode = false;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    this.review = this.reviewCopy;
    this.reviewCopy = new Review();
  }

  public edit(): void {
    this.editMode = true;
    this.reviewCopy = new Review(this.review);
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
  }

  public save(): void {
    this.maintenanceProcedureService.saveReview(this.review).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.review = response.review;
      this.reviewCopy = new Review();
      this.editMode = false;
      this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
      this.notificationService.successMsg('Review saved successfully');
    });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
