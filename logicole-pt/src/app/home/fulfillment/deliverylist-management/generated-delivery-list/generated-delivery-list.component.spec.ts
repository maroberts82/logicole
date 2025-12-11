import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { GeneratedDeliveryListComponent } from './generated-delivery-list.component';
import {LoggerService} from '@lc-logger-service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FulfillmentPipesModule} from '../../pipes/fulfillment-pipes.module';
import {DeliverylistManagementService} from '../services/deliverylist-management.service';
import {PicklistManagementService} from '../../picklist-management/services/picklist-management.service';
import {InventoryService} from '../../../inventory/services/inventory.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NotificationService} from '@lc-services/*';

describe('GeneratedDeliveryListComponent', () => {
  let component: GeneratedDeliveryListComponent;
  let fixture: ComponentFixture<GeneratedDeliveryListComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        CommonComponentsModule,
        FormsModule,
        PipesModule,
        BrowserAnimationsModule,
        FulfillmentPipesModule
      ],
      declarations: [ GeneratedDeliveryListComponent ],
      providers: [
        DeliverylistManagementService,
        PicklistManagementService,
        NotificationService,
        InventoryService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
    .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GeneratedDeliveryListComponent);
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
