import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {EventEmitter} from '@angular/core';

import {LcQuantityTickerComponent} from './lc-quantity-ticker.component';
import {LoggerService} from '../../services/logger/logger.service';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../services/core/notification.service.mock';

describe('LcQuantityTickerComponent', () => {
  let component: LcQuantityTickerComponent;
  let fixture: ComponentFixture<LcQuantityTickerComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [LcQuantityTickerComponent],
      providers: [LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock}],
      schemas: []
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcQuantityTickerComponent);
    component = fixture.componentInstance;
    component.index = '0';
    component.quantity = 0;
    component.quantityChange = new EventEmitter<number>();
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
