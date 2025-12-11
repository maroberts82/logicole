import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ModalityService} from '../../services/modality.service';
import {Observable, Subject} from 'rxjs';
import {Transition} from '@uirouter/angular';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {RouteModalityConstants} from '../../constants/route-modality.constants';
import {takeUntil, tap} from 'rxjs/operators';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {Modality} from '../../models/modality.model';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementModalityConstants} from '../../constants/element-modality.constants';
import {Consultant} from '../../../consultant/models/consultant.model';

@Component({
  selector: 'lc-modality-details',
  templateUrl: './modality-details.component.html',
  styleUrls: []
})
export class ModalityDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isLoadingModality: boolean = false;
  public editElement: string = ElementModalityConstants.MODALITY_EDIT;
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

  constructor(public modalityService: ModalityService,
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

  public getModalityById(id: string): void {
    this.isLoadingModality = true;
    this.modalityService.getModalityById(id)
      .pipe(takeUntil(this.destroy$),
        tap((modality: Modality) => {
            this.getNomenclaturesByModalityId(modality?.id);
            this.getConsultantsByModalityId(modality?.id);
        })
      ).subscribe(modality => {
        this.modalityService.setSelectedModality(modality);
        this.isLoadingModality = false;
      });
  }

  public getNomenclaturesByModalityId(id: string): void {
    if (id) {
      this.modalityService.getNomenclaturesByModality(id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(nomeclatures => {
          this.modalityService.setSelectedNomenclatures(nomeclatures);
        });
    }
  }

  public getConsultantsByModalityId(id: string): void {
    if (id) {
      this.modalityService.getConsultantsByModality(id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((consultants: Consultant[]) => {
          this.modalityService.setSelectedConsultants(consultants);
        });
    }
  }

  private getTransitionParams(params): void {
    if (params?.id) {
      this.getModalityById(params.id);
    } else {
      this.navigationService.navigateTo(RouteModalityConstants.MODALITY_MANAGEMENT);
    }
  }

  public showIsActiveMessageBox(isActive: boolean): void {
    this.setIsActiveMessageBoxTitle = 'Set Inactive/Set Active Warning';
    if (isActive) {
      this.setIsActiveMessageBoxText = 'This Modality will be set to Active. Select Yes to continue.';
    } else {
      this.modalityService.getNomenclatureCountByModalityId(this.modalityService.selectedModality.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((result: number) => {
          this.setIsActiveMessageBoxText = (result > 0)
            ? `This Modality will be set to Inactive and will be removed from ${result} Nomenclature ${result === 1 ? 'record' : 'records'}. Select Yes to continue.`
            : 'This Modality will be set to Inactive. Select Yes to continue.';
        });
    }
    this.setIsActiveMessageBox.showDialog();
  }

  public confirmSetIsActive(value): void {
    if (value === 'Yes') {
      this.modalityService.setModalityIsActive(this.modalityService.selectedModality.id, this.modalityService.selectedModality.isActive)
        .pipe(takeUntil(this.destroy$))
        .subscribe((result: Modality) => {
          this.updateModality(result);
          const activeText = result.isActive ? 'Active' : 'Inactive';
          const modalityName = result.name;
          this.notificationService.successMsg(`${modalityName} has been set to ${activeText}`);
          this.setIsActiveMessageBox.hideDialog();
          this.modalityService.refreshModalitySearch$.next(true);
        });
    } else {
      this.modalityService.selectedModality.isActive = !this.modalityService.selectedModality.isActive;
      this.setIsActiveMessageBox.hideDialog();
    }
  }

  public onClickBack(): void {
    this.navigationService.back();
  }

  public updateModality(modality: Modality): void {
    this.modalityService.setSelectedModality(modality);
    this.getNomenclaturesByModalityId(modality.id);
    this.getConsultantsByModalityId(modality.id);
  }
}
