import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {OrderFulfillmentComponent} from './order-fulfillment.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {LoggerService, NotificationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FulfillmentPipesModule} from '../pipes/fulfillment-pipes.module';
import {ToastrModule} from 'ngx-toastr';
import {OrderFulfillmentApiService} from './services/order-fulfillment-api.service';
import {InventoryService} from '../../inventory/services/inventory.service';
import {InventoryApiService} from '../../inventory/services/inventory-api.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';


describe('OrderFulfillmentComponent', () => {
  let component: OrderFulfillmentComponent;
  let fixture: ComponentFixture<OrderFulfillmentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [PipesModule, CommonComponentsModule, NavigationTestModule.forRoot(), HttpTestModule.forRoot(), BrowserAnimationsModule,
        FormsModule, FulfillmentPipesModule, ToastrModule.forRoot()],
      declarations: [OrderFulfillmentComponent],
      providers: [LoggerService, NotificationService, OrderFulfillmentApiService, InventoryService, InventoryApiService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrderFulfillmentComponent);
    component = fixture.componentInstance;
    component.searchingForOwners = true;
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
