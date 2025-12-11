import {
  AfterViewInit,
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnDestroy,
  OnInit,
  Output,
  ViewChild
} from '@angular/core';
import {Subject} from 'rxjs';
import {CustodianService} from '../../services/custodian.service';
import {UtilService} from '../../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {Custodian} from '../../models/custodian.model';
import {NotificationService} from '@lc-services/*';
import {CustodianDropdownOption} from '../../models/custodian-dropdown-option.model';
import {MessageBoxConfiguration, UserProfile} from '@lc-app-models';
import {CustodianApiService} from '../../services/custodian-api.service';
import {LcButtonComponent, LcMessageBoxComponent} from '@lc-common-components';

@Component({
  selector: 'lc-custodian-edit',
  templateUrl: './custodian-edit.component.html'
})
export class CustodianEditComponent implements OnInit, OnDestroy {
  @Output() public editChange: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public custodianCollapsed: boolean = false;

  public custodianCopy: Custodian;

  public custodianProfileOptions: CustodianDropdownOption[] = [];
  public isLoadingCustodianOptions: boolean = false;

  @ViewChild('cancelButtonComponent', { static: false }) public cancelButtonComponent: LcButtonComponent;
  @ViewChild('saveButtonComponent', { static: false }) public saveButtonComponent: LcButtonComponent;
  @ViewChild('editCustodianInformationForm') public editCustodianInformationForm: NgForm;

  public subcustodianAssignedMessageBoxText: string = 'Subcustodian(s) assigned. Would you like to keep Subcustodian(s)';
  @ViewChild('subcustodianAssignedMessageBox')
  public subcustodianAssignedMessageBox: LcMessageBoxComponent;
  public subcustodianAssignedMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: false,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true
  };

  constructor(private custodianApiService: CustodianApiService,
              public custodianService: CustodianService,
              public utilService: UtilService,
              private notificationService: NotificationService) { }

  public ngOnInit() {
    this.setCustodianCopy();
    this.loadCustodianUserList();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelCustodianEdit() {
    this.setCustodianCopy();
    this.editChange.emit(false);
  }

  public setCustodianCopy(): void {
    this.custodianCopy = this.utilService.deepCopy(this.custodianService.currentCustodianRecord);
  }

  public onSaveCustodianInformation(): void {
    if (this.editCustodianInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editCustodianInformationForm));
    } else {
      if (this.custodianCopy.profileRef.id !== this.custodianService.currentCustodianRecord.profileRef.id) {
        this.checkIfSubcustodianAssignedToCustomer();
      } else {
        this.save();
      }
    }
  }

  private save(): void {
    this.custodianService.saveCustodianInformation(this.custodianCopy)
      .pipe(takeUntil(this.destroy$))
      .subscribe((custodian) => {
        this.custodianService.currentCustodianRecord = custodian;
        this.notificationService.successMsg('Custodian information saved');
        this.editChange.emit(false);
      });
  }

  private checkIfSubcustodianAssignedToCustomer(): void {
    this.custodianApiService.checkIfSubcustodianAssignedToCustomer(this.custodianService.currentCustodianRecord.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((subcustodianAssigned) => {
        if (subcustodianAssigned) {
          this.subcustodianAssignedMessageBox.showDialog();
        } else {
          this.save();
        }
      });
  }

  public onClickSubcustodianAssignedMessageBox(value?: string): void {
    if (value.toLowerCase() === 'yes') {
      this.save();
    } else {
      this.removeAllSubcustodiansAtCustomer();
    }
    this.subcustodianAssignedMessageBox.hideDialog();
  }

  private removeAllSubcustodiansAtCustomer(): void {
    this.custodianApiService.removeAllSubcustodiansAtCustomer(this.custodianService.currentCustodianRecord.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(_ => {
        this.custodianService.refreshSubcustodianList$.next(true);
        this.save();
      });
  }

  public loadCustodianUserList(): void {
    this.isLoadingCustodianOptions = true;
    this.custodianApiService.getPotentialCustodianUserProfiles()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.isLoadingCustodianOptions = false; })
      ).subscribe((custodians: UserProfile[]) => {
      if (!this.utilService.isArrayNullOrEmpty(custodians)) {
        this.custodianProfileOptions = this.custodianService.buildCustodianDropdownOptions(custodians);
      } else {
        this.custodianProfileOptions = [];
      }

      if (this.custodianProfileOptions.filter(opt => opt.id === this.custodianCopy.profileRef.id).length < 1) {
        this.custodianProfileOptions.push(new CustodianDropdownOption({
          id: this.custodianCopy.profileRef.id,
          email: this.custodianCopy.email,
          phoneNumber: this.custodianCopy.phoneNumber,
          fullName: this.custodianCopy.profileRef.fullName
        }));
      }
    });
  }

  public setNameAndContactFields(selectedCustodianProfile: CustodianDropdownOption): void {
    this.custodianCopy = this.custodianService.setNameAndContactFields(selectedCustodianProfile, this.custodianCopy);
  }
}
