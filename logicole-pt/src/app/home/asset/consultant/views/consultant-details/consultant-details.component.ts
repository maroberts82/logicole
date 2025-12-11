import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {Transition} from '@uirouter/angular';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConsultantConstants} from '../../constants/element-consultant.constants';
import {ConsultantApiService} from '../../services/consultant-api.service';
import {Consultant} from '../../models/consultant.model';
import {RouteConsultantConstants} from '../../constants/route-consultant.constants';
import {ConsultantService} from '../../services/consultant.service';

@Component({
  selector: 'lc-consultant-details',
  templateUrl: './consultant-details.component.html',
  styleUrls: []
})
export class ConsultantDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoadingConsultant: boolean = false;
  public editElement: string = ElementConsultantConstants.CONSULTANT_EDIT;
  public canEditIsActive: boolean = false;

  public setIsActiveMessageBoxText: string = '';
  public setIsActiveMessageBoxTitle: string = '';
  @ViewChild('setIsActiveMessageBox')
  public setIsActiveMessageBox: LcMessageBoxComponent;
  public setIsActiveMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: false,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true,
    allowBackdropClickToClose: false,
    allowEscapeToClose: false
  };

  constructor(public consultantApiService: ConsultantApiService,
              public consultantService: ConsultantService,
              private transition: Transition,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService) { }

  public ngOnInit(): void {
    this.getTransitionParams(this.transition.params());
    this.canEditIsActive = this.permissionService.checkElements(this.editElement);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getConsultantById(id: string): void {
    this.isLoadingConsultant = true;
    this.consultantApiService.getConsultantById(id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingConsultant = false)
      ).subscribe((consultant: Consultant) => {
        this.consultantService.setSelectedConsultant(consultant);
      });
  }

  private getTransitionParams(params): void {
    if (params?.id) {
      this.getConsultantById(params.id);
    } else {
      this.navigationService.navigateTo(RouteConsultantConstants.CONSULTANT_MANAGEMENT);
    }
  }

  public showIsActiveMessageBox(isActive: boolean): void {
    this.setIsActiveMessageBoxTitle = 'Set Inactive/Set Active Warning';
    if (isActive) {
      this.setIsActiveMessageBoxText = 'This Consultant will be set to Active. Select Yes to continue.';
    } else {
      this.setIsActiveMessageBoxText = 'This Consultant will be set to Inactive. Select Yes to continue.';
    }
    this.setIsActiveMessageBox.showDialog();
  }

  public confirmSetIsActive(value): void {
    if (value === 'Yes') {
      this.consultantApiService.setConsultantIsActive(this.consultantService.selectedConsultant.id, this.consultantService.selectedConsultant.isActive)
        .pipe(takeUntil(this.destroy$))
        .subscribe((result: Consultant) => {
          this.consultantService.selectedConsultant = result;
          const activeText = result.isActive ? 'Active' : 'Inactive';
          this.notificationService.successMsg(`Consultant record has been set to ${activeText}`);
          this.setIsActiveMessageBox.hideDialog();
          this.consultantService.refreshConsultantSearch$.next(true);
        });
    } else {
      this.consultantService.selectedConsultant.isActive = !this.consultantService.selectedConsultant.isActive;
      this.setIsActiveMessageBox.hideDialog();
    }
  }

  public onClickBack(): void {
    this.navigationService.back();
  }

  public updateConsultant(consultant: Consultant): void {
    this.consultantService.setSelectedConsultant(consultant);
  }
}
