import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcNotes2Component} from './lc-notes2.component';
import {a11yTests, prettyPrintA11Y} from '../../accessibility';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {PipesModule} from '../../pipes/pipes.module';
import {LcDataWrapperComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {LoginService} from '../../services/core';
import {LoginServiceMock} from '../../services/core/login.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PermissionService} from '../../services/permission.service';
import {PermissionServiceMock} from '../../services/permission.service.mock';
import {UtilServiceMock} from '../../services/util.service.mock';
import {UtilService} from '../../services/util.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LcNotes2Component', () => {
  let component: LcNotes2Component;
  let fixture: ComponentFixture<LcNotes2Component>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NgxBootstrapModule.forRoot(), PipesModule.forRoot(), BrowserAnimationsModule],
      declarations: [LcNotes2Component, LcDataWrapperComponent],
      providers: [LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcNotes2Component);
    component = fixture.componentInstance;
    component.notesId = 'test';
    component.notes = [];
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
