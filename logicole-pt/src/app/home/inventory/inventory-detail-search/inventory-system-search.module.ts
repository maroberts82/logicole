import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
// import {InventorySystemSearchComponent} from './inventory-system-search.component';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {CommonComponentsModule} from '@lc-common-components';
import {UIRouterModule} from '@uirouter/angular';
import {MatExpansionModule} from '@angular/material/expansion';
import {InventoryDetailsComponent} from './inventory-details/inventory-details.component';
import {InvOwnersModule} from '../inv-owners/inv-owners.module';


@NgModule({
    imports: [
        CommonModule,
        FormsModule,
        ReactiveFormsModule,
        CommonComponentsModule,
        PaginationModule.forRoot(),
        PipesModule,
        TooltipModule.forRoot(),
        UIRouterModule,
        MatExpansionModule,
        InvOwnersModule
    ],

  declarations: [
    InventoryDetailsComponent,
  ],
  exports: [
  ]
})
export class InventorySystemSearchModule {
}
