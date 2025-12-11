import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {BuyerShippingAddressComponent} from './buyer-shipping-address.component';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService} from '@lc-services/*';
import {BuyerService} from '../services/buyer.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BuyerServiceMock} from '../services/buyer.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('BuyerShippingAddressComponent', () => {
  let component: BuyerShippingAddressComponent;
  let fixture: ComponentFixture<BuyerShippingAddressComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule, PipesModule.forRoot() ],
      declarations: [ BuyerShippingAddressComponent ],
      providers: [LoggerService,
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
        ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BuyerShippingAddressComponent);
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
