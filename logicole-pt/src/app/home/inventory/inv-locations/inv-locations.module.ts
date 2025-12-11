import {CUSTOM_ELEMENTS_SCHEMA, NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {InvRecDetailsComponent} from '../inv-rec-search/inv-rec-details/inv-rec-details.component';
import {InvRecLocDetailsComponent} from '../inv-rec-search/inv-rec-loc-details/inv-rec-loc-details.component';
import {InvRecLocAccountabilityDetailsComponent} from '../inv-rec-accountability/inv-rec-loc-accountability-details/inv-rec-loc-accountability-details.component';
import {InvRecAccountabilityDetailsComponent} from '../inv-rec-accountability/inv-rec-accountability-details/inv-rec-accountability-details.component';
import {CommonComponentsModule} from '@lc-common-components';
import {InvLocationItemDetailsComponent} from './inv-location-item-details/inv-location-item-details.component';
import { InvLocationFinderComponent } from './inv-location-finder/inv-location-finder.component';
import {PipesModule} from '../../../pipes/pipes.module';

@NgModule({
    imports: [
        CommonModule,
        FormsModule,
        CommonComponentsModule,
        PipesModule
    ],

  declarations: [
    InvLocationItemDetailsComponent,
    InvLocationFinderComponent
  ],
  exports: [
    InvLocationItemDetailsComponent,
    InvLocationFinderComponent
  ],
  schemas: [CUSTOM_ELEMENTS_SCHEMA]
})
export class InvLocationsModule {
}
