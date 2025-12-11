import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FileManagerService} from '../../../services/file-manager.service';
import {EquipmentTestingService} from './services/equipment-testing.service';
import {EquipmentTestingApiService} from './services/equipment-testing-api.service';
import {RequestService} from '../../equipment/equipment-requests/services/request.service';
import {RequestApiService} from '../../equipment/equipment-requests/services/request-api.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {EquipmentRequest} from '../../equipment/equipment-requests/models/equipment-request.model';

@Component({
  selector: 'equipment-testing',
  templateUrl: './equipment-testing.component.html'
})

export class EquipmentTestingComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private isModifiedDateCalendarOpen: Boolean;
  private modifiedDateOptions: any;

  public requestsToBeUpdated: EquipmentRequest[] = [];
  public requestNumber: string;
  public objectId: string;
  public meId: string;
  public dodaac: string;
  public dodaacToPullFrom: string;
  public meIDdodaac: string;
  public itemdodaac: string;
  public datedodaac: string;
  public itemId: string;
  public modifiedDate: Date;
  public equipmentReqJson: any;
  public equipmentRecordCountsJson: any;
  public ner: EquipmentRequest;
  public isLoading: boolean = false;
  public isReloading: boolean = false;
  public maxFileSize: number;
  public maxFileText: string;
  public showJson: boolean = true;
  public workflowProcessing: any;
  public dmlssStatus: string;
  public dmlssReceivedDate: string;
  public dmlssStatusMsg: string;
  public fileType: string = 'Json';

  constructor(private loginService: LoginService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private equipmentTestingService: EquipmentTestingService,
              private equipmentTestingServiceApi: EquipmentTestingApiService,
              public requestService: RequestService,
              private navigationService: StateNavigationService,
              private requestApiService: RequestApiService,
              private fileManagerService: FileManagerService) {}

  public ngOnInit() {
    const today = new Date();
    const minDate = new Date('January 1, 2000');
    this.isModifiedDateCalendarOpen = false;
    this.modifiedDateOptions = {
      formatYear: 'yyyy',
      initDate: today,
      minDate: minDate,
      maxMode: 'month',
      startingDay: 0,
      showWeeks: false
    };
    this.getMaxFileSize();
  }

  private getMaxFileSize() {
    if (!this.maxFileSize) {
      this.fileManagerService.getMaxPostSize()
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.isLoading = false;
        }))
        .subscribe((response) => {
          this.maxFileSize = response;
          const sizes: string[] = ['Bytes', 'KB', 'MB', 'GB', 'TB'];
          const index: number = Math.floor(Math.log(this.maxFileSize) / Math.log(1000));
          const number: number = parseFloat((this.maxFileSize / Math.pow(1000, index)).toFixed(2));
          this.maxFileText = number + ' ' + sizes[index];
        });
    }
  }

  public submitRequestViaReqNum() {
    if (this.requestNumber) {
      this.isLoading = true;
      this.equipmentTestingService.sendViaReqNum(this.requestNumber)
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.isLoading = false;
        }))
        .subscribe((response) => {
          this.ner = response;
          this.equipmentReqJson = JSON.stringify(this.ner, null, '    ');
          this.isLoading = false;
        });
    } else {
      this.notificationService.errorMsg('Missing Request Number');
    }
  }

  public submitRequestViaObjId() {
    if (this.objectId) {
      this.isLoading = true;
      this.equipmentTestingService.sendViaObjId(this.objectId)
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.isLoading = false;
        }))
        .subscribe((response) => {
          this.ner = response;
          this.equipmentReqJson = JSON.stringify(this.ner, null, '    ');
          this.isLoading = false;
        });
    } else {
      this.notificationService.errorMsg('Missing Object ID');
    }
  }

  public lookupNerViaReqNum(val: string) {
    if (val) {
      this.requestNumber = val;
      this.isLoading = true;
      this.equipmentTestingService.lookupNerViaReqNum(this.requestNumber)
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.isLoading = false;
        }))
        .subscribe((response: EquipmentRequest) => {
          this.ner = response;

          if (this.ner) {
            this.equipmentReqJson = JSON.stringify(this.ner, null, '    ');

            if (this.ner.workflowProcessingRef && this.ner.workflowProcessingRef.id) {
              this.getWorkflowStatus(this.ner.workflowProcessingRef.id);
            } else {
              this.clearDmlssStatus();
            }
          } else {
            this.equipmentReqJson = 'No Equipment Request found';
          }
          this.isLoading = false;
        });
    } else {
      this.notificationService.errorMsg('Missing Request Number');
    }
  }

  public lookupNerViaObjId(val: string) {
    if (val) {
      this.objectId = val;
      this.isLoading = true;
      this.equipmentTestingService.lookupNerViaObjId(this.objectId)
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.isLoading = false;
        }))
        .subscribe((response: EquipmentRequest) => {
          this.ner = response;
          if (this.ner) {
            this.equipmentReqJson = JSON.stringify(this.ner, null, '    ');

            if (this.ner.workflowProcessingRef && this.ner.workflowProcessingRef.id) {
              this.getWorkflowStatus(this.ner.workflowProcessingRef.id);
            } else {
              this.clearDmlssStatus();
            }
          } else {
            this.equipmentReqJson = 'No Equipment Request found';
          }

          this.isLoading = false;
        });
    } else {
      this.notificationService.errorMsg('Missing Object ID');
    }
  }

  public getEquipmentRecordByMeId() {
    this.equipmentTestingService.getEquipmentRecordByMeId(this.meIDdodaac, this.meId)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isLoading = false;
      }))
      .subscribe(() => {
        this.notificationService.successMsg('Get Site Equipment Record by Medical Equipment ID complete');
      });
  }

  public getEquipmentRecordByItemId() {
    this.equipmentTestingService.getEquipmentRecordByItemId(this.itemdodaac, this.itemId)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isLoading = false;
      }))
      .subscribe(() => {
        this.notificationService.successMsg('Get Site Equipment Record by Item ID complete');
      });
  }

  public getSiteEquipmentRecordAfterDate() {
    this.equipmentTestingService.getSiteEquipmentRecordAfterDate(this.datedodaac, this.modifiedDate)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isLoading = false;
      }))
      .subscribe(() => {
        this.notificationService.successMsg('Get Site Equipment Record after date complete');
      });
  }

  public syncEquipmentRecordCounts() {
    this.isLoading = true;
    this.equipmentTestingService.syncEquipmentRecordCounts()
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isLoading = false;
      }))
      .subscribe((response) => {
        this.notificationService.successMsg('Sync complete');
        this.equipmentRecordCountsJson = JSON.stringify(response, null, '    ');
        this.isLoading = false;
      });
  }

  public reloadWorkflowStateRules() {
    this.isReloading = true;
    this.equipmentTestingService.reloadWorkflowStateRules()
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isLoading = false;
      }))
      .subscribe((response) => {
        this.notificationService.successMsg('Reload complete');
        this.isReloading = false;
      });
  }

  public getWorkflowStatus(id: string) {
    this.equipmentTestingService.getWorkflowProcessById(id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isLoading = false;
      }))
      .subscribe((response) => {
        this.workflowProcessing = response;
        this.dmlssStatus = this.workflowProcessing.dmlssStatus;
        this.dmlssReceivedDate = this.workflowProcessing.dmlssReceivedDate;
        this.dmlssStatusMsg = this.workflowProcessing.dmlssStatusMsg;
      });
  }

  public getDmlssSiteNerCustomer(siteDodaac: string) {
    if (!siteDodaac || siteDodaac.trim() === '') {
      this.notificationService.errorMsg('Please enter a Dodaac');
      return;
    }
    this.requestsToBeUpdated = [];
    this.equipmentTestingService.getDmlssSiteNerCustomer(siteDodaac.trim())
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isLoading = false;
      }))
      .subscribe((result) => {
        this.requestsToBeUpdated = result;
      });
  }

  public clearDmlssStatus() {
    this.dmlssStatus = '';
    this.dmlssReceivedDate = '';
    this.dmlssStatusMsg = '';
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
