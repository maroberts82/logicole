import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {CustodianService} from '../../services/custodian.service';
import {Custodian} from '../../models/custodian.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {RouteCustodianConstants} from '../../constants/route-custodian.constants';
import {Transition} from '@uirouter/angular';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'custodian-details',
  templateUrl: './custodian-details.component.html',
  styles: []
})
export class CustodianDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public removeCustodianMessageBoxText: string = '';
  public removeCustodianMessageBoxTitle: string = '';
  @ViewChild('removeCustodianMessageBox')
  public removeCustodianMessageBox: LcMessageBoxComponent;
  public removeCustodianMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: false,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true,
    allowBackdropClickToClose: false,
    allowEscapeToClose: false
  };

  public isLoadingCustodian: boolean = false;

  constructor(public custodianService: CustodianService,
              private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private transition: Transition,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.getTransitionParams(this.transition.params());
    this.loadCustodianDetails(this.custodianService.currentCustodianRecord.id);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getTransitionParams(params): void {
    if (params?.id) {
      this.custodianService.currentCustodianRecord.id = params.id;
    } else {
      this.navigationService.navigateTo(RouteCustodianConstants.CUSTODIAN_MANAGEMENT);
    }
  }

  private loadCustodianDetails(custodianId: string): void {
    this.isLoadingCustodian = true;
    this.custodianService.currentCustodianRecord = new Custodian();

    this.custodianService.getCustodianRecordById(custodianId)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingCustodian = false)
      ).subscribe((custodian: Custodian) => {
      if (custodian) {
        this.custodianService.currentCustodianRecord = custodian;
      }
    });
  }

  public onGoBack(): void {
    this.navigationService.back();
  }

  public onRemoveCustodian(): void {
    this.removeCustodianMessageBoxTitle = 'Remove Custodian';
    this.removeCustodianMessageBoxText = 'This custodian will be removed. Select Yes to continue.';
    this.removeCustodianMessageBox.showDialog();
  }

  public confirmRemoveCustodian(value): void {
    if (value === 'Yes') {
      this.removeCustodian();
    } else {
      this.removeCustodianMessageBox.hideDialog();
    }
  }

  private removeCustodian(): void {
    this.custodianService.removeCustodian(this.custodianService.currentCustodianRecord.id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.removeCustodianMessageBox.hideDialog()))
      .subscribe(isRemoved => {
        if (isRemoved) {
          this.custodianService.currentCustodianRecord = new Custodian();
          this.notificationService.successMsg('Custodian removed');
          this.navigationService.navigateToState(RouteCustodianConstants.CUSTODIAN_MANAGEMENT);
        }
      });
  }
}
