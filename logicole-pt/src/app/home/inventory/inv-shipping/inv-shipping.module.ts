import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {InvShippingComponent} from './inv-shipping.component';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {InvShipmentFilterPipe} from './pipes/inv-shipment-filter.pipe';
import {InvShipmentDetailsComponent} from './inv-shipment-details/inv-shipment-details.component';
import {InvShipmentInfoComponent} from './inv-shipment-info/inv-shipment-info.component';
import {InvShipmentItemComponent} from './inv-shipment-item/inv-shipment-item.component';
import {InvShipmentTrackingHistoryComponent} from './inv-shipment-tracking-history/inv-shipment-tracking-history.component';
import {InvShipperAddComponent} from './inv-shipper-add/inv-shipper-add.component';
import {InvShipperDetailsComponent} from './inv-shipper-details/inv-shipper-details.component';
import {InvShipperInfoComponent} from './inv-shipper-info/inv-shipper-info.component';
import {InvShippersComponent} from './inv-shippers/inv-shippers.component';
import {UIRouterModule} from '@uirouter/angular';

@NgModule({
  imports: [
    CommonModule,
    CommonComponentsModule.forRoot(),
    PipesModule,
    FormsModule,
    UIRouterModule
  ],
  declarations: [
    InvShippingComponent,
    InvShipmentFilterPipe,
    InvShipmentDetailsComponent,
    InvShipmentInfoComponent,
    InvShipmentItemComponent,
    InvShipperAddComponent,
    InvShipperDetailsComponent,
    InvShipmentTrackingHistoryComponent,
    InvShipperInfoComponent,
    InvShippersComponent,

  ],
  exports: [
    InvShippingComponent,
    InvShipmentDetailsComponent,
    InvShipmentInfoComponent,
    InvShipmentItemComponent,
    InvShipmentTrackingHistoryComponent,
    InvShipperAddComponent,
    InvShipperDetailsComponent,
    InvShipperInfoComponent,
    InvShippersComponent,
  ]
})
export class InvShippingModule {
}
