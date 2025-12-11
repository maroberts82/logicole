import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {DrawingService} from 'app/home/real-property/services/drawing.service';
import {FileManagerService} from 'app/services/file-manager.service';
import {PermissionService} from 'app/services/permission.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {Attachment, MessageBoxConfiguration} from '@lc-app-models';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {FloorService} from 'app/home/real-property/services/floor.service';
import {saveAs} from 'file-saver';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {FloorPlanApiService} from '../../../../../../../services/floor-plan-api.service';
import {LcAttachmentsComponent, LcMessageBoxComponent} from '@lc-common-components';
import {LcFloorPlanViewerComponent} from '../../../../../../../common-components/lc-floor-plan-viewer/lc-floor-plan-viewer.component';

@Component({
  selector: 'lc-drawing-details-pane',
  templateUrl: './drawing-details-pane.component.html'
})
export class DrawingDetailsPaneComponent implements OnInit, OnDestroy {

  @ViewChild('drawingAttachment') public drawingAttachment: LcAttachmentsComponent;
  @ViewChild('floorPlanViewerComponent') public floorPlanViewerComponent: LcFloorPlanViewerComponent;

  @ViewChild('confirmDeleteFloorPlanBox', {static: true})
  public confirmDeleteFloorPlanBox: LcMessageBoxComponent;
  public confirmDeleteFloorPlanConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public addDrawingElement: string = ElementConstants.REAL_PROPERTY_DRAWING_ADD;
  public updateDrawingElement: string = ElementConstants.REAL_PROPERTY_DRAWING_UPDATE;
  public deleteDrawingElement: string = ElementConstants.REAL_PROPERTY_DRAWING_DELETE;
  public downloadDrawingElement: string = ElementConstants.REAL_PROPERTY_DRAWING_DOWNLOAD;
  public userCanDeleteDrawings: boolean = false;

  public collapsed: boolean = false;
  public viewUploadComponent: boolean = false;
  public attachments: Array<Attachment> = [];
  public maxUploadSize: number;
  public documentTypes: string[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public drawingService: DrawingService,
              private floorPlanApiService: FloorPlanApiService,
              public floorService: FloorService,
              private fileManagerService: FileManagerService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.userCanDeleteDrawings = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_DRAWING_DELETE);

    this.floorPlanApiService.getMaxDrawingAttachmentSize()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.maxUploadSize = result;
      });

    this.floorPlanApiService.getDocumentTypes().pipe(takeUntil(this.destroy$)).subscribe((result) => {
      this.documentTypes = result;
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onDownloadFloorPlanButtonClicked(): void {
    this.floorPlanApiService.downloadFloorPlan(this.floorService.selectedFloor.drawing.fileRef.fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        const file = new Blob([response], {type: 'text/plain;charset=utf-8'});
        saveAs(file, this.floorService.selectedFloor.drawing.fileRef.uploadedFileName);
      }, () => {
        this.notificationService.errorMsg('Error retrieving the file. Please contact your system administrator.');
      });
  }

  public onReplaceFloorPlanButtonClicked(): void {
    this.attachments = [];
    this.viewUploadComponent = true;
  }

  public onUploadFloorPlanButtonClicked(): void {
    this.viewUploadComponent = true;
  }

  public onDeleteFloorPlanButtonClicked(): void {
    if (this.confirmDeleteFloorPlanBox) {
      this.confirmDeleteFloorPlanBox.showDialog();
    }
  }

  public onCancelButtonClicked(): void {
    this.viewUploadComponent = false;
  }

  public onAddAttachment(): void {
    this.notificationService.successMsg('Drawing was successfully queued for conversion.');
    this.drawingService.refreshDrawingManagement$.next(true);
    this.viewUploadComponent = false;
    this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT);
  }

  public confirmDeleteFloorPlan(action: string): void {
    if (action === 'Yes') {
      this.floorPlanApiService.removeDrawingFromFloor(this.drawingService.selectedDrawingSummary.floorRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((floor) => {
          this.floorService.selectedFloor = floor;
          if (floor) {
            let foundIndex: number = -1;
            for (let i = 0; i < this.attachments.length; i++) {
              if (this.attachments[i].fileRef.fileId === this.drawingService.selectedDrawingSummary.drawing.fileRef.id) {
                foundIndex = i;
                break;
              }
            }
            if (foundIndex !== -1) {
              this.attachments.splice(foundIndex, 1);
            }
            this.drawingService.refreshDrawingManagement$.next(true);
            this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_DRAWING_MANAGEMENT);
            this.viewUploadComponent = false;
            this.notificationService.successMsg('Drawing was successfully deleted.');
          } else {
            this.notificationService.errorMsg('There was an issue saving the drawing.');
          }
        });
    }
  }
}
