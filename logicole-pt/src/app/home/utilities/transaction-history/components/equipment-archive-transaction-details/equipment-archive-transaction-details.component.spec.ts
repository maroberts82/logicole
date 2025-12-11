import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { EquipmentArchiveTransactionDetailsComponent } from './equipment-archive-transaction-details.component';
import {LoggerService} from '@lc-logger-service';
import {MaterialManagementArchiveDetailsComponent} from '../material-management-archive-details/material-management-archive-details.component';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LegacyDmlssHistoryApiService} from '../../services/legacy-dmlss-history-api.service';
import {LegacyDmlssHistoryServiceMock} from '../../services/legacy-dmlss-history.service.mock';
import {Transition} from '@uirouter/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('EquipmentArchiveTransactionsComponent', () => {
  let component: EquipmentArchiveTransactionDetailsComponent;
  let fixture: ComponentFixture<EquipmentArchiveTransactionDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MaterialManagementArchiveDetailsComponent],
      imports: [
        PipesModule
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LegacyDmlssHistoryApiService, useClass: LegacyDmlssHistoryServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],

    });
    loggerService = TestBed.inject(LoggerService);

  });

  beforeEach(() => {
    fixture = TestBed.createComponent(EquipmentArchiveTransactionDetailsComponent);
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
