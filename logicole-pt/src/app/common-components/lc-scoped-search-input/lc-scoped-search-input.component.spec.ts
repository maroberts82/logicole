import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../accessibility';
import {LcButtonComponent} from '..';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../pipes/pipes.module';
import {PermissionServiceMock} from '../../services/permission.service.mock';
import {PermissionService} from '../../services/permission.service';
import {UtilServiceMock} from '../../services/util.service.mock';
import {UtilService} from '../../services/util.service';
import {LcScopedSearchInputComponent} from './lc-scoped-search-input.component';

describe('LcScopedSearchInputComponent', () => {
  let component: LcScopedSearchInputComponent;
  let fixture: ComponentFixture<LcScopedSearchInputComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NgxBootstrapModule.forRoot(), PipesModule.forRoot()],
      declarations: [
        LcScopedSearchInputComponent,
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
    fixture = TestBed.createComponent(LcScopedSearchInputComponent);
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
