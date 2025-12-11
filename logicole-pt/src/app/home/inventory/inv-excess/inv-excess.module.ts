import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {InvExcessItemDetailsComponent} from './inv-excess-item-details/inv-excess-item-details.component';
import {InvExcessReportCustomerItemDetailsComponent} from './inv-excess-report/inv-excess-report-customer-item-details/inv-excess-report-customer-item-details.component';
import {InvExcessReportDetailsComponent} from './inv-excess-report/inv-excess-report-details/inv-excess-report-details.component';
import {InvExcessReportExcessDetailsComponent} from './inv-excess-report/inv-excess-report-excess-details/inv-excess-report-excess-details.component';
import {InvMyExcessReportsDetailsComponent} from './inv-excess-report/inv-my-excess-reports-details/inv-my-excess-reports-details.component';
import {InvExcessReportComponent} from './inv-excess-report/inv-excess-report.component';
import {InvExcessCustomerRequestDetailsComponent} from './inv-excess-request/inv-excess-customer-request-details/inv-excess-customer-request-details.component';
import {InvExcessRequestDetailsComponent} from './inv-excess-request/inv-excess-request-details/inv-excess-request-details.component';
import {InvExcessRequestExcessDetailsComponent} from './inv-excess-request/inv-excess-request-excess-details/inv-excess-request-excess-details.component';
import {InvExcessRequestStatusComponent} from './inv-excess-request/inv-excess-request-status/inv-excess-request-status.component';
import {InvExcessRequestComponent} from './inv-excess-request/inv-excess-request.component';
import {InvExcessRequestFilterPipe} from './pipes/inv-excess-request-filter.pipe';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../pipes/pipes.module';
import {InvPotentialExcessFilterPipe} from './pipes/inv-potential-excess-filter.pipe';
import {UIRouterModule} from '@uirouter/angular';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule,
    PipesModule.forRoot(),
    UIRouterModule
  ],
  declarations: [
    InvExcessItemDetailsComponent,
    InvExcessReportCustomerItemDetailsComponent,
    InvExcessReportDetailsComponent,
    InvExcessReportExcessDetailsComponent,
    InvExcessReportExcessDetailsComponent,
    InvMyExcessReportsDetailsComponent,
    InvExcessReportComponent,
    InvExcessCustomerRequestDetailsComponent,
    InvExcessRequestDetailsComponent,
    InvExcessRequestExcessDetailsComponent,
    InvExcessRequestStatusComponent,
    InvExcessRequestComponent,
    InvExcessRequestFilterPipe,
    InvPotentialExcessFilterPipe

  ],
  exports: [
  //  InvExcessRoutingModule,
    InvExcessItemDetailsComponent,
    InvExcessReportCustomerItemDetailsComponent,
    InvExcessReportDetailsComponent,
    InvExcessReportExcessDetailsComponent,
    InvExcessReportExcessDetailsComponent,
    InvMyExcessReportsDetailsComponent,
    InvExcessReportComponent,
    InvExcessCustomerRequestDetailsComponent,
    InvExcessRequestDetailsComponent,
    InvExcessRequestExcessDetailsComponent,
    InvExcessRequestStatusComponent,
    InvExcessRequestComponent,
    InvExcessRequestFilterPipe,
    InvPotentialExcessFilterPipe

  ]
})
export class InvExcessModule {
}
