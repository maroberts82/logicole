import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {BuyerService} from '../services/buyer.service';
import {BuyerAssociatedBuyerAccountComponent} from './buyer-associated-buyer-account.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {BuyerServiceMock} from '../services/buyer.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';

describe('BuyerAssociatedBuyerAccountComponent', () => {
  let component: BuyerAssociatedBuyerAccountComponent;
  let fixture: ComponentFixture<BuyerAssociatedBuyerAccountComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule, PipesModule],
      declarations: [ BuyerAssociatedBuyerAccountComponent ],
      providers: [LoggerService,
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
        ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BuyerAssociatedBuyerAccountComponent);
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
