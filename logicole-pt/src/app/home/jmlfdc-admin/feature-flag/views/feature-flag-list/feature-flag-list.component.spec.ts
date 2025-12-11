import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {FeatureFlagListComponent} from './feature-flag-list.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {SystemFeatureFlagServiceMock} from '../../../../../services/feature-flag/system-feature-flag.service.mock';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {WindowService} from '../../../../../services/window.service';
import {FormsModule} from '@angular/forms';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';

describe('FeatureFlagListComponent', () => {
  let component: FeatureFlagListComponent;
  let fixture: ComponentFixture<FeatureFlagListComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        FeatureFlagListComponent,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, NotificationService,
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: SystemFeatureFlagService, useClass: SystemFeatureFlagServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FeatureFlagListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
