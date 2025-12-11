import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcButtonComponent, LcDataWrapperComponent, LcTextInputComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DrawingSpaceFillComponent} from './drawing-space-fill.component';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PipesModule} from '../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {DrawingLookupApiService} from '../../../services/drawing-lookup-api.service';
import {DrawingLookupApiServiceMock} from '../../../services/drawing-lookup-api.service.mock';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {SpaceLookupApiService} from '../services/space-lookup-api.service';
import {SpaceLookupApiServiceMock} from '../services/space-lookup-api.service.mock';
import {LcColorPickerComponent} from '../../../common-components/form-other/lc-color-picker/lc-color-picker.component';

describe('DrawingSpaceFillComponent', () => {
  let component: DrawingSpaceFillComponent;
  let fixture: ComponentFixture<DrawingSpaceFillComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        DrawingSpaceFillComponent,
        LcButtonComponent,
        LcColorPickerComponent,
        LcDataWrapperComponent,
        LcElementCheckerDirective,
        LcTextInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: DrawingLookupApiService, useClass: DrawingLookupApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceLookupApiService, useClass: SpaceLookupApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingSpaceFillComponent);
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
