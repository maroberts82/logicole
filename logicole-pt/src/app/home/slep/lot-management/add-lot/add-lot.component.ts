import {Component, OnInit, ViewChild} from '@angular/core';
import {DatePipe} from '@angular/common';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SlepNsnStatusService} from '../../services/slep-nsn-status.service';
import {SlepApiService} from '../../services/slep-api.service';
import {SlepLot} from '../../models/slep-lot';
import {LotManagementApiService} from '../services/lot-management-api.service';
import {LotManagementStateService} from '../services/lot-management-state.service';
import {NgForm} from '@angular/forms';
import {NsnManagementApiService} from '../../nsn-management/services/nsn-management-api.service';
import {SiteManagementApiService} from '../../site-management/services/site-management-api.service';
import {UtilService} from '../../../../services/util.service';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'app-add-lot',
  templateUrl: './add-lot.component.html'
})
export class AddLotComponent implements OnInit {
  @ViewChild('addLotNumberForm') public addLotNumberForm: NgForm;

  public slepLot: SlepLot = new SlepLot();

  public nsnNomenclatureList: Array<any> = [];
  public dodaacList: Array<any> = [];
  public manufacturerList: Array<string> = [];

  public selectedNsnNomenclature: string = '';
  public selectedDodaac: string = '';
  public selectedManufacturer: string = '';
  public selectedOrigExpDate: any = new Date();

  public submitting: boolean = false;
  public hasAddManufacturerPermission: boolean;
  public hasBypassRequiredLotFieldsPermission: boolean;
  public isSlepAccessGranted: boolean;

  constructor(private datePipe: DatePipe,
              private loggerService: LoggerService,
              private lotManagementApiService: LotManagementApiService,
              private lotManagementStateService: LotManagementStateService,
              private notificationService: NotificationService,
              private nsnManagementApiService: NsnManagementApiService,
              private permissionService: PermissionService,
              private siteManagementApiService: SiteManagementApiService,
              private slepService: SlepNsnStatusService,
              private slepApiService: SlepApiService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    // Do not allow users to access SLEP content if they are not a SLEP DoD Program Manager or SLEP Read-only
    // and do not have a SLEP user profile assigned
    this.slepApiService.getUser().subscribe(user => {
      this.isSlepAccessGranted = this.permissionService.checkElements(ElementConstants.SLEP_ACCESS_GRANTED) || user['slepUserProfile'] != null;

      if (this.isSlepAccessGranted) {
        this.hasAddManufacturerPermission = this.permissionService.checkElements(ElementConstants.SLEP_ADD_MANUFACTURER);
        this.hasBypassRequiredLotFieldsPermission = this.permissionService.checkElements(ElementConstants.SLEP_BYPASS_REQUIRED_LOT_FIELDS);
        this.initNsnNomenclatureList();
        this.initDoDAACList();
        this.initManufacturerList();
        //  Since we're providing a default date, the user may just go with that, in which case
        //  setOrigExpDate() won't get called, and we'll end up with NULL in the origExpDate field.
        this.slepLot.origExpDate = this.datePipe.transform(this.selectedOrigExpDate, 'MM/dd/yyyy');
      }
    });
  }

  public initNsnNomenclatureList(): void {
    this.nsnManagementApiService.getNsnList([], [this.slepService.ACTIVE]).subscribe(result => {
      for (let i: number = 0; i < result.length; i++) {
        const record: any = result[i];
        this.nsnNomenclatureList.push({
          optionValue: record.nsn + ' - ' + record.nomenclature,
          nsn: record.nsn,
          nsnStatus: record.nsnStatus,
          nomenclature: record.nomenclature
        });
      }
    });
  }

  public initDoDAACList(): void {
    this.siteManagementApiService.getDoDAACList([], [], [true]).subscribe(result => {
      for (let i: number = 0; i < result.length; i++) {
        const record: any = result[i];
        this.dodaacList.push({
          optionValue: record.dodaacId + ' - ' + record.dodaacName,
          dodaacId: record.dodaacId,
          dodaacName: record.dodaacName
        });
      }

      // If there is only one available DoDAAC, set it automatically
      if (this.dodaacList.length === 1) {
        this.selectedDodaac = this.dodaacList[0].optionValue;
        this.slepLot.addedDodaacId = this.dodaacList[0].dodaacId;
      }
    });
  }

  public initManufacturerList(): void {
    this.slepApiService.getManufacturerList().subscribe(result => {
      this.manufacturerList = result;
      setTimeout(() => {
        this.addLotNumberForm.form.controls['manufacturer'].markAsPristine();
      });
    });
  }

  public setNsnAndNomenclature(nsnNomenclature: any): void {
    if (!nsnNomenclature) {
      this.slepLot.nsn = '';
      this.slepLot.nomenclature = '';
    } else if (typeof nsnNomenclature === 'string') {
      for (let i: number = 0; i < this.nsnNomenclatureList.length; i++) {
        if (this.nsnNomenclatureList[i].optionValue === nsnNomenclature) {
          this.slepLot.nsn = this.nsnNomenclatureList[i].nsn;
          this.slepLot.nomenclature = this.nsnNomenclatureList[i].nomenclature;
          break;
        }
      }
    } else {
      this.slepLot.nsn = nsnNomenclature.nsn;
      this.slepLot.nomenclature = nsnNomenclature.nomenclature;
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

  public convertManufModelToUppercase(newValue: string): void {
    if (newValue != null && newValue !== '') {
      this.selectedManufacturer = newValue.toUpperCase();
    }
  }

  public setOrigExpDate(newValue?): void {
    const date = newValue;
    if (date && date.toString() !== 'Invalid Date') {
      this.slepLot.origExpDate = this.datePipe.transform(date, 'MM/dd/yyyy');
    } else {
      this.slepLot.origExpDate = null;
    }
  }

  public goToLotManagement(): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_LOT_MANAGEMENT, null, true);
  }

  public goToMyDashboard(): void {
    this.stateNavigationService.navigateToState(RouteConstants.MY_DASHBOARD);
  }

  public submit(): void {
    if (this.isAddLotFormValid()) {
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
          this.addLot();

          // Update the list of manufacturers after adding new manufacturer
          this.initManufacturerList();
        }, () => {
          this.submitting = false;
        });
      } else {
        this.addLot();
      }
    } else {
      this.submitting = false;
    }
  }

  private isAddLotFormValid(): boolean {
    let isValid: boolean = false;
    let errorMessage = this.utilService.getFormValidationError(this.addLotNumberForm);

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

  private addLot(): void {
    this.lotManagementApiService.addLotNumber(this.slepLot).subscribe(() => {
      this.notificationService.successMsg('New lot has been submitted. Now pending approval.');
      this.submitting = false;
      this.goToLotManagement();
    }, () => {
      this.submitting = false;
    });
  }
}
