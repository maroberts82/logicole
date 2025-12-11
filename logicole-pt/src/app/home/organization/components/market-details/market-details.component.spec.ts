import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MarketDetailsComponent} from './market-details.component';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {OrganizationService} from '../../services/organization.service';
import {OrganizationServiceMock} from '../../services/organization.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('MarketDetailsComponent', () => {
  let component: MarketDetailsComponent;
  let fixture: ComponentFixture<MarketDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [MarketDetailsComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, UtilService, CurrencyPipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));
  beforeEach(() => {
    fixture = TestBed.createComponent(MarketDetailsComponent);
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
