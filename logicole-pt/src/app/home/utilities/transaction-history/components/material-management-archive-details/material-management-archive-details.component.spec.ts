import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {MaterialManagementArchiveDetailsComponent} from './material-management-archive-details.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Transition} from '@uirouter/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {LegacyDmlssHistoryApiService} from '../../services/legacy-dmlss-history-api.service';
import {LegacyDmlssHistoryServiceMock} from '../../services/legacy-dmlss-history.service.mock';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {LegacyDmlssHistoryService} from '../../services/legacy-dmlss-history.service';
import {LegacyDmlssHistoryApiServiceMock} from '../../services/legacy-dmlss-history-api.service.mock';

describe('MaterialManagementArchiveDetailsComponent', () => {
  let component: MaterialManagementArchiveDetailsComponent;
  let fixture: ComponentFixture<MaterialManagementArchiveDetailsComponent>;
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
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LegacyDmlssHistoryService, useClass: LegacyDmlssHistoryServiceMock},
        {provide: LegacyDmlssHistoryApiService, useClass: LegacyDmlssHistoryApiServiceMock},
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
    fixture = TestBed.createComponent(MaterialManagementArchiveDetailsComponent);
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
