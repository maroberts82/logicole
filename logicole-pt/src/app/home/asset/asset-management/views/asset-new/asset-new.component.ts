import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AssetService} from '../../services/asset.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {LoggerService, NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {NomenclatureDetailsService} from '../../../classification/nomenclature/services/nomenclature-details.service';
import {Asset} from '../../models/asset.model';
import {RouteConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {AssetConditionAssessment} from '../../models/asset-condition-assessment.model';

@Component({
  selector: 'lc-asset-new',
  templateUrl: './asset-new.component.html'
})
export class AssetNewComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public newAssessment: AssetConditionAssessment = new AssetConditionAssessment();

  @ViewChild('newAssetForm') public newAssetForm: NgForm;

  constructor(private navigationService: StateNavigationService,
              private logger: LoggerService,
              private nomenclatureDetailsService: NomenclatureDetailsService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public assetService: AssetService) {
  }

  public ngOnInit() {
    if (this.assetService.cloningEquipment) {
      this.cloneEquipment();
    }

    this.assetService.selectedAsset.assetType = this.assetService.REAL_PROPERTY_EQUIPMENT;
    this.assetService.loadConditionCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public isAssetValid(): boolean {
    let isValid = true;

    if (this.newAssetForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.newAssetForm));
      isValid = false;
    }

    if (this.utilService.isNullOrEmpty(this.assetService.selectedAsset.locationInformation.spaceRef.identifier) &&
      this.utilService.isNullOrEmpty(this.assetService.selectedAsset.locationInformation.otherLocation)) {
      this.notificationService.errorMsg('Room number or Location is required.');
      isValid = false;
    }

    return isValid;
  }

  public onGoBack(): void {
    this.assetService.cloningEquipment = false;
    this.assetService.selectedAsset.assetType = '';
    this.assetService.selectedAsset = new Asset();
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORDS);
  }

  public onSave() {
    const newDate: Date = new Date();

    if (this.isAssetValid()) {
      this.assetService.selectedAsset.isActive = true;
      if (this.assetService.selectedAsset.additionalInformation.qaInspectionMethod === '') {
        delete this.assetService.selectedAsset.additionalInformation.qaInspectionMethod;
      }

      if (this.assetService.selectedAsset.additionalInformation.qcInspectionMethod === '') {
        delete this.assetService.selectedAsset.additionalInformation.qcInspectionMethod;
      }

      if (!this.assetService.cloningEquipment) {
        delete this.assetService.selectedAsset.assetGroupRef;
      }

      if (!this.assetService.cloningEquipment) {
        this.newAssessment.conditionDeterminationDate = newDate;
        this.newAssessment.createdDate = newDate;
        this.newAssessment.condition = '0 - Unknown';
        this.assetService.selectedAsset.conditionInformation.assessments = [];
        this.assetService.selectedAsset.conditionInformation.assessments.unshift(this.newAssessment);
      }

      this.assetService.saveAssetRecord(this.assetService.selectedAsset).pipe(takeUntil(this.destroy$)).subscribe((result) => {
        this.notificationService.successMsg('New Equipment successfully saved');
        this.assetService.cloningEquipment = false;
        this.assetService.getAssetRecordById(result.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe((assetRecord) => {
            if (assetRecord) {
              this.assetService.selectedAsset = assetRecord;
              this.navigationService.navigateTo(RouteConstants.ASSET_DETAILS);
            }
          });
      });
    }
  }

  private cloneEquipment() {
    const newDate: Date = new Date();
    const assetToClone: Asset = this.utilService.deepCopy(this.assetService.selectedAsset);

    this.assetService.selectedAsset = new Asset();
    this.assetService.selectedAsset.assetType = assetToClone.assetType;

    if (assetToClone.locationInformation) {
      if (assetToClone.locationInformation.installationRef) {
        this.assetService.selectedAsset.locationInformation.installationRef = assetToClone.locationInformation.installationRef;
        this.assetService.isSiteDisabled = false;
      }
      if (assetToClone.locationInformation.installationSiteRef) {
        this.assetService.selectedAsset.locationInformation.installationSiteRef = assetToClone.locationInformation.installationSiteRef;
        this.assetService.isFacilityDisabled = false;
      }
      if (assetToClone.locationInformation.facilityRef) {
        this.assetService.selectedAsset.locationInformation.facilityRef = assetToClone.locationInformation.facilityRef;
        this.assetService.isRoomDisabled = false;
        this.assetService.isZonesDisabled = false;
      }
    }
    if (this.assetService.selectedAsset.assetGroupRef) {
      this.assetService.selectedAsset.assetGroupRef = assetToClone.assetGroupRef;
    }
    if (this.assetService.selectedAsset.nomenclatureRef) {
      this.assetService.selectedAsset.nomenclatureRef = assetToClone.nomenclatureRef;
    }
    if (assetToClone.features) {
      this.assetService.selectedAsset.features = assetToClone.features;
    }
    if (assetToClone.customFieldValues) {
      this.assetService.selectedAsset.customFieldValues = assetToClone.customFieldValues;
    }
    if (assetToClone.acquisitionInformation) {
      this.assetService.selectedAsset.acquisitionInformation = assetToClone.acquisitionInformation;
    }
    if (assetToClone.realPropertyAsset) {
      this.assetService.selectedAsset.realPropertyAsset = assetToClone.realPropertyAsset;
      this.assetService.selectedAsset.realPropertyAsset.serialNumber = null;
    }
    if (assetToClone.additionalInformation) {
      this.assetService.selectedAsset.additionalInformation = assetToClone.additionalInformation;
    }
    if (assetToClone.conditionInformation) {
      const assessment: AssetConditionAssessment = new AssetConditionAssessment();

      assessment.condition = '0 - Unknown';
      assessment.conditionDeterminationDate = newDate;
      assessment.createdDate = newDate;
      this.assetService.selectedAsset.conditionInformation.assessments.push(assessment);
    }
    if (assetToClone.identification) {
      this.assetService.selectedAsset.identification = assetToClone.identification;
      this.assetService.selectedAsset.identification.barcode = '';
    }
    if (this.assetService.selectedAsset.maintenanceInformation) {
      this.assetService.selectedAsset.maintenanceInformation = assetToClone.maintenanceInformation;
    }
    if (this.assetService.selectedAsset.maintenanceContractInformation) {
      this.assetService.selectedAsset.maintenanceContractInformation = assetToClone.maintenanceContractInformation;
    }
    if (assetToClone.assemblyCategoryRef) {
      this.assetService.selectedAsset.assemblyCategoryRef = assetToClone.assemblyCategoryRef;
    }
    if (assetToClone.facilitySubsystemRef) {
      this.assetService.selectedAsset.facilitySubsystemRef = assetToClone.facilitySubsystemRef;
    }
    if (assetToClone.facilitySystemRef) {
      this.assetService.selectedAsset.facilitySystemRef = assetToClone.facilitySystemRef;
    }
    if (assetToClone.realPropertyEquipmentSpare) {
      this.assetService.selectedAsset.realPropertyEquipmentSpare = assetToClone.realPropertyEquipmentSpare;
    }
    if (assetToClone.parentAssetRef) {
      this.assetService.selectedAsset.parentAssetRef = assetToClone.parentAssetRef;
    }
  }
}
