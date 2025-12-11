import {Component, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {AssetService} from '../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../services/asset-management-bulk-update.service';
import {RouteConstants} from '../../../../../constants';

@Component({
  selector: 'equipment-records-bulk-select-fields',
  templateUrl: './bulk-select-fields.component.html',
  styles: []
})
export class BulkSelectFieldsComponent implements OnInit {

  public defaultBulkUpdateType: string = this.assetManagementBulkUpdateService.ASSEMBLY_TYPE;
  public groupName: string = 'bulkUpdateType';

  public headerText: string = 'Bulk Update - Select Type and Field(s)';
  public selectBulkUpdateTypeText: string = 'Select Bulk Update Type';
  public selectBulkUpdateFieldsText: string = 'Select Bulk Update Field(s)';

  private NO_FIELD_SELECTED_ERROR_MSG: string = 'A field must be selected';
  private selectors: Array<boolean> = [];

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public utilService: UtilService,
              public assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
    if (!this.assetManagementBulkUpdateService.hasSelectedAssets()) {
      this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORDS);
    }
    this.chooseType(this.defaultBulkUpdateType);
  }

  public chooseType(value: string) {
    this.assetManagementBulkUpdateService.clearBulkUpdateFields();
    this.assetManagementBulkUpdateService.selectedBulkUpdateType = value;
  }

  public goBack() {
    this.navigationService.back();
  }

  public isBulkUpdateSelected(): boolean {
    return !this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.selectedBulkUpdateType);
  }

  public verifyBulkUpdatesAreValid(): boolean {
    return this.isBulkUpdateSelected();
  }

  public goToAssetManagementBulkUpdateConfirm() {
    if (this.validateBulkUpdates()) {
      this.navigationService.navigateTo(RouteConstants.EQUIPMENT_RECORDS_BULK_UPDATE_CONFIRM);
    }
  }

  private isLocationRoomOrOtherValid(): boolean {
    const spaceRefId = this.assetManagementBulkUpdateService.spaceRefIdUpdatedValue;
    const otherLocation = this.assetManagementBulkUpdateService.otherLocationUpdatedValue;
    return !this.utilService.isNullOrEmpty(spaceRefId)
      || !this.utilService.isNullOrEmpty(otherLocation);
  }

  private validateBulkUpdates(): boolean {
    let isValid: boolean = true;
    if (this.assetManagementBulkUpdateService.isRecordStatusFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.recordStatusUpdatedValue)) {
        this.notificationService.errorMsg('Record Status must be specified.');
        isValid = false;
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.LOCATION_TYPE) {
      this.selectors = [
        this.assetManagementBulkUpdateService.isRoomNumberFieldSelected,
        this.assetManagementBulkUpdateService.isOtherLocationFieldSelected,
        this.assetManagementBulkUpdateService.isZoneFieldSelected
      ];
      if (!this.selectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isRoomNumberFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.spaceRefIdUpdatedValue)) {
          this.notificationService.errorMsg('Room Number must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isOtherLocationFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.otherLocationUpdatedValue)) {
          this.notificationService.errorMsg('Other Location must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isZoneFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.zoneIdUpdatedValue)) {
          this.notificationService.errorMsg('Zone must be specified.');
          isValid = false;
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.ASSEMBLY_TYPE) {
      this.selectors = [
        this.assetManagementBulkUpdateService.isAssemblyBarcodeFieldSelected,
        this.assetManagementBulkUpdateService.isAssemblyEngineeringRpeId,
        this.assetManagementBulkUpdateService.isAssemblyPrimeComponentFieldSelected,
        this.assetManagementBulkUpdateService.isAssemblyPmPerformedWithPrimeComponentFieldSelected,
        this.assetManagementBulkUpdateService.isAssemblyPmScheduleRequiredFieldSelected,
        this.assetManagementBulkUpdateService.isAssemblyRealPropertyEquipmentSpareFieldSelected,
        this.assetManagementBulkUpdateService.isAssemblySectionNameFieldSelected
      ];
      if (!this.selectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isAssemblyBarcodeFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblyBarcodeUpdatedValue)) {
          this.notificationService.errorMsg('Barcode must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isAssemblyEngineeringRpeId) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblyEngineeringRpeIdUpdatedValue)) {
          this.notificationService.errorMsg('Engineering Real Property ID must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isAssemblyPrimeComponentFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblyPrimeComponentUpdatedValue)) {
          this.notificationService.errorMsg('Prime Component must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isAssemblyPmPerformedWithPrimeComponentFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblyPmPerformedWithPrimeComponentUpdatedValue)) {
          this.notificationService.errorMsg('PM Performed With Prime Component must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isAssemblyRealPropertyEquipmentSpareFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblyRealPropertyEquipmentSpareUpdatedValue)) {
          this.notificationService.errorMsg('Real Property Equipment Spare must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isAssemblySectionNameFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblySectionNameUpdatedValue)) {
          this.notificationService.errorMsg('Section Name must be specified.');
          isValid = false;
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.ADDITIONAL_TYPE) {
      this.selectors = [
        this.assetManagementBulkUpdateService.isAuditQaInspectionMethodFieldSelected,
        this.assetManagementBulkUpdateService.isAuditQcInspectionMethodFieldSelected,
        this.assetManagementBulkUpdateService.isAuditRiskFactorFieldSelected
      ];
      if (!this.selectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isAuditQaInspectionMethodFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.auditQaInspectionMethodUpdatedValue)) {
          this.notificationService.errorMsg('Quality Assurance Inspection Method must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isAuditQcInspectionMethodFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.auditQcInspectionMethodUpdatedValue)) {
          this.notificationService.errorMsg('Quality Control Inspection Method must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isAuditRiskFactorFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.auditRiskFactorFieldUpdatedValue)) {
          this.notificationService.errorMsg('Risk Factor must be specified.');
          isValid = false;
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.AUDIT_TYPE) {
      this.selectors = [
        this.assetManagementBulkUpdateService.isAuditByFieldSelected,
        this.assetManagementBulkUpdateService.isAuditDateFieldSelected
      ];
      if (!this.selectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isAuditByFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.auditByUpdatedValue)) {
          this.notificationService.errorMsg('Audit By must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.auditDateUpdatedValue)) {
          this.notificationService.errorMsg('Audit Date must be specified.');
          isValid = false;
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.CONDITION_INFORMATION_TYPE) {
      this.selectors = [
        this.assetManagementBulkUpdateService.isConditionAssessmentRequiredFieldSelected,
        this.assetManagementBulkUpdateService.isInstallDateFieldSelected,
        this.assetManagementBulkUpdateService.isLifeExpectancyFieldSelected
      ];
      if (!this.selectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isInstallDateFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.installDateUpdatedValue)) {
          this.notificationService.errorMsg('Install / Major Upgrade Date must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isLifeExpectancyFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.lifeExpectancyUpdatedValue)) {
          this.notificationService.errorMsg('Life Expectancy (Years) must be specified.');
          isValid = false;
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.CONDITION_ASSESSMENT_TYPE) {
      this.selectors = [
        this.assetManagementBulkUpdateService.isConditionAssessmentOrganizationFieldSelected,
        this.assetManagementBulkUpdateService.isConditionAssessmentCodeFieldSelected,
        this.assetManagementBulkUpdateService.isConditionAssessmentConditionDateFieldSelected,

        this.assetManagementBulkUpdateService.isConditionAssessmentRelatedCauseFieldSelected
      ];
      if (!this.selectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isConditionAssessmentOrganizationFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.conditionAssessmentOrganizationUpdatedValue)) {
          this.notificationService.errorMsg('Assessment Organization must be specified.');
          isValid = false;
        } else {
          this.assetManagementBulkUpdateService.isConditionAssessmentPointOfContactFieldSelected = true;
        }
      }
      if (this.assetManagementBulkUpdateService.isConditionAssessmentCodeFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.conditionAssessmentConditionCodeUpdatedValue)) {
          this.notificationService.errorMsg('Condition Code must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isConditionAssessmentConditionDateFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.conditionAssessmentConditionDateUpdatedValue)) {
          this.notificationService.errorMsg('Condition Date must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isConditionAssessmentRelatedCauseFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.conditionAssessmentRelatedCauseUpdatedValue)) {
          this.notificationService.errorMsg('Related Cause must be specified.');
          isValid = false;
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.PRODUCT_INFORMATION_TYPE) {
      this.selectors = [
        this.assetManagementBulkUpdateService.isProductCatalogNumberFieldSelected,
        this.assetManagementBulkUpdateService.isProductManufacturerNameFieldSelected,
        this.assetManagementBulkUpdateService.isProductManufacturerSerialNumberFieldSelected,
        this.assetManagementBulkUpdateService.isProductModelNumberFieldSelected
      ];
      if (!this.selectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isProductCatalogNumberFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.productCatalogNumberUpdatedValue)) {
          this.notificationService.errorMsg('Catalog Number must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isProductManufacturerNameFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.productManufacturerNameUpdatedValue)) {
          this.notificationService.errorMsg('Manufacturer Name must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isProductManufacturerSerialNumberFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.productManufacturerSerialNumberUpdatedValue)) {
          this.notificationService.errorMsg('Manufacturer Serial Number must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isProductModelNumberFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.productModelNumberUpdatedValue)) {
          this.notificationService.errorMsg('Model Number must be specified.');
          isValid = false;
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.COST_INFORMATION_TYPE) {
      this.selectors = [
        this.assetManagementBulkUpdateService.isAcquisitionCostFieldSelected,
        this.assetManagementBulkUpdateService.isCostInformationReplacementCostFieldSelected
      ];
      if (!this.selectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isAcquisitionCostFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.acquisitionCostUpdatedValue)) {
          this.notificationService.errorMsg('Acquisition Cost must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isCostInformationReplacementCostFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.costInformationReplacementCostUpdatedValue)) {
          this.notificationService.errorMsg('Replacement Cost must be specified.');
          isValid = false;
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.MAINTENANCE_CONTRACT_INFORMATION_TYPE) {
      this.selectors = [
        this.assetManagementBulkUpdateService.isMaintenanceContractEndDateFieldSelected,
        this.assetManagementBulkUpdateService.isMaintenanceContractNumberFieldSelected,
        this.assetManagementBulkUpdateService.isMaintenanceContractStartDateFieldSelected,
        this.assetManagementBulkUpdateService.isMaintenanceContractTitleFieldSelected,
        this.assetManagementBulkUpdateService.isMaintenanceContractorFieldSelected
      ];
      if (!this.selectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isMaintenanceContractEndDateFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.maintenanceContractEndDateUpdatedValue)) {
          this.notificationService.errorMsg('Maintenance Contract End Date must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isMaintenanceContractNumberFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.maintenanceContractNumberUpdatedValue)) {
          this.notificationService.errorMsg('Maintenance Contract Number must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isMaintenanceContractStartDateFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.maintenanceContractStartDateUpdatedValue)) {
          this.notificationService.errorMsg('Maintenance Contract Start Date must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isMaintenanceContractTitleFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.maintenanceContractTitleUpdatedValue)) {
          this.notificationService.errorMsg('Maintenance Contract Title must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isMaintenanceContractorFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.maintenanceContractorUpdatedValue)) {
          this.notificationService.errorMsg('Maintenance Contractor must be specified.');
          isValid = false;
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.CUSTOM_FIELDS_TYPE) {
      const selectedCustomFieldsCount = this.assetManagementBulkUpdateService.customFieldsUpdatedValue.length;
      if (selectedCustomFieldsCount < 1) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      this.assetManagementBulkUpdateService.customFieldsUpdatedValue.forEach(field => {
        switch (field.customFieldRef.fieldType) {
          case this.assetManagementBulkUpdateService.CUSTOM_FIELD_TYPE_CURRENCY:
            if (!field.valCurrency) {
              this.notificationService.errorMsg(`${field.customFieldRef.label} must be specified`);
              isValid = false;
            }
            break;
          case this.assetManagementBulkUpdateService.CUSTOM_FIELD_TYPE_DATE:
            if (!field.valDate) {
              this.notificationService.errorMsg(`${field.customFieldRef.label} must be specified`);
              isValid = false;
            }
            break;
          case this.assetManagementBulkUpdateService.CUSTOM_FIELD_TYPE_INTEGER:
            if (!field.valInteger) {
              this.notificationService.errorMsg(`${field.customFieldRef.label} must be specified`);
              isValid = false;
            }
            break;
          case this.assetManagementBulkUpdateService.CUSTOM_FIELD_TYPE_STRING:
            if (!field.valString) {
              this.notificationService.errorMsg(`${field.customFieldRef.label} must be specified`);
              isValid = false;
            }
            break;
        }
      });
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.SPACE_ROOMS_TYPE) {
      if (!this.assetManagementBulkUpdateService.isSpaceRoomsFieldSelected) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      } else if (this.utilService.isArrayNullOrEmpty(this.assetManagementBulkUpdateService.spaceRoomsUpdatedValue)) {
        this.notificationService.errorMsg('A room must be selected');
        isValid = false;
      } else {
        for (const roomUpdate of this.assetManagementBulkUpdateService.spaceRoomsUpdatedValue) {
          if (!roomUpdate.spaceRef || this.utilService.isStringNullOrEmpty(roomUpdate.spaceRef.id)) {
            this.notificationService.errorMsg('A room must be selected');
            isValid = false;
            break;
          }
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.SPACE_ZONES_TYPE) {
      if (!this.assetManagementBulkUpdateService.isSpaceZonesFieldSelected) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      } else if (this.utilService.isArrayNullOrEmpty(this.assetManagementBulkUpdateService.spaceZonesUpdatedValue)) {
        this.notificationService.errorMsg('A zone must be selected');
        isValid = false;
      } else {
        for (const zoneUpdate of this.assetManagementBulkUpdateService.spaceZonesUpdatedValue) {
          if (this.utilService.isStringNullOrEmpty(zoneUpdate.zoneId)) {
            this.notificationService.errorMsg('A zone must be selected');
            isValid = false;
            break;
          }
        }
      }
    }

    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.HAZARDS_TYPE) {
      if (!this.assetManagementBulkUpdateService.isHazardsFieldSelected ) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      } else if (this.utilService.isArrayNullOrEmpty(this.assetManagementBulkUpdateService.hazardsUpdatedValue)) {
        this.notificationService.errorMsg('A hazard must be selected');
        isValid = false;
      } else {
        for (const hazardUpdate of this.assetManagementBulkUpdateService.hazardsUpdatedValue) {
          if (this.utilService.isStringNullOrEmpty(hazardUpdate.hazard)) {
            this.notificationService.errorMsg('A hazard must be selected');
            isValid = false;
            break;
          }
        }
      }
    }

    if (this.assetManagementBulkUpdateService.isAssemblySectionNameFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblySectionNameUpdatedValue)) {
        this.notificationService.errorMsg('Section Name must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isAssemblyBarcodeFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblyBarcodeUpdatedValue)) {
        this.notificationService.errorMsg('Barcode must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isAssemblyPrimeComponentFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblyPrimeComponentUpdatedValue)) {
        this.notificationService.errorMsg('Prime Component must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isAssemblyRealPropertyEquipmentSpareFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblyRealPropertyEquipmentSpareUpdatedValue)) {
        this.notificationService.errorMsg('Real Property Equipment Spare must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isAcquisitionCostFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.acquisitionCostUpdatedValue)) {
        this.notificationService.errorMsg('Acquisition Cost must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isMaintenanceContractNumberFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.maintenanceContractNumberUpdatedValue)) {
        this.notificationService.errorMsg('Maintenance Contract Number must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isMaintenanceContractorFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.maintenanceContractorUpdatedValue)) {
        this.notificationService.errorMsg('Maintenance Contractor must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isMaintenanceContractStartDateFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.maintenanceContractStartDateUpdatedValue)) {
        this.notificationService.errorMsg('Maintenance Contract Start Date must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isMaintenanceContractEndDateFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.maintenanceContractEndDateUpdatedValue)) {
        this.notificationService.errorMsg('Maintenance Contract End Date must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isEquipmentIdentifierFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.equipmentIdentifierUpdatedValue)) {
        this.notificationService.errorMsg('Identifier must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isCostInformationReplacementCostFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.costInformationReplacementCostUpdatedValue)) {
        this.notificationService.errorMsg('Replacement Cost must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.selectedBulkUpdateType === this.assetManagementBulkUpdateService.WARRANTY_INFORMATION_TYPE) {
      const warrantyInformationSelectors: Array<boolean> = [
        this.assetManagementBulkUpdateService.isWarrantyLaborDurationFieldSelected,
        this.assetManagementBulkUpdateService.isWarrantyPartsDurationFieldSelected,
        this.assetManagementBulkUpdateService.isWarrantyPurchaseOrderNumberFieldSelected,
        this.assetManagementBulkUpdateService.isWarrantyVendorContactFieldSelected,
        this.assetManagementBulkUpdateService.isWarrantyStartDateFieldSelected
      ];
      if (!warrantyInformationSelectors.some(selected => selected)) {
        this.notificationService.errorMsg(this.NO_FIELD_SELECTED_ERROR_MSG);
        isValid = false;
      }
      if (this.assetManagementBulkUpdateService.isWarrantyLaborDurationFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.warrantyLaborDurationUpdatedValue)) {
          this.notificationService.errorMsg('Labor Duration must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isWarrantyLaborDurationFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.warrantyLaborCalendarTypeUpdatedValue)) {
          this.notificationService.errorMsg('Labor Calendar Type must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isWarrantyPartsDurationFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.warrantyPartsDurationUpdatedValue)) {
          this.notificationService.errorMsg('Parts Duration must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isWarrantyPartsDurationFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.warrantyPartsCalendarTypeUpdatedValue)) {
          this.notificationService.errorMsg('Parts Calendar Type must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isWarrantyPurchaseOrderNumberFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.warrantyPurchaseOrderNumberUpdatedValue)) {
          this.notificationService.errorMsg('Purchase Order Number must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isWarrantyVendorContactFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.warrantyContactUpdatedValue)) {
          this.notificationService.errorMsg('Vendor Contact must be specified.');
          isValid = false;
        }
      }
      if (this.assetManagementBulkUpdateService.isWarrantyStartDateFieldSelected) {
        if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.warrantyStartDateUpdatedValue)) {
          this.notificationService.errorMsg('Start Date must be specified.');
          isValid = false;
        }
      }
    }
    if (this.assetManagementBulkUpdateService.isAssemblyNomenclatureFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.assemblyNomenclatureUpdatedValue)) {
        this.notificationService.errorMsg('Nomenclature must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isConditionAssessmentCodeFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.conditionAssessmentConditionCodeUpdatedValue)) {
        this.notificationService.errorMsg('Condition Code must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isConditionAssessmentDateFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.conditionAssessmentDateUpdatedValue)) {
        this.notificationService.errorMsg('Condition Date must be specified.');
        isValid = false;
      }
    }
    if (this.assetManagementBulkUpdateService.isCapacitiesFieldSelected) {
      if (this.utilService.isNullOrEmpty(this.assetManagementBulkUpdateService.capacitiesUpdatedValue)) {
        this.notificationService.errorMsg('Condition Date must be specified.');
        isValid = false;
      }
    }

    if (this.assetManagementBulkUpdateService.isCapacitiesFieldSelected) {
      this.assetManagementBulkUpdateService.capacitiesUpdatedValue.forEach(capacityUpdate => {
        if (this.utilService.isNullOrEmpty(capacityUpdate.updateAction)) {
          this.notificationService.errorMsg('Capacity update action must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(capacityUpdate.capacity.capacityUnit)) {
          this.notificationService.errorMsg('Capacity unit of measure must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(capacityUpdate.capacity.capacityValue)) {
          this.notificationService.errorMsg('Capacity value must be specified.');
          isValid = false;
        }
      });
    }
    if (this.assetManagementBulkUpdateService.isSpecificationsFieldSelected) {
      this.assetManagementBulkUpdateService.specificationsUpdatedValue.forEach(specificationUpdate => {
        if (this.utilService.isNullOrEmpty(specificationUpdate.updateAction)) {
          this.notificationService.errorMsg('Specification update action must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(specificationUpdate.specification.specificationUnit)) {
          this.notificationService.errorMsg('Specification unit of measure must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(specificationUpdate.specification.specificationValue)) {
          this.notificationService.errorMsg('Specification value must be specified.');
          isValid = false;
        }
      });
    }

    return isValid;
  }
}
