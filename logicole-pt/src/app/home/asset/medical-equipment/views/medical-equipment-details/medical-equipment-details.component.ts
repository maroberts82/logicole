import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {CurrencyPipe, DecimalPipe} from '@angular/common';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';
import {RouteMedicalEquipmentConstants} from '../../constants/route-medical-equipment.constants';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {Transition} from '@uirouter/core';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementMedicalEquipmentConstants} from '../../constants/element-medical-equipment.constants';
import {MedicalEquipmentApiService} from '../../services/medical-equipment-api.service';
import {AssetAttachmentsComponent} from '../../../asset-management/components/asset-attachments/asset-attachments.component';
import {Asset} from '../../../asset-management/models/asset.model';
import {MedicalEquipmentAsset} from '../../models/medical-equipment-asset.model';
import {AssetManagementBulkUpdateService} from '../../../asset-management/services/asset-management-bulk-update.service';
import {RouteConstants} from '@lc-constants/*';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {RouteModalityConstants} from '../../../modality/constants/route-modality.constants';
import {FundCodeRef} from '../../../../finance/models/fund-code-ref.model';

@Component({
  selector: 'lc-medical-equipment-details',
  templateUrl: './medical-equipment-details.component.html',
  providers: [DecimalPipe]
})
export class MedicalEquipmentDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public canEditIsActive: boolean = false;
  public isECNEditing: boolean = false;

  public currentPage: number = 1;

  public modalityId: string;
  public modalityName: string;

  public editElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_EDIT_ME;
  public lossElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_LOSS;
  public transferElement: string = ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_TRANSFER;

  public equipmentRecord: Asset;
  public equipmentRecordCopy: Asset;
  public selectedEquipment: Asset;

  @ViewChild('assetAttachmentsComponent') private assetAttachmentsComponent: AssetAttachmentsComponent;

  constructor(private currencyPipe: CurrencyPipe,
              private decimalPipe: DecimalPipe,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private transition: Transition,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              public loginService: LoginService,
              public medicalEquipmentService: MedicalEquipmentService,
              public medicalEquipmentApiService: MedicalEquipmentApiService,
              public nomenclatureDetailsService: NomenclatureDetailsService,
              public utilService: UtilService) {
    this.medicalEquipmentService.editingAnyComponent = false;
  }

  public ngOnInit() {
    if (this.transition.params() && this.transition.params().id) {
      const assetId = this.transition.params().id;
      this.loadMERecordDetails(assetId);
      this.checkPermissions();
    } else if (this.medicalEquipmentService.selectedEquipment
      && !this.utilService.isStringNullOrEmpty(this.medicalEquipmentService.selectedEquipment.id)) {
      this.loadMERecordDetails(this.medicalEquipmentService.selectedEquipment.id);
      this.checkPermissions();
    } else {
      this.navigationService.navigateToState(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public isPaginationVisible(): boolean {
    return ((this.assetManagementBulkUpdateService.selectedMEs && this.assetManagementBulkUpdateService.selectedMEs.length > 1) &&
      !this.medicalEquipmentService.editingAnyComponent);
  }

  public onGoBack(): void {
    this.medicalEquipmentService.selectedEquipment = new Asset();
    this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset = new MedicalEquipmentAsset();
    this.navigationService.back();
  }

  public onGoToCatalogDetails() {}

  public onGoToModalityDetails() {
    this.navigationService.navigateToStateWithDataParameters(RouteModalityConstants.MODALITY_DETAILS, {
      'id': this.modalityId,
    });
  }

  public onGoToNomenclatureDetails() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_NOMENCLATURE_DETAILS, {
      'id': this.medicalEquipmentService.selectedEquipment.nomenclatureRef?.id,
    });
  }

  public onGoToOrganizationDetails() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ORGANIZATION_VIEW, {
      'id': this.medicalEquipmentService.selectedEquipment.managedByNodeRef?.organizationIdentifier,
    });
    // this.navigationService.navigateToState(RouteConstants.ORGANIZATION_VIEW);
  }

  public onGoToProductDetails() {}

  public onPageChanged(index: number): void {
    this.medicalEquipmentService.currentMEChanged(index);

    const selectedME = this.assetManagementBulkUpdateService.selectedMEs[index];
    this.loadMERecordDetails(selectedME.id);
  }

  public onLoss() {
    const medicalEquipment = this.medicalEquipmentService.selectedEquipment;
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_SELECT, {medicalEquipment});
  }

  public onTransfer() {
    if (this.loginService.getCurrentUser().profile.nodeTypeRef.name === 'Site') {
      const medicalEquipment = this.medicalEquipmentService.selectedEquipment;
      this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_SELECT, {medicalEquipment});
    } else {
      this.notificationService.errorMsg('Must be logged on with a site level profile to transfer medical equipment.');
    }
  }

  public scrollToTop(): void {
    window.scrollTo(0, 0);
  }

  private checkPermissions() {
    this.canEditIsActive = this.permissionService.checkElements(ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT_EDIT_ME);
  }

  private getModalityRefByNomenclatureId() {
    this.nomenclatureDetailsService.getModalityRefByNomenclatureId(this.medicalEquipmentService.selectedEquipment.nomenclatureRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(modalityRef => {
        if (modalityRef) {
          this.modalityId = modalityRef.id;
          this.modalityName = modalityRef.name;
        }
      });
  }

  private loadMERecordDetails(assetId: string): void {
    this.medicalEquipmentService.getMEAssetRecordById(assetId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(meAsset => {
        if (meAsset) {
          this.medicalEquipmentService.selectedEquipment = meAsset;
          const acquisitionFundCodeRef: FundCodeRef = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.generalInformation.acquisitionFundCodeRef);
          this.medicalEquipmentService.selectedEquipment.medicalEquipmentAsset.generalInformation.acquisitionFundCodeRef.codeAndDescription = [acquisitionFundCodeRef.code, acquisitionFundCodeRef.description].filter(Boolean).join(' - ');

          this.loadDetails();
        } else {
          this.navigationService.navigateToState(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT);
        }
      });
  }

  private loadDetails(): void {
    this.medicalEquipmentService.refreshSoftwareList.next(true);
    this.getModalityRefByNomenclatureId();
  }
}
