import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DeliveryListReportComponent} from './delivery-list-report.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {DeliverylistManagementService} from '../../services/deliverylist-management.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DeliverylistManagementServiceMock} from '../../services/deliverylist-management.service.mock';

describe('DeliveryListReportComponent', () => {
  let component: DeliveryListReportComponent;
  let fixture: ComponentFixture<DeliveryListReportComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DeliveryListReportComponent],
      providers: [
        {provide: DeliverylistManagementService, useClass: DeliverylistManagementServiceMock},
        LoggerService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeliveryListReportComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
