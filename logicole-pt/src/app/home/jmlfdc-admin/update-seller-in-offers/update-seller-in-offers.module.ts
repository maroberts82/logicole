import { NgModule, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { CommonModule } from '@angular/common';

import {FormsModule} from '@angular/forms';
import {UpdateSellerInOffersComponent} from './update-seller-in-offers.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FileManagerService} from '../../../services/file-manager.service';
import {UpdateSellerInOffersApiService} from './services/update-seller-in-offers-api.service';
import {UpdateSellerInOffersPipe} from './pipes/update-seller-in-offers.pipe';

@NgModule({
    imports: [
        CommonModule,
        FormsModule,
        PipesModule,
        CommonComponentsModule,
    ],
    schemas: [CUSTOM_ELEMENTS_SCHEMA],
    declarations: [UpdateSellerInOffersComponent, UpdateSellerInOffersPipe],
    exports: [UpdateSellerInOffersComponent],
    providers: [FileManagerService, UpdateSellerInOffersApiService]
})
export class UpdateSellerInOffersModule { }
