import {Injectable} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {InvReturn} from '../models/inv-return.model';
import {InvReturnApiService} from './inv-return-api.service';
import {RouteConstants} from '@lc-constants/*';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import { Subject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

@Injectable(
  {providedIn: 'root'}
)
export class InvReturnService {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public invReturns: InvReturn[] = [];

  public selectedReturn: InvReturn = new InvReturn();

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private invReturnApiService: InvReturnApiService,
              private loginService: LoginService, // TODO remove this
              private navigationService: StateNavigationService) {
    this.logger.debug(`starting InvReturnService`);
  }

  public getSelectedReturn(): InvReturn {
    return this.selectedReturn;
  }

  public setSelectedReturn(value: InvReturn) {
    this.selectedReturn = value;
  }

  public getDestructionMethods() {
    return this.invReturnApiService.getDestructionMethods().toPromise().then((methods) => {
      return methods;
    }, (error) => {
      this.notificationService.errorMsg('There was an error completing the request');
    });
  }

  public getReturnTypes() {
    return this.invReturnApiService.getReturnTypes().toPromise().then((returnTypes) => {
      return returnTypes;
    }, (error) => {
      this.notificationService.errorMsg('There was an error completing the request');
    });
  }

  public refreshReturns() {
    // TODO the BT knows who the current user is - change to get my returns
    return this.invReturnApiService.getReturnsByOrgId(this.loginService.getCurrentUserProfileNodeRefId())
      .pipe(takeUntil(this.destroy$))
      .subscribe((invReturns) => {
      this.invReturns = invReturns;
      // refresh the selected audit
      if (this.selectedReturn && this.selectedReturn.id) {
        for (const invReturn of this.invReturns) {
          if (this.selectedReturn.id === invReturn.id) {
            this.selectedReturn = invReturn;
            break;
          }
        }
      }
    });
  }

  public saveReturnInfo() {
    return this.invReturnApiService.saveReturnInfo(this.selectedReturn)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      this.notificationService.successMsg('The Return Information has been saved.');
      this.logger.debug(`InvReturnService saveReturnInfo = ${JSON.stringify(this.selectedReturn)}`);
      this.refreshReturns();
    }, (error) => {
      this.notificationService.errorMsg('There was an error completing the request');
    });
  }

  public saveReturnPickupInfo() {
    return this.invReturnApiService.saveReturnPickupInfo(this.selectedReturn)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      this.notificationService.successMsg('The Pickup Information has been saved.');
      this.refreshReturns();
      this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURN_ACTION_TYPE_DETAILS);
      this.logger.debug(`InvReturnService saveReturnPickupInfo = ${JSON.stringify(this.selectedReturn)}`);
    }, (error) => {
      this.notificationService.errorMsg('There was an error completing the request');
    });
  }

  public saveReturnDispositionInfo() {
    return this.invReturnApiService.saveReturnDispositionInfo(this.selectedReturn, this.selectedReturn.returnTypeRef.name)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      this.notificationService.successMsg('The Disposition Information has been saved.');
      this.refreshReturns();
      this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURN_FINAL_REVIEW);
      this.logger.debug(`InvReturnService saveReturnDispositionInfo = ${JSON.stringify(this.selectedReturn)}`);
    }, (error) => {
      this.notificationService.errorMsg('There was an error completing the request');
    });
  }

  public cancelReturn() {
    return this.invReturnApiService.cancelReturn(this.selectedReturn)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
      this.notificationService.successMsg('The return has been canceled.');
      this.refreshReturns();
      this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURNS);
      this.logger.debug(`InvReturnService cancelReturn = ${JSON.stringify(this.selectedReturn)}`);
    }, (error) => {
      this.notificationService.errorMsg('There was an error completing the request');
    });
  }

  public completeReturn() {
    return this.invReturnApiService.completeReturn(this.selectedReturn)
      .pipe(takeUntil(this.destroy$))
      .subscribe( (result) => {
      this.notificationService.successMsg('The return has been submitted.');
      this.refreshReturns();
      this.navigationService.navigateTo(RouteConstants.INVENTORY_RETURN_COMPLETE);
      this.logger.debug(`InvReturnService completeReturn = ${JSON.stringify(this.selectedReturn)}`);
    }, (error) => {
      this.notificationService.errorMsg('There was an error completing the request');
    });
  }
}
