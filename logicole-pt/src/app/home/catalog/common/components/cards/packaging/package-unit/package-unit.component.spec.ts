import {CUSTOM_ELEMENTS_SCHEMA, Input} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {PackagingLabelsService} from '../../../../../services/packaging-labels/packaging-labels.service';
import {PackageUnitApiService} from '../../../../../services/package-unit-api/package-unit-api.service';
import {PackageUnitApiServiceMock} from '../../../../../services/package-unit-api/package-unit-api.service.mock';
import {PackageUnitComponent} from './package-unit.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthenticationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../../services/core/authentication.service.mock';

describe('PackageUnitComponent', () => {
  let component: PackageUnitComponent;
  let fixture: ComponentFixture<PackageUnitComponent>;
  let logger: LoggerService;

  function getElementById(id) {
    return fixture.debugElement.nativeElement.querySelector(`#${id}`);
  }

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
        PackageUnitComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        {provide: PackageUnitApiService, useClass: PackageUnitApiServiceMock},
        PackagingLabelsService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PackageUnitComponent);
    component = fixture.componentInstance;
    component.inputId = 'testInputIdString';
    component.label = 'testLabelString';
    component.mode = 'packUnit';  // valid modes are: packUnit, size, and weight
    component.unit = 'container';
    component.unitText = 'testUnitTextString';
    component.quantity = 4;
    component.tooltip = 'testToolTipString';
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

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
