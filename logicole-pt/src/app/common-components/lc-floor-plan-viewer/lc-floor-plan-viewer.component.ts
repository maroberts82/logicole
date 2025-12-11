import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChange, SimpleChanges, ViewChild} from '@angular/core';
import {FileManagerService} from 'app/services/file-manager.service';
import {NotificationService} from '@lc-services/*';
import {Floor} from 'app/home/real-property/space/models/floor.model';
import {FileRef} from '@lc-app-models';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {LcFloorPlanSvgComponent} from './lc-floor-plan-svg/lc-floor-plan-svg.component';

@Component({
  selector: 'lc-floor-plan-viewer',
  templateUrl: './lc-floor-plan-viewer.component.html'
})
export class LcFloorPlanViewerComponent implements OnInit, OnChanges, OnDestroy {

  @ViewChild('floorPlanSvg')
  public floorPlanSvg: LcFloorPlanSvgComponent;

  @Input() public floor: Floor;
  @Input() public roomNumbers: Array<string>;
  @Input() public legendApi: string;
  @Input() public floorPlanLayerApi: string;
  @Input() public relatedRecordsApi: string;
  @Input() public roomMetadataApi: string;

  public floorPlan: string;
  public isFullScreen: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private fileManagerService: FileManagerService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadDrawing();
  }

  public ngOnChanges(changes: SimpleChanges) {
    const floorChanges: SimpleChange = changes['floor'];
    if (floorChanges != null && floorChanges.currentValue != null && floorChanges.previousValue != null
      && floorChanges.currentValue.id !== floorChanges.previousValue.id) {
      this.loadDrawing();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadDrawing(): void {
    if (this.floor && this.floor.drawing) {
      this.floorPlan = null;
      const fileRef: FileRef = this.floor.drawing.fileRef;

      if (fileRef) {
        this.fileManagerService.base64Download(fileRef.fileId)
          .pipe(takeUntil(this.destroy$))
          .subscribe((data) => {
              this.floorPlan = this.decodeUnicode(data);
            },
            (error) => {
              this.notificationService.errorMsg('Could not load image: ' + fileRef.uploadedFileName);
            });
      }
    } else {
      this.floorPlan = null;
    }
  }

  // This function was found on page: https://attacomsian.com/blog/javascript-base64-encode-decode
  private decodeUnicode(str: string): string {
    // Going backwards: from bytestream, to percent-encoding, to original string.
    return decodeURIComponent(atob(str).split('').map(function (c) {
      return '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2);
    }).join(''));
  }
}

