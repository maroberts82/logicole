import {Component, OnDestroy, OnInit, QueryList, ViewChild, ViewChildren} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSingleAttachmentComponent} from '@lc-common-components';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {Attachment} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {FloorPlanApiService} from '../../../../../services/floor-plan-api.service';
import {NotificationService} from '../../../../../services/core';
import {DrawingService} from '../../../services/drawing.service';
import {DrawingSummary} from '../../models/drawing-summary.model';
import {RouteConstants} from '../../../../../constants';

@Component({
  selector: 'lc-drawing-bulk-upload',
  templateUrl: './drawing-bulk-upload.component.html'
})
export class DrawingBulkUploadComponent implements OnInit, OnDestroy {

  @ViewChildren('uploadAttachment')
  public uploadAttachmentComponents: QueryList<LcSingleAttachmentComponent>;

  @ViewChild('bulkUploadWrapper', {static: true})
  public bulkUploadWrapperComponent: LcDataWrapperComponent;
  public bulkUploadWrapperSettings: LcDataWrapperSettings = {
    id: 'bulkUploadWrapper',
    title: 'Bulk Upload Selections',
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: false,
    isInnerObject: true
  };

  public bulkUploadPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public maxUploadSize: number;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public drawingService: DrawingService,
              private floorPlanApiService: FloorPlanApiService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.floorPlanApiService.getMaxDrawingAttachmentSize()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.maxUploadSize = result;
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getRecordCount(dataWrapper: LcDataWrapperComponent): number {
    let recordCount: number = 0;
    if (dataWrapper) {
      recordCount = dataWrapper.recordCount;
    }
    return recordCount;
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public confirmBulkUpload(): void {
    this.stateNavigationService.navigateToState(RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT);
  }

  public saveAttachment(): void {
    this.notificationService.successMsg('Drawing was successfully queued for conversion.');
    this.drawingService.refreshDrawingManagement$.next(true);
  }

  public removeAttachment(drawingSummary: DrawingSummary): void {
    this.floorPlanApiService.removeDrawingFromFloor(drawingSummary.floorRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
        this.notificationService.successMsg('Drawing was successfully deleted.');
        this.drawingService.refreshDrawingManagement$.next(true);
      });
  }
}
