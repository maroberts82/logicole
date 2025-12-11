import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcOrgFinderComponent} from './lc-org-finder.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {OrganizationService} from '../../home/organization/services/organization.service';
import {LcLoadingIconComponent} from '../lc-loading-icon/lc-loading-icon.component';
import {PipesModule} from '../../pipes/pipes.module';
import {NotificationService} from '@lc-services/*';
import {OrganizationApiService} from '../../home/organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../home/organization/services/organization-api.service.mock';
import {FormsModule} from '@angular/forms';
import {NotificationServiceMock} from '../../services/core/notification.service.mock';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LcOrgFinderComponent', () => {
  let component: LcOrgFinderComponent;
  let fixture: ComponentFixture<LcOrgFinderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot()
      ],
      declarations: [LcOrgFinderComponent, LcLoadingIconComponent],
      providers: [
        LoggerService,
        {provide: OrganizationService, useClass: OrganizationApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock}
      ],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcOrgFinderComponent);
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
