import {AfterContentChecked, NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {ViewStagingRecordsComponent} from './views/manage-staging/view-staging-records/view-staging-records.component';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {AbiRecordNavigationService} from './services/abi-record-navigation.service';
import {AbiSelectedRowsService} from './services/abi-selected-rows.service';
import {AbiStagingJoinManagementApiService} from './services/abi-staging-join-management-api.service';
import {AbiStagingManagementApiService} from './services/abi-staging-management-api.service';
import {AbiUtilityApiService} from './services/abi-utility-api.service';
import {AbiStagingSearchComponent} from './components/abi-staging-search/abi-staging-search.component';
import {EditStagingRecordComponent} from './views/manage-staging/edit-staging-record/edit-staging-record.component';
import {UIRouterModule} from '@uirouter/angular';
import {AbiTypeaheadApiService} from './services/abi-typeahead-api.service';
import {AbiStagingMoveRecordsApiService} from './services/abi-staging-move-records-api.service';
import {AbiCatalogRecordEditComponent} from './components/abi-catalog-record-edit/abi-catalog-record-edit.component';
import {TaxonomyDataService} from './services/taxonomy-data.service';
import {UnspscCriticalItemCategoryMapDataService} from './services/unspsc-critical-item-category-map-data.service';
import {AbiTaxonomyApiService} from './services/abi-taxonomy-api.service';
import {StringListComponent} from './components/string-list/string-list.component';
import {PackagingControlComponent} from './components/packaging-control/packaging-control.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {BarcodeEntryControlComponent} from './components/barcode-entry-control/barcode-entry-control.component';
import {BarcodeListBoxComponent} from './components/barcode-entry-control/barcode-list-box/barcode-list-box.component';
import {AbiService} from '../../abi-search/services/abi.service';
import {TaxonomyControlComponent} from './components/taxonomy-control/taxonomy-control.component';
import {TaxonomyExplorerControlComponent} from './components/taxonomy-control/taxonomy-explorer-control/taxonomy-explorer-control.component';
import {TaxonomySearchControlComponent} from './components/taxonomy-control/taxonomy-search-control/taxonomy-search-control.component';
import {AbiStagingWorkflowGraphComponent} from './components/abi-staging-workflow-graph/abi-staging-workflow-graph.component';
import {PackagingDetailsComponent} from './components/packaging-details/packaging-details.component';
import {PackageUnitDescriptionComponent} from './components/package-unit-description/package-unit-description.component';
import {AbiCatalogRecordReadonlyComponent} from './components/abi-catalog-record-readonly/abi-catalog-record-readonly.component';
import {PackagingReadonlyComponent} from './components/packaging-readonly/packaging-readonly.component';
import {PackagingDetailsReadonlyComponent} from './components/packaging-details-readonly/packaging-details-readonly.component';
import {SetTaxonomyComponent} from './views/manage-staging/set-taxonomy/set-taxonomy.component';
import {SetAttributesComponent} from './views/manage-staging/set-attributes/set-attributes.component';
import {MergeRecordsComponent} from './views/manage-staging/merge-records/merge-records.component';
import {JoinObjectPickerComponent} from './components/join-object-picker/join-object-picker.component';
import {JoinStringPickerComponent} from './components/join-string-picker/join-string-picker.component';
import {JoinDropDownListPickerComponent} from './components/join-drop-down-list-picker/join-drop-down-list-picker.component';
import {JoinTextAreaPickerComponent} from './components/join-text-area-picker/join-text-area-picker.component';
import {JoinTypeaheadPickerComponent} from './components/join-typeahead-picker/join-typeahead-picker.component';
import {JoinProductIdentifierListPickerComponent} from './components/join-product-identifier-list-picker/join-product-identifier-list-picker.component';
import {JoinFileUploadListPickerComponent} from './components/join-file-upload-list-picker/join-file-upload-list-picker.component';
import {JoinProductDocumentationListPickerComponent} from './components/join-product-documentation-list-picker/join-product-documentation-list-picker.component';
import {JoinStringListPickerComponent} from './components/join-string-list-picker/join-string-list-picker.component';
import {JoinPackagingListPickerComponent} from './components/join-packaging-list-picker/join-packaging-list-picker.component';
import {JoinPackagingDetailGridComponent} from './components/join-packaging-detail-grid/join-packaging-detail-grid.component';
import {JoinDatePickerComponent} from './components/join-date-picker/join-date-picker.component';
import {MergeByMmcComponent} from './views/manage-staging/merge-by-mmc/merge-by-mmc.component';
import {AbiManagementComponent} from './abi-management.component';
import {ManageMergedRecordsComponent} from './views/manage-staging/manage-merged-records/manage-merged-records.component';
import {JoinStaticLabelValueComponent} from './components/join-static-label-value/join-static-label-value.component';
import {JoinStaticLabelListComponent} from './components/join-static-label-list/join-static-label-list.component';
import {JoinStaticPackagingListComponent} from './components/join-static-packaging-list/join-static-packaging-list.component';
import {JoinStaticObjectComponent} from './components/join-static-object/join-static-object.component';
import {AbiCollectionManagerApiService} from './services/abi-collection-manager-api.service';
import {AbiTaskHistoryManagerApiService} from './services/abi-task-history-manager-api.service';
import {AbiFileManagerApiService} from './services/abi-file-manager-api.service';
import {ViewDeltaRecordsComponent} from './views/manage-delta/view-delta-records/view-delta-records.component';
import {DeltaUpdateOverriddenFieldsComponent} from './components/delta-update-overridden-fields/delta-update-overridden-fields.component';
import {DeltaUpdateStringComponent} from './components/delta-update-string/delta-update-string.component';
import {DeltaUpdateStringListComponent} from './components/delta-update-string-list/delta-update-string-list.component';
import {DeltaUpdatePackagingComponent} from './components/delta-update-packaging/delta-update-packaging.component';
import {DeltaUpdatePackagingDetailsTableComponent} from './components/delta-update-packaging-details-table/delta-update-packaging-details-table.component';
import {DeltaUpdateObjectComponent} from './components/delta-update-object/delta-update-object.component';
import {DeltaUpdateNumberComponent} from './components/delta-update-number/delta-update-number.component';
import {DeltaRecordDetailsComponent} from './views/manage-delta/delta-record-details/delta-record-details.component';
import {EhrItemWarningComponent} from './components/ehr-item-warning/ehr-item-warning.component';
import {AbiDeltaManagementApiService} from './services/abi-delta-management-api.service';
import {AbiConfigurationManagerApiService} from './services/abi-configuration-manager-api.service';
import {MoveRecordsToProductionComponent} from './views/move-records-to-production/move-records-to-production.component';
import {ManageSiteRecordLinkageComponent} from './views/manage-site-record-linkage/manage-site-record-linkage.component';
import {AbiToSiteRecordLinkManagerApiService} from './services/abi-to-site-record-link-manager-api.service';
import {ManageConfigurationComponent} from './views/manage-configuration/manage-configuration.component';
import {AbiPurgeRequestsControlComponent} from './components/abi-purge-requests-control/abi-purge-requests-control.component';
import {ViewMergeDetailsComponent} from './views/manage-staging/view-merge-details/view-merge-details.component';
import {AbiSearchAndReplaceManagementApiService} from './services/abi-search-and-replace-management-api.service';
import {StagingRequestUtilityComponent} from './views/manage-staging/staging-request-utility/staging-request-utility.component';
import {SearchAndReplaceUtilityComponent} from './views/manage-staging/search-and-replace-utility/search-and-replace-utility.component';
import {ManageDataCollectionsUtilityComponent} from './views/manage-staging/manage-data-collections-utility/manage-data-collections-utility.component';
import {UnspscCriticalItemCategoryMappingComponent} from './views/manage-staging/unspsc-critical-item-category-mapping/unspsc-critical-item-category-mapping.component';
import {ManageUploadsUtilityComponent} from './views/manage-staging/manage-uploads-utility/manage-uploads-utility.component';
import {EditUnspscCriticalItemCategoryMappingComponent} from './views/manage-staging/edit-unspsc-critical-item-category-mapping/edit-unspsc-critical-item-category-mapping.component';
import {ManageDownloadsUtilityComponent} from './views/manage-staging/manage-downloads-utility/manage-downloads-utility.component';
import {DataCollectionComponent} from './views/manage-staging/data-collection/data-collection.component';
import {AbiProductApiService} from '../../abi-search/services/abi-product-api.service';
import { JoinCriticalItemPickerComponent } from './components/join-critical-item-picker/join-critical-item-picker.component';
import { JoinCriticalItemLabelValueComponent } from './components/join-critical-item-label-value/join-critical-item-label-value.component';
import { NumberListComponent } from './components/number-list/number-list.component';
import { JoinNumberListPickerComponent } from './components/join-number-list-picker/join-number-list-picker.component';
import {AbiEnterpriseProductIdentifierComponent} from './components/abi-enterprise-product-identifier/abi-enterprise-product-identifier.component';
import {DropDownListsApiService} from '../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    UIRouterModule.forChild(),
    PipesModule.forRoot()
  ],
  declarations: [
    AbiManagementComponent,
    ViewStagingRecordsComponent,
    AbiStagingSearchComponent,
    EditStagingRecordComponent,
    AbiCatalogRecordEditComponent,
    StringListComponent,
    NumberListComponent,
    PackagingControlComponent,
    BarcodeEntryControlComponent,
    BarcodeListBoxComponent,
    TaxonomyControlComponent,
    TaxonomyExplorerControlComponent,
    TaxonomySearchControlComponent,
    AbiStagingWorkflowGraphComponent,
    PackagingDetailsComponent,
    PackageUnitDescriptionComponent,
    AbiCatalogRecordReadonlyComponent,
    PackagingReadonlyComponent,
    PackagingDetailsReadonlyComponent,
    SetTaxonomyComponent,
    SetAttributesComponent,
    MergeRecordsComponent,
    JoinObjectPickerComponent,
    JoinStringPickerComponent,
    JoinDropDownListPickerComponent,
    JoinTextAreaPickerComponent,
    JoinTypeaheadPickerComponent,
    JoinProductIdentifierListPickerComponent,
    JoinFileUploadListPickerComponent,
    JoinProductDocumentationListPickerComponent,
    JoinStringListPickerComponent,
    JoinNumberListPickerComponent,
    JoinPackagingListPickerComponent,
    JoinPackagingDetailGridComponent,
    JoinDatePickerComponent,
    MergeByMmcComponent,
    ManageMergedRecordsComponent,
    JoinStaticLabelValueComponent,
    JoinStaticLabelListComponent,
    JoinStaticPackagingListComponent,
    JoinStaticObjectComponent,
    StagingRequestUtilityComponent,
    ManageDownloadsUtilityComponent,
    ManageUploadsUtilityComponent,
    ManageDataCollectionsUtilityComponent,
    UnspscCriticalItemCategoryMappingComponent,
    EditUnspscCriticalItemCategoryMappingComponent,
    SearchAndReplaceUtilityComponent,
    ViewDeltaRecordsComponent,
    DeltaUpdateOverriddenFieldsComponent,
    DeltaUpdateStringComponent,
    DeltaUpdateStringListComponent,
    DeltaUpdatePackagingComponent,
    DeltaUpdatePackagingDetailsTableComponent,
    DeltaUpdateObjectComponent,
    DeltaUpdateNumberComponent,
    DeltaRecordDetailsComponent,
    EhrItemWarningComponent,
    MoveRecordsToProductionComponent,
    ManageSiteRecordLinkageComponent,
    ManageConfigurationComponent,
    AbiPurgeRequestsControlComponent,
    ViewMergeDetailsComponent,
    DataCollectionComponent,
    JoinCriticalItemPickerComponent,
    JoinCriticalItemLabelValueComponent,
    AbiEnterpriseProductIdentifierComponent

  ],
  exports: [
    StringListComponent
  ],
  providers: [
    AbiService,
    AbiProductApiService,
    DropDownListsApiService,
    AbiRecordNavigationService,
    AbiSelectedRowsService,
    AbiStagingJoinManagementApiService,
    AbiStagingManagementApiService,
    AbiStagingMoveRecordsApiService,
    AbiUtilityApiService,
    AbiTypeaheadApiService,
    TaxonomyDataService,
    UnspscCriticalItemCategoryMapDataService,
    AbiTaxonomyApiService,
    AbiCollectionManagerApiService,
    AbiTaskHistoryManagerApiService,
    AbiFileManagerApiService,
    AbiDeltaManagementApiService,
    AbiConfigurationManagerApiService,
    AbiToSiteRecordLinkManagerApiService,
    AbiSearchAndReplaceManagementApiService,
    AbiProductApiService
  ]
})
export class AbiManagementModule {
}
