import {CUSTOM_ELEMENTS_SCHEMA, NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {InvRecDetailsComponent} from '../inv-rec-search/inv-rec-details/inv-rec-details.component';
import {InvRecLocDetailsComponent} from '../inv-rec-search/inv-rec-loc-details/inv-rec-loc-details.component';
import {CommonComponentsModule} from '@lc-common-components';
import {InvLocationsModule} from '../inv-locations/inv-locations.module';
import {InvStorageLocationAddComponent} from './inv-storage-location-add/inv-storage-location-add.component';
import {InvStorageLocationInfoComponent} from './inv-storage-location-info/inv-storage-location-info.component';
import { InventorySystemLocationComponent } from './inventory-system-location-component/inventory-system-location.component';
import {InvRecLocAccountabilityDetailsComponent} from '../inv-rec-accountability/inv-rec-loc-accountability-details/inv-rec-loc-accountability-details.component';
import {InvRecAccountabilityDetailsComponent} from '../inv-rec-accountability/inv-rec-accountability-details/inv-rec-accountability-details.component';
import { InvStorageLocationSearchComponent } from './inv-storage-location-info/inv-storage-location-search/inv-storage-location-search.component';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule,
    InvLocationsModule

  ],

  declarations: [
    InvStorageLocationAddComponent,
    InvStorageLocationInfoComponent,
    InventorySystemLocationComponent,
    InvStorageLocationSearchComponent
  ],
  exports: [
    InvStorageLocationAddComponent,
    InvStorageLocationInfoComponent,
    InventorySystemLocationComponent,
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA]

})
export class InvStorageLocationsModule {
}

