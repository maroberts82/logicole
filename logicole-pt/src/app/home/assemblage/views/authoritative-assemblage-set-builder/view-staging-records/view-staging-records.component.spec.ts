import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ViewStagingRecordsComponent} from './view-staging-records.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoginService, StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {AssemblageLookupApiServiceMock} from '../../../services/assemblage-lookup-api.service.mock';
import {AssemblageLookupApiService} from '../../../services/assemblage-lookup-api.service';
import {AssemblageService} from '../../../services/assemblage.service';
import {AssemblageServiceMock} from '../../../services/assemblage.service.mock';
import {AuthoritativeAssemblageStagingServiceMock} from '../../../services/authoritative-assemblage-staging.service.mock';
import {AuthoritativeAssemblageStagingApiService} from '../../../services/authoritative-assemblage-staging-api.service';
import {AuthoritativeAssemblageStagingApiServiceMock} from '../../../services/authoritative-assemblage-staging-api.service.mock';
import {AuthoritativeAssemblageStagingService} from '../../../services/authoritative-assemblage-staging.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CommonComponentsModule} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('ViewStagingRecordsComponent', () => {
  let component: ViewStagingRecordsComponent;
  let fixture: ComponentFixture<ViewStagingRecordsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [BrowserAnimationsModule, CommonComponentsModule],
      declarations: [ViewStagingRecordsComponent],
      providers: [
        LoggerService,
        {provide: AssemblageLookupApiService, useClass: AssemblageLookupApiServiceMock},
        {provide: AssemblageService, useClass: AssemblageServiceMock},
        {provide: AuthoritativeAssemblageStagingApiService, useClass: AuthoritativeAssemblageStagingApiServiceMock},
        {provide: AuthoritativeAssemblageStagingService, useClass: AuthoritativeAssemblageStagingServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ViewStagingRecordsComponent);
    component = fixture.componentInstance;
    component.authoritativeAssemblageStagingService.displayedAssemblageSearchSummaries = [];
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
