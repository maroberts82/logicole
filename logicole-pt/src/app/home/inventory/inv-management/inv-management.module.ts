import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {InvManagementComponent} from './inv-management.component';
import {InvLocationsModule} from '../inv-locations/inv-locations.module';
import {InvStorageLocationsModule} from '../inv-storage-locations/inv-storage-locations.module';
import {InvOwnersModule} from '../inv-owners/inv-owners.module';
import {UIRouterModule} from '@uirouter/angular';

@NgModule({
  imports: [
    CommonModule,
    PipesModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    InvLocationsModule,
    InvStorageLocationsModule,
    InvOwnersModule,
    UIRouterModule
  ],

  declarations: [
    InvManagementComponent,
  ],
  exports: [
    InvManagementComponent,
  ]
})
export class InvManagementModule {
}
