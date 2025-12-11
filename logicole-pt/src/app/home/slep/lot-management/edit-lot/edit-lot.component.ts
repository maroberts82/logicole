import {Component, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {DatePipe} from '@angular/common';
import {BsModalRef, BsModalService} from 'ngx-bootstrap/modal';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepApiService} from '../../services/slep-api.service';
import {LotManagementApiService} from '../services/lot-management-api.service';
import {SlepLot} from '../../models/slep-lot';
import {LcSlepModalComponent} from '../../components/lc-slep-modal/lc-slep-modal.component';
import {SiteManagementApiService} from '../../site-management/services/site-management-api.service';
import {SlepUnsavedChangesService} from '../../services/slep-unsaved-changes.service';
import {UtilService} from '../../../../services/util.service';
import {PermissionService} from '../../../../services/permission.service';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'app-edit-lot',
  templateUrl: './edit-lot.component.html'
})
export class EditLotComponent implements OnInit {
  @ViewChild('editLotNumberForm') public editLotNumberForm: NgForm;

  private transitionParams: any;

  public slepLot: SlepLot = new SlepLot();
  public slepLotBeforeEdit: SlepLot = new SlepLot();

  public dodaacList: Array<any> = [];
  public manufacturerList: Array<string> = [];
  public lotStatusList: Array<string> = [];

  public selectedNsnNomenclature: string = '';
  public selectedDodaac: string = '';
  public selectedManufacturer: string = '';
  public selectedOrigExpDate: any;
  public selectedExpDate: any;

  public submitting: boolean = false;
  public hasAddManufacturerPermission: boolean;
  public hasBypassRequiredLotFieldsPermission: boolean;
  public hasEditApprovedLotPermission: boolean;
  public isApprovedLot: boolean;
  public formHasUnsavedChanges: boolean = false;

  constructor(private datePipe: DatePipe,
              private loggerService: LoggerService,
              private lotManagementApiService: LotManagementApiService,
              private modalService: BsModalService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private siteManagementApiService: SiteManagementApiService,
              private slepApiService: SlepApiService,
              private slepUnsavedChangesService: SlepUnsavedChangesService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService,
              private transition: Transition) {
  }

  public ngOnInit(): void {

    this.transitionParams = this.transition.params();
    const slepLot = this.transitionParams.slepLot;

    if (slepLot) {

      this.hasAddManufacturerPermission = this.permissionService.checkElements(ElementConstants.SLEP_ADD_MANUFACTURER);
      this.hasBypassRequiredLotFieldsPermission = this.permissionService.checkElements(ElementConstants.SLEP_BYPASS_REQUIRED_LOT_FIELDS);
      this.hasEditApprovedLotPermission = this.permissionService.checkElements(ElementConstants.SLEP_EDIT_APPROVED_LOT);
      this.initDoDAACs();
      this.initManufacturerList();
      this.initLotStatusList();

      this.lotManagementApiService.getLotNumberDetails(slepLot.nsn, slepLot.lotNum).subscribe(
        result => {
          this.slepLot = result;
          this.slepLotBeforeEdit = Object.assign({}, result);

          this.isApprovedLot = this.slepApiService.pendingStatuses.indexOf(this.slepLot.status) === -1;

          this.isValidNdc();

          this.selectedNsnNomenclature = this.slepLot.nsn + ' - ' + this.slepLot.nomenclature;
          this.selectedDodaac = this.slepLot.addedDodaacId;
          this.selectedManufacturer = this.slepLot.manufacturer;

          if (this.slepLot.origExpDate) {
            this.selectedOrigExpDate = new Date(this.slepLot.origExpDate);
          }

          if (this.slepLot.expDate) {
            this.selectedExpDate = new Date(this.slepLot.expDate);
          }
        }
      );
    }
  }

  public initDoDAACs(): void {
    this.siteManagementApiService.getDoDAACList([], [], [true]).subscribe(result => {
      for (let i: number = 0; i < result.length; i++) {
        const record: any = result[i];
        this.dodaacList.push({
          optionValue: record.dodaacId + ' - ' + record.dodaacName,
          dodaacId: record.dodaacId,
          dodaacName: record.dodaacName
        });
      }
    });
  }

  public initManufacturerList(): void {
    this.slepApiService.getManufacturerList().subscribe(result => {
      this.manufacturerList = result;
    });
  }

  public initLotStatusList(): void {
    for (let i: number = 0; i < this.slepApiService.lotStatusList.length; i++) {
      this.lotStatusList.push(this.slepApiService.lotStatusList[i].statusDescription);
    }
  }

  public setDodaac(dodaac: any): void {
    if (!dodaac) {
      this.slepLot.addedDodaacId = '';
    } else if (typeof dodaac === 'string') {
      for (let i: number = 0; i < this.dodaacList.length; i++) {
        if (this.dodaacList[i].optionValue === dodaac) {
          this.slepLot.addedDodaacId = this.dodaacList[i].dodaacId;
          break;
        }
      }
    } else {
      this.slepLot.addedDodaacId = dodaac.dodaacId;
    }
  }

  public setManufacturer(newValue: string): void {
    if (newValue != null && newValue !== '') {
      this.selectedManufacturer = newValue;
      this.slepLot.manufacturer = newValue.toUpperCase();
    } else {
      this.selectedManufacturer = '';
      this.slepLot.manufacturer = '';
    }
  }

  public setOrigExpDate(newValue: any): void {
    const date = newValue;
    if (date && date.toString() !== 'Invalid Date') {
      this.slepLot.origExpDate = this.datePipe.transform(date, 'MM/dd/yyyy');
    } else {
      this.slepLot.origExpDate = null;
    }
  }

  public submit(): void {
    this.submitting = true;

    if (this.isEditLotFormValid()) {
      this.submitting = false;

      const approvedManufacturers: Array<any> = this.manufacturerList;
      let isApprovedManufacturer: boolean = false;

      for (let i = 0; i < approvedManufacturers.length; i++) {
        const approvedManufacturer = approvedManufacturers[i];

        if (approvedManufacturer === this.slepLot.manufacturer) {
          isApprovedManufacturer = true;
          break;
        }
      }

      if (!isApprovedManufacturer && this.hasAddManufacturerPermission) {
        this.slepApiService.addManufacturer(this.slepLot.manufacturer).subscribe(() => {
          this.notificationService.successMsg('New Manufacturer has been added.');
          this.editLot();

          // Update the list of manufacturers after adding new manufacturer
          this.initManufacturerList();
        }, () => {
          this.submitting = false;
        });
      } else {
        this.editLot();
      }
    } else {
      this.submitting = false;
    }
  }

  public goToLotManagement(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_LOT_MANAGEMENT, null, true);
  }

  public detectIfFieldChanged(fieldName: string): void {
    if (this.slepLotBeforeEdit) {
      const control = this.editLotNumberForm.form.controls[fieldName];

      if (control != null) {
        const origValue = this.slepLotBeforeEdit[fieldName];
        const newValue = this.slepLot[fieldName];

        if (origValue === newValue) {
          control.markAsPristine();
          this.formHasUnsavedChanges = this.slepUnsavedChangesService.checkForUnsavedEdits(this.editLotNumberForm.form.controls);
        } else {
          if ((origValue == null || origValue === '') && (newValue == null || newValue === '')) {
            control.markAsPristine();
            this.formHasUnsavedChanges = this.slepUnsavedChangesService.checkForUnsavedEdits(this.editLotNumberForm.form.controls);
          } else {
            control.markAsDirty();
            this.formHasUnsavedChanges = true;
          }
        }
      }
    }
  }

  private isValidNdc(): boolean {
    // NDC must be XXXXX-XXXX-XX format
    const regex: RegExp = new RegExp('^[0-9]{5}\-[0-9]{4}\-[0-9]{2}$');
    return regex.test(this.slepLot.ndc);
  }

  private isEditLotFormValid(): boolean {
    let isValid: boolean = false;
    let errorMessage = this.utilService.getFormValidationError(this.editLotNumberForm);

    if (errorMessage != null) {
      if (errorMessage.includes('Manufacturer is a required field.')) {
        errorMessage = errorMessage + ' If you cannot locate the appropriate manufacturer, please use "-- Not Available --".';
      }
      this.notificationService.errorMsgWithHtml(errorMessage);
    } else {
      isValid = true;
    }

    return isValid;
  }

  private editLot(): void {
    this.lotManagementApiService.editLotNumber(this.slepLot).subscribe(() => {
      if (this.slepApiService.pendingStatuses.indexOf(this.slepLot.status) > -1) {
        this.notificationService.successMsg('Edited lot has been submitted. Now pending approval.');
      } else {
        this.notificationService.successMsg('Edited lot has been submitted.');
      }

      this.submitting = false;

      // Set current expiration date equal to original expiration date (only if the lot was originally pending)
      if (this.slepApiService.pendingStatuses.indexOf(this.slepLotBeforeEdit.status) > -1) {
        this.selectedExpDate = this.selectedOrigExpDate;
      }

      // Set form fields back to pristine
      this.slepLotBeforeEdit = Object.assign({}, this.slepLot);

      Object.keys(this.editLotNumberForm.controls).forEach(control => {
        this.detectIfFieldChanged(control);
      });
    }, () => {
      this.submitting = false;
    });
  }
}
