import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { InvReplenishmentComponent } from './inv-replenishment.component';
import {UIRouterModule} from '@uirouter/angular';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';



@NgModule({
  declarations: [InvReplenishmentComponent],
  imports: [
    UIRouterModule,
    CommonComponentsModule,
    CommonModule,
    FormsModule
  ]
})
export class InvReplenishmentModule { }
