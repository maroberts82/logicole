import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {StatesComponent} from './states.component';
import {LoggerService, NotificationService} from '@lc-services/*';
import {CommonModule} from '@angular/common';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionApiService} from '../../services/permission-api.service';
import {PermissionApiServiceMock} from '../../services/permission-api.service.mock';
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

describe('StatesComponent', () => {
  let component: StatesComponent;
  let fixture: ComponentFixture<StatesComponent>;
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
        StatesComponent,
        LcElementCheckerDirective,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService, ArraySortPipePipe, StringArrayCaseInsensitiveSortPipe,
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        NotificationService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(StatesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
    loggerService = TestBed.inject(LoggerService);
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
