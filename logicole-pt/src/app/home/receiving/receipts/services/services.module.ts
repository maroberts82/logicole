import { ModuleWithProviders, NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReceiptService } from './receipt.service';
import {ReceiptApiService} from './receipt-api.service';
import {ReceiptDetailService} from './receipt-detail-service';



@NgModule({
  imports: [
    CommonModule
  ],
  providers: [
    ReceiptService, ReceiptApiService, ReceiptDetailService
  ]
})
export class ServicesModule {}
