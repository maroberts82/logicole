import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcCustomFieldValuesComponent} from './lc-custom-field-values.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../accessibility';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {NotificationService} from '../../services/core';
import {NotificationServiceMock} from '../../services/core/notification.service.mock';
import {PermissionService} from '../../services/permission.service';
import {PermissionServiceMock} from '../../services/permission.service.mock';
import {UtilService} from '../../services/util.service';
import {UtilServiceMock} from '../../services/util.service.mock';

describe('LcCustomFieldValuesComponent', () => {
  let component: LcCustomFieldValuesComponent;
  let fixture: ComponentFixture<LcCustomFieldValuesComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [LcCustomFieldValuesComponent],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [
        CUSTOM_ELEMENTS_SCHEMA,
        NO_ERRORS_SCHEMA
      ]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcCustomFieldValuesComponent);
    component = fixture.componentInstance;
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
