import {Component, OnDestroy, OnInit} from '@angular/core';
import {Attachment} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {COBieImportStatus} from '../../../cobie/models/cobie-import-status.model';
import {COBieApiService} from '../../../services/cobie-api.service';
import {Subject} from 'rxjs';
import {NotificationService, StateNavigationService} from '../../../../../services/core';
import {FacilityService} from 'app/home/real-property/services/facility.service';

@Component({
  selector: 'lc-facility-cobie-import',
  templateUrl: './facility-cobie-import.component.html',
  styles: []
})
export class FacilityCOBieImportComponent implements OnInit, OnDestroy {

  public attachment: Attachment = null;
  public maxUploadSize: number;
  public allowedFileExtensions: Array<string> = ['.xlsx'];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cobieApiService: COBieApiService,
              private facilityService: FacilityService,
              private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.cobieApiService.getMaxCOBieImportAttachmentSize()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.maxUploadSize = result;
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public saveAttachment(attachment: Attachment): void {
    const facilityId: string = this.facilityService.selectedFacilitySummaries[0].id;
    this.cobieApiService.importCOBieFile(facilityId, attachment)
      .pipe(takeUntil(this.destroy$))
      .subscribe((cobieImportStatus: COBieImportStatus) => {
        this.notificationService.successMsg(cobieImportStatus.processingStatus);
        this.stateNavigationService.back();
      });
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }
}
