import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {StringListBuilderComponent} from './string-list-builder.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {CatalogService} from '../../../../catalog-management/services/catalog.service';
import {CatalogServiceMock} from '../../../../catalog-management/services/catalog-service.mock';

describe('StringListBuilderComponent', () => {
  let component: StringListBuilderComponent;
  let fixture: ComponentFixture<StringListBuilderComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        StringListBuilderComponent,
        LcTextInputComponent,
        LcButtonComponent
      ],
      providers: [
        LoggerService,
        {provide: CatalogService, useClass: CatalogServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(StringListBuilderComponent);
    component = fixture.componentInstance;
    component.slId = 'test';
    component.slLabel = 'test';
    component.slModel = [];
    component.slDisabled = false;
    component.slPreventDuplicates = false;
    component.slValueMaxLength = 10;
    component.slPattern = '.*';
    component.slPatternMessage = 'test';
    component.slTooltip = 'test';
    component.applyCasingWithExceptions = true;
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
