import {NgModule, ModuleWithProviders} from '@angular/core';
import { CommonModule } from '@angular/common';
import {UpdateSellerInOffersApiService} from './update-seller-in-offers-api.service';

@NgModule({
    imports: [
        CommonModule
    ],
    providers: [UpdateSellerInOffersApiService]
})
export class UpdateSellerInOffersModule {
    public static forRoot(): ModuleWithProviders {
        return {
            ngModule: UpdateSellerInOffersModule,
            providers: [
                UpdateSellerInOffersApiService
            ]
        };
    }
}
