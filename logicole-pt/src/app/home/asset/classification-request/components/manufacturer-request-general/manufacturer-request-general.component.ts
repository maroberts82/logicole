import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {ManufacturerRequest} from '../../models/manufacturer-request.model';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ClassificationRequestStatus} from '../../models/classification-request-status.enum';
import {NgForm} from '@angular/forms';
import {PermissionService} from '../../../../../services/permission.service';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';

@Component({
  selector: 'lc-manufacturer-request-general',
  templateUrl: './manufacturer-request-general.component.html'
})
export class ManufacturerRequestGeneralComponent implements OnInit, OnDestroy {
  @Input() public editingCard: string = null;
  @Output() public editCardChange: EventEmitter<string> = new EventEmitter<string>();

  public readOnlyMode: boolean = false;
  public createNew: boolean = false;
  public showRejected: boolean = false;
  public showAccepted: boolean = false;
  public isSiteOwned: boolean = false;
  public isGeneralEditing: boolean = false;
  public isGeneralCollapsed: boolean = false;

  public editManufacturerRequest: ManufacturerRequest = new ManufacturerRequest();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('editGeneralInformationForm') public editGeneralInformationForm: NgForm;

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
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEditGeneralInformation() {
    this.isGeneralEditing = true;
    this.classificationRequestService.isEditingRequestDetails = true;
    this.editCardChange.emit('general');
    this.editManufacturerRequest = this.utilService.deepCopy(this.classificationRequestService.selectedManufacturerRequest);
  }

  public onSaveGeneralInformation() {
    if (this.editGeneralInformationForm.valid) {
      this.classificationRequestService.saveManufacturerRequest(this.classificationRequestService.selectedManufacturerRequest)
        .pipe(takeUntil(this.destroy$))
        .subscribe((manufacturer: ManufacturerRequest) => {
          this.classificationRequestService.setSelectedManufacturerRequest(manufacturer);
          this.classificationRequestService.setPreviousMfrRef();
          this.isGeneralEditing = false;
          this.classificationRequestService.isEditingRequestDetails = false;
          this.editCardChange.emit(null);
          this.notificationService.successMsg('Manufacturer Information saved');
        });
    } else {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editGeneralInformationForm));
    }
  }

  public onCancelGeneralInformationEdit() {
    this.isGeneralEditing = false;
    this.classificationRequestService.isEditingRequestDetails = false;
    this.editCardChange.emit(null);
    this.classificationRequestService.selectedManufacturerRequest = this.utilService.deepCopy(this.editManufacturerRequest);
  }

  private checkIfSiteOwned() {
    this.isSiteOwned = this.classificationRequestService.selectedManufacturerRequest.managedByNodeRef.id === this.loginService.getCurrentUser().profile.currentNodeRef.id;
  }

  public setEditCard(editing: string | null): void {
    this.editCardChange.emit(editing);
  }
}
