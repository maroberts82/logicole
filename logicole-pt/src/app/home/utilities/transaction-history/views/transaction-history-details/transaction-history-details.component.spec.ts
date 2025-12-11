import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';
import {TransactionHistoryDetailsComponent} from './transaction-history-details.component';
import {LoggerService} from '@lc-logger-service';
import { CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import { Transition } from '@uirouter/core';
import {TransactionHistoryService} from '../../services/transaction-history.service';
import {TransactionHistoryApiService} from '../../services/transaction-history-api.service';
import {TransactionHistoryApiServiceMock} from '../../services/transaction-history-api.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../services/util.service';
import { CurrencyPipe } from '@angular/common';
import {PipesModule} from '../../../../../pipes/pipes.module';

describe('TransactionHistoryDetailsComponent', () => {
  let component: TransactionHistoryDetailsComponent;
  let fixture: ComponentFixture<TransactionHistoryDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ TransactionHistoryDetailsComponent ],
      imports: [
        PipesModule.forRoot()
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        UtilService,
        LoggerService,
        TransactionHistoryService,
        {provide: TransactionHistoryApiService, useClass: TransactionHistoryApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
        CurrencyPipe
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(TransactionHistoryDetailsComponent);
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
