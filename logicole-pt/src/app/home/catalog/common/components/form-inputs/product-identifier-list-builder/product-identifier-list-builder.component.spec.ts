import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProductIdentifierListBuilderComponent} from './product-identifier-list-builder.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcReadonlyLabelValueComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule, NgForm} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {ItemService} from '../../../../item-management/services/item.service';
import {LoaderService} from '../../../../../../services/loader.service';
import {CurrencyPipe} from '@angular/common';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';

describe('ProductIdentifierListBuilderComponent', () => {
  let component: ProductIdentifierListBuilderComponent;
  let fixture: ComponentFixture<ProductIdentifierListBuilderComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpClientTestingModule,
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        ProductIdentifierListBuilderComponent,
        LcTextInputComponent,
        LcButtonComponent,
        LcReadonlyLabelValueComponent,
      ],
      providers: [
        LoggerService,
        NgForm,
        ItemService,
        LoggerService,
        LoaderService,
        CurrencyPipe,
        { provide: UtilService, useClass: UtilServiceMock },
        { provide: NotificationService, useClass: NotificationServiceMock },
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProductIdentifierListBuilderComponent);
    component = fixture.componentInstance;
    component.pilDisabled = false;
    component.pilId = 'test';
    component.pilModel = [];
    component.label = 'test';
    component.pilModelUpdated = null;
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
