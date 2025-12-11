import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ReceiptNotesComponent} from './receipt-notes.component';
import {DueInService} from '../../dueIns/services/duein.service';
import {DueInServiceMock} from '../../dueIns/services/duein.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {ReceiptService} from '../services/receipt.service';
import {ReceiptServiceMock} from '../services/receipt.service.mock';
import {ReceiptDetailService} from '../services/receipt-detail-service';
import {ReceiptDetailServiceMock} from '../services/receipt-detail.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';

describe('ReceiptNotesComponent', () => {
  let component: ReceiptNotesComponent;
  let fixture: ComponentFixture<ReceiptNotesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ReceiptNotesComponent],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: DueInService, useClass: DueInServiceMock},
        {provide: ReceiptService, useClass: ReceiptServiceMock},
        {provide: ReceiptDetailService, useClass: ReceiptDetailServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ReceiptNotesComponent);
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
