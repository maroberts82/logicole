import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SystemConfigurationsComponent} from './system-configurations.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {SystemConfigurationService} from '../../../../services/system-configuration.service';
import {SystemConfigurationServiceMock} from '../../../../services/system-configuration.service.mock';
import {ConfigurationGroupComponent} from '../components/configuration-group/configuration-group.component';
import {HttpTestModule} from '@lc-test-modules';
import {AuthenticationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../services/loader.service';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';

describe('SystemConfigurationsComponent', () => {
  let component: SystemConfigurationsComponent;
  let fixture: ComponentFixture<SystemConfigurationsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [SystemConfigurationsComponent],
      imports: [HttpTestModule, BrowserAnimationsModule],
      providers: [LoggerService, LoaderService,
        {provide: SystemConfigurationService, useClass: SystemConfigurationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock }],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    }).overrideComponent(ConfigurationGroupComponent, {
      set: {
        selector: 'lc-configuration-group',
        template: `<h6>Configuration group</h6>`
      }
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SystemConfigurationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
