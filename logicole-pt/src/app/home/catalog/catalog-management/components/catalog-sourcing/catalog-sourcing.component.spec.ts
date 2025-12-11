import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CatalogSourcingComponent} from './catalog-sourcing.component';
import {LoggerService} from '@lc-logger-service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {FormsModule, NgForm} from '@angular/forms';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../../../services/util.service';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoaderService} from '../../../../../services/loader.service';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {CurrencyPipe} from '@angular/common';
import {CatalogItem} from '../../../models/catalog-item.model';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';

describe('CatalogSourcingComponent', () => {
  let component: CatalogSourcingComponent;
  let fixture: ComponentFixture<CatalogSourcingComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        ToastrModule.forRoot(),
        PaginationModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        CatalogSourcingComponent,
      ],
      providers: [
        LoggerService,
        NgForm,
        LoggerService,
        LoaderService,
        CurrencyPipe,
        { provide: AuthenticationService, useClass: AuthenticationServiceMock},
        { provide: UtilService, useClass: UtilServiceMock },
        { provide: PermissionService, useClass: PermissionServiceMock },
        { provide: NotificationService, useClass: NotificationServiceMock }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CatalogSourcingComponent);
    component = fixture.componentInstance;
    component.inputId = 'foo';
    component.catalogItemRecord = new CatalogItem();
    component.currentlyActive = true;
    component.isReadonly = false;
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
