import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {LoggerService, LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CartApiService} from '../../cart/services/cart-api.service';
import {CartService} from '../../cart/services/cart.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CatalogSearchService} from '../../catalog/catalog-search/services/catalog-search.service';
import {CatalogSearchApiService} from '../../catalog/catalog-search/services/catalog-search-api.service';
import {CatalogSearchProductApiService} from '../../catalog/catalog-search/services/catalog-search-product-api.service';
import {ViewOrderApiService} from '../../view-orders/services/view-order-api.service';
import {WishlistApiService} from '../../lists/services/wishlist-api.service';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {CartItemsComponent} from './cart-items.component';
import {FormsModule} from '@angular/forms';
import {ListService} from '../../lists/services/list.service';
import {ListApiService} from '../../lists/services/list-api.service';
import {BuyerService} from '../../../organization/organization-role-services-management/buyer/services/buyer.service';
import {BuyerApiService} from '../../../organization/organization-role-services-management/buyer/services/buyer-api.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {AnimationBuilder} from '@angular/animations';


describe('CartItemsComponent', () => {
    let component: CartItemsComponent;
    let fixture: ComponentFixture<CartItemsComponent>;
    let loggerService: LoggerService;

    beforeEach(waitForAsync(() => {
        TestBed.configureTestingModule({
            imports: [
                HttpTestModule.forRoot(), ToastrModule.forRoot(), PipesModule.forRoot(), NavigationTestModule.forRoot(), FormsModule ],
          declarations: [CartItemsComponent],
          providers: [
            {provide: LoginService, useClass: LoginServiceMock},
            {provide: NotificationService, useClass: NotificationServiceMock},
            CatalogSearchService, CatalogSearchApiService, CatalogSearchProductApiService,
            ListService, ListApiService, BuyerService, BuyerApiService, AnimationBuilder,
            CartService, CartApiService, ProfileApiService, ViewOrderApiService, WishlistApiService],
          schemas: [CUSTOM_ELEMENTS_SCHEMA]
        })
          .compileComponents();
      loggerService = TestBed.inject(LoggerService);
    }));

    beforeEach(() => {
        fixture = TestBed.createComponent(CartItemsComponent);
        component = fixture.componentInstance;
        fixture.detectChanges();
    });

    it('should create', () => {
        expect(component).toBeTruthy();
    });

    describe('Accessibility Tests', () => {
        it('should have no a11y violations', waitForAsync(() => {
            a11yTests(fixture.nativeElement)
                .then((results) => {
                    expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
                })
                .catch((error) => {
                    loggerService.error(`${error}`);
                });
        }));
    });
});
