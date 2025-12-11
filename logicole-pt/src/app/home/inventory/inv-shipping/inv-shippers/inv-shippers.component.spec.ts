import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {InvShippingService} from '../services/inv-shipping.service';
import {InvShippingApiService} from '../services/inv-shipping-api.service';
import {InvShippersComponent} from './inv-shippers.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {InvShippingApiServiceMock} from '../services/inv-shipping-api.service.mock';
import {PipesModule} from '../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('InvShippersComponent', () => {
  let component: InvShippersComponent;
  let fixture: ComponentFixture<InvShippersComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [PipesModule, CommonComponentsModule, BrowserAnimationsModule],
      declarations: [InvShippersComponent],
      providers: [
        LoggerService,
        NotificationService,
        InvShippingService,
        {provide: InvShippingApiService, useClass: InvShippingApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvShippersComponent);
    component = fixture.componentInstance;
    component.shipperWrapperComponent.recordCount = 10;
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
          logger.error(`${error}`);
        });
    }));
  });

});
