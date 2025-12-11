import {Component, OnInit, ViewChild} from '@angular/core';
import {DatePipe} from '@angular/common';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {SlepApiService} from '../../services/slep-api.service';
import {SlepNsn} from '../../models/slep-nsn';
import {NsnManagementApiService} from '../services/nsn-management-api.service';
import {NsnManagementStateService} from '../services/nsn-management-state.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'app-add-nsn',
  templateUrl: './add-nsn.component.html'
})
export class AddNsnComponent implements OnInit {
  @ViewChild('addNsnForm', { static: true }) public addNsnForm: NgForm;
  public submitting: boolean = false;
  public slepNsn: SlepNsn = new SlepNsn();
  public unitOfIssueCodeList: Array<any> = [];
  public selectedUnitOfIssueCode: string = '';

  constructor(private datePipe: DatePipe,
              private loggerService: LoggerService,
              private notificationService: NotificationService,
              private nsnManagementApiService: NsnManagementApiService,
              private nsnManagementStateService: NsnManagementStateService,
              private slepApiService: SlepApiService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.initUnitOfIssueCodeList();
  }

  public initUnitOfIssueCodeList(): void {
    this.slepApiService.getPackageUnitList().subscribe(result => {
      for (let i: number = 0; i < result.length; i++) {
        const record: any = result[i];
        this.unitOfIssueCodeList.push({
          optionValue: record.dodPackUnit + ' - ' + record.packText,
          dodPackUnit: record.dodPackUnit,
          packText: record.packText
        });
      }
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

  public submit(): void {
    if (this.isAddNsnFormValid()) {
      this.addNsn();
    } else {
      this.submitting = false;
    }
  }

  private isAddNsnFormValid(): boolean {
    let isValid: boolean = false;
    const errorMessage = this.utilService.getFormValidationError(this.addNsnForm);

    if (errorMessage != null) {
      this.notificationService.errorMsgWithHtml(errorMessage);
    } else {
      isValid = true;
    }

    return isValid;
  }

  private addNsn(): void {
    this.nsnManagementApiService.addNsn(this.slepNsn).subscribe(() => {
      this.notificationService.successMsg('New NSN has been submitted.');
      this.submitting = false;
      this.goToNsnManagement();
    }, () => {
      this.submitting = false;
    });
  }
}
