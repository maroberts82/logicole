import {Component, EventEmitter, Injectable, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NomenclatureSearchService} from '../../services/nomenclature-search.service';
import {NomenclatureDetailsService} from '../../services/nomenclature-details.service';
import {Transition} from '@uirouter/angular';
import {UtilService} from '../../../../../../services/util.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {AssetService} from '../../../../asset-management/services/asset.service';
import {Subject} from 'rxjs';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {AssetManagementBulkUpdateService} from '../../../../asset-management/services/asset-management-bulk-update.service';
import {Nomenclature} from '../../models/nomenclature.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../../services/permission.service';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'lc-nomenclature-details',
  templateUrl: './nomenclature-details.component.html'
})

@Injectable()

export class NomenclatureDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public editElement: string = ElementConstants.ASSET_NOMENCLATURE_EDIT;

  public canEditIsActive: boolean = false;

  public nomenclatureId: string = null;
  public nomenclature: Nomenclature = new Nomenclature();
  public isLoadingNomenclature: boolean = false;

  public currentPage: number = 1;

  @ViewChild('editNomenclatureForm') public editNomenclatureForm: NgForm;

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

  constructor(public assetClassificationService: AssetClassificationService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              private assetService: AssetService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              public nomenclatureDetailsService: NomenclatureDetailsService,
              private nomenclatureSearchService: NomenclatureSearchService,
              private notificationService: NotificationService,
              private transition: Transition,
              private utilService: UtilService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.getTransitionParams(this.transition.params());
    this.getNomenclatureById(this.nomenclatureId);
    this.canEditIsActive = this.permissionService.checkElements(this.editElement);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private getTransitionParams(params): void {
    if (params?.id) {
      this.nomenclatureId = params.id;
    } else {
      this.navigationService.navigateTo(RouteConstants.EQUIPMENT_NOMENCLATURE);
    }
  }

  private getNomenclatureById(nomenclatureId: string): void {
    this.isLoadingNomenclature = true;
    this.nomenclatureSearchService.getNomenclatureById(nomenclatureId)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingNomenclature = false)
      ).subscribe((result: Nomenclature) => {
        this.nomenclature = new Nomenclature(result);
      });
  }

  public onPageChanged(index: number): void {
    this.nomenclatureSearchService.currentNomenclatureChanged(index);

    const selectedNomenclature = this.assetManagementBulkUpdateService.selectedNomenclatures[index];
    this.getNomenclatureById(selectedNomenclature.id);
  }

  public onClickBack(): void {
    this.navigationService.back();
  }

  public isPaginationVisible(): boolean {
    return ((this.assetManagementBulkUpdateService.selectedNomenclatures && this.assetManagementBulkUpdateService.selectedNomenclatures.length > 1) &&
      !this.nomenclatureDetailsService.isEditingAnyComponent);
  }

  public showIsActiveMessageBox(isActive: boolean): void {
    const activeText: string = isActive ? 'Active' : 'Inactive';
    this.setIsActiveMessageBoxTitle = 'Set Inactive/Set Active Warning';
    this.setIsActiveMessageBoxText = 'This Nomenclature will set to ' + activeText + '. Select Yes to continue.';
    this.setIsActiveMessageBox.showDialog();
  }

  public confirmSetIsActive(value): void {
    if (value === 'Yes') {
      this.nomenclatureDetailsService.setNomenclatureIsActive(this.nomenclature.id, this.nomenclature.isActive)
        .pipe(takeUntil(this.destroy$))
        .subscribe(record => {
          this.nomenclature = record;
          const activeText = record.isActive ? 'Active' : 'Inactive';
          const nomenclatureString = record.nomenclatureCode + ' - ' + record.nomenclatureText;
          this.notificationService.successMsg(nomenclatureString + ' has been set to ' + activeText);
          this.setIsActiveMessageBox.hideDialog();
          this.nomenclatureSearchService.refreshNomenclatureSearch$.next(true);
        });
    } else {
      this.nomenclature.isActive = !this.nomenclature.isActive;
      this.setIsActiveMessageBox.hideDialog();
    }
  }

  public updateNomenclature(nomenclature: Nomenclature): void {
    this.nomenclature = new Nomenclature(nomenclature);
  }

}
