import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from 'app/common-components/common-components.module';
import {BasicProductInformationComponent} from './components/cards/basic-product-information/basic-product-information.component';
import {SuggestedItemsComponent} from './components/form-controls/suggested-items/suggested-items.component';
import {ClinicalAttributesComponent} from './components/cards/clinical-attributes/clinical-attributes.component';
import {DescriptiveAttributesComponent} from './components/cards/descriptive-attributes/descriptive-attributes.component';
import {UnspscControlComponent} from './components/form-inputs/unspsc-control/unspsc-control.component';
import {UnspscSearchControlComponent} from './components/form-inputs/unspsc-control/unspsc-search-control/unspsc-search-control.component';
import {ProductDocumentationComponent} from './components/cards/product-documentation/product-documentation.component';
import {AbiManagementModule} from '../../jmlfdc-admin/abi-management/abi-management.module';
import {EnterpriseProductIdentifierComponent} from './components/form-inputs/enterprise-product-identifier/enterprise-product-identifier.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {UIRouterModule} from '@uirouter/angular';
import {PackagingComponent} from './components/cards/packaging/packaging.component';
import {PackagingDetailsComponent} from './components/cards/packaging/packaging-details/packaging-details.component';
import {PackageUnitComponent} from './components/cards/packaging/package-unit/package-unit.component';
import {PackagingDetailsTableComponent} from './components/cards/packaging/packaging-details-table/packaging-details-table.component';
import {PackagingDetailsRowComponent} from './components/cards/packaging/packaging-details-row/packaging-details-row.component';
import {BarcodeComponent} from './components/cards/packaging/barcode/barcode.component';
import {BarcodeListBoxComponent} from './components/cards/packaging/barcode-list-box/barcode-list-box.component';
import {StringListBuilderComponent} from './components/form-inputs/string-list-builder/string-list-builder.component';
import {ProductIdentifierListBuilderComponent} from './components/form-inputs/product-identifier-list-builder/product-identifier-list-builder.component';
import {LcExpandCollapseWithEditComponent} from './components/form-controls/lc-expand-collapse-with-edit/lc-expand-collapse-with-edit.component';
import {EditConflictsSummaryComponent} from './components/form-controls/edit-conflicts-summary/edit-conflicts-summary.component';
import {ExpandCollapseEditService} from './components/form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {ChangeHistoryComponent} from './components/cards/change-history/change-history.component';
import {NewItemSearchComponent} from './components/form-controls/new-item-search/new-item-search.component';
import {CatalogNotesComponent} from './components/cards/catalog-notes/catalog-notes.component';
import {AddEditCatalogNoteComponent} from './components/cards/catalog-notes/add-edit-catalog-note/add-edit-catalog-note.component';
import {EquipmentAttributesComponent} from './components/cards/equipment-attributes/equipment-attributes.component';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    AbiManagementModule,
    CommonComponentsModule.forRoot(),
    PipesModule,
    UIRouterModule
  ],
  declarations: [
    BasicProductInformationComponent,
    ClinicalAttributesComponent,
    DescriptiveAttributesComponent,
    UnspscControlComponent,
    UnspscSearchControlComponent,
    EquipmentAttributesComponent,
    ProductDocumentationComponent,
    ChangeHistoryComponent,
    CatalogNotesComponent,
    AddEditCatalogNoteComponent,
    EnterpriseProductIdentifierComponent,
    PackageUnitComponent,
    SuggestedItemsComponent,
    PackagingComponent,
    PackagingDetailsComponent,
    PackagingDetailsTableComponent,
    PackagingDetailsRowComponent,
    PackageUnitComponent,
    BarcodeComponent,
    BarcodeListBoxComponent,
    StringListBuilderComponent,
    ProductIdentifierListBuilderComponent,
    LcExpandCollapseWithEditComponent,
    EditConflictsSummaryComponent,
    NewItemSearchComponent,
  ],
  exports: [
    BasicProductInformationComponent,
    ClinicalAttributesComponent,
    DescriptiveAttributesComponent,
    UnspscControlComponent,
    UnspscSearchControlComponent,
    EquipmentAttributesComponent,
    ProductDocumentationComponent,
    ChangeHistoryComponent,
    CatalogNotesComponent,
    AddEditCatalogNoteComponent,
    EnterpriseProductIdentifierComponent,
    PackageUnitComponent,
    SuggestedItemsComponent,
    PackagingComponent,
    PackagingDetailsComponent,
    PackagingDetailsTableComponent,
    PackagingDetailsRowComponent,
    PackageUnitComponent,
    BarcodeComponent,
    BarcodeListBoxComponent,
    StringListBuilderComponent,
    ProductIdentifierListBuilderComponent,
    LcExpandCollapseWithEditComponent,
    EditConflictsSummaryComponent,
    NewItemSearchComponent,
  ],
  providers: [
    ExpandCollapseEditService,
  ]
})
export class CommonCatalogModule {
}
