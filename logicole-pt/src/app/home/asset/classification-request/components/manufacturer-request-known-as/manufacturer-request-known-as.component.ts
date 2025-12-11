import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {ManufacturerRequest} from '../../models/manufacturer-request.model';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {ClassificationRequestStatus} from '../../models/classification-request-status.enum';
import {NgForm} from '@angular/forms';
import {ManufacturerRef} from '../../../classification/manufacturer/models/manufacturer-ref.model';
import {PermissionService} from '../../../../../services/permission.service';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';

@Component({
  selector: 'lc-manufacturer-request-known-as',
  templateUrl: './manufacturer-request-known-as.component.html'
})
export class ManufacturerRequestKnownAsComponent implements OnInit, OnDestroy {
  @Input() public editingCard: string = null;
  @Output() public editCardChange: EventEmitter<string> = new EventEmitter<string>();

  public readOnlyMode: boolean = false;
  public createNew: boolean = false;
  public showRejected: boolean = false;
  public showAccepted: boolean = false;
  public isSiteOwned: boolean = false;
  public isKnownAsEditing: boolean = false;
  public isKnownAsCollapsed: boolean = false;
  public isLoadingManufacturerOptions: boolean = false;

  public editManufacturerRequest: ManufacturerRequest = new ManufacturerRequest();
  public manufacturerOptions: ManufacturerRef[] = [];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('editKnownAsInformationForm') public editKnownAsInformationForm: NgForm;

  constructor(private classificationRequestApiService: ClassificationRequestApiService,
              public classificationRequestService: ClassificationRequestService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) { }

  public ngOnInit() {
    if (this.utilService.isStringNullOrEmpty(this.classificationRequestService.selectedManufacturerRequest.id)) {
      this.createNew = true;
    } else if (this.classificationRequestService.selectedManufacturerRequest.status !== ClassificationRequestStatus.SUBMITTED_FOR_REVIEW
      && this.classificationRequestService.selectedManufacturerRequest.status !== ClassificationRequestStatus.REWORK) {
      this.readOnlyMode = true;
    }

    if (this.classificationRequestService.selectedManufacturerRequest.status === ClassificationRequestStatus.ACCEPTED) {
      this.showAccepted = true;
    } else if (this.classificationRequestService.selectedManufacturerRequest.status === ClassificationRequestStatus.REJECTED) {
      this.showRejected = true;
    }

    this.checkIfSiteOwned();
    this.loadManufacturerList();
    this.classificationRequestService.setPreviousMfrRef();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadManufacturerList(): void {
    if (!this.classificationRequestService.isRequestor) {
      return;
    }
    this.isLoadingManufacturerOptions = true;
    this.classificationRequestApiService.getAllManufacturerRefs()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.isLoadingManufacturerOptions = false; })
      ).subscribe((records: ManufacturerRef[]) => {
        this.manufacturerOptions = records;
        if (this.manufacturerOptions && this.manufacturerOptions.length > 0) {
          records.forEach((record: ManufacturerRef) => {
            record.manufacturerNameCode = this.classificationRequestService.formatManufacturerNameCode(record.manufacturerName, record.manufacturerCode);
          });
        }
    });
  }

  public onEditKnownAsInformation() {
    this.isKnownAsEditing = true;
    this.classificationRequestService.isEditingRequestDetails = true;
    this.editCardChange.emit('known-as');
    this.editManufacturerRequest = this.utilService.deepCopy(this.classificationRequestService.selectedManufacturerRequest);
  }

  public onSaveKnownAsInformation(): void {
    if (this.editKnownAsInformationForm.valid) {
      this.classificationRequestService.saveManufacturerRequest(this.classificationRequestService.selectedManufacturerRequest)
        .pipe(takeUntil(this.destroy$))
        .subscribe((response: ManufacturerRequest) => {
          this.notificationService.successMsg('Manufacturer Known As Information saved');
          this.classificationRequestService.setSelectedManufacturerRequest(response);
          this.classificationRequestService.setPreviousMfrRef();
          this.isKnownAsEditing = false;
          this.editCardChange.emit(null);
          this.classificationRequestService.isEditingRequestDetails = false;
      });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editKnownAsInformationForm));
    }
  }

  public onCancelKnownAsInformationEdit() {
    this.isKnownAsEditing = false;
    this.editCardChange.emit(null);
    this.classificationRequestService.isEditingRequestDetails = false;
    this.classificationRequestService.selectedManufacturerRequest = this.utilService.deepCopy(this.editManufacturerRequest);
  }

  private checkIfSiteOwned() {
    this.isSiteOwned = this.classificationRequestService.selectedManufacturerRequest.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  public setPreviousManufacturerRef(previousManufacturerRef: ManufacturerRef): void {
    this.classificationRequestService.selectedManufacturerRequest.previousManufacturerRef = previousManufacturerRef ? previousManufacturerRef : null;
  }
}
