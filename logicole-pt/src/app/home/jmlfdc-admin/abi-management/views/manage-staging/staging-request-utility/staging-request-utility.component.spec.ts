import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {StagingRequestUtilityComponent} from './staging-request-utility.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {AbiStagingSearchComponent} from '../../../components/abi-staging-search/abi-staging-search.component';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {AbiTaskHistoryManagerApiService} from '../../../services/abi-task-history-manager-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../../services/abi-staging-management-api.service.mock';
import {AbiUtilityApiServiceMock} from '../../../services/abi-utility-api.service.mock';
import {AbiTaskHistoryManagerApiServiceMock} from '../../../services/abi-task-history-manager-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('StagingRequestUtilityComponent', () => {
  let component: StagingRequestUtilityComponent;
  let fixture: ComponentFixture<StagingRequestUtilityComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        StagingRequestUtilityComponent,
        AbiStagingSearchComponent
      ],
      providers: [
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AbiTaskHistoryManagerApiService, useClass: AbiTaskHistoryManagerApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(StagingRequestUtilityComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
