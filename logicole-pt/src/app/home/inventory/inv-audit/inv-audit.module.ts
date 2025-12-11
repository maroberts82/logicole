import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {InvAuditComponent} from './inv-audit.component';
import {CommonComponentsModule} from '@lc-common-components';
import {InvAuditCancelledDetailsComponent} from './inv-audit-cancelled-details/inv-audit-cancelled-details.component';
import {InvAuditCompletedDetailsComponent} from './inv-audit-completed-details/inv-audit-completed-details.component';
import {InvAuditCompletedInfoComponent} from './inv-audit-completed-info/inv-audit-completed-info.component';
import {InvAuditCountlistInfoComponent} from './inv-audit-countlist-info/inv-audit-countlist-info.component';
import {InvAuditFinalizeDetailsComponent} from './inv-audit-finalize-details/inv-audit-finalize-details.component';
import {InvAuditNotificationInfoComponent} from './inv-audit-notification-info/inv-audit-notification-info.component';
import {InvAuditPocInfoComponent} from './inv-audit-poc-info/inv-audit-poc-info.component';
import {InvAuditProgressDetailsComponent} from './inv-audit-progress-details/inv-audit-progress-details.component';
import {InvAuditResearchDetailsComponent} from './inv-audit-research-details/inv-audit-research-details.component';
import {InvAuditScheduledCreateComponent} from './inv-audit-scheduled-create/inv-audit-scheduled-create.component';
import {InvAuditScheduledDetailsComponent} from './inv-audit-scheduled-details/inv-audit-scheduled-details.component';
import {InvAuditScheduledInfoComponent} from './inv-audit-scheduled-info/inv-audit-scheduled-info.component';
import {InvAuditSelectedLocationsComponent} from './inv-audit-selected-locations/inv-audit-selected-locations.component';
import {InvAuditSelectedStorageAreasComponent} from './inv-audit-selected-storage-areas/inv-audit-selected-storage-areas.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {UIRouterModule} from '@uirouter/angular';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    PipesModule.forRoot(),
    UIRouterModule
  ],
  declarations: [
    InvAuditComponent,
    InvAuditCancelledDetailsComponent,
    InvAuditCompletedDetailsComponent,
    InvAuditCompletedInfoComponent,
    InvAuditCompletedInfoComponent,
    InvAuditCountlistInfoComponent,
    InvAuditFinalizeDetailsComponent,
    InvAuditNotificationInfoComponent,
    InvAuditPocInfoComponent,
    InvAuditProgressDetailsComponent,
    InvAuditResearchDetailsComponent,
    InvAuditScheduledCreateComponent,
    InvAuditScheduledDetailsComponent,
    InvAuditScheduledInfoComponent,
    InvAuditSelectedLocationsComponent,
    InvAuditSelectedStorageAreasComponent
  ],
  exports: [
    InvAuditComponent,
   // InvAuditRoutingModule,
    InvAuditCancelledDetailsComponent,
    InvAuditCompletedDetailsComponent,
    InvAuditCompletedInfoComponent,
    InvAuditCompletedInfoComponent,
    InvAuditCountlistInfoComponent,
    InvAuditFinalizeDetailsComponent,
    InvAuditNotificationInfoComponent,
    InvAuditPocInfoComponent,
    InvAuditProgressDetailsComponent,
    InvAuditResearchDetailsComponent,
    InvAuditScheduledCreateComponent,
    InvAuditScheduledDetailsComponent,
    InvAuditScheduledInfoComponent,
    InvAuditSelectedLocationsComponent,
    InvAuditSelectedStorageAreasComponent
  ]
})
export class InvAuditModule {
}
