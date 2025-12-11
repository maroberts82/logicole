import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcBusinessSearchInputComponent} from "./lc-business-search-input.component";
import {PermissionService} from "../../../../../../services/permission.service";
import {UtilService} from "../../../../../../services/util.service";
import {UtilServiceMock} from "../../../../../../services/util.service.mock";
import {NgxBootstrapModule} from "../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module";
import {LcButtonComponent} from "@lc-common-components";
import {PermissionServiceMock} from "../../../../../../services/permission.service.mock";
import {a11yTests, prettyPrintA11Y} from "@lc-a11y/*";
import {LoggerService} from "@lc-logger-service";
import {PipesModule} from "../../../../../../pipes/pipes.module";
import {FormsModule} from "@angular/forms";
import {CUSTOM_ELEMENTS_SCHEMA} from "@angular/core";
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LcBusinessSearchInputComponent', () => {
  let component: LcBusinessSearchInputComponent;
  let fixture: ComponentFixture<LcBusinessSearchInputComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        LcBusinessSearchInputComponent,
        LcButtonComponent],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcBusinessSearchInputComponent);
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
