import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NewSpaceOccupantComponent} from './new-space-occupant.component';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {SpaceService} from '../../../services/space.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SpaceApiService} from '../../../services/space-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {FormsModule} from '@angular/forms';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {LoggerService} from '@lc-logger-service';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';

describe('NewSpaceOccupantComponent', () => {
  let component: NewSpaceOccupantComponent;
  let fixture: ComponentFixture<NewSpaceOccupantComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [
        NewSpaceOccupantComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService, OrganizationService,
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewSpaceOccupantComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }), 10000);
  });
});
