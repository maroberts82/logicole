import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ReceiptDiscrepancyComponent } from './receipt-discrepancy.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DueInService} from '../../../../dueIns/services/duein.service';
import {DueInServiceMock} from '../../../../dueIns/services/duein.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../../spec-helper/a11y-tests.spec';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {Discrepancy} from '../../../../models/discrepancy.model';
import {ReceiptService} from '../../../services/receipt.service';
import {ReceiptServiceMock} from '../../../services/receipt.service.mock';
import {ReceiptDetail} from '../../../../models/receipt-detail.model';
import {ReceiptDetailServiceMock} from '../../../services/receipt-detail.service.mock';
import {ReceiptDetailService} from '../../../services/receipt-detail-service';
import {ReceiptDetailApiService} from '../../../services/receipt-detail-api.service';
import {ReceiptDetailApiServiceMock} from '../../../services/receipt-detail-api.service.mock';

describe('ReceiptDiscrepancyComponent', () => {
  let component: ReceiptDiscrepancyComponent;
  let fixture: ComponentFixture<ReceiptDiscrepancyComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [ReceiptDiscrepancyComponent],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ReceiptService, useClass: ReceiptServiceMock},
        {provide: ReceiptDetailService, useClass: ReceiptDetailServiceMock},
        {provide: ReceiptDetailApiService, useClass: ReceiptDetailApiServiceMock},
        {provide: DueInService, useClass: DueInServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ReceiptDiscrepancyComponent);
    component = fixture.componentInstance;
    component.discrepancy = new Discrepancy();
    component.discrepancy.billedQuantity = 0;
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
