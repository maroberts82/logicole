import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CommonModule} from '@angular/common';
import {ToastrModule} from 'ngx-toastr';
import {LoggerService, NotificationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PermissionApiService} from '../../services/permission-api.service';
import {PermissionApiServiceMock} from '../../services/permission-api.service.mock';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {SystemFeatureFlagServiceMock} from '../../../../../services/feature-flag/system-feature-flag.service.mock';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {LcDataWrapperComponent} from '@lc-common-components';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {BiReportsComponent} from './bi-reports.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';

describe('BiReportsComponent', () => {
  let component: BiReportsComponent;
  let fixture: ComponentFixture<BiReportsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule,
        FormsModule,
        NgxBootstrapModule,
        ToastrModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        BiReportsComponent,
        LcElementCheckerDirective,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService, ArraySortPipePipe, StringArrayCaseInsensitiveSortPipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SystemFeatureFlagService, useClass: SystemFeatureFlagServiceMock},

        NotificationService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BiReportsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    loggerService = TestBed.inject(LoggerService);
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
