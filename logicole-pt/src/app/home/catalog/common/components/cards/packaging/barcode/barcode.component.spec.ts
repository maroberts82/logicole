import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {NgxBootstrapModule} from '../../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {BarcodeComponent} from './barcode.component';
import {PackagingLabelsService} from '../../../../../services/packaging-labels/packaging-labels.service';
import {PackageUnitApiService} from '../../../../../services/package-unit-api/package-unit-api.service';
import {PackageUnitApiServiceMock} from '../../../../../services/package-unit-api/package-unit-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {AuthenticationServiceMock} from '../../../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../../../services/loader.service';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {PackagingDetail} from '../../../../../models/packaging-detail.model';

describe('BarcodeComponent', () => {
  let component: BarcodeComponent;
  let fixture: ComponentFixture<BarcodeComponent>;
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
        BarcodeComponent,
      ],
      providers: [
        NgForm,
        LoggerService,
        { provide: PackageUnitApiService, useClass: PackageUnitApiServiceMock },
        LoaderService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BarcodeComponent);
    component = fixture.componentInstance;
    component.inputId = 'test111222';
    component.label = 'barcode';
    component.packaging = new PackagingDetail();
    component.tooltip = 'tooltip';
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
