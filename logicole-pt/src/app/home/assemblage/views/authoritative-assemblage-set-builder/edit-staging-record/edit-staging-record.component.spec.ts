import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {EditStagingRecordComponent} from './edit-staging-record.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../../services/assemblage-api.service.mock';
import {AssemblageService} from '../../../services/assemblage.service';
import {AuthoritativeAssemblageStagingService} from '../../../services/authoritative-assemblage-staging.service';
import {AuthoritativeAssemblageStagingApiService} from '../../../services/authoritative-assemblage-staging-api.service';
import {AssemblageServiceMock} from '../../../services/assemblage.service.mock';
import {AuthoritativeAssemblageStagingApiServiceMock} from '../../../services/authoritative-assemblage-staging-api.service.mock';
import {AuthoritativeAssemblageStagingServiceMock} from '../../../services/authoritative-assemblage-staging.service.mock';

describe('EditStagingRecordComponent', () => {
  let component: EditStagingRecordComponent;
  let fixture: ComponentFixture<EditStagingRecordComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [EditStagingRecordComponent],
      providers: [
        LoggerService,
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AuthoritativeAssemblageStagingApiService, useClass: AuthoritativeAssemblageStagingApiServiceMock},
        {provide: AuthoritativeAssemblageStagingService, useClass: AuthoritativeAssemblageStagingServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(waitForAsync(() => {
    fixture = TestBed.createComponent(EditStagingRecordComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  }));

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
