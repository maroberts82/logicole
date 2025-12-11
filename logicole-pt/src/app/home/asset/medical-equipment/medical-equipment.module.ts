import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {FormsModule} from '@angular/forms';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {PipesModule} from '../../../pipes/pipes.module';
import {NgSelectModule} from '@ng-select/ng-select';
import {MedicalEquipmentComponent} from './medical-equipment.component';
import {MedicalEquipmentRoutingModule} from './medical-equipment-routing.module';
import {MedicalEquipmentManagementComponent} from './medical-equipment-management/medical-equipment-management.component';
import {MedicalEquipmentService} from './services/medical-equipment.service';
import {MedicalEquipmentApiService} from './services/medical-equipment-api.service';
import {MedicalEquipmentDetailsComponent} from './views/medical-equipment-details/medical-equipment-details.component';
import {EquipmentStatusFilterComponent} from './components/equipment-status-filter/equipment-status-filter.component';
import {EquipmentViewFilterComponent} from './components/equipment-view-filter/equipment-view-filter.component';
import {AcquisitionCostFilterComponent} from './components/acquisition-cost-filter/acquisition-cost-filter.component';
import {MainComponent} from './components/main/main.component';
import {OwnerCustodianComponent} from './components/main/owner-custodian/owner-custodian.component';
import {InventoryAcquisitionComponent} from './components/inventory-acquisition/inventory-acquisition.component';
import {LocationComponent} from './components/inventory-acquisition/location/location.component';
import {InventoryComponent} from './components/inventory-acquisition/inventory/inventory.component';
import {ElectronicHealthRecordsComponent} from './components/inventory-acquisition/electronic-health-records/electronic-health-records.component';
import {MaintenanceComponent} from './components/maintenance/maintenance.component';
import {ReadinessComponent} from './components/readiness/readiness.component';
import {CyberComponent} from './components/cyber/cyber.component';
import {NetworkComponent} from './components/cyber/network/network.component';
import {MedicalEquipmentNotesComponent} from './components/notes/medical-equipment-notes.component';
import {GeneralComponent} from './components/main/general/general.component';
import {ComplianceComponent} from './components/cyber/compliance/compliance.component';
import {ProductSupportComponent} from './components/product-support/product-support.component';
import {ProductGeneralComponent} from './components/product-support/product-general/product-general.component';
import {ReadinessGeneralComponent} from './components/readiness/readiness-general/readiness-general.component';
import {AssemblageComponent} from './components/readiness/assemblage/assemblage.component';
import {EquipmentAttachmentsComponent} from './components/equipment-attachments/equipment-attachments.component';
import {LoanComponent} from './components/inventory-acquisition/loan/loan.component';
import {ApprovalGainComponent} from './components/inventory-acquisition/approval-gain/approval-gain.component';
import {IdentificationComponent} from './components/inventory-acquisition/identification/identification.component';
import {CyberGeneralComponent} from './components/cyber/cyber-general/cyber-general.component';
import {SoftwareComponent} from './components/cyber/software/software.component';
import {FirmwareComponent} from './components/cyber/firmware/firmware.component';
import {CyberSecurityComponent} from './components/cyber/cyber-security/cyber-security.component';
import {CyberMiscComponent} from './components/cyber/cyber-misc/cyber-misc.component';
import {MaintenanceGeneralComponent} from './components/maintenance/maintenance-general/maintenance-general.component';
import {RiskComponent} from './components/maintenance/risk/risk.component';
import {MaintenanceMiscComponent} from './components/maintenance/maintenance-misc/maintenance-misc.component';
import {AccountableEquipmentMaintenanceComponent} from './components/maintenance/accountable-equipment-maintenance/accountable-equipment-maintenance.component';
import {EnterpriseMaintenancePlanComponent} from './components/product-support/enterprise-maintenance-plan/enterprise-maintenance-plan.component';
import {DodComponent} from './components/readiness/dod/dod.component';
import {ArmyComponent} from './components/readiness/dod/army/army.component';
import {NavyComponent} from './components/readiness/dod/navy/navy.component';
import {AirForceComponent} from './components/readiness/dod/air-force/air-force.component';
import {MarineCorpsComponent} from './components/readiness/dod/marine-corps/marine-corps.component';
import {DhaComponent} from './components/readiness/dod/dha/dha.component';
import {DhsComponent} from './components/readiness/dhs/dhs.component';
import {CoastGuardComponent} from './components/readiness/dhs/coast-guard/coast-guard.component';
import {FemaComponent} from './components/readiness/dhs/fema/fema.component';
import {VhaComponent} from './components/readiness/vha/vha.component';
import {LiteratureComponent} from './components/cyber/literature/literature.component';
import {LicenseComponent} from './components/cyber/license/license.component';
import {AssetApiService} from '../asset-management/services/asset-api.service';
import {AssetClassificationApiService} from '../classification/services/asset-classification-api.service';
import {NomenclatureDetailsService} from '../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureSearchService} from '../classification/nomenclature/services/nomenclature-search.service';
import {AssetService} from '../asset-management/services/asset.service';
import {AssetClassificationService} from '../classification/services/asset-classification.service';
import {MedicalEquipmentNewComponent} from './views/medical-equipment-new/medical-equipment-new.component';
import {EquipmentItemSearchComponent} from './components/equipment-item-search/equipment-item-search.component';
import {ContractWarrantyComponent} from './components/maintenance/contract-warranty/contract-warranty.component';
import {BulkUpdateConfirmComponent} from './views/bulk-update-confirm/bulk-update-confirm.component';
import {TransferToComponent} from './components/transfer/transfer-to/transfer-to.component';
import {TransferSelectComponent} from './views/medical-equipment-transfer/transfer-select/transfer-select.component';
import {TransferConfirmComponent} from './views/medical-equipment-transfer/transfer-confirm/transfer-confirm.component';
import {TransferSummaryComponent} from './components/transfer/transfer-summary/transfer-summary.component';
import {TransferOrganizationComponent} from './components/transfer/transfer-organization/transfer-organization.component';
import {TransferResultsComponent} from './views/medical-equipment-transfer/transfer-results/transfer-results.component';
import {AssetManagementBulkUpdateService} from '../asset-management/services/asset-management-bulk-update.service';
import {MedicalEquipmentLoanDetailsComponent} from './views/medical-equipment-loan-details/medical-equipment-loan-details.component';
import {MedicalEquipmentLoanSearchComponent} from './views/medical-equipment-loan-search/medical-equipment-loan-search.component';
import {MedicalEquipmentSoftwareManagementComponent} from './views/medical-equipment-software-management/medical-equipment-software-management.component';
import {MedicalEquipmentSoftwareDetailsComponent} from './views/medical-equipment-software-details/medical-equipment-software-details.component';
import {EquipmentSoftwareInfoComponent} from './components/equipment-software-info/equipment-software-info.component';
import {EquipmentSoftwareLicenseComponent} from './components/equipment-software-license/equipment-software-license.component';
import {EquipmentSoftwareNotesComponent} from './components/equipment-software-notes/equipment-software-notes.component';
import {TransferResultsCardComponent} from './components/transfer/transfer-results-card/transfer-results-card.component';
import {LossSelectComponent} from './views/medical-equipment-loss/loss-select/loss-select.component';
import {LossInformationComponent} from './components/loss/loss-information/loss-information.component';
import {LossSummaryComponent} from './components/loss/loss-summary/loss-summary.component';
import {LossConfirmComponent} from './views/medical-equipment-loss/loss-confirm/loss-confirm.component';
import {LossInformationViewComponent} from './components/loss/loss-information-view/loss-information-view.component';
import {LossResultsComponent} from './views/medical-equipment-loss/loss-results/loss-results.component';
import {MedicalEquipmentSoftwareNewComponent} from './views/medical-equipment-software-new/medical-equipment-software-new.component';
import {EquipmentLoanMainComponent} from './components/equipment-loan/equipment-loan-main/equipment-loan-main.component';
import {EquipmentLoanGeneralComponent} from './components/equipment-loan/equipment-loan-main/equipment-loan-general/equipment-loan-general.component';
import {MedicalEquipmentLoanNotesComponent} from './components/equipment-loan/notes/medical-equipment-loan-notes.component';
import {EquipmentLoanFromComponent} from './components/equipment-loan/equipment-loan-main/equipment-loan-from/equipment-loan-from.component';
import {EquipmentLoanToComponent} from './components/equipment-loan/equipment-loan-main/equipment-loan-to/equipment-loan-to.component';
import {EquipmentLoanItemsComponent} from './components/equipment-loan/equipment-loan-items/equipment-loan-items.component';
import {EquipmentItemsComponent} from './components/equipment-loan/equipment-loan-items/equipment-items/equipment-items.component';
import {DurableItemsComponent} from './components/equipment-loan/equipment-loan-items/durable-items/durable-items.component';

@NgModule({
  declarations: [
    AccountableEquipmentMaintenanceComponent,
    AcquisitionCostFilterComponent,
    AirForceComponent,
    ApprovalGainComponent,
    ArmyComponent,
    AssemblageComponent,
    BulkUpdateConfirmComponent,
    CoastGuardComponent,
    ComplianceComponent,
    ContractWarrantyComponent,
    CyberComponent,
    CyberGeneralComponent,
    CyberMiscComponent,
    CyberSecurityComponent,
    DhaComponent,
    DhsComponent,
    DodComponent,
    DurableItemsComponent,
    ElectronicHealthRecordsComponent,
    EnterpriseMaintenancePlanComponent,
    EquipmentAttachmentsComponent,
    EquipmentItemSearchComponent,
    EquipmentItemsComponent,
    EquipmentLoanFromComponent,
    EquipmentLoanGeneralComponent,
    EquipmentLoanItemsComponent,
    EquipmentLoanMainComponent,
    EquipmentLoanToComponent,
    EquipmentSoftwareInfoComponent,
    EquipmentSoftwareLicenseComponent,
    EquipmentSoftwareNotesComponent,
    EquipmentStatusFilterComponent,
    EquipmentViewFilterComponent,
    FemaComponent,
    FirmwareComponent,
    GeneralComponent,
    IdentificationComponent,
    InventoryAcquisitionComponent,
    InventoryComponent,
    LicenseComponent,
    LiteratureComponent,
    LoanComponent,
    LocationComponent,
    LossConfirmComponent,
    LossInformationComponent,
    LossInformationViewComponent,
    LossResultsComponent,
    LossSelectComponent,
    LossSummaryComponent,
    MainComponent,
    MaintenanceComponent,
    MaintenanceGeneralComponent,
    MaintenanceMiscComponent,
    MarineCorpsComponent,
    MedicalEquipmentComponent,
    MedicalEquipmentDetailsComponent,
    MedicalEquipmentLoanDetailsComponent,
    MedicalEquipmentLoanNotesComponent,
    MedicalEquipmentLoanSearchComponent,
    MedicalEquipmentManagementComponent,
    MedicalEquipmentNewComponent,
    MedicalEquipmentNotesComponent,
    MedicalEquipmentSoftwareDetailsComponent,
    MedicalEquipmentSoftwareManagementComponent,
    MedicalEquipmentSoftwareNewComponent,
    NavyComponent,
    NetworkComponent,
    OwnerCustodianComponent,
    ProductGeneralComponent,
    ProductSupportComponent,
    ReadinessComponent,
    ReadinessGeneralComponent,
    RiskComponent,
    SoftwareComponent,
    TransferConfirmComponent,
    TransferOrganizationComponent,
    TransferResultsCardComponent,
    TransferResultsComponent,
    TransferSelectComponent,
    TransferSummaryComponent,
    TransferToComponent,
    VhaComponent
  ],
  imports: [
    CommonComponentsModule.forRoot(),
    CommonModule,
    DirectivesModule,
    FormsModule,
    MedicalEquipmentRoutingModule,
    NgSelectModule,
    PaginationModule.forRoot(),
    PipesModule.forRoot(),
    TooltipModule.forRoot()
  ],
  providers: [
    AssetApiService,
    AssetClassificationApiService,
    AssetClassificationService,
    AssetManagementBulkUpdateService,
    AssetService,
    MedicalEquipmentApiService,
    MedicalEquipmentService,
    NomenclatureDetailsService,
    NomenclatureSearchService
  ]
})
export class MedicalEquipmentModule {}
