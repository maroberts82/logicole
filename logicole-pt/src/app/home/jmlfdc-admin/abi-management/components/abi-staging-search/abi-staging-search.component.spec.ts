import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AbiStagingSearchComponent} from './abi-staging-search.component';
import {FormsModule} from '@angular/forms';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthenticationService} from '../../../../../services/core';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../services/loader.service';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {EhrInternalApiServiceMock} from '../../../ehr/services/ehr-internal-api-service.mock';
import {EhrInternalApiService} from '../../../ehr/services/ehr-internal-api.service';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {NotificationService} from '@lc-services/*';
import {AbiStagingManagementApiServiceMock} from '../../services/abi-staging-management-api.service.mock';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';
import {AbiRecordNavigationService} from '../../services/abi-record-navigation.service';

describe('AbiStagingSearchComponent', () => {
  let component: AbiStagingSearchComponent;
  let fixture: ComponentFixture<AbiStagingSearchComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [AbiStagingSearchComponent],
      providers: [
        CurrencyPipe,
        LoggerService, LoaderService, UtilService,
        AbiRecordNavigationService,
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock}
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AbiStagingSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
