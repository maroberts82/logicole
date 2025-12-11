import {Injectable} from '@angular/core';
import {SlepProject} from '../../models/slep-project';
import {LoggerService, NotificationService} from '@lc-services/*';
import {ProjectManagementApiService} from './project-management-api.service';
import {SlepLot} from '../../models/slep-lot';
import {DatePipe} from '@angular/common';

@Injectable()
export class ProjectManagementStateService {

  private static statusTesting = 'TESTING';
  private static statusFailed = 'FAILED TESTING - RETURN FOR CREDIT OR DESTROY';
  private static statusTestedExtended = 'TESTED - EXTENDED';
  private static statusTestedExtendedFinalBudgetToReplace = 'TESTED - EXTENDED - FINAL. BUDGET TO REPLACE';
  private static statusTestedNotExtended = 'TESTED - NOT EXTENDED';

  public allProjectsView: Array<SlepProject> = [];
  public displayedProjectsView: Array<SlepProject> = [];

  public allAssignedLotsView: Array<SlepLot> = [];
  public displayedAssignedLotsView: Array<SlepLot> = [];

  public allLotsToVerify: Array<SlepLot> = [];
  public displayedLotsToVerify: Array<SlepLot> = [];
  public selectedLotsToVerify: Array<SlepLot> = [];

  public allLotsToEdit: Array<SlepLot> = [];
  public displayedLotsToEdit: Array<SlepLot> = [];
  public selectedLotsToEdit: Array<SlepLot> = [];

  public allLotsToAddToExistingProject: Array<SlepLot> = [];
  public displayedLotsToAddToExistingProject: Array<SlepLot> = [];
  public selectedLotsToAddToExistingProject: Array<SlepLot> = [];
  public newLotsToAddToExistingProject: Array<SlepLot> = [];

  public allNewLots: Array<SlepLot> = [];
  public displayedNewLots: Array<SlepLot> = [];

  public allNewLotsToAdd: Array<SlepLot> = [];
  public displayedNewLotsToAdd: Array<SlepLot> = [];
  public selectedNewLotsToAdd: Array<SlepLot> = [];

  public newLotsRepopulateNeeded: boolean;

  public fdaLotStatusList: Array<any> = [];

  private serviceName: string = 'ProjectManagementStateService';

  constructor(private logger: LoggerService,
              private projectManagementApiService: ProjectManagementApiService,
              private notificationService: NotificationService,
              private datePipe: DatePipe) {

    this.logger.debug(`${this.serviceName} - Start`);
  }

  public static isEmpty(stringToCheck: string) {
    if (stringToCheck) {
      if (stringToCheck !== '') {
        if (stringToCheck.length > 0) {
          return false;
        }
      }
    }
    return true;
  }

  public static isFutureDate(date: string): boolean {
    if (date) {
      return new Date(date).getTime() > new Date().getTime();
    }
    return false;
  }

  public static isFirstDateOlder(date1: string, date2: string, allowEqual: boolean): boolean {
    if (date1 && date2) {
      if (allowEqual) {
        return new Date(date1).getTime() <= new Date(date2).getTime();
      } else {
        return new Date(date1).getTime() < new Date(date2).getTime();
      }
    }
    return false;
  }

  public static setIsNew(lotToSet: SlepLot, list: SlepLot[], isNew: boolean) {
    const index = list.findIndex(lot => lot.lotNum === lotToSet.lotNum);
    list[index].isNew = isNew;
  }

  public static setIsEditing(lotToSet: SlepLot, list: SlepLot[], isNew: boolean) {
    const index = list.findIndex(lot => lot.lotNum === lotToSet.lotNum);
    list[index].isEditing = isNew;
  }

  public static setVerificationStatus(lotToSet: SlepLot, list: SlepLot[], verificationStatus: string) {
    const index = list.findIndex(lot => lot.lotNum === lotToSet.lotNum);
    list[index].verificationStatus = verificationStatus;
  }

  public static setNewExpirationDateFormatted(lotToSet: SlepLot, list: SlepLot[], newExpDateFormatted: string) {
    const index = list.findIndex(lot => lot.lotNum === lotToSet.lotNum);
    list[index].newExpDateFormatted = newExpDateFormatted;
  }

  public static setFDADecisionDateFormatted(lotToSet: SlepLot, list: SlepLot[], fdaDecisionDateFormatted: string) {
    const index = list.findIndex(lot => lot.lotNum === lotToSet.lotNum);
    list[index].fdaDecisionDateFormatted = fdaDecisionDateFormatted;
  }

  public createFdaLotStatusArray(fdaLotStatusList: Array<any>): void {
    const fdaLotStatusArr: Array<string> = [];
    for (let i = 0; i < fdaLotStatusList.length; i++) {
      fdaLotStatusArr.push(fdaLotStatusList[i].statusDescription);
    }
    this.fdaLotStatusList = fdaLotStatusArr;
  }

  public isLotValid(slepLot: SlepLot, showNotifications: boolean, isBulkUpdate: boolean): boolean {

    let isValid: boolean = true;

    let isExtended: boolean = false;
    let isTesting: boolean = false;
    let isFailed: boolean = false;
    let isTestedNotExtended: boolean = false;

    if (slepLot.fdaStatus !== null) {
      if (slepLot.fdaStatus === ProjectManagementStateService.statusTesting) {
        isTesting = true;
      } else if (slepLot.fdaStatus === ProjectManagementStateService.statusFailed) {
        isFailed = true;
      } else if (slepLot.fdaStatus === ProjectManagementStateService.statusTestedExtended || slepLot.status === ProjectManagementStateService.statusTestedExtendedFinalBudgetToReplace) {
        isExtended = true;
      } else if (slepLot.fdaStatus === ProjectManagementStateService.statusTestedNotExtended) {
        isTestedNotExtended = true;
      }
    }

    if (!this.isNewLotStatusValid(slepLot, showNotifications)) {
      isValid = false;
    }

    if (!this.isNewExpirationDateValid(slepLot, isFailed, isExtended, isTestedNotExtended, isTesting, showNotifications, isBulkUpdate)) {
      isValid = false;
    }

    if (!this.isFdaDecisionValid(slepLot, showNotifications)) {
      isValid = false;
    }

    if (!this.isFdaDecisionDateValid(slepLot, isFailed, isExtended, isTestedNotExtended, isTesting, showNotifications)) {
      isValid = false;
    }

    return isValid;
  }

  private isNewLotStatusValid(slepLot: SlepLot, showNotifications: boolean): boolean {
    if (ProjectManagementStateService.isEmpty(slepLot.fdaStatus)) {
      if (showNotifications) {
        this.notificationService.warningMsg('New Lot Status is required.');
      }
      return false;
    }
    return true;
  }

  private isNewExpirationDateValid(slepLot: SlepLot, isFailed: boolean, isExtended: boolean, isTestedNotExtended: boolean,
                                   isTesting: boolean, showNotifications: boolean, isBulkUpdate: boolean): boolean {

    let isValid = true;

    slepLot.newExpDate = this.datePipe.transform(slepLot.newExpDate, 'MM/dd/yyyy');

    if (ProjectManagementStateService.isEmpty(slepLot.newExpDate)) {
      if (isFailed || isExtended) {
        if (showNotifications) {
          this.notificationService.warningMsg('New Expiration Date is required if New Lot Status is ' + ProjectManagementStateService.statusFailed +
            ', ' + ProjectManagementStateService.statusTestedExtended + ', or ' + ProjectManagementStateService.statusTestedExtendedFinalBudgetToReplace + '.');
        }
        isValid = false;
      }
    } else {
      if (isTestedNotExtended || isTesting) {
        if (showNotifications) {
          this.notificationService.warningMsg(
            'New Expiration Date is not allowed if New Lot Status is ' + ProjectManagementStateService.statusTestedNotExtended + ' or ' + ProjectManagementStateService.statusTesting + '.');
        }
        isValid = false;
      } else if (!isBulkUpdate && isFailed && ProjectManagementStateService.isFirstDateOlder(slepLot.expDate, slepLot.newExpDate, true)) {
        if (showNotifications) {
          this.notificationService.warningMsg('For Lot(s) with New Lot Status of  ' + ProjectManagementStateService.statusFailed +
            ', New Expiration Date must be prior to or equal to the Current Expiration Date.');
        }
        isValid = false;
      } else if (!isBulkUpdate && isExtended && ProjectManagementStateService.isFirstDateOlder(slepLot.newExpDate, slepLot.origExpDate, true)) {
        if (showNotifications) {
          this.notificationService.warningMsg(
            'For Lot(s) with New Lot Status of ' + ProjectManagementStateService.statusTestedExtended + ' or ' + ProjectManagementStateService.statusTestedExtendedFinalBudgetToReplace +
            ', New Expiration Date must be after the Original Expiration Date.');
        }
        isValid = false;
      }
    }

    return isValid;
  }

  private isFdaDecisionValid(slepLot: SlepLot, showNotifications): boolean {
    let isValid = true;

    if (ProjectManagementStateService.isEmpty(slepLot.fdaDecision)) {
      if (showNotifications) {
        this.notificationService.warningMsg('FDA Decision is required.');
      }
      isValid = false;
    }

    return isValid;
  }

  private isFdaDecisionDateValid(slepLot: SlepLot, isFailed: boolean, isExtended: boolean,  isTestedNotExtended: boolean, isTesting: boolean, showNotifications: boolean): boolean {

    let isValid = true;

    slepLot.fdaDecisionDate = this.datePipe.transform(slepLot.fdaDecisionDate, 'MM/dd/yyyy');

    if (ProjectManagementStateService.isEmpty(slepLot.fdaDecisionDate)) {
      if (isFailed || isExtended || isTestedNotExtended) {
        if (showNotifications) {
          this.notificationService.warningMsg('FDA Decision Date is required if New Lot Status is ' + ProjectManagementStateService.statusTestedExtended + ', ' +
            ProjectManagementStateService.statusTestedExtendedFinalBudgetToReplace + ', ' + ProjectManagementStateService.statusFailed + ', ' + ProjectManagementStateService.statusTestedNotExtended + '.');
        }
        isValid = false;
      }
    } else {
      if (ProjectManagementStateService.isFutureDate(slepLot.fdaDecisionDate)) {
        if (showNotifications) {
          this.notificationService.warningMsg('FDA Decision Date must be today\'s date or a past date. It cannot be a future date.');
        }
        isValid = false;
      }
      if (isTesting) {
        if (showNotifications) {
          this.notificationService.warningMsg('FDA Decision Date is not allowed if New Lot Status is ' + ProjectManagementStateService.statusTesting + '.');
        }
        isValid = false;
      }
    }

    return isValid;
  }
}
