import {NgModule} from '@angular/core';
import {CommonModule, DatePipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {LotManagementRouterModule} from './lot-management-router.module';
import {LotManagementComponent} from './lot-management.component';
import {AddLotComponent} from './add-lot/add-lot.component';
import {ApproveDisapproveLotComponent} from './approve-disapprove-lot/approve-disapprove-lot.component';
import {EditLotComponent} from './edit-lot/edit-lot.component';
import {ViewLotComponent} from './view-lot/view-lot.component';
import {LcSlepNdcInputComponent} from '../components/lc-slep-ndc-input/lc-slep-ndc-input.component';
import {LotManagementApiService} from './services/lot-management-api.service';
import {LotManagementStateService} from './services/lot-management-state.service';
import {NsnManagementApiService} from '../nsn-management/services/nsn-management-api.service';
import {SiteManagementApiService} from '../site-management/services/site-management-api.service';
import {SlepNsnStatusService} from '../services/slep-nsn-status.service';
import {PipesModule} from '../../../pipes/pipes.module';
import {BulkUpdateLotComponent} from './bulk-update-lot/bulk-update-lot.component';

@NgModule({
  imports: [
    CommonComponentsModule.forRoot(),
    CommonModule,
    FormsModule,
    LotManagementRouterModule,
    PipesModule
  ],
  declarations: [
    LotManagementComponent,
    AddLotComponent,
    ApproveDisapproveLotComponent,
    EditLotComponent,
    ViewLotComponent,
    LcSlepNdcInputComponent,
    BulkUpdateLotComponent
  ],
  exports: [
    LotManagementComponent,
    AddLotComponent,
    ApproveDisapproveLotComponent,
    EditLotComponent,
    ViewLotComponent,
    BulkUpdateLotComponent,
    LcSlepNdcInputComponent
  ],
  providers: [
    DatePipe,
    SlepNsnStatusService,
    LotManagementApiService,
    LotManagementStateService,
    NsnManagementApiService,
    SiteManagementApiService
  ]
})
export class LotManagementModule {
}
