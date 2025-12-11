import {UIRouterModule} from '@uirouter/angular';
import {CommonComponentsModule} from '@lc-common-components';
import {CommonModule} from '@angular/common';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {EhrExternalApiService} from './services/ehr-external-api.service';
import {EhrInternalApiService} from './services/ehr-internal-api.service';
import {DmlssHostApiService} from '../dmlss-host/services/dmlss-host-api.service';
import {OfferApiService} from './ehr-item-sync/services/offer-api.service';
import {EhrItemSyncService} from './ehr-item-sync/services/ehr-item-sync.service';
import {AbiCatalogApiService} from './ehr-item-sync/services/abi-catalog-api.service';
import {EhrNewOfferComponent} from './ehr-item-sync/components/ehr-new-offer/ehr-new-offer.component';
import {EhrManagementComponent} from './ehr-management.component';
import {LcSiteCustomerComponent} from './components/lc-site-customer/lc-site-customer.component';
import {EhrAbiSearchDetailsComponent} from './ehr-item-sync/views/ehr-abi-search-details/ehr-abi-search-details.component';
import {EhrOfferSearchComponent} from './ehr-item-sync/views/ehr-offer-search/ehr-offer-search.component';
import {EhrItemSyncDetailsComponent} from './ehr-item-sync/views/ehr-item-sync-details/ehr-item-sync-details.component';
import {EhrEquipmentSyncComponent} from './ehr-equipment-sync/ehr-equipment-sync.component';
import {EhrItemSyncComponent} from './ehr-item-sync/ehr-item-sync.component';
import {EhrSiteCustomerManagementComponent} from './ehr-site-customer-management/ehr-site-customer-management.component';
import {EhrAbiSearchComponent} from './ehr-item-sync/views/ehr-abi-search/ehr-abi-search.component';
import {NgModule} from '@angular/core';
import { EhrManageEndpointClientComponent } from './ehr-manage-endpoint-client/ehr-manage-endpoint-client.component';
import {EhrTestingComponent} from './ehr-testing/ehr-testing.component';
import {CommunicationsEhrApiService} from '../../communications/ehr-messages/services/communications-ehr-api.service';
import {DirectivesModule} from '../../../directives/directives.module';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    UIRouterModule.forChild(),
    PipesModule.forRoot(),
    DirectivesModule
  ],
  declarations: [
    EhrSiteCustomerManagementComponent,
    EhrEquipmentSyncComponent,
    EhrItemSyncComponent,
    EhrItemSyncDetailsComponent,
    EhrAbiSearchComponent,
    EhrOfferSearchComponent,
    LcSiteCustomerComponent,
    EhrAbiSearchDetailsComponent,
    EhrNewOfferComponent,
    EhrManagementComponent,
    EhrManageEndpointClientComponent,
    EhrTestingComponent,
  ],
  providers: [
    EhrExternalApiService,
    EhrInternalApiService,
    DmlssHostApiService,
    EhrItemSyncService,
    OfferApiService,
    AbiCatalogApiService,
    CommunicationsEhrApiService
  ]
})
export class EhrManagementModule {
}
