import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ManageConfigurationComponent} from './manage-configuration.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {AbiStagingManagementApiService} from '../../services/abi-staging-management-api.service';
import {AbiDeltaManagementApiService} from '../../services/abi-delta-management-api.service';
import {AbiConfigurationManagerApiService} from '../../services/abi-configuration-manager-api.service';
import {AbiConfigurationManagerApiServiceMock} from '../../services/abi-configuration-manager-api.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {AbiUtilityApiServiceMock} from '../../services/abi-utility-api.service.mock';
import {AbiStagingManagementApiServiceMock} from '../../services/abi-staging-management-api.service.mock';
import {AbiDeltaManagementApiServiceMock} from '../../services/abi-delta-management-api.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';


describe('ManageConfigurationComponent', () => {
  let component: ManageConfigurationComponent;
  let fixture: ComponentFixture<ManageConfigurationComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
      ],
      declarations: [ManageConfigurationComponent],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AbiConfigurationManagerApiService, useClass: AbiConfigurationManagerApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AbiUtilityApiService, useClass: AbiUtilityApiServiceMock},
        {provide: AbiStagingManagementApiService, useClass: AbiStagingManagementApiServiceMock},
        {provide: AbiDeltaManagementApiService, useClass: AbiDeltaManagementApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManageConfigurationComponent);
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
