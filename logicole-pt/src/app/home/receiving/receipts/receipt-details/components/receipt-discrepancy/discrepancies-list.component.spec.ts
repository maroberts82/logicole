import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { DiscrepanciesListComponent } from './discrepancies-list.component';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {DueInService} from '../../../../dueIns/services/duein.service';
import {DueInServiceMock} from '../../../../dueIns/services/duein.service.mock';
import {DueInApiService} from '../../../../dueIns/services/duein-api.service';
import {DueInApiServiceMock} from '../../../../dueIns/services/duein-api.service.mock';
import {ReceiptService} from '../../../services/receipt.service';
import {ReceiptServiceMock} from '../../../services/receipt.service.mock';
import {ReceiptDetailService} from '../../../services/receipt-detail-service';
import {ReceiptDetailServiceMock} from '../../../services/receipt-detail.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('DiscrepanciesListComponent', () => {
  let component: DiscrepanciesListComponent;
  let fixture: ComponentFixture<DiscrepanciesListComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(async () => {
    await TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [ DiscrepanciesListComponent ],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: DueInService, useClass: DueInServiceMock},
        {provide: DueInApiService, useClass: DueInApiServiceMock},
        {provide: ReceiptService, useClass: ReceiptServiceMock},
        {provide: ReceiptDetailService, useClass: ReceiptDetailServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DiscrepanciesListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
