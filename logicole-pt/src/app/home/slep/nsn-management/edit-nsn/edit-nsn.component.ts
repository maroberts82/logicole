import {Component, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {DatePipe} from '@angular/common';
import {BsModalRef, BsModalService} from 'ngx-bootstrap/modal';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepNsnStatusService} from '../../services/slep-nsn-status.service';
import {SlepApiService} from '../../services/slep-api.service';
import {NsnManagementApiService} from '../services/nsn-management-api.service';
import {NsnManagementStateService} from '../services/nsn-management-state.service';
import {SlepNsn} from '../../models/slep-nsn';
import {LcSlepModalComponent} from '../../components/lc-slep-modal/lc-slep-modal.component';
import {SlepUnsavedChangesService} from '../../services/slep-unsaved-changes.service';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'app-edit-nsn',
  templateUrl: './edit-nsn.component.html'
})
export class EditNsnComponent implements OnInit {
  @ViewChild('editNsnForm') public editNsnForm: NgForm;
  public submitting: boolean = false;
  public loadingUnitOfIssueCodes: boolean = false;

  public formHasUnsavedChanges: boolean = false;
  public slepNsn: SlepNsn = new SlepNsn();
  public slepNsnBeforeEdit: SlepNsn = new SlepNsn();
  public unitOfIssueCodeList: Array<any> = [];
  public selectedUnitOfIssueCode: string = null;
  private unsavedChangesModal: BsModalRef;

  constructor(private datePipe: DatePipe,
              private loggerService: LoggerService,
              private modalService: BsModalService,
              private notificationService: NotificationService,
              private nsnManagementApiService: NsnManagementApiService,
              public nsnManagementStateService: NsnManagementStateService,
              public slepService: SlepNsnStatusService,
              private slepApiService: SlepApiService,
              private slepUnsavedChangesService: SlepUnsavedChangesService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    if (this.nsnManagementStateService.editSlepNsn) {
      this.slepNsn.nsnStatus = this.nsnManagementStateService.editSlepNsn.nsnStatus;

      this.nsnManagementApiService.getNsnList([this.nsnManagementStateService.editSlepNsn.nsn], []).subscribe(
        result => {
          this.slepNsn = result[0];
          this.slepNsnBeforeEdit = Object.assign({}, result[0]);

          this.initUnitOfIssueCodeList();
        });
    }
  }

  public initUnitOfIssueCodeList(): void {
    this.loadingUnitOfIssueCodes = true;
    this.slepApiService.getPackageUnitList().subscribe(result => {
      this.unitOfIssueCodeList = [];
      for (let i: number = 0; i < result.length; i++) {
        const record: any = result[i];
        this.unitOfIssueCodeList.push({
          optionValue: record.dodPackUnit + ' - ' + record.packText,
          dodPackUnit: record.dodPackUnit,
          packText: record.packText
        });

        if (record.dodPackUnit === this.slepNsn.unitOfIssueCode) {
          this.selectedUnitOfIssueCode = record.dodPackUnit + ' - ' + record.packText;
        }
      }

      this.utilService.sortByName(this.unitOfIssueCodeList, 'optionValue');

      if (this.slepNsn.unitOfIssueCode === 'N/A') {
        this.selectedUnitOfIssueCode = this.slepNsn.unitOfIssueCode;
      }

      this.loadingUnitOfIssueCodes = false;
    });
  }

  public setUnitOfIssueCode(unitOfIssue: any): void {
    if (!unitOfIssue) {
      this.slepNsn.unitOfIssueCode = '';
    } else if (typeof unitOfIssue === 'string') {
      for (let i: number = 0; i < this.unitOfIssueCodeList.length; i++) {
        if (this.unitOfIssueCodeList[i].optionValue === unitOfIssue) {
          this.slepNsn.unitOfIssueCode = this.unitOfIssueCodeList[i].dodPackUnit;
          break;
        }
      }
    } else {
      this.slepNsn.unitOfIssueCode = unitOfIssue.dodPackUnit;
    }
  }

  public goToNsnManagement(): void {
    this.stateNavigationService.navigateToState(RouteConstants.SLEP_NSN_MANAGEMENT);
  }

  public detectIfFieldChanged(fieldName: string): void {
    if (this.slepNsnBeforeEdit) {
      const control = this.editNsnForm.form.controls[fieldName];

      if (control != null) {
        const origValue = this.slepNsnBeforeEdit[fieldName];
        const newValue = this.slepNsn[fieldName];

        if (origValue === newValue) {
          control.markAsPristine();
          this.formHasUnsavedChanges = this.slepUnsavedChangesService.checkForUnsavedEdits(this.editNsnForm.form.controls);
        } else {
          if ((origValue == null || origValue === '') && (newValue == null || newValue === '')) {
            control.markAsPristine();
            this.formHasUnsavedChanges = this.slepUnsavedChangesService.checkForUnsavedEdits(this.editNsnForm.form.controls);
          } else {
            control.markAsDirty();
            this.formHasUnsavedChanges = true;
          }
        }
      }
    }
  }

  public submit(): void {
    this.submitting = true;

    if (this.isEditNsnFormValid()) {
      this.editNsn();
    } else {
      this.submitting = false;
    }
  }

  private isEditNsnFormValid(): boolean {
    let isValid: boolean = false;
    const errorMessage = this.utilService.getFormValidationError(this.editNsnForm);

    if (errorMessage != null) {
      this.notificationService.errorMsgWithHtml(errorMessage);
    } else {
      isValid = true;
    }

    return isValid;
  }

  private editNsn(): void {
    this.nsnManagementApiService.editNsn(this.slepNsn).subscribe(() => {
      this.notificationService.successMsg('Edited NSN has been submitted.');
      this.submitting = false;

      // Set form fields back to pristine
      this.slepNsnBeforeEdit = Object.assign({}, this.slepNsn);
      Object.keys(this.editNsnForm.controls).forEach(control => {
        this.detectIfFieldChanged(control);
      });
    }, () => {
      this.submitting = false;
    });
  }
}
