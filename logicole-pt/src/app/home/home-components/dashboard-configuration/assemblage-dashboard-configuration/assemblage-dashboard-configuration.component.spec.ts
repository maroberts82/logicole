import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageDashboardConfigurationComponent} from './assemblage-dashboard-configuration.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {LoginServiceMock} from '../../my-profile.component.spec';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {ProfileApiServiceMock} from '../../../../services/core/profile-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('AssemblageDashboardConfigurationComponent', () => {
  let component: AssemblageDashboardConfigurationComponent;
  let fixture: ComponentFixture<AssemblageDashboardConfigurationComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [ AssemblageDashboardConfigurationComponent ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock}
      ]
    })
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageDashboardConfigurationComponent);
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
