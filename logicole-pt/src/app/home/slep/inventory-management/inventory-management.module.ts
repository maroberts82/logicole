import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {InventoryManagementComponent} from './inventory-management.component';
import {InventoryManagementRouterModule} from './inventory-management-router.module';
import {SlepPipesModule} from '../pipes/slep-pipes.module';
import {EditInventoryComponent} from './edit-inventory/edit-inventory.component';
import {AddLotsToInventoryComponent} from './edit-inventory/add-lots-to-inventory/add-lots-to-inventory.component';
import {EditInventoryStateService} from './services/edit-inventory-state.service';
import {InventoryManagementStateService} from './services/inventory-management-state.service';
import {InventoryManagementApiService} from './services/inventory-management-api.service';
import {SiteManagementApiService} from '../site-management/services/site-management-api.service';
import {SlepNsnStatusService} from '../services/slep-nsn-status.service';
import {NsnManagementApiService} from '../nsn-management/services/nsn-management-api.service';
import {PipesModule} from '../../../pipes/pipes.module';

@NgModule({
  imports: [
    CommonComponentsModule.forRoot(),
    CommonModule,
    FormsModule,
    InventoryManagementRouterModule,
    SlepPipesModule,
    PipesModule
  ],
  declarations: [
    InventoryManagementComponent,
    EditInventoryComponent,
    AddLotsToInventoryComponent
  ],
  exports: [
    InventoryManagementComponent,
    EditInventoryComponent,
    AddLotsToInventoryComponent
  ],
  providers: [
    EditInventoryStateService,
    InventoryManagementStateService,
    InventoryManagementApiService,
    SiteManagementApiService,
    SlepNsnStatusService,
    NsnManagementApiService
  ]
})
export class InventoryManagementModule {
}
