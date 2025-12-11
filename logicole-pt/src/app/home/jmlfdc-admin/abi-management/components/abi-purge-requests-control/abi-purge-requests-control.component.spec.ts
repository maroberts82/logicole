import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AbiPurgeRequestsControlComponent} from './abi-purge-requests-control.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcNumberInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';
import {LoaderService} from '../../../../../services/loader.service';
import {EhrInternalApiServiceMock} from '../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../ehr/services/ehr-internal-api.service';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NotificationService} from '@lc-services/*';
import {AbiStagingManagementApiServiceMock} from '../../services/abi-staging-management-api.service.mock';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {DropDownListsApiService} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';
import {DropDownListsApiServiceMock} from '../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service.mock';

describe('AbiPurgeRequestsControlComponent', () => {
  let component: AbiPurgeRequestsControlComponent;
  let fixture: ComponentFixture<AbiPurgeRequestsControlComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        AbiPurgeRequestsControlComponent,
        LcNumberInputComponent,
        LcButtonComponent
      ],
      providers: [
        AbiRecordNavigationService, LoggerService,
        LoaderService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: DropDownListsApiService, useClass: DropDownListsApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AbiPurgeRequestsControlComponent);
    component = fixture.componentInstance;
    component.prcId = 'test';
    component.prcLabel = 'test';
    component.prcTooltip = 'test';
    component.prcMaxRetention = 365;
    component.prcMinRetention = 30;
    component.prcRetentionPeriodModel = 40;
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
