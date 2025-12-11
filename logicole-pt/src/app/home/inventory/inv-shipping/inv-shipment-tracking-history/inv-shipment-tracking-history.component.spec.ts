import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {InvShippingService} from '../services/inv-shipping.service';
import {InvShipmentTrackingHistoryComponent} from './inv-shipment-tracking-history.component';
import {InvShipmentTrackingHistoryEvent} from '../models/inv-shipment-tracking-history-event.model';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NavigationTestModule} from '@lc-test-modules';

export class InvShippingServiceMock {

  constructor() {
  }

  public getShipmentTrackingHistoryEvents(): InvShipmentTrackingHistoryEvent[] {
    return [];
  }
}

describe('InvShipmentTrackingHistoryComponent', () => {
  let component: InvShipmentTrackingHistoryComponent;
  let fixture: ComponentFixture<InvShipmentTrackingHistoryComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NavigationTestModule.forRoot()],
      declarations: [InvShipmentTrackingHistoryComponent],
      providers: [LoggerService,
        {provide: InvShippingService, useClass: InvShippingServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvShipmentTrackingHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          logger.error(`${error}`);
        });
    }));
  });

});
