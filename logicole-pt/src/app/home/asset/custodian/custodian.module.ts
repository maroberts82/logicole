import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {CustodianComponent} from './custodian.component';
import {CustodianManagementComponent} from './custodian-management/custodian-management.component';
import {CustodianDetailsComponent} from './views/custodian-details/custodian-details.component';
import {CustodianRoutingModule} from './custodian-routing.module';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {FormsModule} from '@angular/forms';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {PipesModule} from '../../../pipes/pipes.module';
import {CustodianNewComponent} from './views/custodian-new/custodian-new.component';
import {CustodianApiService} from './services/custodian-api.service';
import {CustodianService} from './services/custodian.service';
import {CustodianTabContentComponent} from './components/custodian-tab-content/custodian-tab-content.component';
import {CustodianViewComponent} from './components/custodian-view/custodian-view.component';
import {CustodianEditComponent} from './components/custodian-edit/custodian-edit.component';
import {AssetClassificationApiService} from '../classification/services/asset-classification-api.service';
import {AssetClassificationService} from '../classification/services/asset-classification.service';
import {AssetManagementBulkUpdateService} from '../asset-management/services/asset-management-bulk-update.service';
import {AssetService} from '../asset-management/services/asset.service';
import {AssetApiService} from '../asset-management/services/asset-api.service';
import {MedicalEquipmentApiService} from '../medical-equipment/services/medical-equipment-api.service';
import {MedicalEquipmentService} from '../medical-equipment/services/medical-equipment.service';
import {NomenclatureDetailsService} from '../classification/nomenclature/services/nomenclature-details.service';
import {NomenclatureSearchService} from '../classification/nomenclature/services/nomenclature-search.service';
import {ManufacturerSearchService} from '../classification/manufacturer/services/manufacturer-search.service';
import { CustodianInventoryViewComponent } from './components/custodian-inventory-view/custodian-inventory-view.component';
import { CustodianNotesComponent } from './components/custodian-notes/custodian-notes.component';
import { CustodianInventoryEditComponent } from './components/custodian-inventory-edit/custodian-inventory-edit.component';
import {SubcustodianDetailsComponent} from './components/subcustodian-details/subcustodian-details.component';
import {SubcustodianTabContentComponent} from './components/subcustodian-tab-content/subcustodian-tab-content.component';
import {SubcustodianViewComponent} from './components/subcustodian-view/subcustodian-view.component';
import { SubcustodianAssignedEquipmentComponent } from './components/subcustodian-assigned-equipment/subcustodian-assigned-equipment.component';

@NgModule({
  declarations: [
    CustodianComponent,
    CustodianDetailsComponent,
    CustodianManagementComponent,
    CustodianNewComponent,
    CustodianNewComponent,
    CustodianTabContentComponent,
    CustodianViewComponent,
    CustodianEditComponent,
    CustodianInventoryViewComponent,
    CustodianNotesComponent,
    SubcustodianTabContentComponent,
    SubcustodianViewComponent,
    SubcustodianDetailsComponent,
    CustodianInventoryEditComponent,
    SubcustodianAssignedEquipmentComponent
  ],
  imports: [
    CommonComponentsModule.forRoot(),
    CommonModule,
    CustodianRoutingModule,
    DirectivesModule,
    FormsModule,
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
    CustodianApiService,
    CustodianService,
    ManufacturerSearchService,
    MedicalEquipmentApiService,
    MedicalEquipmentService,
    NomenclatureDetailsService,
    NomenclatureSearchService
  ]
})
export class CustodianModule { }
